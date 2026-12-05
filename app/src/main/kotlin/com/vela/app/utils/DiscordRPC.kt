

package com.vela.app.utils

import android.content.Context
import com.vela.app.BuildConfig
import com.vela.app.R
import com.vela.app.constants.DiscordActivityButton1CustomUrlKey
import com.vela.app.constants.DiscordActivityButton1EnabledKey
import com.vela.app.constants.DiscordActivityButton1LabelKey
import com.vela.app.constants.DiscordActivityButton1UrlSourceKey
import com.vela.app.constants.DiscordActivityButton2CustomUrlKey
import com.vela.app.constants.DiscordActivityButton2EnabledKey
import com.vela.app.constants.DiscordActivityButton2LabelKey
import com.vela.app.constants.DiscordActivityButton2UrlSourceKey
import com.vela.app.constants.DiscordActivityDetailsKey
import com.vela.app.constants.DiscordActivityNameKey
import com.vela.app.constants.DiscordActivityPlatformKey
import com.vela.app.constants.DiscordActivityStateKey
import com.vela.app.constants.DiscordActivityTypeKey
import com.vela.app.constants.DiscordLargeImageCustomUrlKey
import com.vela.app.constants.DiscordLargeImageTypeKey

import com.vela.app.constants.DiscordPresenceStatusKey
import com.vela.app.constants.DiscordShowWhenPausedKey
import com.vela.app.constants.DiscordSmallImageCustomUrlKey
import com.vela.app.constants.DiscordSmallImageTypeKey
import com.vela.app.constants.DiscordSmallImageTypeKey
import com.vela.app.db.entities.Song
import com.vela.app.discord.DiscordActivityPlatform
import com.vela.app.discord.DiscordActivityType
import com.vela.app.discord.DiscordOnlineStatus
import com.vela.app.discord.DiscordPresenceActivity
import com.vela.app.discord.DiscordPresenceAssets
import com.vela.app.discord.DiscordPresenceButton
import com.vela.app.discord.DiscordPresenceTimestamps
import com.vela.app.discord.DiscordSocialPresenceClient
import com.vela.app.discord.DiscordStatusDisplayType
import timber.log.Timber

class DiscordRPC(
    private val context: Context,
    private val accessToken: String,
) {
    companion object {
        private const val PAUSE_IMAGE_URL =
            "https://avatars.githubusercontent.com/u/258176326?s=200&v=4"
        private const val APP_ICON_URL =
            "https://avatars.githubusercontent.com/u/258176326?s=200&v=4"
        private const val TAG = "DiscordRPC"
    }

    private val translationCache: MutableMap<String, String> = mutableMapOf()
    private var lastSongId: String? = null

    fun isRpcRunning(): Boolean = DiscordSocialPresenceClient.isStarted

    suspend fun stopActivity() {
        DiscordSocialPresenceClient.clearPresence(accessToken).getOrElse {
            Timber.tag(TAG).v(it, "clearPresence failed")
        }
    }

    suspend fun closeRPC() {
        DiscordSocialPresenceClient.close().getOrElse {
            Timber.tag(TAG).v(it, "close failed")
        }
    }

    suspend fun updateSong(
        song: Song,
        currentPlaybackTimeMillis: Long,
        isPaused: Boolean = false,
    ) = runCatching {
        if (lastSongId != song.song.id) {
            translationCache.clear()
            DiscordImageResolver.clearCache()
            lastSongId = song.song.id
        }

        val showWhenPaused = context.dataStore[DiscordShowWhenPausedKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordShowWhenPaused
        if (isPaused && !showWhenPaused) {
            Timber.tag(TAG).v("Paused and show-when-paused is disabled; clearing Discord presence")
            stopActivity()
            return@runCatching
        }

        val translatedMap = translateSongFields(song)
        val appName = context.getString(R.string.app_name)
        val namePref = context.dataStore[DiscordActivityNameKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordActivityName
        val detailsPref = context.dataStore[DiscordActivityDetailsKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordActivityDetails
        val statePref = context.dataStore[DiscordActivityStateKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordActivityState

        val activityName =
            sourceValue(
                pref = namePref,
                song = song,
                translatedMap = translatedMap,
                default = appName,
            )

        val activityDetails =
            sourceValue(
                pref = detailsPref,
                song = song,
                translatedMap = translatedMap,
                default = song.song.title.ifBlank { appName },
            ).toDiscordText(maxLength = 128, fallback = song.song.title.ifBlank { appName })

        val activityState =
            sourceValue(
                pref = statePref,
                song = song,
                translatedMap = translatedMap,
                default = song.artists.joinToString { it.name }.ifBlank { appName },
            ).toDiscordText(maxLength = 128, fallback = appName)

        val baseSongUrl = song.youtubeMusicUrl()
        val resolvedImages = DiscordImageResolver.resolveImagesForSong(context, song)
        val largeImageType = context.dataStore[DiscordLargeImageTypeKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordLargeImageType
        val largeImageCustomUrl = context.dataStore[DiscordLargeImageCustomUrlKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordLargeImageCustomUrl
        val smallImageType = context.dataStore[DiscordSmallImageTypeKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordSmallImageType
        val smallImageCustomUrl = context.dataStore[DiscordSmallImageCustomUrlKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordSmallImageCustomUrl

        val largeImage =
            when (largeImageType.lowercase()) {
                "appicon" -> {
                    APP_ICON_URL
                }

                else -> {
                    DiscordImageResolver.buildImageUrl(
                        imageType = largeImageType,
                        customUrl = largeImageCustomUrl,
                        resolvedImages = resolvedImages,
                        song = song,
                    )
                }
            }

        val smallImage =
            when {
                isPaused -> {
                    PAUSE_IMAGE_URL
                }

                smallImageType.equals("appicon", ignoreCase = true) -> {
                    APP_ICON_URL
                }

                else -> {
                    DiscordImageResolver.buildImageUrl(
                        imageType = smallImageType,
                        customUrl = smallImageCustomUrl,
                        resolvedImages = resolvedImages,
                        song = song,
                    )
                }
            }

        val largeText = resolveLargeText(song, translatedMap)
        val smallText =
            if (isPaused) {
                "Paused"
            } else {
                resolveSmallText(song, translatedMap, smallImageType, appName)
            }

        val buttons = resolveButtons(song)
        val activityType =
            DiscordActivityType.fromPreference(
                context.dataStore[DiscordActivityTypeKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordActivityType,
            )
        val platform =
            DiscordActivityPlatform.fromPreference(
                context.dataStore[DiscordActivityPlatformKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordActivityPlatform,
            )
        val status =
            DiscordOnlineStatus.fromPreference(
                context.dataStore[DiscordPresenceStatusKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordPresenceStatus,
            )

        val timestamps =
            buildTimestamps(
                song = song,
                currentPlaybackTimeMillis = currentPlaybackTimeMillis,
                isPaused = isPaused,
                showWhenPaused = showWhenPaused,
            )

        val activity =
            DiscordPresenceActivity(
                applicationId = BuildConfig.DISCORD_APPLICATION_ID_LONG,
                name = activityName.toDiscordText(maxLength = 128, fallback = appName),
                type = activityType,
                details = activityDetails,
                state = activityState,
                detailsUrl = baseSongUrl.toDiscordUrl(),
                assets =
                    DiscordPresenceAssets(
                        largeImage = largeImage.toDiscordUrl(),
                        largeText = largeText.toDiscordText(maxLength = 128),
                        largeUrl = largeImage.toDiscordUrl(),
                        smallImage = smallImage.toDiscordUrl(),
                        smallText = smallText.toDiscordText(maxLength = 128),
                        smallUrl = baseSongUrl.toDiscordUrl(),
                    ),
                buttons = buttons,
                timestamps = timestamps,
                statusDisplayType = DiscordStatusDisplayType.State,
                supportedPlatforms = platform,
                onlineStatus = status,
            )

        DiscordSocialPresenceClient
            .updatePresence(
                accessToken = accessToken,
                activity = activity,
            ).getOrThrow()

        Timber.tag(TAG).i(
            "Updated Discord presence via Gateway name=%s details=%s state=%s",
            activityName,
            activityDetails,
            activityState,
        )
    }

    suspend fun refreshActivity(
        song: Song,
        currentPlaybackTimeMillis: Long,
        isPaused: Boolean = false,
    ) = runCatching {
        updateSong(song, currentPlaybackTimeMillis, isPaused).getOrThrow()
    }

    private suspend fun translateSongFields(song: Song): Map<String, String> {
        return emptyMap()
    }

    private fun sourceValue(
        pref: String,
        song: Song,
        translatedMap: Map<String, String>,
        default: String,
    ): String =
        when (pref.uppercase()) {
            "ARTIST" -> translatedMap["{artist}"] ?: song.artists.firstOrNull()?.name ?: default
            "ALBUM" -> translatedMap["{album}"] ?: song.song.albumName ?: song.album?.title ?: default
            "SONG" -> translatedMap["{song}"] ?: song.song.title.ifBlank { default }
            "APP" -> context.getString(R.string.app_name)
            else -> default
        }

    private suspend fun resolveLargeText(
        song: Song,
        translatedMap: Map<String, String>,
    ): String? =
        translatedMap["{album}"] ?: song.song.albumName ?: song.album?.title ?: song.song.title

    private fun resolveSmallText(
        song: Song,
        translatedMap: Map<String, String>,
        smallImageType: String,
        appName: String,
    ): String? {
        val base =
            when (smallImageType.lowercase()) {
                "song" -> translatedMap["{song}"] ?: song.song.title
                "artist" -> translatedMap["{artist}"] ?: song.artists.firstOrNull()?.name
                "thumbnail", "album" -> translatedMap["{album}"] ?: song.song.albumName ?: song.album?.title
                "appicon", "app" -> appName
                "dontshow", "none" -> null
                else -> translatedMap["{artist}"] ?: song.artists.firstOrNull()?.name
            }

        return base?.let { "$it on $appName" }
    }

    private suspend fun resolveButtons(song: Song): List<DiscordPresenceButton> {
        val button1Label = context.dataStore[DiscordActivityButton1LabelKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordButton1Label
        val button1Enabled = context.dataStore[DiscordActivityButton1EnabledKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordButton1Enabled
        val button2Label = context.dataStore[DiscordActivityButton2LabelKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordButton2Label
        val button2Enabled = context.dataStore[DiscordActivityButton2EnabledKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordButton2Enabled
        val button1UrlSource = context.dataStore[DiscordActivityButton1UrlSourceKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordButton1UrlSource
        val button1CustomUrl = context.dataStore[DiscordActivityButton1CustomUrlKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordButton1CustomUrl
        val button2UrlSource = context.dataStore[DiscordActivityButton2UrlSourceKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordButton2UrlSource
        val button2CustomUrl =
            context.dataStore[DiscordActivityButton2CustomUrlKey]
                ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDiscordButton2CustomUrl

        return buildList {
            if (button1Enabled) {
                val url = resolveUrl(button1UrlSource, song, button1CustomUrl)
                if (button1Label.isNotBlank() && !url.isNullOrBlank()) {
                    add(DiscordPresenceButton(button1Label.toButtonLabel(), url))
                }
            }

            if (button2Enabled) {
                val url = resolveUrl(button2UrlSource, song, button2CustomUrl)
                if (button2Label.isNotBlank() && !url.isNullOrBlank()) {
                    add(DiscordPresenceButton(button2Label.toButtonLabel(), url))
                }
            }
        }.take(2)
    }

    private fun resolveUrl(
        source: String,
        song: Song,
        custom: String,
    ): String? =
        when (source.lowercase()) {
            "songurl" -> {
                song.youtubeMusicUrl()
            }

            "artisturl" -> {
                song.artists
                    .firstOrNull()
                    ?.id
                    ?.takeUnless { song.song.isLocal || it.startsWith("LOCAL_ARTIST_") || it.isLocalMediaId() }
                    ?.let { "https://music.youtube.com/channel/$it" }
            }

            "albumurl" -> {
                song.album?.playlistId?.let { "https://music.youtube.com/playlist?list=$it" }
            }

            "custom" -> {
                custom.normalizeUrl()
            }

            else -> {
                null
            }
        }?.toDiscordUrl()

    private fun buildTimestamps(
        song: Song,
        currentPlaybackTimeMillis: Long,
        isPaused: Boolean,
        showWhenPaused: Boolean,
    ): DiscordPresenceTimestamps {
        if (isPaused && showWhenPaused) {
            val pausedStartMs = System.currentTimeMillis() - currentPlaybackTimeMillis.coerceAtLeast(0L)
            return DiscordPresenceTimestamps(
                startMs = pausedStartMs,
            )
        }

        val durationSeconds = song.song.duration.toLong()
        if (isPaused || durationSeconds <= 0L) {
            return DiscordPresenceTimestamps()
        }

        val startMs = System.currentTimeMillis() - currentPlaybackTimeMillis.coerceAtLeast(0L)
        return DiscordPresenceTimestamps(
            startMs = startMs,
            endMs = startMs + durationSeconds * 1000L,
        )
    }

    private fun String.normalizeUrl(): String? {
        val trimmed = trim()
        if (trimmed.isBlank()) return null
        return if (
            trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    private fun String?.toDiscordText(
        maxLength: Int,
        fallback: String? = null,
    ): String? {
        val value = this?.trim().orEmpty().ifBlank { fallback?.trim().orEmpty() }
        return value
            .takeIf { it.length >= 2 }
            ?.take(maxLength)
    }

    private fun String?.toDiscordUrl(): String? = this?.normalizeUrl()?.take(256)

    private fun String.toButtonLabel(): String = trim().take(32).ifBlank { context.getString(R.string.app_name) }

    private fun Song.youtubeMusicUrl(): String? =
        song.id
            .takeUnless { song.isLocal || it.isLocalMediaId() }
            ?.let { "https://music.youtube.com/watch?v=$it" }
}
