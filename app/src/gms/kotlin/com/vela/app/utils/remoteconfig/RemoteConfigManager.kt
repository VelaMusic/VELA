package com.vela.app.utils.remoteconfig

import android.content.Context
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.vela.app.BuildConfig
import timber.log.Timber

/**
 * Firebase Remote Config — GMS flavor only (same pattern as AnalyticsBootstrap).
 *
 * Lets behaviour change from the Firebase console without an app update.
 * `App.onCreate` calls [install] once; [install] sets local defaults (so the
 * app works offline and on first run), then fetches + activates in the
 * background. Values are read through the accessors below, never through
 * FirebaseRemoteConfig directly, so every read has a safe fallback if Remote
 * Config is unavailable (no google-services.json, fetch failed, ...).
 *
 * Keys (also created in the Firebase console template with these defaults):
 * - [KEY_TOGETHER_SERVER_URL]: Listen Together server URL override. Empty
 *   means "no override" — the built-in / server.json server list applies.
 * - [KEY_TOGETHER_MAX_RECONNECT_ATTEMPTS]: how many times the Together
 *   client retries a dropped connection before giving up.
 * - [KEY_EXTENSIONS_SETTINGS_VISIBLE]: whether the Extensions ("Add-on
 *   servers") row shows on the main Settings screen.
 */
object RemoteConfigManager {

    const val KEY_TOGETHER_SERVER_URL = "listen_together_server_url"
    const val KEY_TOGETHER_MAX_RECONNECT_ATTEMPTS = "listen_together_max_reconnect_attempts"
    const val KEY_EXTENSIONS_SETTINGS_VISIBLE = "extensions_settings_visible"

    const val DEFAULT_TOGETHER_SERVER_URL = ""
    const val DEFAULT_TOGETHER_MAX_RECONNECT_ATTEMPTS = 15L
    const val DEFAULT_EXTENSIONS_SETTINGS_VISIBLE = true

    // Remote values refresh at most once an hour; instant in debug builds so
    // console changes can be verified without waiting.
    private val MIN_FETCH_INTERVAL_SECONDS = if (BuildConfig.DEBUG) 0L else 3600L

    @Volatile
    private var remoteConfig: FirebaseRemoteConfig? = null

    fun install(context: Context) {
        try {
            val config = FirebaseRemoteConfig.getInstance()
            remoteConfig = config
            config.setConfigSettingsAsync(
                FirebaseRemoteConfigSettings.Builder()
                    .setMinimumFetchIntervalInSeconds(MIN_FETCH_INTERVAL_SECONDS)
                    .build()
            )
            config.setDefaultsAsync(
                mapOf(
                    KEY_TOGETHER_SERVER_URL to DEFAULT_TOGETHER_SERVER_URL,
                    KEY_TOGETHER_MAX_RECONNECT_ATTEMPTS to DEFAULT_TOGETHER_MAX_RECONNECT_ATTEMPTS,
                    KEY_EXTENSIONS_SETTINGS_VISIBLE to DEFAULT_EXTENSIONS_SETTINGS_VISIBLE,
                )
            )
            config.fetchAndActivate()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Timber.i("Remote Config fetched: updated=${task.result}")
                    } else {
                        Timber.w(task.exception, "Remote Config fetch failed — using local defaults")
                    }
                }
        } catch (t: Throwable) {
            // A broken/missing Firebase setup must never take the app down.
            Timber.w(t, "RemoteConfigManager.install failed — remote values stay at defaults")
        }
    }

    /** Listen Together server URL override, or "" for "no override". */
    val togetherServerUrl: String
        get() = try {
            remoteConfig?.getString(KEY_TOGETHER_SERVER_URL) ?: DEFAULT_TOGETHER_SERVER_URL
        } catch (t: Throwable) {
            DEFAULT_TOGETHER_SERVER_URL
        }

    /** Whether the Extensions row shows in Settings; true unless Remote Config says otherwise. */
    val extensionsSettingsVisible: Boolean
        get() = try {
            remoteConfig?.getBoolean(KEY_EXTENSIONS_SETTINGS_VISIBLE) ?: DEFAULT_EXTENSIONS_SETTINGS_VISIBLE
        } catch (t: Throwable) {
            DEFAULT_EXTENSIONS_SETTINGS_VISIBLE
        }

    /** Max Together reconnect attempts; always >= 1. */
    val togetherMaxReconnectAttempts: Long
        get() = try {
            val value = remoteConfig?.getLong(KEY_TOGETHER_MAX_RECONNECT_ATTEMPTS)
                ?: DEFAULT_TOGETHER_MAX_RECONNECT_ATTEMPTS
            if (value < 1) DEFAULT_TOGETHER_MAX_RECONNECT_ATTEMPTS else value
        } catch (t: Throwable) {
            DEFAULT_TOGETHER_MAX_RECONNECT_ATTEMPTS
        }
}
