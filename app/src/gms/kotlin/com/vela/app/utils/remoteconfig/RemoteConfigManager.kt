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
 * - One boolean per remaining main Settings row (Account, Appearance,
 *   Player & audio, Swipe Flow, Content, AI Lyrics, Listening Summary,
 *   Privacy, Storage, Backup & Restore, About, System Update):
 *   `KEY_<ROW>_SETTINGS_VISIBLE`, true = row shows. All default true;
 *   only Extensions defaults to false on the server.
 * - [KEY_ABOUT_CONNECT_VISIBLE]: whether the Connect section shows on the
 *   About screen. When false, Connect is hidden and the Instagram row moves
 *   into the Community section instead.
 * - [KEY_ABOUT_TELEGRAM_USERNAME]: Telegram username shown on the About
 *   screen (no @). The Telegram rows link to https://t.me/<username>.
 * - [KEY_ABOUT_DISCORD_VISIBLE]: whether the Discord row shows in the
 *   Community section on the About screen.
 */
object RemoteConfigManager {

    const val KEY_TOGETHER_SERVER_URL = "listen_together_server_url"
    const val KEY_TOGETHER_MAX_RECONNECT_ATTEMPTS = "listen_together_max_reconnect_attempts"
    const val KEY_EXTENSIONS_SETTINGS_VISIBLE = "extensions_settings_visible"
    const val KEY_ACCOUNT_SETTINGS_VISIBLE = "account_settings_visible"
    const val KEY_APPEARANCE_SETTINGS_VISIBLE = "appearance_settings_visible"
    const val KEY_PLAYER_SETTINGS_VISIBLE = "player_settings_visible"
    const val KEY_SWIPE_FLOW_SETTINGS_VISIBLE = "swipe_flow_settings_visible"
    const val KEY_CONTENT_SETTINGS_VISIBLE = "content_settings_visible"
    const val KEY_AI_LYRICS_SETTINGS_VISIBLE = "ai_lyrics_settings_visible"
    const val KEY_LISTENING_SUMMARY_SETTINGS_VISIBLE = "listening_summary_settings_visible"
    const val KEY_PRIVACY_SETTINGS_VISIBLE = "privacy_settings_visible"
    const val KEY_STORAGE_SETTINGS_VISIBLE = "storage_settings_visible"
    const val KEY_BACKUP_SETTINGS_VISIBLE = "backup_settings_visible"
    const val KEY_ABOUT_SETTINGS_VISIBLE = "about_settings_visible"
    const val KEY_SYSTEM_UPDATE_SETTINGS_VISIBLE = "system_update_settings_visible"
    const val KEY_ABOUT_CONNECT_VISIBLE = "about_connect_visible"
    const val KEY_ABOUT_TELEGRAM_USERNAME = "about_telegram_username"
    const val KEY_ABOUT_DISCORD_VISIBLE = "about_discord_visible"

    const val DEFAULT_TOGETHER_SERVER_URL = ""
    const val DEFAULT_TOGETHER_MAX_RECONNECT_ATTEMPTS = 15L
    const val DEFAULT_EXTENSIONS_SETTINGS_VISIBLE = true
    const val DEFAULT_ACCOUNT_SETTINGS_VISIBLE = true
    const val DEFAULT_APPEARANCE_SETTINGS_VISIBLE = true
    const val DEFAULT_PLAYER_SETTINGS_VISIBLE = true
    const val DEFAULT_SWIPE_FLOW_SETTINGS_VISIBLE = true
    const val DEFAULT_CONTENT_SETTINGS_VISIBLE = true
    const val DEFAULT_AI_LYRICS_SETTINGS_VISIBLE = true
    const val DEFAULT_LISTENING_SUMMARY_SETTINGS_VISIBLE = true
    const val DEFAULT_PRIVACY_SETTINGS_VISIBLE = true
    const val DEFAULT_STORAGE_SETTINGS_VISIBLE = true
    const val DEFAULT_BACKUP_SETTINGS_VISIBLE = true
    const val DEFAULT_ABOUT_SETTINGS_VISIBLE = true
    const val DEFAULT_SYSTEM_UPDATE_SETTINGS_VISIBLE = true
    const val DEFAULT_ABOUT_CONNECT_VISIBLE = true
    const val DEFAULT_ABOUT_TELEGRAM_USERNAME = "velamusicapp"
    const val DEFAULT_ABOUT_DISCORD_VISIBLE = false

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
                    KEY_ACCOUNT_SETTINGS_VISIBLE to DEFAULT_ACCOUNT_SETTINGS_VISIBLE,
                    KEY_APPEARANCE_SETTINGS_VISIBLE to DEFAULT_APPEARANCE_SETTINGS_VISIBLE,
                    KEY_PLAYER_SETTINGS_VISIBLE to DEFAULT_PLAYER_SETTINGS_VISIBLE,
                    KEY_SWIPE_FLOW_SETTINGS_VISIBLE to DEFAULT_SWIPE_FLOW_SETTINGS_VISIBLE,
                    KEY_CONTENT_SETTINGS_VISIBLE to DEFAULT_CONTENT_SETTINGS_VISIBLE,
                    KEY_AI_LYRICS_SETTINGS_VISIBLE to DEFAULT_AI_LYRICS_SETTINGS_VISIBLE,
                    KEY_LISTENING_SUMMARY_SETTINGS_VISIBLE to DEFAULT_LISTENING_SUMMARY_SETTINGS_VISIBLE,
                    KEY_PRIVACY_SETTINGS_VISIBLE to DEFAULT_PRIVACY_SETTINGS_VISIBLE,
                    KEY_STORAGE_SETTINGS_VISIBLE to DEFAULT_STORAGE_SETTINGS_VISIBLE,
                    KEY_BACKUP_SETTINGS_VISIBLE to DEFAULT_BACKUP_SETTINGS_VISIBLE,
                    KEY_ABOUT_SETTINGS_VISIBLE to DEFAULT_ABOUT_SETTINGS_VISIBLE,
                    KEY_SYSTEM_UPDATE_SETTINGS_VISIBLE to DEFAULT_SYSTEM_UPDATE_SETTINGS_VISIBLE,
                    KEY_ABOUT_CONNECT_VISIBLE to DEFAULT_ABOUT_CONNECT_VISIBLE,
                    KEY_ABOUT_TELEGRAM_USERNAME to DEFAULT_ABOUT_TELEGRAM_USERNAME,
                    KEY_ABOUT_DISCORD_VISIBLE to DEFAULT_ABOUT_DISCORD_VISIBLE,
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

    /** Shared safe read for the per-row visibility flags. */
    private fun booleanFlag(key: String, default: Boolean): Boolean = try {
        remoteConfig?.getBoolean(key) ?: default
    } catch (t: Throwable) {
        default
    }

    /** Whether the Account row shows in Settings; true unless Remote Config says otherwise. */
    val accountSettingsVisible: Boolean
        get() = booleanFlag(KEY_ACCOUNT_SETTINGS_VISIBLE, DEFAULT_ACCOUNT_SETTINGS_VISIBLE)

    /** Whether the Appearance row shows in Settings; true unless Remote Config says otherwise. */
    val appearanceSettingsVisible: Boolean
        get() = booleanFlag(KEY_APPEARANCE_SETTINGS_VISIBLE, DEFAULT_APPEARANCE_SETTINGS_VISIBLE)

    /** Whether the Player row shows in Settings; true unless Remote Config says otherwise. */
    val playerSettingsVisible: Boolean
        get() = booleanFlag(KEY_PLAYER_SETTINGS_VISIBLE, DEFAULT_PLAYER_SETTINGS_VISIBLE)

    /** Whether the Swipe Flow row shows in Settings; true unless Remote Config says otherwise. */
    val swipeFlowSettingsVisible: Boolean
        get() = booleanFlag(KEY_SWIPE_FLOW_SETTINGS_VISIBLE, DEFAULT_SWIPE_FLOW_SETTINGS_VISIBLE)

    /** Whether the Content row shows in Settings; true unless Remote Config says otherwise. */
    val contentSettingsVisible: Boolean
        get() = booleanFlag(KEY_CONTENT_SETTINGS_VISIBLE, DEFAULT_CONTENT_SETTINGS_VISIBLE)

    /** Whether the Ai Lyrics row shows in Settings; true unless Remote Config says otherwise. */
    val aiLyricsSettingsVisible: Boolean
        get() = booleanFlag(KEY_AI_LYRICS_SETTINGS_VISIBLE, DEFAULT_AI_LYRICS_SETTINGS_VISIBLE)

    /** Whether the Listening Summary row shows in Settings; true unless Remote Config says otherwise. */
    val listeningSummarySettingsVisible: Boolean
        get() = booleanFlag(KEY_LISTENING_SUMMARY_SETTINGS_VISIBLE, DEFAULT_LISTENING_SUMMARY_SETTINGS_VISIBLE)

    /** Whether the Privacy row shows in Settings; true unless Remote Config says otherwise. */
    val privacySettingsVisible: Boolean
        get() = booleanFlag(KEY_PRIVACY_SETTINGS_VISIBLE, DEFAULT_PRIVACY_SETTINGS_VISIBLE)

    /** Whether the Storage row shows in Settings; true unless Remote Config says otherwise. */
    val storageSettingsVisible: Boolean
        get() = booleanFlag(KEY_STORAGE_SETTINGS_VISIBLE, DEFAULT_STORAGE_SETTINGS_VISIBLE)

    /** Whether the Backup row shows in Settings; true unless Remote Config says otherwise. */
    val backupSettingsVisible: Boolean
        get() = booleanFlag(KEY_BACKUP_SETTINGS_VISIBLE, DEFAULT_BACKUP_SETTINGS_VISIBLE)

    /** Whether the About row shows in Settings; true unless Remote Config says otherwise. */
    val aboutSettingsVisible: Boolean
        get() = booleanFlag(KEY_ABOUT_SETTINGS_VISIBLE, DEFAULT_ABOUT_SETTINGS_VISIBLE)

    /** Whether the System Update row shows in Settings; true unless Remote Config says otherwise. */
    val systemUpdateSettingsVisible: Boolean
        get() = booleanFlag(KEY_SYSTEM_UPDATE_SETTINGS_VISIBLE, DEFAULT_SYSTEM_UPDATE_SETTINGS_VISIBLE)

    /** Whether the Connect section shows on the About screen; false hides Connect and moves Instagram into Community. */
    val aboutConnectVisible: Boolean
        get() = booleanFlag(KEY_ABOUT_CONNECT_VISIBLE, DEFAULT_ABOUT_CONNECT_VISIBLE)

    /** About screen Telegram username (no @); the Telegram rows link to https://t.me/<username>. Falls back to the default when unset or blank. */
    val aboutTelegramUsername: String
        get() = try {
            remoteConfig?.getString(KEY_ABOUT_TELEGRAM_USERNAME)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_ABOUT_TELEGRAM_USERNAME
        } catch (t: Throwable) {
            DEFAULT_ABOUT_TELEGRAM_USERNAME
        }

    /** Whether the Discord row shows in the Community section on the About screen; false hides it. */
    val aboutDiscordVisible: Boolean
        get() = booleanFlag(KEY_ABOUT_DISCORD_VISIBLE, DEFAULT_ABOUT_DISCORD_VISIBLE)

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

