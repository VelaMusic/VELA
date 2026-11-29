/*
 * NomaTune (2026)
 * © Shahdullah — github.com/shahdullah
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 *
 * Based on ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.vela.app

import android.app.Application
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.edit
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.request.CachePolicy
import coil3.request.allowHardware
import coil3.request.crossfade
import com.vela.app.constants.*
import com.vela.app.extensions.*
import com.vela.app.ui.screens.settings.ThemePalettes
import com.vela.app.ui.theme.ThemeSeedPalette
import com.vela.app.ui.theme.ThemeSeedPaletteCodec
import com.vela.app.utils.dataStore
import com.vela.app.utils.PreferenceStore
import com.vela.app.utils.ProxyUtils
import com.vela.app.utils.YTPlayerUtils
import com.vela.app.utils.get
import com.vela.app.utils.reportException
import com.vela.app.utils.clearPlaybackWebAuthSession
import com.vela.app.utils.clearPlaybackAuthSession
import com.vela.app.innertube.YouTube
import com.vela.app.innertube.models.YouTubeLocale
import com.vela.app.kugou.KuGou
import com.vela.app.lastfm.LastFM
import com.vela.app.canvas.VelaCanvas
import com.vela.app.paxsenix.PaxsenixLyrics
import com.vela.app.storage.StorageFolderKind
import com.vela.app.storage.StorageLocationRepository
import com.vela.app.ui.player.CanvasArtworkPlaybackCache
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import android.content.Intent
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.system.exitProcess
import timber.log.Timber
import okhttp3.Dns
import androidx.datastore.preferences.core.stringPreferencesKey
import java.net.Proxy
import java.util.*
import java.util.concurrent.atomic.AtomicBoolean
import com.vela.app.playback.stream.ResolveAudioStreamUseCase
import com.vela.app.playback.stream.YoutubeiStreamRepository
import com.vela.app.utils.toPlaybackAuthState
import com.vela.app.utils.potoken.BotGuardTokenGenerator
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

@HiltAndroidApp
class App : Application(), SingletonImageLoader.Factory {
    @Inject
    lateinit var youtubeiStreamRepository: YoutubeiStreamRepository

    @Inject
    lateinit var resolveAudioStream: ResolveAudioStreamUseCase

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    @Volatile private var isInitialized = false
    private val didRunImageCacheTrim = AtomicBoolean(false)

    private fun currentProcessName(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Application.getProcessName()
        } else {
            val pid = android.os.Process.myPid()
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            activityManager?.runningAppProcesses
                ?.firstOrNull { it.pid == pid }
                ?.processName
        }
    }
    
    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate() {
        super.onCreate()
        instance = this
        if (currentProcessName()?.endsWith(":crash") == true) {
            Timber.plant(Timber.DebugTree())
            return
        }
        BotGuardTokenGenerator.initialize(this)
        PreferenceStore.start(this)
        Timber.plant(Timber.DebugTree())
        try {
            Timber.plant(com.vela.app.utils.GlobalLogTree())
        } catch (_: Exception) {}

        initializeCriticalSync()
        scheduleUpdateCheck()
        initializeDeferredAsync()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (::youtubeiStreamRepository.isInitialized) {
            youtubeiStreamRepository.trimMemory(level)
        }
    }

    /**
     * Enqueues the periodic update check as soon as the process starts.
     *
     * Previously the only thing that ever called [UpdateNotificationManager.schedulePeriodicUpdateCheck]
     * was the Updates settings screen, so a user who never opened that screen had no work
     * enqueued at all and could sit on an old build indefinitely without ever being told a
     * new release existed. WorkManager's KEEP policy makes this idempotent.
     */
    private fun scheduleUpdateCheck() {
        applicationScope.launch(Dispatchers.IO) {
            runCatching {
                com.vela.app.utils.UpdateNotificationManager.createNotificationChannel(this@App)
                val enabled = dataStore.data.first()[com.vela.app.constants.EnableUpdateNotificationKey] ?: true
                if (enabled) {
                    com.vela.app.utils.UpdateNotificationManager.schedulePeriodicUpdateCheck(this@App)
                    com.vela.app.utils.UpdateNotificationManager.enqueueImmediateUpdateCheck(this@App)
                }
            }.onFailure { reportException(it) }
        }
    }

    private fun initializeCriticalSync() {
        CanvasArtworkPlaybackCache.init(this)
        VelaCanvas.initialize(BuildConfig.CANVAS_BEARER_TOKEN)
        PaxsenixLyrics.setUserAgent("Vela", BuildConfig.VERSION_NAME)

        val locale = Locale.getDefault()
        val languageTag = locale.toLanguageTag().replace("-Hant", "")
        YouTube.locale = YouTubeLocale(
            gl = locale.country.takeIf { it in CountryCodeToName } ?: "US",
            hl = locale.language.takeIf { it in LanguageCodeToName }
                ?: languageTag.takeIf { it in LanguageCodeToName }
                ?: "en"
        )
        if (languageTag == "zh-TW") {
            KuGou.useTraditionalChinese = true
        }
        LastFM.initialize(
            apiKey = BuildConfig.LASTFM_API_KEY,
            secret = BuildConfig.LASTFM_SECRET
        )
    }

    private fun initializeDeferredAsync() {
        // Match Epsilon Music's startup network warm-up. Resolving the common
        // YouTube hosts before the first tap removes cold DNS lookup latency
        // from the first player/stream request; this is best-effort and never
        // blocks application startup.
        applicationScope.launch(Dispatchers.IO) {
            listOf(
                "music.youtube.com",
                "youtubei.googleapis.com",
                "googlevideo.com",
            ).forEach { host ->
                runCatching { java.net.InetAddress.getAllByName(host) }
                    .onFailure { Timber.tag("PlaybackWarmup").d(it, "DNS warm-up skipped for $host") }
            }
        }

        applicationScope.launch(Dispatchers.IO) {
            try {
                youtubeiStreamRepository.preWarm()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (throwable: Throwable) {
                Timber.tag("YoutubeiResolver").w(throwable, "youtubei.js runtime prewarm failed")
            }
        }

        applicationScope.launch(Dispatchers.IO) {
            try {
                val prefs = dataStore.data.first()
                
                prefs[ContentCountryKey]?.takeIf { it != SYSTEM_DEFAULT }?.let { country ->
                    YouTube.locale = YouTube.locale.copy(gl = country)
                }
                prefs[ContentLanguageKey]?.takeIf { it != SYSTEM_DEFAULT }?.let { lang ->
                    YouTube.locale = YouTube.locale.copy(hl = lang)
                }
                
                LastFM.sessionKey = prefs[LastFMSessionKey]

                ProxyUtils.applyYouTubeProxy(
                    enabled = prefs[ProxyEnabledKey] == true,
                    type = prefs[ProxyTypeKey].toEnum(defaultValue = Proxy.Type.HTTP),
                    host = prefs[ProxyHostKey],
                    port = prefs[ProxyPortKey],
                    username = prefs[ProxyUsernameKey],
                    password = prefs[ProxyPasswordKey],
                )
                YouTube.streamBypassProxy = YouTube.proxy != null && prefs[StreamBypassProxyKey] == true

                if (prefs[IpRotationEnabledKey] == true) {
                    try {
                        YouTube.enableIpRotation()
                    } catch (e: Exception) {
                        reportException(e)
                    }
                }

                if (prefs[UseLoginForBrowse] != false) {
                    YouTube.useLoginForBrowse = true
                }
                
                // Apply random theme on startup if enabled
                if (prefs[RandomThemeOnStartupKey] == true) {
                    val randomPalette = ThemePalettes.generateRandomPalette()
                    val seedPalette = ThemeSeedPalette(
                        primary = randomPalette.primary,
                        secondary = randomPalette.secondary,
                        tertiary = randomPalette.tertiary,
                        neutral = randomPalette.neutral
                    )
                    val encodedPalette = ThemeSeedPaletteCodec.encodeForPreference(seedPalette, "Random")
                    dataStore.edit { settings ->
                        settings[CustomThemeColorKey] = encodedPalette
                    }
                }
                
                isInitialized = true
            } catch (e: Exception) {
                Timber.e(e, "Error during deferred initialization")
                reportException(e)
            }
        }

        applicationScope.launch(Dispatchers.IO) {
            dataStore.data
                .map {
                    Triple(
                        it[EnableDnsOverHttpsKey] ?: false,
                        it[DnsOverHttpsProviderKey] ?: "Cloudflare",
                        it[stringPreferencesKey("customDnsUrl")] ?: "https://"
                    )
                }
                .distinctUntilChanged()
                .collect { (enabled, provider, customUrl) ->
                    if (enabled) {
                        val dnsProviderUrls = mapOf(
                            "Google" to "https://dns.google/dns-query",
                            "Cloudflare" to "https://cloudflare-dns.com/dns-query",
                            "AdGuard" to "https://dns.adguard.com/dns-query",
                            "Quad9" to "https://dns.quad9.net/dns-query"
                        )
                        val url = if (provider == "Custom") customUrl else dnsProviderUrls[provider]
                        if (!url.isNullOrBlank() && url.startsWith("https://")) {
                            runCatching {
                                YouTube.dns = YouTube.createDnsOverHttps(url)
                            }
                        } else {
                            YouTube.dns = Dns.SYSTEM
                        }
                    } else {
                        YouTube.dns = Dns.SYSTEM
                    }
                }
        }

        applicationScope.launch(Dispatchers.IO) {
            dataStore.data
                .map { it.toPlaybackAuthState() }
                .distinctUntilChanged()
                .collect { authState ->
                    YouTube.authState = authState
                    resolveAudioStream.clear()
                    YTPlayerUtils.clearPlaybackAuthCaches()
                    BotGuardTokenGenerator.invalidateAll()
                    youtubeiStreamRepository.invalidateSessions()
                    YTPlayerUtils.preWarmYoutubeiPoTokens(authState)
                }
        }

        applicationScope.launch(Dispatchers.IO) {
            dataStore.data
                .map { it.toPlaybackAuthState().visitorData }
                .distinctUntilChanged()
                .collect { visitorData ->
                    if (!visitorData.isNullOrBlank()) return@collect
                    YouTube.visitorData().onFailure {
                        reportException(it)
                    }.getOrNull()?.also { newVisitorData ->
                        dataStore.edit { settings ->
                            settings[VisitorDataKey] = newVisitorData
                        }
                    }
                }
        }

        try {
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                try {
                    val sw = StringWriter()
                    val pw = PrintWriter(sw)
                    throwable.printStackTrace(pw)
                    val stack = sw.toString()

                    val intent = Intent(this@App, DebugActivity::class.java).apply {
                        putExtra(DebugActivity.EXTRA_STACK_TRACE, stack)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    }
                    startActivity(intent)
                    try { Thread.sleep(100) } catch (_: InterruptedException) {}
                } catch (e: Exception) {
                    reportException(e)
                } finally {
                    android.os.Process.killProcess(android.os.Process.myPid())
                    exitProcess(2)
                }
            }
        } catch (e: Exception) {
            reportException(e)
        }
        applicationScope.launch(Dispatchers.IO) {
            dataStore.data
                .map { it[LastFMSessionKey] }
                .distinctUntilChanged()
                .collect { sessionKey ->
                    LastFM.sessionKey = sessionKey
                }
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        val smartTrimmer = dataStore[SmartTrimmerKey] ?: false
        val imageCacheConfig = resolveImageDiskCacheConfig(dataStore[MaxImageCacheSizeKey])

        // Kept as an explicit local (build + attach separated) rather than one long
        // chained expression: the chained form produced a coroutine lambda that R8
        // mis-dexed into unverifiable bytecode (java.lang.VerifyError on launch,
        // "Uninitialized Reference: org.json.JSONException" in
        // App$newImageLoader$1.invokeSuspend).
        val diskCacheBuilder =
            DiskCache.Builder()
                .directory(StorageLocationRepository.cacheDirectory(this, StorageFolderKind.IMAGE_CACHE))
                .maxSizeBytes(imageCacheConfig.maxSizeBytes)
        val diskCache = diskCacheBuilder.build()

        if (smartTrimmer && imageCacheConfig.policy == CachePolicy.ENABLED && didRunImageCacheTrim.compareAndSet(false, true)) {
            applicationScope.launch(Dispatchers.IO) { trimImageDiskCache(diskCache) }
        }

        return ImageLoader
            .Builder(this)
            .crossfade(true)
            .allowHardware(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
            .diskCache(diskCache)
            .diskCachePolicy(imageCacheConfig.policy)
            .build()
    }

    private fun trimImageDiskCache(diskCache: DiskCache) {
        try {
            val limitBytes = diskCache.maxSize
            if (limitBytes <= 0L || limitBytes == Long.MAX_VALUE) return

            val dir = java.io.File(diskCache.directory.toString())
            if (!dir.exists()) return

            val files = dir.walkTopDown().filter { it.isFile }.sortedBy { it.lastModified() }.toList()
            var currentSize = files.sumOf { it.length() }
            if (currentSize <= limitBytes) return

            for (file in files) {
                if (currentSize <= limitBytes) break
                val size = file.length()
                if (runCatching { file.delete() }.getOrDefault(false)) currentSize -= size
            }
        } catch (_: Exception) {
        }
    }

    companion object {
        lateinit var instance: App
            private set

        fun forgetAccount(
            context: Context,
            clearWebAuthSession: Boolean = true,
        ) {
            if (clearWebAuthSession) {
                clearPlaybackWebAuthSession(context)
            }
            // Drop the in-memory playback auth immediately. Otherwise playback keeps using the
            // previous cookie / PoToken until the DataStore collector catches up, which is how a
            // signed-out device ends up sending an authenticated-but-dead request and getting
            // "Please sign in" back from YouTube.
            YouTube.authState = com.vela.app.innertube.PlaybackAuthState.EMPTY
            YTPlayerUtils.clearPlaybackAuthCaches()
            CoroutineScope(Dispatchers.IO).launch {
                context.dataStore.edit { settings ->
                    settings.clearPlaybackAuthSession()
                }
                context.dataStore.data.first().let { prefs ->
                    YouTube.authState = prefs.toPlaybackAuthState()
                }
                YTPlayerUtils.clearPlaybackAuthCaches()
            }
        }
    }
}

internal data class ImageDiskCacheConfig(
    val policy: CachePolicy,
    val maxSizeBytes: Long,
)

internal fun resolveImageDiskCacheConfig(maxImageCacheSizeMb: Int?): ImageDiskCacheConfig {
    val sizeMb = maxImageCacheSizeMb ?: 512
    if (sizeMb == 0) return ImageDiskCacheConfig(policy = CachePolicy.DISABLED, maxSizeBytes = 1L)
    if (sizeMb < 0) return ImageDiskCacheConfig(policy = CachePolicy.ENABLED, maxSizeBytes = Long.MAX_VALUE)
    val bytesPerMb = 1024L * 1024L
    val safeSizeMb = sizeMb.toLong().coerceAtMost(Long.MAX_VALUE / bytesPerMb)
    return ImageDiskCacheConfig(policy = CachePolicy.ENABLED, maxSizeBytes = safeSizeMb * bytesPerMb)
}
