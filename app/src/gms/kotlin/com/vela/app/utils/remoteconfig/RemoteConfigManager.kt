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

    // v6 — 1. About screen links
    const val KEY_INSTAGRAM_USERNAME = "about_instagram_username"
    const val KEY_DISCORD_INVITE = "about_discord_invite"
    const val KEY_GITHUB_PROFILE = "about_github_profile"
    const val KEY_LINKEDIN_PROFILE = "about_linkedin_profile"
    const val KEY_X_PROFILE = "about_x_profile"
    const val KEY_BMC_USERNAME = "about_bmc_username"
    const val KEY_GITHUB_REPO = "about_github_repo"
    // v6 — 2. Appearance
    const val KEY_DYNAMIC_THEME = "default_dynamic_theme"
    const val KEY_HIGH_REFRESH_RATE = "default_high_refresh_rate"
    const val KEY_HAPTICS = "default_haptics"
    const val KEY_THEME_COLOR = "default_theme_color"
    const val KEY_APP_FONT = "default_app_font"
    const val KEY_APP_ICON = "default_app_icon"
    const val KEY_NEW_PLAYER_DESIGN = "default_new_player_design"
    const val KEY_SHOW_CODEC_ON_PLAYER = "default_show_codec_on_player"
    const val KEY_HIDE_PLAYER_SLIDER = "default_hide_player_slider"
    const val KEY_HIDE_PLAYER_THUMBNAIL = "default_hide_player_thumbnail"
    const val KEY_CROP_ALBUM_ART = "default_crop_album_art"
    const val KEY_PLAYER_BACKGROUND_STYLE = "default_player_background_style"
    const val KEY_MINI_PLAYER_BACKGROUND_STYLE = "default_mini_player_background_style"
    const val KEY_OPEN_TAB = "default_open_tab"
    const val KEY_PLAYER_BUTTONS_STYLE = "default_player_buttons_style"
    const val KEY_PLAYER_STYLE = "default_player_style"
    const val KEY_LYRICS_TEXT_POSITION = "default_lyrics_text_position"
    const val KEY_LYRICS_CLICK_CHANGE = "default_lyrics_click_change"
    const val KEY_LYRICS_AUTO_SCROLL = "default_lyrics_auto_scroll"
    const val KEY_LYRICS_ANIMATION_STYLE = "default_lyrics_animation_style"
    const val KEY_LYRICS_TEXT_SIZE = "default_lyrics_text_size"
    const val KEY_LYRICS_LINE_SPACING = "default_lyrics_line_spacing"
    const val KEY_LYRICS_GLOW_EFFECT = "default_lyrics_glow_effect"
    const val KEY_SWIPE_LYRICS_CHANGE_SONG = "default_swipe_lyrics_change_song"
    const val KEY_SHOW_PLAY_PAUSE_ON_THUMBNAIL = "default_show_play_pause_on_thumbnail"
    const val KEY_HIDE_STATUS_BAR_FULLSCREEN = "default_hide_status_bar_fullscreen"
    const val KEY_PLAYER_SLIDER_STYLE = "default_player_slider_style"
    const val KEY_SQUIGGLY_SLIDER = "default_squiggly_slider"
    const val KEY_SWIPE_THUMBNAIL_CHANGE_SONG = "default_swipe_thumbnail_change_song"
    const val KEY_MINI_PLAYER_SWIPE_SENSITIVITY = "default_mini_player_swipe_sensitivity"
    const val KEY_CANVAS_ANIMATION = "default_canvas_animation"
    const val KEY_GRID_CELL_SIZE = "default_grid_cell_size"
    const val KEY_SWIPE_TO_SONG = "default_swipe_to_song"
    const val KEY_SWIPE_TO_REMOVE_SONG = "default_swipe_to_remove_song"
    const val KEY_HOME_CAROUSEL = "default_home_carousel"
    const val KEY_SHOW_LIKED_PLAYLIST = "default_show_liked_playlist"
    const val KEY_SHOW_DOWNLOADED_PLAYLIST = "default_show_downloaded_playlist"
    const val KEY_SHOW_EXPORTED_PLAYLIST = "default_show_exported_playlist"
    const val KEY_SHOW_TOP_PLAYLIST = "default_show_top_playlist"
    const val KEY_SHOW_CACHED_PLAYLIST = "default_show_cached_playlist"
    const val KEY_SHOW_COMMENT_BUTTON = "default_show_comment_button"
    const val KEY_LIBRARY_CHIP = "default_library_chip"
    const val KEY_THUMBNAIL_CORNER_RADIUS = "default_thumbnail_corner_radius"
    const val KEY_THEME_MODE = "default_theme_mode"
    const val KEY_PURE_BLACK = "default_pure_black"
    const val KEY_PURE_BLACK_MINI_PLAYER = "default_pure_black_mini_player"
    const val KEY_MONOCHROME_THEME = "default_monochrome_theme"
    const val KEY_USE_NEW_MINI_PLAYER_DESIGN = "default_use_new_mini_player_design"
    const val KEY_AMBIENT_SHOW_ART = "default_ambient_show_art"
    const val KEY_AMBIENT_ART_SCALE = "default_ambient_art_scale"
    const val KEY_AMBIENT_SHOW_TITLE = "default_ambient_show_title"
    const val KEY_AMBIENT_SHOW_ARTIST = "default_ambient_show_artist"
    const val KEY_AMBIENT_SHOW_LYRICS = "default_ambient_show_lyrics"
    const val KEY_AMBIENT_SPACING = "default_ambient_spacing"
    const val KEY_LIQUID_GLASS_ENABLED = "default_liquid_glass_enabled"
    const val KEY_LIQUID_GLASS_VIBRANCY = "default_liquid_glass_vibrancy"
    const val KEY_LIQUID_GLASS_BLUR_RADIUS = "default_liquid_glass_blur_radius"
    const val KEY_LIQUID_GLASS_LENS_HEIGHT = "default_liquid_glass_lens_height"
    const val KEY_LIQUID_GLASS_LENS_AMOUNT = "default_liquid_glass_lens_amount"
    const val KEY_LIQUID_GLASS_CHROMATIC_ABERRATION = "default_liquid_glass_chromatic_aberration"
    const val KEY_LIQUID_GLASS_DEPTH_EFFECT = "default_liquid_glass_depth_effect"
    const val KEY_LIQUID_GLASS_SURFACE_TINT = "default_liquid_glass_surface_tint"
    const val KEY_LIQUID_GLASS_SURFACE_OPACITY = "default_liquid_glass_surface_opacity"
    const val KEY_LIQUID_GLASS_TEXT_COLOR = "default_liquid_glass_text_color"
    const val KEY_LIQUID_GLASS_PLAYER = "default_liquid_glass_player"
    const val KEY_LIQUID_GLASS_MINI_PLAYER = "default_liquid_glass_mini_player"
    const val KEY_LIQUID_GLASS_NAV_BAR = "default_liquid_glass_nav_bar"
    const val KEY_FLOATING_NAV_BAR = "default_floating_nav_bar"
    // v6 — 3. Player
    const val KEY_AUDIO_QUALITY = "default_audio_quality"
    const val KEY_AUDIO_QUALITY_WIFI = "default_audio_quality_wifi"
    const val KEY_AUDIO_QUALITY_CELLULAR = "default_audio_quality_cellular"
    const val KEY_DOWNLOAD_QUALITY = "default_download_quality"
    const val KEY_PLAYBACK_ENGINE = "default_playback_engine"
    const val KEY_AUDIO_LOUDNESS_PRESET = "default_audio_loudness_preset"
    const val KEY_CROSSFADE_ENABLED = "default_crossfade_enabled"
    const val KEY_CROSSFADE_DURATION = "default_crossfade_duration"
    const val KEY_CROSSFADE_GAPLESS = "default_crossfade_gapless"
    const val KEY_AUTOMIX_CROSSFADE = "default_automix_crossfade"
    const val KEY_AUTOMIX_DEBUG_OVERLAY = "default_automix_debug_overlay"
    const val KEY_PERSISTENT_QUEUE = "default_persistent_queue"
    const val KEY_SKIP_SILENCE = "default_skip_silence"
    const val KEY_SKIP_SILENCE_INSTANT = "default_skip_silence_instant"
    const val KEY_AUDIO_NORMALIZATION = "default_audio_normalization"
    const val KEY_AUDIO_OFFLOAD = "default_audio_offload"
    const val KEY_PRELOAD_NEXT_SONG = "default_preload_next_song"
    const val KEY_PRELOAD_NEXT_SONG_LIMIT = "default_preload_next_song_limit"
    const val KEY_PRELOAD_LYRICS = "default_preload_lyrics"
    const val KEY_DATA_SAVER = "default_data_saver"
    const val KEY_EXPORT_AS_MP3 = "default_export_as_mp3"
    const val KEY_GOOGLE_CAST = "default_google_cast"
    const val KEY_SHOW_SEEK_BUTTONS = "default_show_seek_buttons"
    const val KEY_PROGRESSIVE_SEEK = "default_progressive_seek"
    const val KEY_AUTO_LOAD_MORE = "default_auto_load_more"
    const val KEY_DISABLE_LOAD_MORE_REPEAT_ALL = "default_disable_load_more_repeat_all"
    const val KEY_AUTO_DOWNLOAD_ON_LIKE = "default_auto_download_on_like"
    const val KEY_DOWNLOAD_WITH_METADATA = "default_download_with_metadata"
    const val KEY_SIMILAR_CONTENT = "default_similar_content"
    const val KEY_AUTO_SKIP_ON_ERROR = "default_auto_skip_on_error"
    const val KEY_PERSISTENT_SHUFFLE = "default_persistent_shuffle"
    const val KEY_REMEMBER_SHUFFLE_REPEAT = "default_remember_shuffle_repeat"
    const val KEY_SHUFFLE_PLAYLIST_FIRST = "default_shuffle_playlist_first"
    const val KEY_PREVENT_DUPLICATE_TRACKS = "default_prevent_duplicate_tracks"
    const val KEY_STOP_MUSIC_ON_TASK_CLEAR = "default_stop_music_on_task_clear"
    const val KEY_PAUSE_ON_MUTE = "default_pause_on_mute"
    const val KEY_RESUME_ON_BLUETOOTH = "default_resume_on_bluetooth"
    const val KEY_AUTOPLAY_ON_AUTO = "default_autoplay_on_auto"
    const val KEY_KEEP_SCREEN_ON = "default_keep_screen_on"
    // v6 — 4. Swipe Flow
    const val KEY_SWIPE_FLOW_ENABLED = "default_swipe_flow_enabled"
    const val KEY_SWIPE_FLOW_AUTOPLAY = "default_swipe_flow_autoplay"
    const val KEY_SWIPE_FLOW_AUTO_NEXT = "default_swipe_flow_auto_next"
    const val KEY_SWIPE_FLOW_HIDE_RECENT = "default_swipe_flow_hide_recent"
    const val KEY_SWIPE_FLOW_ANIMATED_BACKGROUND = "default_swipe_flow_animated_background"
    const val KEY_SWIPE_FLOW_LYRICS = "default_swipe_flow_lyrics"
    const val KEY_SWIPE_FLOW_CELLULAR_PREFETCH = "default_swipe_flow_cellular_prefetch"
    // v6 — 5. Content
    const val KEY_APP_LANGUAGE = "default_app_language"
    const val KEY_CONTENT_LANGUAGE = "default_content_language"
    const val KEY_CONTENT_COUNTRY = "default_content_country"
    const val KEY_SUGGESTION_REGION = "default_suggestion_region"
    const val KEY_HIDE_EXPLICIT = "default_hide_explicit"
    const val KEY_HIDE_VIDEO_SONGS = "default_hide_video_songs"
    const val KEY_HIDE_YOUTUBE_SHORTS = "default_hide_youtube_shorts"
    const val KEY_SPONSORBLOCK = "default_sponsorblock"
    const val KEY_SHOW_ARTIST_DESCRIPTION = "default_show_artist_description"
    const val KEY_SHOW_ARTIST_SUBSCRIBER_COUNT = "default_show_artist_subscriber_count"
    const val KEY_SHOW_MONTHLY_LISTENERS = "default_show_monthly_listeners"
    const val KEY_SHOW_ARTIST_VIDEO = "default_show_artist_video"
    const val KEY_SHOW_ARTIST_BACKGROUND_VIDEO = "default_show_artist_background_video"
    const val KEY_ALBUM_CANVAS = "default_album_canvas"
    const val KEY_PROXY_ENABLED = "default_proxy_enabled"
    const val KEY_PROXY_TYPE = "default_proxy_type"
    const val KEY_ENABLE_LRCLIB = "default_enable_lrclib"
    const val KEY_ENABLE_KUGOU = "default_enable_kugou"
    const val KEY_ENABLE_BETTER_LYRICS = "default_enable_better_lyrics"
    const val KEY_ENABLE_SIMP_MUSIC = "default_enable_simp_music"
    const val KEY_ENABLE_YOU_LY_PLUS = "default_enable_you_ly_plus"
    const val KEY_ENABLE_PAXSENIX = "default_enable_paxsenix"
    const val KEY_LYRICS_ROMANIZE_AS_MAIN = "default_lyrics_romanize_as_main"
    const val KEY_QUICK_PICKS = "default_quick_picks"
    const val KEY_TOP_SIZE = "default_top_size"
    const val KEY_SHOW_SPEED_DIAL = "default_show_speed_dial"
    const val KEY_RANDOMIZE_HOME_ORDER = "default_randomize_home_order"
    const val KEY_IP_VERSION = "default_ip_version"
    const val KEY_ROMANIZE_JAPANESE = "default_romanize_japanese"
    const val KEY_ROMANIZE_KOREAN = "default_romanize_korean"
    const val KEY_ROMANIZE_CHINESE = "default_romanize_chinese"
    const val KEY_ROMANIZE_HINDI = "default_romanize_hindi"
    const val KEY_ROMANIZE_PUNJABI = "default_romanize_punjabi"
    const val KEY_ROMANIZE_RUSSIAN = "default_romanize_russian"
    const val KEY_ROMANIZE_UKRAINIAN = "default_romanize_ukrainian"
    const val KEY_ROMANIZE_SERBIAN = "default_romanize_serbian"
    const val KEY_ROMANIZE_BULGARIAN = "default_romanize_bulgarian"
    const val KEY_ROMANIZE_BELARUSIAN = "default_romanize_belarusian"
    const val KEY_ROMANIZE_KYRGYZ = "default_romanize_kyrgyz"
    const val KEY_ROMANIZE_MACEDONIAN = "default_romanize_macedonian"
    const val KEY_ROMANIZE_CYRILLIC_BY_LINE = "default_romanize_cyrillic_by_line"
    // v6 — 6. AI Lyrics
    const val KEY_AI_PROVIDER = "default_ai_provider"
    const val KEY_AI_BASE_URL = "default_ai_base_url"
    const val KEY_AI_MODEL = "default_ai_model"
    const val KEY_TRANSLATE_LANGUAGE = "default_translate_language"
    const val KEY_TRANSLATE_MODE = "default_translate_mode"
    const val KEY_AUTO_TRANSLATE = "default_auto_translate"
    const val KEY_AI_RECOMMENDATIONS = "default_ai_recommendations"
    const val KEY_CREATE_FROM_TASTE_DAILY = "default_create_from_taste_daily"
    const val KEY_DEEPL_FORMALITY = "default_deepl_formality"
    // v6 — 7. Privacy
    const val KEY_PAUSE_LISTEN_HISTORY = "default_pause_listen_history"
    const val KEY_PAUSE_SEARCH_HISTORY = "default_pause_search_history"
    const val KEY_DISABLE_SCREENSHOTS = "default_disable_screenshots"
    // v6 — 8. Storage
    const val KEY_MAX_IMAGE_CACHE_SIZE = "default_max_image_cache_size"
    const val KEY_MAX_SONG_CACHE_SIZE = "default_max_song_cache_size"
    // v6 — 9. Account
    const val KEY_USE_LOGIN_FOR_BROWSE = "default_use_login_for_browse"
    const val KEY_YTM_SYNC = "default_ytm_sync"
    const val KEY_RECOMMENDATION_SOURCE = "default_recommendation_source"
    const val KEY_LISTENBRAINZ_ENABLED = "default_listenbrainz_enabled"
    // v6 — 10. Extensions
    const val KEY_PREFER_EXTENSION_AUDIO = "default_prefer_extension_audio"
    const val KEY_PREFERRED_AUDIO_ADDON_ID = "default_preferred_audio_addon_id"
    // v6 — 11. System update
    const val KEY_AUTO_UPDATE_CHECK = "default_auto_update_check"
    const val KEY_UPDATE_NOTIFICATIONS = "default_update_notifications"
    const val KEY_BETA_UPDATES = "default_beta_updates"
    // v6 — 12. Listen Together
    const val KEY_TOGETHER_AUTO_APPROVAL = "default_together_auto_approval"
    const val KEY_TOGETHER_SYNC_VOLUME = "default_together_sync_volume"
    const val KEY_TOGETHER_SMART_RESYNC = "default_together_smart_resync"
    // v6 — 13. Discord
    const val KEY_DISCORD_RPC_ENABLED = "default_discord_rpc_enabled"
    const val KEY_DISCORD_PRESENCE_STATUS = "default_discord_presence_status"
    const val KEY_DISCORD_ACTIVITY_PLATFORM = "default_discord_activity_platform"
    const val KEY_DISCORD_ACTIVITY_NAME = "default_discord_activity_name"
    const val KEY_DISCORD_ACTIVITY_DETAILS = "default_discord_activity_details"
    const val KEY_DISCORD_ACTIVITY_STATE = "default_discord_activity_state"
    const val KEY_DISCORD_SHOW_WHEN_PAUSED = "default_discord_show_when_paused"
    const val KEY_DISCORD_ACTIVITY_TYPE = "default_discord_activity_type"
    const val KEY_DISCORD_LARGE_IMAGE_TYPE = "default_discord_large_image_type"
    const val KEY_DISCORD_SMALL_IMAGE_TYPE = "default_discord_small_image_type"
    const val KEY_DISCORD_LARGE_IMAGE_CUSTOM_URL = "default_discord_large_image_custom_url"
    const val KEY_DISCORD_SMALL_IMAGE_CUSTOM_URL = "default_discord_small_image_custom_url"
    const val KEY_DISCORD_BUTTON1_ENABLED = "default_discord_button1_enabled"
    const val KEY_DISCORD_BUTTON2_ENABLED = "default_discord_button2_enabled"
    const val KEY_DISCORD_BUTTON1_LABEL = "default_discord_button1_label"
    const val KEY_DISCORD_BUTTON2_LABEL = "default_discord_button2_label"
    const val KEY_DISCORD_BUTTON1_URL_SOURCE = "default_discord_button1_url_source"
    const val KEY_DISCORD_BUTTON2_URL_SOURCE = "default_discord_button2_url_source"
    const val KEY_DISCORD_BUTTON1_CUSTOM_URL = "default_discord_button1_custom_url"
    const val KEY_DISCORD_BUTTON2_CUSTOM_URL = "default_discord_button2_custom_url"
    // v6 — 14. Last.fm
    const val KEY_LASTFM_SCROBBLING = "default_lastfm_scrobbling"
    const val KEY_LASTFM_NOW_PLAYING = "default_lastfm_now_playing"
    const val KEY_LASTFM_SEND_LIKES = "default_lastfm_send_likes"
    const val KEY_SCROBBLE_MIN_DURATION = "default_scrobble_min_duration"
    const val KEY_SCROBBLE_DELAY_PERCENT = "default_scrobble_delay_percent"
    const val KEY_SCROBBLE_DELAY_SECONDS = "default_scrobble_delay_seconds"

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

    // v6 — 1. About screen links
    const val DEFAULT_INSTAGRAM_USERNAME = "velamusic.in"
    const val DEFAULT_DISCORD_INVITE = "discord.gg/sQxjHvQu4"
    const val DEFAULT_GITHUB_PROFILE = "VihaanAngaria"
    const val DEFAULT_LINKEDIN_PROFILE = "vihaanangaria"
    const val DEFAULT_X_PROFILE = "VihaanAngaria"
    const val DEFAULT_BMC_USERNAME = "vihaanangaria"
    const val DEFAULT_GITHUB_REPO = "VelaMusic/VELA"
    // v6 — 2. Appearance
    const val DEFAULT_DYNAMIC_THEME = true
    const val DEFAULT_HIGH_REFRESH_RATE = true
    const val DEFAULT_HAPTICS = true
    const val DEFAULT_THEME_COLOR = "FFED5564"
    const val DEFAULT_APP_FONT = "system"
    const val DEFAULT_APP_ICON = "L1"
    const val DEFAULT_NEW_PLAYER_DESIGN = true
    const val DEFAULT_SHOW_CODEC_ON_PLAYER = false
    const val DEFAULT_HIDE_PLAYER_SLIDER = true
    const val DEFAULT_HIDE_PLAYER_THUMBNAIL = false
    const val DEFAULT_CROP_ALBUM_ART = false
    const val DEFAULT_PLAYER_BACKGROUND_STYLE = "GLOW_ANIMATED"
    const val DEFAULT_MINI_PLAYER_BACKGROUND_STYLE = "DEFAULT"
    const val DEFAULT_OPEN_TAB = "HOME"
    const val DEFAULT_PLAYER_BUTTONS_STYLE = "DEFAULT"
    const val DEFAULT_PLAYER_STYLE = "V4"
    const val DEFAULT_LYRICS_TEXT_POSITION = "LEFT"
    const val DEFAULT_LYRICS_CLICK_CHANGE = true
    const val DEFAULT_LYRICS_AUTO_SCROLL = true
    const val DEFAULT_LYRICS_ANIMATION_STYLE = "vela_1"
    const val DEFAULT_LYRICS_TEXT_SIZE = 24f
    const val DEFAULT_LYRICS_LINE_SPACING = 1.3f
    const val DEFAULT_LYRICS_GLOW_EFFECT = false
    const val DEFAULT_SWIPE_LYRICS_CHANGE_SONG = false
    const val DEFAULT_SHOW_PLAY_PAUSE_ON_THUMBNAIL = false
    const val DEFAULT_HIDE_STATUS_BAR_FULLSCREEN = false
    const val DEFAULT_PLAYER_SLIDER_STYLE = "SLIM"
    const val DEFAULT_SQUIGGLY_SLIDER = false
    const val DEFAULT_SWIPE_THUMBNAIL_CHANGE_SONG = true
    const val DEFAULT_MINI_PLAYER_SWIPE_SENSITIVITY = 0.73f
    const val DEFAULT_CANVAS_ANIMATION = false
    const val DEFAULT_GRID_CELL_SIZE = "BIG"
    const val DEFAULT_SWIPE_TO_SONG = true
    const val DEFAULT_SWIPE_TO_REMOVE_SONG = false
    const val DEFAULT_HOME_CAROUSEL = true
    const val DEFAULT_SHOW_LIKED_PLAYLIST = true
    const val DEFAULT_SHOW_DOWNLOADED_PLAYLIST = true
    const val DEFAULT_SHOW_EXPORTED_PLAYLIST = true
    const val DEFAULT_SHOW_TOP_PLAYLIST = true
    const val DEFAULT_SHOW_CACHED_PLAYLIST = true
    const val DEFAULT_SHOW_COMMENT_BUTTON = false
    const val DEFAULT_LIBRARY_CHIP = "LIBRARY"
    const val DEFAULT_THUMBNAIL_CORNER_RADIUS = 3f
    const val DEFAULT_THEME_MODE = "AUTO"
    const val DEFAULT_PURE_BLACK = false
    const val DEFAULT_PURE_BLACK_MINI_PLAYER = false
    const val DEFAULT_MONOCHROME_THEME = false
    const val DEFAULT_USE_NEW_MINI_PLAYER_DESIGN = true
    const val DEFAULT_AMBIENT_SHOW_ART = true
    const val DEFAULT_AMBIENT_ART_SCALE = 0.85f
    const val DEFAULT_AMBIENT_SHOW_TITLE = false
    const val DEFAULT_AMBIENT_SHOW_ARTIST = false
    const val DEFAULT_AMBIENT_SHOW_LYRICS = true
    const val DEFAULT_AMBIENT_SPACING = 32f
    const val DEFAULT_LIQUID_GLASS_ENABLED = false
    const val DEFAULT_LIQUID_GLASS_VIBRANCY = 1f
    const val DEFAULT_LIQUID_GLASS_BLUR_RADIUS = 8f
    const val DEFAULT_LIQUID_GLASS_LENS_HEIGHT = 0.5f
    const val DEFAULT_LIQUID_GLASS_LENS_AMOUNT = 0.5f
    const val DEFAULT_LIQUID_GLASS_CHROMATIC_ABERRATION = true
    const val DEFAULT_LIQUID_GLASS_DEPTH_EFFECT = true
    const val DEFAULT_LIQUID_GLASS_SURFACE_TINT = 0
    const val DEFAULT_LIQUID_GLASS_SURFACE_OPACITY = 0.4f
    const val DEFAULT_LIQUID_GLASS_TEXT_COLOR = 0
    const val DEFAULT_LIQUID_GLASS_PLAYER = true
    const val DEFAULT_LIQUID_GLASS_MINI_PLAYER = true
    const val DEFAULT_LIQUID_GLASS_NAV_BAR = true
    const val DEFAULT_FLOATING_NAV_BAR = false
    // v6 — 3. Player
    const val DEFAULT_AUDIO_QUALITY = "OPUS"
    const val DEFAULT_AUDIO_QUALITY_WIFI = "LOSSLESS"
    const val DEFAULT_AUDIO_QUALITY_CELLULAR = "MEDIUM"
    const val DEFAULT_DOWNLOAD_QUALITY = "YOUTUBE"
    const val DEFAULT_PLAYBACK_ENGINE = "AUTO"
    const val DEFAULT_AUDIO_LOUDNESS_PRESET = "NORMAL"
    const val DEFAULT_CROSSFADE_ENABLED = false
    const val DEFAULT_CROSSFADE_DURATION = 5f
    const val DEFAULT_CROSSFADE_GAPLESS = true
    const val DEFAULT_AUTOMIX_CROSSFADE = false
    const val DEFAULT_AUTOMIX_DEBUG_OVERLAY = false
    const val DEFAULT_PERSISTENT_QUEUE = true
    const val DEFAULT_SKIP_SILENCE = false
    const val DEFAULT_SKIP_SILENCE_INSTANT = false
    const val DEFAULT_AUDIO_NORMALIZATION = true
    const val DEFAULT_AUDIO_OFFLOAD = false
    const val DEFAULT_PRELOAD_NEXT_SONG = true
    const val DEFAULT_PRELOAD_NEXT_SONG_LIMIT = 10
    const val DEFAULT_PRELOAD_LYRICS = true
    const val DEFAULT_DATA_SAVER = false
    const val DEFAULT_EXPORT_AS_MP3 = false
    const val DEFAULT_GOOGLE_CAST = true
    const val DEFAULT_SHOW_SEEK_BUTTONS = false
    const val DEFAULT_PROGRESSIVE_SEEK = false
    const val DEFAULT_AUTO_LOAD_MORE = true
    const val DEFAULT_DISABLE_LOAD_MORE_REPEAT_ALL = false
    const val DEFAULT_AUTO_DOWNLOAD_ON_LIKE = false
    const val DEFAULT_DOWNLOAD_WITH_METADATA = true
    const val DEFAULT_SIMILAR_CONTENT = true
    const val DEFAULT_AUTO_SKIP_ON_ERROR = false
    const val DEFAULT_PERSISTENT_SHUFFLE = false
    const val DEFAULT_REMEMBER_SHUFFLE_REPEAT = true
    const val DEFAULT_SHUFFLE_PLAYLIST_FIRST = false
    const val DEFAULT_PREVENT_DUPLICATE_TRACKS = false
    const val DEFAULT_STOP_MUSIC_ON_TASK_CLEAR = false
    const val DEFAULT_PAUSE_ON_MUTE = false
    const val DEFAULT_RESUME_ON_BLUETOOTH = false
    const val DEFAULT_AUTOPLAY_ON_AUTO = false
    const val DEFAULT_KEEP_SCREEN_ON = false
    // v6 — 4. Swipe Flow
    const val DEFAULT_SWIPE_FLOW_ENABLED = true
    const val DEFAULT_SWIPE_FLOW_AUTOPLAY = true
    const val DEFAULT_SWIPE_FLOW_AUTO_NEXT = true
    const val DEFAULT_SWIPE_FLOW_HIDE_RECENT = true
    const val DEFAULT_SWIPE_FLOW_ANIMATED_BACKGROUND = false
    const val DEFAULT_SWIPE_FLOW_LYRICS = true
    const val DEFAULT_SWIPE_FLOW_CELLULAR_PREFETCH = true
    // v6 — 5. Content
    const val DEFAULT_APP_LANGUAGE = "SYSTEM_DEFAULT"
    const val DEFAULT_CONTENT_LANGUAGE = "system"
    const val DEFAULT_CONTENT_COUNTRY = "system"
    const val DEFAULT_SUGGESTION_REGION = "system"
    const val DEFAULT_HIDE_EXPLICIT = false
    const val DEFAULT_HIDE_VIDEO_SONGS = false
    const val DEFAULT_HIDE_YOUTUBE_SHORTS = false
    const val DEFAULT_SPONSORBLOCK = false
    const val DEFAULT_SHOW_ARTIST_DESCRIPTION = true
    const val DEFAULT_SHOW_ARTIST_SUBSCRIBER_COUNT = true
    const val DEFAULT_SHOW_MONTHLY_LISTENERS = true
    const val DEFAULT_SHOW_ARTIST_VIDEO = true
    const val DEFAULT_SHOW_ARTIST_BACKGROUND_VIDEO = true
    const val DEFAULT_ALBUM_CANVAS = false
    const val DEFAULT_PROXY_ENABLED = false
    const val DEFAULT_PROXY_TYPE = "HTTP"
    const val DEFAULT_ENABLE_LRCLIB = true
    const val DEFAULT_ENABLE_KUGOU = true
    const val DEFAULT_ENABLE_BETTER_LYRICS = true
    const val DEFAULT_ENABLE_SIMP_MUSIC = true
    const val DEFAULT_ENABLE_YOU_LY_PLUS = true
    const val DEFAULT_ENABLE_PAXSENIX = true
    const val DEFAULT_LYRICS_ROMANIZE_AS_MAIN = false
    const val DEFAULT_QUICK_PICKS = "QUICK_PICKS"
    const val DEFAULT_TOP_SIZE = "50"
    const val DEFAULT_SHOW_SPEED_DIAL = true
    const val DEFAULT_RANDOMIZE_HOME_ORDER = true
    const val DEFAULT_IP_VERSION = "AUTO"
    const val DEFAULT_ROMANIZE_JAPANESE = true
    const val DEFAULT_ROMANIZE_KOREAN = true
    const val DEFAULT_ROMANIZE_CHINESE = true
    const val DEFAULT_ROMANIZE_HINDI = true
    const val DEFAULT_ROMANIZE_PUNJABI = true
    const val DEFAULT_ROMANIZE_RUSSIAN = true
    const val DEFAULT_ROMANIZE_UKRAINIAN = true
    const val DEFAULT_ROMANIZE_SERBIAN = true
    const val DEFAULT_ROMANIZE_BULGARIAN = true
    const val DEFAULT_ROMANIZE_BELARUSIAN = true
    const val DEFAULT_ROMANIZE_KYRGYZ = true
    const val DEFAULT_ROMANIZE_MACEDONIAN = true
    const val DEFAULT_ROMANIZE_CYRILLIC_BY_LINE = false
    // v6 — 6. AI Lyrics
    const val DEFAULT_AI_PROVIDER = "OpenRouter"
    const val DEFAULT_AI_BASE_URL = "https://openrouter.ai/api/v1/chat/completions"
    const val DEFAULT_AI_MODEL = "google/gemini-2.5-flash-lite"
    const val DEFAULT_TRANSLATE_LANGUAGE = "en"
    const val DEFAULT_TRANSLATE_MODE = "Literal"
    const val DEFAULT_AUTO_TRANSLATE = false
    const val DEFAULT_AI_RECOMMENDATIONS = false
    const val DEFAULT_CREATE_FROM_TASTE_DAILY = false
    const val DEFAULT_DEEPL_FORMALITY = "default"
    // v6 — 7. Privacy
    const val DEFAULT_PAUSE_LISTEN_HISTORY = false
    const val DEFAULT_PAUSE_SEARCH_HISTORY = false
    const val DEFAULT_DISABLE_SCREENSHOTS = false
    // v6 — 8. Storage
    const val DEFAULT_MAX_IMAGE_CACHE_SIZE = 512
    const val DEFAULT_MAX_SONG_CACHE_SIZE = 1024
    // v6 — 9. Account
    const val DEFAULT_USE_LOGIN_FOR_BROWSE = true
    const val DEFAULT_YTM_SYNC = true
    const val DEFAULT_RECOMMENDATION_SOURCE = "YOUTUBE"
    const val DEFAULT_LISTENBRAINZ_ENABLED = false
    // v6 — 10. Extensions
    const val DEFAULT_PREFER_EXTENSION_AUDIO = true
    const val DEFAULT_PREFERRED_AUDIO_ADDON_ID = ""
    // v6 — 11. System update
    const val DEFAULT_AUTO_UPDATE_CHECK = true
    const val DEFAULT_UPDATE_NOTIFICATIONS = true
    const val DEFAULT_BETA_UPDATES = false
    // v6 — 12. Listen Together
    const val DEFAULT_TOGETHER_AUTO_APPROVAL = false
    const val DEFAULT_TOGETHER_SYNC_VOLUME = true
    const val DEFAULT_TOGETHER_SMART_RESYNC = true
    // v6 — 13. Discord
    const val DEFAULT_DISCORD_RPC_ENABLED = true
    const val DEFAULT_DISCORD_PRESENCE_STATUS = "online"
    const val DEFAULT_DISCORD_ACTIVITY_PLATFORM = "android"
    const val DEFAULT_DISCORD_ACTIVITY_NAME = "APP"
    const val DEFAULT_DISCORD_ACTIVITY_DETAILS = "SONG"
    const val DEFAULT_DISCORD_ACTIVITY_STATE = "ARTIST"
    const val DEFAULT_DISCORD_SHOW_WHEN_PAUSED = false
    const val DEFAULT_DISCORD_ACTIVITY_TYPE = "LISTENING"
    const val DEFAULT_DISCORD_LARGE_IMAGE_TYPE = "thumbnail"
    const val DEFAULT_DISCORD_SMALL_IMAGE_TYPE = "artist"
    const val DEFAULT_DISCORD_LARGE_IMAGE_CUSTOM_URL = ""
    const val DEFAULT_DISCORD_SMALL_IMAGE_CUSTOM_URL = ""
    const val DEFAULT_DISCORD_BUTTON1_ENABLED = true
    const val DEFAULT_DISCORD_BUTTON2_ENABLED = true
    const val DEFAULT_DISCORD_BUTTON1_LABEL = "Listen on YouTube Music"
    const val DEFAULT_DISCORD_BUTTON2_LABEL = "Go to VELA"
    const val DEFAULT_DISCORD_BUTTON1_URL_SOURCE = "songurl"
    const val DEFAULT_DISCORD_BUTTON2_URL_SOURCE = "custom"
    const val DEFAULT_DISCORD_BUTTON1_CUSTOM_URL = ""
    const val DEFAULT_DISCORD_BUTTON2_CUSTOM_URL = "https://github.com/VelaMusic/VELA"
    // v6 — 14. Last.fm
    const val DEFAULT_LASTFM_SCROBBLING = false
    const val DEFAULT_LASTFM_NOW_PLAYING = false
    const val DEFAULT_LASTFM_SEND_LIKES = false
    const val DEFAULT_SCROBBLE_MIN_DURATION = 30
    const val DEFAULT_SCROBBLE_DELAY_PERCENT = 0.5f
    const val DEFAULT_SCROBBLE_DELAY_SECONDS = 180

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
    // v6 — 1. About screen links
                    KEY_INSTAGRAM_USERNAME to DEFAULT_INSTAGRAM_USERNAME,
                    KEY_DISCORD_INVITE to DEFAULT_DISCORD_INVITE,
                    KEY_GITHUB_PROFILE to DEFAULT_GITHUB_PROFILE,
                    KEY_LINKEDIN_PROFILE to DEFAULT_LINKEDIN_PROFILE,
                    KEY_X_PROFILE to DEFAULT_X_PROFILE,
                    KEY_BMC_USERNAME to DEFAULT_BMC_USERNAME,
                    KEY_GITHUB_REPO to DEFAULT_GITHUB_REPO,
    // v6 — 2. Appearance
                    KEY_DYNAMIC_THEME to DEFAULT_DYNAMIC_THEME,
                    KEY_HIGH_REFRESH_RATE to DEFAULT_HIGH_REFRESH_RATE,
                    KEY_HAPTICS to DEFAULT_HAPTICS,
                    KEY_THEME_COLOR to DEFAULT_THEME_COLOR,
                    KEY_APP_FONT to DEFAULT_APP_FONT,
                    KEY_APP_ICON to DEFAULT_APP_ICON,
                    KEY_NEW_PLAYER_DESIGN to DEFAULT_NEW_PLAYER_DESIGN,
                    KEY_SHOW_CODEC_ON_PLAYER to DEFAULT_SHOW_CODEC_ON_PLAYER,
                    KEY_HIDE_PLAYER_SLIDER to DEFAULT_HIDE_PLAYER_SLIDER,
                    KEY_HIDE_PLAYER_THUMBNAIL to DEFAULT_HIDE_PLAYER_THUMBNAIL,
                    KEY_CROP_ALBUM_ART to DEFAULT_CROP_ALBUM_ART,
                    KEY_PLAYER_BACKGROUND_STYLE to DEFAULT_PLAYER_BACKGROUND_STYLE,
                    KEY_MINI_PLAYER_BACKGROUND_STYLE to DEFAULT_MINI_PLAYER_BACKGROUND_STYLE,
                    KEY_OPEN_TAB to DEFAULT_OPEN_TAB,
                    KEY_PLAYER_BUTTONS_STYLE to DEFAULT_PLAYER_BUTTONS_STYLE,
                    KEY_PLAYER_STYLE to DEFAULT_PLAYER_STYLE,
                    KEY_LYRICS_TEXT_POSITION to DEFAULT_LYRICS_TEXT_POSITION,
                    KEY_LYRICS_CLICK_CHANGE to DEFAULT_LYRICS_CLICK_CHANGE,
                    KEY_LYRICS_AUTO_SCROLL to DEFAULT_LYRICS_AUTO_SCROLL,
                    KEY_LYRICS_ANIMATION_STYLE to DEFAULT_LYRICS_ANIMATION_STYLE,
                    KEY_LYRICS_TEXT_SIZE to DEFAULT_LYRICS_TEXT_SIZE,
                    KEY_LYRICS_LINE_SPACING to DEFAULT_LYRICS_LINE_SPACING,
                    KEY_LYRICS_GLOW_EFFECT to DEFAULT_LYRICS_GLOW_EFFECT,
                    KEY_SWIPE_LYRICS_CHANGE_SONG to DEFAULT_SWIPE_LYRICS_CHANGE_SONG,
                    KEY_SHOW_PLAY_PAUSE_ON_THUMBNAIL to DEFAULT_SHOW_PLAY_PAUSE_ON_THUMBNAIL,
                    KEY_HIDE_STATUS_BAR_FULLSCREEN to DEFAULT_HIDE_STATUS_BAR_FULLSCREEN,
                    KEY_PLAYER_SLIDER_STYLE to DEFAULT_PLAYER_SLIDER_STYLE,
                    KEY_SQUIGGLY_SLIDER to DEFAULT_SQUIGGLY_SLIDER,
                    KEY_SWIPE_THUMBNAIL_CHANGE_SONG to DEFAULT_SWIPE_THUMBNAIL_CHANGE_SONG,
                    KEY_MINI_PLAYER_SWIPE_SENSITIVITY to DEFAULT_MINI_PLAYER_SWIPE_SENSITIVITY,
                    KEY_CANVAS_ANIMATION to DEFAULT_CANVAS_ANIMATION,
                    KEY_GRID_CELL_SIZE to DEFAULT_GRID_CELL_SIZE,
                    KEY_SWIPE_TO_SONG to DEFAULT_SWIPE_TO_SONG,
                    KEY_SWIPE_TO_REMOVE_SONG to DEFAULT_SWIPE_TO_REMOVE_SONG,
                    KEY_HOME_CAROUSEL to DEFAULT_HOME_CAROUSEL,
                    KEY_SHOW_LIKED_PLAYLIST to DEFAULT_SHOW_LIKED_PLAYLIST,
                    KEY_SHOW_DOWNLOADED_PLAYLIST to DEFAULT_SHOW_DOWNLOADED_PLAYLIST,
                    KEY_SHOW_EXPORTED_PLAYLIST to DEFAULT_SHOW_EXPORTED_PLAYLIST,
                    KEY_SHOW_TOP_PLAYLIST to DEFAULT_SHOW_TOP_PLAYLIST,
                    KEY_SHOW_CACHED_PLAYLIST to DEFAULT_SHOW_CACHED_PLAYLIST,
                    KEY_SHOW_COMMENT_BUTTON to DEFAULT_SHOW_COMMENT_BUTTON,
                    KEY_LIBRARY_CHIP to DEFAULT_LIBRARY_CHIP,
                    KEY_THUMBNAIL_CORNER_RADIUS to DEFAULT_THUMBNAIL_CORNER_RADIUS,
                    KEY_THEME_MODE to DEFAULT_THEME_MODE,
                    KEY_PURE_BLACK to DEFAULT_PURE_BLACK,
                    KEY_PURE_BLACK_MINI_PLAYER to DEFAULT_PURE_BLACK_MINI_PLAYER,
                    KEY_MONOCHROME_THEME to DEFAULT_MONOCHROME_THEME,
                    KEY_USE_NEW_MINI_PLAYER_DESIGN to DEFAULT_USE_NEW_MINI_PLAYER_DESIGN,
                    KEY_AMBIENT_SHOW_ART to DEFAULT_AMBIENT_SHOW_ART,
                    KEY_AMBIENT_ART_SCALE to DEFAULT_AMBIENT_ART_SCALE,
                    KEY_AMBIENT_SHOW_TITLE to DEFAULT_AMBIENT_SHOW_TITLE,
                    KEY_AMBIENT_SHOW_ARTIST to DEFAULT_AMBIENT_SHOW_ARTIST,
                    KEY_AMBIENT_SHOW_LYRICS to DEFAULT_AMBIENT_SHOW_LYRICS,
                    KEY_AMBIENT_SPACING to DEFAULT_AMBIENT_SPACING,
                    KEY_LIQUID_GLASS_ENABLED to DEFAULT_LIQUID_GLASS_ENABLED,
                    KEY_LIQUID_GLASS_VIBRANCY to DEFAULT_LIQUID_GLASS_VIBRANCY,
                    KEY_LIQUID_GLASS_BLUR_RADIUS to DEFAULT_LIQUID_GLASS_BLUR_RADIUS,
                    KEY_LIQUID_GLASS_LENS_HEIGHT to DEFAULT_LIQUID_GLASS_LENS_HEIGHT,
                    KEY_LIQUID_GLASS_LENS_AMOUNT to DEFAULT_LIQUID_GLASS_LENS_AMOUNT,
                    KEY_LIQUID_GLASS_CHROMATIC_ABERRATION to DEFAULT_LIQUID_GLASS_CHROMATIC_ABERRATION,
                    KEY_LIQUID_GLASS_DEPTH_EFFECT to DEFAULT_LIQUID_GLASS_DEPTH_EFFECT,
                    KEY_LIQUID_GLASS_SURFACE_TINT to DEFAULT_LIQUID_GLASS_SURFACE_TINT,
                    KEY_LIQUID_GLASS_SURFACE_OPACITY to DEFAULT_LIQUID_GLASS_SURFACE_OPACITY,
                    KEY_LIQUID_GLASS_TEXT_COLOR to DEFAULT_LIQUID_GLASS_TEXT_COLOR,
                    KEY_LIQUID_GLASS_PLAYER to DEFAULT_LIQUID_GLASS_PLAYER,
                    KEY_LIQUID_GLASS_MINI_PLAYER to DEFAULT_LIQUID_GLASS_MINI_PLAYER,
                    KEY_LIQUID_GLASS_NAV_BAR to DEFAULT_LIQUID_GLASS_NAV_BAR,
                    KEY_FLOATING_NAV_BAR to DEFAULT_FLOATING_NAV_BAR,
    // v6 — 3. Player
                    KEY_AUDIO_QUALITY to DEFAULT_AUDIO_QUALITY,
                    KEY_AUDIO_QUALITY_WIFI to DEFAULT_AUDIO_QUALITY_WIFI,
                    KEY_AUDIO_QUALITY_CELLULAR to DEFAULT_AUDIO_QUALITY_CELLULAR,
                    KEY_DOWNLOAD_QUALITY to DEFAULT_DOWNLOAD_QUALITY,
                    KEY_PLAYBACK_ENGINE to DEFAULT_PLAYBACK_ENGINE,
                    KEY_AUDIO_LOUDNESS_PRESET to DEFAULT_AUDIO_LOUDNESS_PRESET,
                    KEY_CROSSFADE_ENABLED to DEFAULT_CROSSFADE_ENABLED,
                    KEY_CROSSFADE_DURATION to DEFAULT_CROSSFADE_DURATION,
                    KEY_CROSSFADE_GAPLESS to DEFAULT_CROSSFADE_GAPLESS,
                    KEY_AUTOMIX_CROSSFADE to DEFAULT_AUTOMIX_CROSSFADE,
                    KEY_AUTOMIX_DEBUG_OVERLAY to DEFAULT_AUTOMIX_DEBUG_OVERLAY,
                    KEY_PERSISTENT_QUEUE to DEFAULT_PERSISTENT_QUEUE,
                    KEY_SKIP_SILENCE to DEFAULT_SKIP_SILENCE,
                    KEY_SKIP_SILENCE_INSTANT to DEFAULT_SKIP_SILENCE_INSTANT,
                    KEY_AUDIO_NORMALIZATION to DEFAULT_AUDIO_NORMALIZATION,
                    KEY_AUDIO_OFFLOAD to DEFAULT_AUDIO_OFFLOAD,
                    KEY_PRELOAD_NEXT_SONG to DEFAULT_PRELOAD_NEXT_SONG,
                    KEY_PRELOAD_NEXT_SONG_LIMIT to DEFAULT_PRELOAD_NEXT_SONG_LIMIT,
                    KEY_PRELOAD_LYRICS to DEFAULT_PRELOAD_LYRICS,
                    KEY_DATA_SAVER to DEFAULT_DATA_SAVER,
                    KEY_EXPORT_AS_MP3 to DEFAULT_EXPORT_AS_MP3,
                    KEY_GOOGLE_CAST to DEFAULT_GOOGLE_CAST,
                    KEY_SHOW_SEEK_BUTTONS to DEFAULT_SHOW_SEEK_BUTTONS,
                    KEY_PROGRESSIVE_SEEK to DEFAULT_PROGRESSIVE_SEEK,
                    KEY_AUTO_LOAD_MORE to DEFAULT_AUTO_LOAD_MORE,
                    KEY_DISABLE_LOAD_MORE_REPEAT_ALL to DEFAULT_DISABLE_LOAD_MORE_REPEAT_ALL,
                    KEY_AUTO_DOWNLOAD_ON_LIKE to DEFAULT_AUTO_DOWNLOAD_ON_LIKE,
                    KEY_DOWNLOAD_WITH_METADATA to DEFAULT_DOWNLOAD_WITH_METADATA,
                    KEY_SIMILAR_CONTENT to DEFAULT_SIMILAR_CONTENT,
                    KEY_AUTO_SKIP_ON_ERROR to DEFAULT_AUTO_SKIP_ON_ERROR,
                    KEY_PERSISTENT_SHUFFLE to DEFAULT_PERSISTENT_SHUFFLE,
                    KEY_REMEMBER_SHUFFLE_REPEAT to DEFAULT_REMEMBER_SHUFFLE_REPEAT,
                    KEY_SHUFFLE_PLAYLIST_FIRST to DEFAULT_SHUFFLE_PLAYLIST_FIRST,
                    KEY_PREVENT_DUPLICATE_TRACKS to DEFAULT_PREVENT_DUPLICATE_TRACKS,
                    KEY_STOP_MUSIC_ON_TASK_CLEAR to DEFAULT_STOP_MUSIC_ON_TASK_CLEAR,
                    KEY_PAUSE_ON_MUTE to DEFAULT_PAUSE_ON_MUTE,
                    KEY_RESUME_ON_BLUETOOTH to DEFAULT_RESUME_ON_BLUETOOTH,
                    KEY_AUTOPLAY_ON_AUTO to DEFAULT_AUTOPLAY_ON_AUTO,
                    KEY_KEEP_SCREEN_ON to DEFAULT_KEEP_SCREEN_ON,
    // v6 — 4. Swipe Flow
                    KEY_SWIPE_FLOW_ENABLED to DEFAULT_SWIPE_FLOW_ENABLED,
                    KEY_SWIPE_FLOW_AUTOPLAY to DEFAULT_SWIPE_FLOW_AUTOPLAY,
                    KEY_SWIPE_FLOW_AUTO_NEXT to DEFAULT_SWIPE_FLOW_AUTO_NEXT,
                    KEY_SWIPE_FLOW_HIDE_RECENT to DEFAULT_SWIPE_FLOW_HIDE_RECENT,
                    KEY_SWIPE_FLOW_ANIMATED_BACKGROUND to DEFAULT_SWIPE_FLOW_ANIMATED_BACKGROUND,
                    KEY_SWIPE_FLOW_LYRICS to DEFAULT_SWIPE_FLOW_LYRICS,
                    KEY_SWIPE_FLOW_CELLULAR_PREFETCH to DEFAULT_SWIPE_FLOW_CELLULAR_PREFETCH,
    // v6 — 5. Content
                    KEY_APP_LANGUAGE to DEFAULT_APP_LANGUAGE,
                    KEY_CONTENT_LANGUAGE to DEFAULT_CONTENT_LANGUAGE,
                    KEY_CONTENT_COUNTRY to DEFAULT_CONTENT_COUNTRY,
                    KEY_SUGGESTION_REGION to DEFAULT_SUGGESTION_REGION,
                    KEY_HIDE_EXPLICIT to DEFAULT_HIDE_EXPLICIT,
                    KEY_HIDE_VIDEO_SONGS to DEFAULT_HIDE_VIDEO_SONGS,
                    KEY_HIDE_YOUTUBE_SHORTS to DEFAULT_HIDE_YOUTUBE_SHORTS,
                    KEY_SPONSORBLOCK to DEFAULT_SPONSORBLOCK,
                    KEY_SHOW_ARTIST_DESCRIPTION to DEFAULT_SHOW_ARTIST_DESCRIPTION,
                    KEY_SHOW_ARTIST_SUBSCRIBER_COUNT to DEFAULT_SHOW_ARTIST_SUBSCRIBER_COUNT,
                    KEY_SHOW_MONTHLY_LISTENERS to DEFAULT_SHOW_MONTHLY_LISTENERS,
                    KEY_SHOW_ARTIST_VIDEO to DEFAULT_SHOW_ARTIST_VIDEO,
                    KEY_SHOW_ARTIST_BACKGROUND_VIDEO to DEFAULT_SHOW_ARTIST_BACKGROUND_VIDEO,
                    KEY_ALBUM_CANVAS to DEFAULT_ALBUM_CANVAS,
                    KEY_PROXY_ENABLED to DEFAULT_PROXY_ENABLED,
                    KEY_PROXY_TYPE to DEFAULT_PROXY_TYPE,
                    KEY_ENABLE_LRCLIB to DEFAULT_ENABLE_LRCLIB,
                    KEY_ENABLE_KUGOU to DEFAULT_ENABLE_KUGOU,
                    KEY_ENABLE_BETTER_LYRICS to DEFAULT_ENABLE_BETTER_LYRICS,
                    KEY_ENABLE_SIMP_MUSIC to DEFAULT_ENABLE_SIMP_MUSIC,
                    KEY_ENABLE_YOU_LY_PLUS to DEFAULT_ENABLE_YOU_LY_PLUS,
                    KEY_ENABLE_PAXSENIX to DEFAULT_ENABLE_PAXSENIX,
                    KEY_LYRICS_ROMANIZE_AS_MAIN to DEFAULT_LYRICS_ROMANIZE_AS_MAIN,
                    KEY_QUICK_PICKS to DEFAULT_QUICK_PICKS,
                    KEY_TOP_SIZE to DEFAULT_TOP_SIZE,
                    KEY_SHOW_SPEED_DIAL to DEFAULT_SHOW_SPEED_DIAL,
                    KEY_RANDOMIZE_HOME_ORDER to DEFAULT_RANDOMIZE_HOME_ORDER,
                    KEY_IP_VERSION to DEFAULT_IP_VERSION,
                    KEY_ROMANIZE_JAPANESE to DEFAULT_ROMANIZE_JAPANESE,
                    KEY_ROMANIZE_KOREAN to DEFAULT_ROMANIZE_KOREAN,
                    KEY_ROMANIZE_CHINESE to DEFAULT_ROMANIZE_CHINESE,
                    KEY_ROMANIZE_HINDI to DEFAULT_ROMANIZE_HINDI,
                    KEY_ROMANIZE_PUNJABI to DEFAULT_ROMANIZE_PUNJABI,
                    KEY_ROMANIZE_RUSSIAN to DEFAULT_ROMANIZE_RUSSIAN,
                    KEY_ROMANIZE_UKRAINIAN to DEFAULT_ROMANIZE_UKRAINIAN,
                    KEY_ROMANIZE_SERBIAN to DEFAULT_ROMANIZE_SERBIAN,
                    KEY_ROMANIZE_BULGARIAN to DEFAULT_ROMANIZE_BULGARIAN,
                    KEY_ROMANIZE_BELARUSIAN to DEFAULT_ROMANIZE_BELARUSIAN,
                    KEY_ROMANIZE_KYRGYZ to DEFAULT_ROMANIZE_KYRGYZ,
                    KEY_ROMANIZE_MACEDONIAN to DEFAULT_ROMANIZE_MACEDONIAN,
                    KEY_ROMANIZE_CYRILLIC_BY_LINE to DEFAULT_ROMANIZE_CYRILLIC_BY_LINE,
    // v6 — 6. AI Lyrics
                    KEY_AI_PROVIDER to DEFAULT_AI_PROVIDER,
                    KEY_AI_BASE_URL to DEFAULT_AI_BASE_URL,
                    KEY_AI_MODEL to DEFAULT_AI_MODEL,
                    KEY_TRANSLATE_LANGUAGE to DEFAULT_TRANSLATE_LANGUAGE,
                    KEY_TRANSLATE_MODE to DEFAULT_TRANSLATE_MODE,
                    KEY_AUTO_TRANSLATE to DEFAULT_AUTO_TRANSLATE,
                    KEY_AI_RECOMMENDATIONS to DEFAULT_AI_RECOMMENDATIONS,
                    KEY_CREATE_FROM_TASTE_DAILY to DEFAULT_CREATE_FROM_TASTE_DAILY,
                    KEY_DEEPL_FORMALITY to DEFAULT_DEEPL_FORMALITY,
    // v6 — 7. Privacy
                    KEY_PAUSE_LISTEN_HISTORY to DEFAULT_PAUSE_LISTEN_HISTORY,
                    KEY_PAUSE_SEARCH_HISTORY to DEFAULT_PAUSE_SEARCH_HISTORY,
                    KEY_DISABLE_SCREENSHOTS to DEFAULT_DISABLE_SCREENSHOTS,
    // v6 — 8. Storage
                    KEY_MAX_IMAGE_CACHE_SIZE to DEFAULT_MAX_IMAGE_CACHE_SIZE,
                    KEY_MAX_SONG_CACHE_SIZE to DEFAULT_MAX_SONG_CACHE_SIZE,
    // v6 — 9. Account
                    KEY_USE_LOGIN_FOR_BROWSE to DEFAULT_USE_LOGIN_FOR_BROWSE,
                    KEY_YTM_SYNC to DEFAULT_YTM_SYNC,
                    KEY_RECOMMENDATION_SOURCE to DEFAULT_RECOMMENDATION_SOURCE,
                    KEY_LISTENBRAINZ_ENABLED to DEFAULT_LISTENBRAINZ_ENABLED,
    // v6 — 10. Extensions
                    KEY_PREFER_EXTENSION_AUDIO to DEFAULT_PREFER_EXTENSION_AUDIO,
                    KEY_PREFERRED_AUDIO_ADDON_ID to DEFAULT_PREFERRED_AUDIO_ADDON_ID,
    // v6 — 11. System update
                    KEY_AUTO_UPDATE_CHECK to DEFAULT_AUTO_UPDATE_CHECK,
                    KEY_UPDATE_NOTIFICATIONS to DEFAULT_UPDATE_NOTIFICATIONS,
                    KEY_BETA_UPDATES to DEFAULT_BETA_UPDATES,
    // v6 — 12. Listen Together
                    KEY_TOGETHER_AUTO_APPROVAL to DEFAULT_TOGETHER_AUTO_APPROVAL,
                    KEY_TOGETHER_SYNC_VOLUME to DEFAULT_TOGETHER_SYNC_VOLUME,
                    KEY_TOGETHER_SMART_RESYNC to DEFAULT_TOGETHER_SMART_RESYNC,
    // v6 — 13. Discord
                    KEY_DISCORD_RPC_ENABLED to DEFAULT_DISCORD_RPC_ENABLED,
                    KEY_DISCORD_PRESENCE_STATUS to DEFAULT_DISCORD_PRESENCE_STATUS,
                    KEY_DISCORD_ACTIVITY_PLATFORM to DEFAULT_DISCORD_ACTIVITY_PLATFORM,
                    KEY_DISCORD_ACTIVITY_NAME to DEFAULT_DISCORD_ACTIVITY_NAME,
                    KEY_DISCORD_ACTIVITY_DETAILS to DEFAULT_DISCORD_ACTIVITY_DETAILS,
                    KEY_DISCORD_ACTIVITY_STATE to DEFAULT_DISCORD_ACTIVITY_STATE,
                    KEY_DISCORD_SHOW_WHEN_PAUSED to DEFAULT_DISCORD_SHOW_WHEN_PAUSED,
                    KEY_DISCORD_ACTIVITY_TYPE to DEFAULT_DISCORD_ACTIVITY_TYPE,
                    KEY_DISCORD_LARGE_IMAGE_TYPE to DEFAULT_DISCORD_LARGE_IMAGE_TYPE,
                    KEY_DISCORD_SMALL_IMAGE_TYPE to DEFAULT_DISCORD_SMALL_IMAGE_TYPE,
                    KEY_DISCORD_LARGE_IMAGE_CUSTOM_URL to DEFAULT_DISCORD_LARGE_IMAGE_CUSTOM_URL,
                    KEY_DISCORD_SMALL_IMAGE_CUSTOM_URL to DEFAULT_DISCORD_SMALL_IMAGE_CUSTOM_URL,
                    KEY_DISCORD_BUTTON1_ENABLED to DEFAULT_DISCORD_BUTTON1_ENABLED,
                    KEY_DISCORD_BUTTON2_ENABLED to DEFAULT_DISCORD_BUTTON2_ENABLED,
                    KEY_DISCORD_BUTTON1_LABEL to DEFAULT_DISCORD_BUTTON1_LABEL,
                    KEY_DISCORD_BUTTON2_LABEL to DEFAULT_DISCORD_BUTTON2_LABEL,
                    KEY_DISCORD_BUTTON1_URL_SOURCE to DEFAULT_DISCORD_BUTTON1_URL_SOURCE,
                    KEY_DISCORD_BUTTON2_URL_SOURCE to DEFAULT_DISCORD_BUTTON2_URL_SOURCE,
                    KEY_DISCORD_BUTTON1_CUSTOM_URL to DEFAULT_DISCORD_BUTTON1_CUSTOM_URL,
                    KEY_DISCORD_BUTTON2_CUSTOM_URL to DEFAULT_DISCORD_BUTTON2_CUSTOM_URL,
    // v6 — 14. Last.fm
                    KEY_LASTFM_SCROBBLING to DEFAULT_LASTFM_SCROBBLING,
                    KEY_LASTFM_NOW_PLAYING to DEFAULT_LASTFM_NOW_PLAYING,
                    KEY_LASTFM_SEND_LIKES to DEFAULT_LASTFM_SEND_LIKES,
                    KEY_SCROBBLE_MIN_DURATION to DEFAULT_SCROBBLE_MIN_DURATION,
                    KEY_SCROBBLE_DELAY_PERCENT to DEFAULT_SCROBBLE_DELAY_PERCENT,
                    KEY_SCROBBLE_DELAY_SECONDS to DEFAULT_SCROBBLE_DELAY_SECONDS,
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

    // v6 — 1. About screen links
    /** Instagram username shown on the About screen; the rows link to instagram.com/<username>. */
    val aboutInstagramUsername: String
        get() = try {
            remoteConfig?.getString(KEY_INSTAGRAM_USERNAME)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_INSTAGRAM_USERNAME
        } catch (t: Throwable) {
            DEFAULT_INSTAGRAM_USERNAME
        }
    /** Discord invite code shown on the About screen; the row links to https://<invite>. */
    val aboutDiscordInvite: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_INVITE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_INVITE
        } catch (t: Throwable) {
            DEFAULT_DISCORD_INVITE
        }
    /** GitHub profile shown on the About screen developer row; the row links to github.com/<profile>. */
    val aboutGithubProfile: String
        get() = try {
            remoteConfig?.getString(KEY_GITHUB_PROFILE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_GITHUB_PROFILE
        } catch (t: Throwable) {
            DEFAULT_GITHUB_PROFILE
        }
    /** LinkedIn profile handle shown on the About screen developer row; the row links to linkedin.com/in/<profile>. */
    val aboutLinkedinProfile: String
        get() = try {
            remoteConfig?.getString(KEY_LINKEDIN_PROFILE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_LINKEDIN_PROFILE
        } catch (t: Throwable) {
            DEFAULT_LINKEDIN_PROFILE
        }
    /** X profile shown on the About screen developer row; the row links to x.com/<profile>. */
    val aboutXProfile: String
        get() = try {
            remoteConfig?.getString(KEY_X_PROFILE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_X_PROFILE
        } catch (t: Throwable) {
            DEFAULT_X_PROFILE
        }
    /** Buy Me a Coffee username shown on the About screen support row; the row links to buymeacoffee.com/<username>. */
    val aboutBmcUsername: String
        get() = try {
            remoteConfig?.getString(KEY_BMC_USERNAME)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_BMC_USERNAME
        } catch (t: Throwable) {
            DEFAULT_BMC_USERNAME
        }
    /** GitHub repository shown on the About screen support row; the row links to github.com/<repo>. */
    val aboutGithubRepo: String
        get() = try {
            remoteConfig?.getString(KEY_GITHUB_REPO)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_GITHUB_REPO
        } catch (t: Throwable) {
            DEFAULT_GITHUB_REPO
        }
    // v6 — 2. Appearance
    /** Whether the app theme follows the wallpaper and system dynamic colors by default. */
    val defaultDynamicTheme: Boolean
        get() = booleanFlag(KEY_DYNAMIC_THEME, DEFAULT_DYNAMIC_THEME)
    /** Whether high refresh rate display mode is enabled by default. */
    val defaultHighRefreshRate: Boolean
        get() = booleanFlag(KEY_HIGH_REFRESH_RATE, DEFAULT_HIGH_REFRESH_RATE)
    /** Whether haptic feedback is enabled by default. */
    val defaultHaptics: Boolean
        get() = booleanFlag(KEY_HAPTICS, DEFAULT_HAPTICS)
    /** Default accent theme color as an AARRGGBB hex value without '#'. */
    val defaultThemeColor: String
        get() = try {
            remoteConfig?.getString(KEY_THEME_COLOR)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_THEME_COLOR
        } catch (t: Throwable) {
            DEFAULT_THEME_COLOR
        }
    /** Default app font for users who have not picked one. */
    val defaultAppFont: String
        get() = try {
            val value = remoteConfig?.getString(KEY_APP_FONT)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("system", "google_sans", "sans_flex", "outfit", "plus_jakarta_sans", "custom")) value else DEFAULT_APP_FONT
        } catch (t: Throwable) {
            DEFAULT_APP_FONT
        }
    /** Default app icon style for users who have not picked one. */
    val defaultAppIcon: String
        get() = try {
            val value = remoteConfig?.getString(KEY_APP_ICON)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("L1", "L2", "L3", "L4")) value else DEFAULT_APP_ICON
        } catch (t: Throwable) {
            DEFAULT_APP_ICON
        }
    /** Whether the new player design is used by default. */
    val defaultNewPlayerDesign: Boolean
        get() = booleanFlag(KEY_NEW_PLAYER_DESIGN, DEFAULT_NEW_PLAYER_DESIGN)
    /** Whether the audio codec is shown on the player by default. */
    val defaultShowCodecOnPlayer: Boolean
        get() = booleanFlag(KEY_SHOW_CODEC_ON_PLAYER, DEFAULT_SHOW_CODEC_ON_PLAYER)
    /** Whether the player seek slider is hidden by default. */
    val defaultHidePlayerSlider: Boolean
        get() = booleanFlag(KEY_HIDE_PLAYER_SLIDER, DEFAULT_HIDE_PLAYER_SLIDER)
    /** Whether the player thumbnail is hidden by default. */
    val defaultHidePlayerThumbnail: Boolean
        get() = booleanFlag(KEY_HIDE_PLAYER_THUMBNAIL, DEFAULT_HIDE_PLAYER_THUMBNAIL)
    /** Whether album art is cropped to fill its frame by default. */
    val defaultCropAlbumArt: Boolean
        get() = booleanFlag(KEY_CROP_ALBUM_ART, DEFAULT_CROP_ALBUM_ART)
    /** Default player background style for users who have not picked one. */
    val defaultPlayerBackgroundStyle: String
        get() = try {
            val value = remoteConfig?.getString(KEY_PLAYER_BACKGROUND_STYLE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("DEFAULT", "GRADIENT", "BLUR", "GLOW_ANIMATED", "APPLE_MUSIC", "LIVE_MESH", "LIQUID_GLASS")) value else DEFAULT_PLAYER_BACKGROUND_STYLE
        } catch (t: Throwable) {
            DEFAULT_PLAYER_BACKGROUND_STYLE
        }
    /** Default mini player background style for users who have not picked one. */
    val defaultMiniPlayerBackgroundStyle: String
        get() = try {
            val value = remoteConfig?.getString(KEY_MINI_PLAYER_BACKGROUND_STYLE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("DEFAULT", "GRADIENT", "BLUR", "GLOW_ANIMATED", "APPLE_MUSIC", "LIVE_MESH", "LIQUID_GLASS")) value else DEFAULT_MINI_PLAYER_BACKGROUND_STYLE
        } catch (t: Throwable) {
            DEFAULT_MINI_PLAYER_BACKGROUND_STYLE
        }
    /** Tab the app opens on by default. */
    val defaultOpenTab: String
        get() = try {
            val value = remoteConfig?.getString(KEY_OPEN_TAB)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("HOME", "SEARCH", "LIBRARY")) value else DEFAULT_OPEN_TAB
        } catch (t: Throwable) {
            DEFAULT_OPEN_TAB
        }
    /** Default player buttons style for users who have not picked one. */
    val defaultPlayerButtonsStyle: String
        get() = try {
            val value = remoteConfig?.getString(KEY_PLAYER_BUTTONS_STYLE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("DEFAULT", "PRIMARY", "TERTIARY")) value else DEFAULT_PLAYER_BUTTONS_STYLE
        } catch (t: Throwable) {
            DEFAULT_PLAYER_BUTTONS_STYLE
        }
    /** Default player design for users who have not picked one (V4 is the Cinematic design). */
    val defaultPlayerStyle: String
        get() = try {
            val value = remoteConfig?.getString(KEY_PLAYER_STYLE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("V4", "V1", "V2", "V3", "V6", "V7", "V8", "V9")) value else DEFAULT_PLAYER_STYLE
        } catch (t: Throwable) {
            DEFAULT_PLAYER_STYLE
        }
    /** Default alignment of lyrics text on the player. */
    val defaultLyricsTextPosition: String
        get() = try {
            val value = remoteConfig?.getString(KEY_LYRICS_TEXT_POSITION)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("LEFT", "CENTER", "RIGHT")) value else DEFAULT_LYRICS_TEXT_POSITION
        } catch (t: Throwable) {
            DEFAULT_LYRICS_TEXT_POSITION
        }
    /** Whether tapping lyrics seeks to that line by default. */
    val defaultLyricsClickChange: Boolean
        get() = booleanFlag(KEY_LYRICS_CLICK_CHANGE, DEFAULT_LYRICS_CLICK_CHANGE)
    /** Whether lyrics auto-scroll with the song by default. */
    val defaultLyricsAutoScroll: Boolean
        get() = booleanFlag(KEY_LYRICS_AUTO_SCROLL, DEFAULT_LYRICS_AUTO_SCROLL)
    /** Default lyrics animation style for users who have not picked one. */
    val defaultLyricsAnimationStyle: String
        get() = try {
            val value = remoteConfig?.getString(KEY_LYRICS_ANIMATION_STYLE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("NONE", "FADE", "GLOW", "SLIDE", "KARAOKE", "APPLE", "APPLE_V2", "vela_1", "LYRICS_V2", "METRO_LYRICS")) value else DEFAULT_LYRICS_ANIMATION_STYLE
        } catch (t: Throwable) {
            DEFAULT_LYRICS_ANIMATION_STYLE
        }
    /** Default lyrics text size in scaled pixels. */
    val defaultLyricsTextSize: Float
        get() = try {
            remoteConfig?.getString(KEY_LYRICS_TEXT_SIZE)?.toFloatOrNull() ?: DEFAULT_LYRICS_TEXT_SIZE
        } catch (t: Throwable) {
            DEFAULT_LYRICS_TEXT_SIZE
        }
    /** Default spacing between lyrics lines as a multiplier. */
    val defaultLyricsLineSpacing: Float
        get() = try {
            remoteConfig?.getString(KEY_LYRICS_LINE_SPACING)?.toFloatOrNull() ?: DEFAULT_LYRICS_LINE_SPACING
        } catch (t: Throwable) {
            DEFAULT_LYRICS_LINE_SPACING
        }
    /** Whether the lyrics glow effect is enabled by default. */
    val defaultLyricsGlowEffect: Boolean
        get() = booleanFlag(KEY_LYRICS_GLOW_EFFECT, DEFAULT_LYRICS_GLOW_EFFECT)
    /** Whether swiping on lyrics changes the song by default. */
    val defaultSwipeLyricsChangeSong: Boolean
        get() = booleanFlag(KEY_SWIPE_LYRICS_CHANGE_SONG, DEFAULT_SWIPE_LYRICS_CHANGE_SONG)
    /** Whether a play/pause button shows on the lyrics thumbnail by default. */
    val defaultShowPlayPauseOnThumbnail: Boolean
        get() = booleanFlag(KEY_SHOW_PLAY_PAUSE_ON_THUMBNAIL, DEFAULT_SHOW_PLAY_PAUSE_ON_THUMBNAIL)
    /** Whether the status bar is hidden in the fullscreen player by default. */
    val defaultHideStatusBarFullscreen: Boolean
        get() = booleanFlag(KEY_HIDE_STATUS_BAR_FULLSCREEN, DEFAULT_HIDE_STATUS_BAR_FULLSCREEN)
    /** Default player seek slider style for users who have not picked one. */
    val defaultPlayerSliderStyle: String
        get() = try {
            val value = remoteConfig?.getString(KEY_PLAYER_SLIDER_STYLE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("DEFAULT", "WAVY", "SLIM")) value else DEFAULT_PLAYER_SLIDER_STYLE
        } catch (t: Throwable) {
            DEFAULT_PLAYER_SLIDER_STYLE
        }
    /** Whether the squiggly seek slider is enabled by default. */
    val defaultSquigglySlider: Boolean
        get() = booleanFlag(KEY_SQUIGGLY_SLIDER, DEFAULT_SQUIGGLY_SLIDER)
    /** Whether swiping the thumbnail changes the song by default. */
    val defaultSwipeThumbnailChangeSong: Boolean
        get() = booleanFlag(KEY_SWIPE_THUMBNAIL_CHANGE_SONG, DEFAULT_SWIPE_THUMBNAIL_CHANGE_SONG)
    /** How sensitive mini player swipe gestures are, from 0 to 1. */
    val defaultMiniPlayerSwipeSensitivity: Float
        get() = try {
            remoteConfig?.getString(KEY_MINI_PLAYER_SWIPE_SENSITIVITY)?.toFloatOrNull() ?: DEFAULT_MINI_PLAYER_SWIPE_SENSITIVITY
        } catch (t: Throwable) {
            DEFAULT_MINI_PLAYER_SWIPE_SENSITIVITY
        }
    /** Whether the animated canvas thumbnail is enabled by default. */
    val defaultCanvasAnimation: Boolean
        get() = booleanFlag(KEY_CANVAS_ANIMATION, DEFAULT_CANVAS_ANIMATION)
    /** Default grid cell size in library and browse screens. */
    val defaultGridCellSize: String
        get() = try {
            val value = remoteConfig?.getString(KEY_GRID_CELL_SIZE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("BIG", "SMALL")) value else DEFAULT_GRID_CELL_SIZE
        } catch (t: Throwable) {
            DEFAULT_GRID_CELL_SIZE
        }
    /** Whether swiping a list item opens the song by default. */
    val defaultSwipeToSong: Boolean
        get() = booleanFlag(KEY_SWIPE_TO_SONG, DEFAULT_SWIPE_TO_SONG)
    /** Whether swiping removes a song from a playlist by default. */
    val defaultSwipeToRemoveSong: Boolean
        get() = booleanFlag(KEY_SWIPE_TO_REMOVE_SONG, DEFAULT_SWIPE_TO_REMOVE_SONG)
    /** Whether the home screen carousel shows by default. */
    val defaultHomeCarousel: Boolean
        get() = booleanFlag(KEY_HOME_CAROUSEL, DEFAULT_HOME_CAROUSEL)
    /** Whether the Liked playlist shows in the library by default. */
    val defaultShowLikedPlaylist: Boolean
        get() = booleanFlag(KEY_SHOW_LIKED_PLAYLIST, DEFAULT_SHOW_LIKED_PLAYLIST)
    /** Whether the Downloaded playlist shows in the library by default. */
    val defaultShowDownloadedPlaylist: Boolean
        get() = booleanFlag(KEY_SHOW_DOWNLOADED_PLAYLIST, DEFAULT_SHOW_DOWNLOADED_PLAYLIST)
    /** Whether the Exported playlist shows in the library by default. */
    val defaultShowExportedPlaylist: Boolean
        get() = booleanFlag(KEY_SHOW_EXPORTED_PLAYLIST, DEFAULT_SHOW_EXPORTED_PLAYLIST)
    /** Whether the Top playlist shows in the library by default. */
    val defaultShowTopPlaylist: Boolean
        get() = booleanFlag(KEY_SHOW_TOP_PLAYLIST, DEFAULT_SHOW_TOP_PLAYLIST)
    /** Whether the Cached playlist shows in the library by default. */
    val defaultShowCachedPlaylist: Boolean
        get() = booleanFlag(KEY_SHOW_CACHED_PLAYLIST, DEFAULT_SHOW_CACHED_PLAYLIST)
    /** Whether the comment button shows in the queue by default. */
    val defaultShowCommentButton: Boolean
        get() = booleanFlag(KEY_SHOW_COMMENT_BUTTON, DEFAULT_SHOW_COMMENT_BUTTON)
    /** Library section the library screen opens on by default. */
    val defaultLibraryChip: String
        get() = try {
            val value = remoteConfig?.getString(KEY_LIBRARY_CHIP)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("SONGS", "ARTISTS", "ALBUMS", "PLAYLISTS", "LIBRARY", "LOCAL", "SPOTIFY")) value else DEFAULT_LIBRARY_CHIP
        } catch (t: Throwable) {
            DEFAULT_LIBRARY_CHIP
        }
    /** Default corner radius of thumbnails in density-independent pixels. */
    val defaultThumbnailCornerRadius: Float
        get() = try {
            remoteConfig?.getString(KEY_THUMBNAIL_CORNER_RADIUS)?.toFloatOrNull() ?: DEFAULT_THUMBNAIL_CORNER_RADIUS
        } catch (t: Throwable) {
            DEFAULT_THUMBNAIL_CORNER_RADIUS
        }
    /** Default theme mode: automatic, light, or dark. */
    val defaultThemeMode: String
        get() = try {
            val value = remoteConfig?.getString(KEY_THEME_MODE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("ON", "OFF", "AUTO")) value else DEFAULT_THEME_MODE
        } catch (t: Throwable) {
            DEFAULT_THEME_MODE
        }
    /** Whether the pure black theme is enabled by default. */
    val defaultPureBlack: Boolean
        get() = booleanFlag(KEY_PURE_BLACK, DEFAULT_PURE_BLACK)
    /** Whether the pure black mini player is enabled by default. */
    val defaultPureBlackMiniPlayer: Boolean
        get() = booleanFlag(KEY_PURE_BLACK_MINI_PLAYER, DEFAULT_PURE_BLACK_MINI_PLAYER)
    /** Whether the monochrome theme is enabled by default. */
    val defaultMonochromeTheme: Boolean
        get() = booleanFlag(KEY_MONOCHROME_THEME, DEFAULT_MONOCHROME_THEME)
    /** Whether the new mini player design is used by default. */
    val defaultUseNewMiniPlayerDesign: Boolean
        get() = booleanFlag(KEY_USE_NEW_MINI_PLAYER_DESIGN, DEFAULT_USE_NEW_MINI_PLAYER_DESIGN)
    /** Whether Ambient mode shows album art by default. */
    val defaultAmbientShowArt: Boolean
        get() = booleanFlag(KEY_AMBIENT_SHOW_ART, DEFAULT_AMBIENT_SHOW_ART)
    /** Default scale of album art in Ambient mode, from 0 to 1. */
    val defaultAmbientArtScale: Float
        get() = try {
            remoteConfig?.getString(KEY_AMBIENT_ART_SCALE)?.toFloatOrNull() ?: DEFAULT_AMBIENT_ART_SCALE
        } catch (t: Throwable) {
            DEFAULT_AMBIENT_ART_SCALE
        }
    /** Whether Ambient mode shows the song title by default. */
    val defaultAmbientShowTitle: Boolean
        get() = booleanFlag(KEY_AMBIENT_SHOW_TITLE, DEFAULT_AMBIENT_SHOW_TITLE)
    /** Whether Ambient mode shows the artist name by default. */
    val defaultAmbientShowArtist: Boolean
        get() = booleanFlag(KEY_AMBIENT_SHOW_ARTIST, DEFAULT_AMBIENT_SHOW_ARTIST)
    /** Whether Ambient mode shows lyrics by default. */
    val defaultAmbientShowLyrics: Boolean
        get() = booleanFlag(KEY_AMBIENT_SHOW_LYRICS, DEFAULT_AMBIENT_SHOW_LYRICS)
    /** Default spacing between Ambient mode elements in density-independent pixels. */
    val defaultAmbientSpacing: Float
        get() = try {
            remoteConfig?.getString(KEY_AMBIENT_SPACING)?.toFloatOrNull() ?: DEFAULT_AMBIENT_SPACING
        } catch (t: Throwable) {
            DEFAULT_AMBIENT_SPACING
        }
    /** Whether the liquid glass effect is enabled by default. */
    val defaultLiquidGlassEnabled: Boolean
        get() = booleanFlag(KEY_LIQUID_GLASS_ENABLED, DEFAULT_LIQUID_GLASS_ENABLED)
    /** Default intensity of the liquid glass vibrancy effect. */
    val defaultLiquidGlassVibrancy: Float
        get() = try {
            remoteConfig?.getString(KEY_LIQUID_GLASS_VIBRANCY)?.toFloatOrNull() ?: DEFAULT_LIQUID_GLASS_VIBRANCY
        } catch (t: Throwable) {
            DEFAULT_LIQUID_GLASS_VIBRANCY
        }
    /** Default blur radius of the liquid glass effect in density-independent pixels. */
    val defaultLiquidGlassBlurRadius: Float
        get() = try {
            remoteConfig?.getString(KEY_LIQUID_GLASS_BLUR_RADIUS)?.toFloatOrNull() ?: DEFAULT_LIQUID_GLASS_BLUR_RADIUS
        } catch (t: Throwable) {
            DEFAULT_LIQUID_GLASS_BLUR_RADIUS
        }
    /** Default lens height of the liquid glass effect, from 0 to 1. */
    val defaultLiquidGlassLensHeight: Float
        get() = try {
            remoteConfig?.getString(KEY_LIQUID_GLASS_LENS_HEIGHT)?.toFloatOrNull() ?: DEFAULT_LIQUID_GLASS_LENS_HEIGHT
        } catch (t: Throwable) {
            DEFAULT_LIQUID_GLASS_LENS_HEIGHT
        }
    /** Default lens amount of the liquid glass effect, from 0 to 1. */
    val defaultLiquidGlassLensAmount: Float
        get() = try {
            remoteConfig?.getString(KEY_LIQUID_GLASS_LENS_AMOUNT)?.toFloatOrNull() ?: DEFAULT_LIQUID_GLASS_LENS_AMOUNT
        } catch (t: Throwable) {
            DEFAULT_LIQUID_GLASS_LENS_AMOUNT
        }
    /** Whether liquid glass chromatic aberration is enabled by default. */
    val defaultLiquidGlassChromaticAberration: Boolean
        get() = booleanFlag(KEY_LIQUID_GLASS_CHROMATIC_ABERRATION, DEFAULT_LIQUID_GLASS_CHROMATIC_ABERRATION)
    /** Whether the liquid glass depth effect is enabled by default. */
    val defaultLiquidGlassDepthEffect: Boolean
        get() = booleanFlag(KEY_LIQUID_GLASS_DEPTH_EFFECT, DEFAULT_LIQUID_GLASS_DEPTH_EFFECT)
    /** Default liquid glass surface tint color as an ARGB integer; 0 means unset. */
    val defaultLiquidGlassSurfaceTint: Int
        get() = try {
            remoteConfig?.getString(KEY_LIQUID_GLASS_SURFACE_TINT)?.toIntOrNull() ?: DEFAULT_LIQUID_GLASS_SURFACE_TINT
        } catch (t: Throwable) {
            DEFAULT_LIQUID_GLASS_SURFACE_TINT
        }
    /** Default opacity of the liquid glass surface, from 0 to 1. */
    val defaultLiquidGlassSurfaceOpacity: Float
        get() = try {
            remoteConfig?.getString(KEY_LIQUID_GLASS_SURFACE_OPACITY)?.toFloatOrNull() ?: DEFAULT_LIQUID_GLASS_SURFACE_OPACITY
        } catch (t: Throwable) {
            DEFAULT_LIQUID_GLASS_SURFACE_OPACITY
        }
    /** Default liquid glass text color as an ARGB integer; 0 means unset. */
    val defaultLiquidGlassTextColor: Int
        get() = try {
            remoteConfig?.getString(KEY_LIQUID_GLASS_TEXT_COLOR)?.toIntOrNull() ?: DEFAULT_LIQUID_GLASS_TEXT_COLOR
        } catch (t: Throwable) {
            DEFAULT_LIQUID_GLASS_TEXT_COLOR
        }
    /** Whether the liquid glass effect applies to the player by default. */
    val defaultLiquidGlassPlayer: Boolean
        get() = booleanFlag(KEY_LIQUID_GLASS_PLAYER, DEFAULT_LIQUID_GLASS_PLAYER)
    /** Whether the liquid glass effect applies to the mini player by default. */
    val defaultLiquidGlassMiniPlayer: Boolean
        get() = booleanFlag(KEY_LIQUID_GLASS_MINI_PLAYER, DEFAULT_LIQUID_GLASS_MINI_PLAYER)
    /** Whether the liquid glass effect applies to the navigation bar by default. */
    val defaultLiquidGlassNavBar: Boolean
        get() = booleanFlag(KEY_LIQUID_GLASS_NAV_BAR, DEFAULT_LIQUID_GLASS_NAV_BAR)
    /** Whether the floating navigation bar is used by default. */
    val defaultFloatingNavBar: Boolean
        get() = booleanFlag(KEY_FLOATING_NAV_BAR, DEFAULT_FLOATING_NAV_BAR)
    // v6 — 3. Player
    /** Default audio quality for users who have not picked one. */
    val defaultAudioQuality: String
        get() = try {
            val value = remoteConfig?.getString(KEY_AUDIO_QUALITY)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("AUTO", "LOW", "MEDIUM", "HIGH", "LOSSLESS", "OPUS")) value else DEFAULT_AUDIO_QUALITY
        } catch (t: Throwable) {
            DEFAULT_AUDIO_QUALITY
        }
    /** Default audio quality on Wi-Fi for users who have not picked one. */
    val defaultAudioQualityWifi: String
        get() = try {
            val value = remoteConfig?.getString(KEY_AUDIO_QUALITY_WIFI)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("AUTO", "LOW", "MEDIUM", "HIGH", "LOSSLESS", "OPUS")) value else DEFAULT_AUDIO_QUALITY_WIFI
        } catch (t: Throwable) {
            DEFAULT_AUDIO_QUALITY_WIFI
        }
    /** Default audio quality on mobile data for users who have not picked one. */
    val defaultAudioQualityCellular: String
        get() = try {
            val value = remoteConfig?.getString(KEY_AUDIO_QUALITY_CELLULAR)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("AUTO", "LOW", "MEDIUM", "HIGH", "LOSSLESS", "OPUS")) value else DEFAULT_AUDIO_QUALITY_CELLULAR
        } catch (t: Throwable) {
            DEFAULT_AUDIO_QUALITY_CELLULAR
        }
    /** Default download quality for users who have not picked one. */
    val defaultDownloadQuality: String
        get() = try {
            val value = remoteConfig?.getString(KEY_DOWNLOAD_QUALITY)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("YOUTUBE")) value else DEFAULT_DOWNLOAD_QUALITY
        } catch (t: Throwable) {
            DEFAULT_DOWNLOAD_QUALITY
        }
    /** Default playback engine for users who have not picked one. */
    val defaultPlaybackEngine: String
        get() = try {
            val value = remoteConfig?.getString(KEY_PLAYBACK_ENGINE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("POTOKEN", "BRAVEPIPE", "AUTO")) value else DEFAULT_PLAYBACK_ENGINE
        } catch (t: Throwable) {
            DEFAULT_PLAYBACK_ENGINE
        }
    /** Default loudness preset for users who have not picked one. */
    val defaultAudioLoudnessPreset: String
        get() = try {
            val value = remoteConfig?.getString(KEY_AUDIO_LOUDNESS_PRESET)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("QUIET", "NORMAL", "LOUD", "AGGRESSIVE")) value else DEFAULT_AUDIO_LOUDNESS_PRESET
        } catch (t: Throwable) {
            DEFAULT_AUDIO_LOUDNESS_PRESET
        }
    /** Whether crossfade between songs is enabled by default. */
    val defaultCrossfadeEnabled: Boolean
        get() = booleanFlag(KEY_CROSSFADE_ENABLED, DEFAULT_CROSSFADE_ENABLED)
    /** Default crossfade duration in seconds. */
    val defaultCrossfadeDuration: Float
        get() = try {
            remoteConfig?.getString(KEY_CROSSFADE_DURATION)?.toFloatOrNull() ?: DEFAULT_CROSSFADE_DURATION
        } catch (t: Throwable) {
            DEFAULT_CROSSFADE_DURATION
        }
    /** Whether gapless crossfade is enabled by default. */
    val defaultCrossfadeGapless: Boolean
        get() = booleanFlag(KEY_CROSSFADE_GAPLESS, DEFAULT_CROSSFADE_GAPLESS)
    /** Whether crossfade is used in automix by default. */
    val defaultAutomixCrossfade: Boolean
        get() = booleanFlag(KEY_AUTOMIX_CROSSFADE, DEFAULT_AUTOMIX_CROSSFADE)
    /** Whether the automix debug overlay shows by default. */
    val defaultAutomixDebugOverlay: Boolean
        get() = booleanFlag(KEY_AUTOMIX_DEBUG_OVERLAY, DEFAULT_AUTOMIX_DEBUG_OVERLAY)
    /** Whether the playback queue is restored after restart by default. */
    val defaultPersistentQueue: Boolean
        get() = booleanFlag(KEY_PERSISTENT_QUEUE, DEFAULT_PERSISTENT_QUEUE)
    /** Whether silent parts are skipped during playback by default. */
    val defaultSkipSilence: Boolean
        get() = booleanFlag(KEY_SKIP_SILENCE, DEFAULT_SKIP_SILENCE)
    /** Whether silence skipping applies instantly by default. */
    val defaultSkipSilenceInstant: Boolean
        get() = booleanFlag(KEY_SKIP_SILENCE_INSTANT, DEFAULT_SKIP_SILENCE_INSTANT)
    /** Whether audio loudness normalization is enabled by default. */
    val defaultAudioNormalization: Boolean
        get() = booleanFlag(KEY_AUDIO_NORMALIZATION, DEFAULT_AUDIO_NORMALIZATION)
    /** Whether audio offload is enabled by default. */
    val defaultAudioOffload: Boolean
        get() = booleanFlag(KEY_AUDIO_OFFLOAD, DEFAULT_AUDIO_OFFLOAD)
    /** Whether the next song is preloaded by default. */
    val defaultPreloadNextSong: Boolean
        get() = booleanFlag(KEY_PRELOAD_NEXT_SONG, DEFAULT_PRELOAD_NEXT_SONG)
    /** How many upcoming songs are preloaded by default. */
    val defaultPreloadNextSongLimit: Int
        get() = try {
            remoteConfig?.getString(KEY_PRELOAD_NEXT_SONG_LIMIT)?.toIntOrNull() ?: DEFAULT_PRELOAD_NEXT_SONG_LIMIT
        } catch (t: Throwable) {
            DEFAULT_PRELOAD_NEXT_SONG_LIMIT
        }
    /** Whether lyrics are preloaded by default. */
    val defaultPreloadLyrics: Boolean
        get() = booleanFlag(KEY_PRELOAD_LYRICS, DEFAULT_PRELOAD_LYRICS)
    /** Whether data saver mode is enabled by default. */
    val defaultDataSaver: Boolean
        get() = booleanFlag(KEY_DATA_SAVER, DEFAULT_DATA_SAVER)
    /** Whether songs are exported as MP3 by default. */
    val defaultExportAsMp3: Boolean
        get() = booleanFlag(KEY_EXPORT_AS_MP3, DEFAULT_EXPORT_AS_MP3)
    /** Whether Google Cast is enabled by default. */
    val defaultGoogleCast: Boolean
        get() = booleanFlag(KEY_GOOGLE_CAST, DEFAULT_GOOGLE_CAST)
    /** Whether seek buttons show on the player by default. */
    val defaultShowSeekButtons: Boolean
        get() = booleanFlag(KEY_SHOW_SEEK_BUTTONS, DEFAULT_SHOW_SEEK_BUTTONS)
    /** Whether progressive seek is enabled by default. */
    val defaultProgressiveSeek: Boolean
        get() = booleanFlag(KEY_PROGRESSIVE_SEEK, DEFAULT_PROGRESSIVE_SEEK)
    /** Whether more songs load automatically by default. */
    val defaultAutoLoadMore: Boolean
        get() = booleanFlag(KEY_AUTO_LOAD_MORE, DEFAULT_AUTO_LOAD_MORE)
    /** Whether auto load-more is disabled when repeat-all is on by default. */
    val defaultDisableLoadMoreRepeatAll: Boolean
        get() = booleanFlag(KEY_DISABLE_LOAD_MORE_REPEAT_ALL, DEFAULT_DISABLE_LOAD_MORE_REPEAT_ALL)
    /** Whether liking a song downloads it by default. */
    val defaultAutoDownloadOnLike: Boolean
        get() = booleanFlag(KEY_AUTO_DOWNLOAD_ON_LIKE, DEFAULT_AUTO_DOWNLOAD_ON_LIKE)
    /** Whether downloads include metadata tags by default. */
    val defaultDownloadWithMetadata: Boolean
        get() = booleanFlag(KEY_DOWNLOAD_WITH_METADATA, DEFAULT_DOWNLOAD_WITH_METADATA)
    /** Whether similar content suggestions are shown by default. */
    val defaultSimilarContent: Boolean
        get() = booleanFlag(KEY_SIMILAR_CONTENT, DEFAULT_SIMILAR_CONTENT)
    /** Whether playback skips to the next song on error by default. */
    val defaultAutoSkipOnError: Boolean
        get() = booleanFlag(KEY_AUTO_SKIP_ON_ERROR, DEFAULT_AUTO_SKIP_ON_ERROR)
    /** Whether shuffle stays on across queues by default. */
    val defaultPersistentShuffle: Boolean
        get() = booleanFlag(KEY_PERSISTENT_SHUFFLE, DEFAULT_PERSISTENT_SHUFFLE)
    /** Whether shuffle and repeat settings are remembered by default. */
    val defaultRememberShuffleRepeat: Boolean
        get() = booleanFlag(KEY_REMEMBER_SHUFFLE_REPEAT, DEFAULT_REMEMBER_SHUFFLE_REPEAT)
    /** Whether playlists start shuffled by default. */
    val defaultShufflePlaylistFirst: Boolean
        get() = booleanFlag(KEY_SHUFFLE_PLAYLIST_FIRST, DEFAULT_SHUFFLE_PLAYLIST_FIRST)
    /** Whether duplicate tracks are kept out of the queue by default. */
    val defaultPreventDuplicateTracks: Boolean
        get() = booleanFlag(KEY_PREVENT_DUPLICATE_TRACKS, DEFAULT_PREVENT_DUPLICATE_TRACKS)
    /** Whether music stops when the app is swiped away by default. */
    val defaultStopMusicOnTaskClear: Boolean
        get() = booleanFlag(KEY_STOP_MUSIC_ON_TASK_CLEAR, DEFAULT_STOP_MUSIC_ON_TASK_CLEAR)
    /** Whether playback pauses when the device is muted by default. */
    val defaultPauseOnMute: Boolean
        get() = booleanFlag(KEY_PAUSE_ON_MUTE, DEFAULT_PAUSE_ON_MUTE)
    /** Whether playback resumes on Bluetooth connect by default. */
    val defaultResumeOnBluetooth: Boolean
        get() = booleanFlag(KEY_RESUME_ON_BLUETOOTH, DEFAULT_RESUME_ON_BLUETOOTH)
    /** Whether playback autoplays on automotive connect by default. */
    val defaultAutoplayOnAuto: Boolean
        get() = booleanFlag(KEY_AUTOPLAY_ON_AUTO, DEFAULT_AUTOPLAY_ON_AUTO)
    /** Whether the screen is kept on during playback by default. */
    val defaultKeepScreenOn: Boolean
        get() = booleanFlag(KEY_KEEP_SCREEN_ON, DEFAULT_KEEP_SCREEN_ON)
    // v6 — 4. Swipe Flow
    /** Whether Swipe Flow is enabled by default. */
    val defaultSwipeFlowEnabled: Boolean
        get() = booleanFlag(KEY_SWIPE_FLOW_ENABLED, DEFAULT_SWIPE_FLOW_ENABLED)
    /** Whether Swipe Flow autoplays by default. */
    val defaultSwipeFlowAutoplay: Boolean
        get() = booleanFlag(KEY_SWIPE_FLOW_AUTOPLAY, DEFAULT_SWIPE_FLOW_AUTOPLAY)
    /** Whether Swipe Flow advances to the next song automatically by default. */
    val defaultSwipeFlowAutoNext: Boolean
        get() = booleanFlag(KEY_SWIPE_FLOW_AUTO_NEXT, DEFAULT_SWIPE_FLOW_AUTO_NEXT)
    /** Whether Swipe Flow hides recently played songs by default. */
    val defaultSwipeFlowHideRecent: Boolean
        get() = booleanFlag(KEY_SWIPE_FLOW_HIDE_RECENT, DEFAULT_SWIPE_FLOW_HIDE_RECENT)
    /** Whether Swipe Flow uses an animated background by default. */
    val defaultSwipeFlowAnimatedBackground: Boolean
        get() = booleanFlag(KEY_SWIPE_FLOW_ANIMATED_BACKGROUND, DEFAULT_SWIPE_FLOW_ANIMATED_BACKGROUND)
    /** Whether Swipe Flow shows lyrics by default. */
    val defaultSwipeFlowLyrics: Boolean
        get() = booleanFlag(KEY_SWIPE_FLOW_LYRICS, DEFAULT_SWIPE_FLOW_LYRICS)
    /** Whether Swipe Flow prefetches on mobile data by default. */
    val defaultSwipeFlowCellularPrefetch: Boolean
        get() = booleanFlag(KEY_SWIPE_FLOW_CELLULAR_PREFETCH, DEFAULT_SWIPE_FLOW_CELLULAR_PREFETCH)
    // v6 — 5. Content
    /** Default app language for users who have not picked one. */
    val defaultAppLanguage: String
        get() = try {
            remoteConfig?.getString(KEY_APP_LANGUAGE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_APP_LANGUAGE
        } catch (t: Throwable) {
            DEFAULT_APP_LANGUAGE
        }
    /** Default content language for users who have not picked one. */
    val defaultContentLanguage: String
        get() = try {
            remoteConfig?.getString(KEY_CONTENT_LANGUAGE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_CONTENT_LANGUAGE
        } catch (t: Throwable) {
            DEFAULT_CONTENT_LANGUAGE
        }
    /** Default content country for users who have not picked one. */
    val defaultContentCountry: String
        get() = try {
            remoteConfig?.getString(KEY_CONTENT_COUNTRY)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_CONTENT_COUNTRY
        } catch (t: Throwable) {
            DEFAULT_CONTENT_COUNTRY
        }
    /** Default region for home suggestions for users who have not picked one. */
    val defaultSuggestionRegion: String
        get() = try {
            remoteConfig?.getString(KEY_SUGGESTION_REGION)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_SUGGESTION_REGION
        } catch (t: Throwable) {
            DEFAULT_SUGGESTION_REGION
        }
    /** Whether explicit content is hidden by default. */
    val defaultHideExplicit: Boolean
        get() = booleanFlag(KEY_HIDE_EXPLICIT, DEFAULT_HIDE_EXPLICIT)
    /** Whether video songs are hidden by default. */
    val defaultHideVideoSongs: Boolean
        get() = booleanFlag(KEY_HIDE_VIDEO_SONGS, DEFAULT_HIDE_VIDEO_SONGS)
    /** Whether YouTube Shorts are hidden by default. */
    val defaultHideYoutubeShorts: Boolean
        get() = booleanFlag(KEY_HIDE_YOUTUBE_SHORTS, DEFAULT_HIDE_YOUTUBE_SHORTS)
    /** Whether SponsorBlock skipping is enabled by default. */
    val defaultSponsorBlock: Boolean
        get() = booleanFlag(KEY_SPONSORBLOCK, DEFAULT_SPONSORBLOCK)
    /** Whether artist descriptions show by default. */
    val defaultShowArtistDescription: Boolean
        get() = booleanFlag(KEY_SHOW_ARTIST_DESCRIPTION, DEFAULT_SHOW_ARTIST_DESCRIPTION)
    /** Whether artist subscriber counts show by default. */
    val defaultShowArtistSubscriberCount: Boolean
        get() = booleanFlag(KEY_SHOW_ARTIST_SUBSCRIBER_COUNT, DEFAULT_SHOW_ARTIST_SUBSCRIBER_COUNT)
    /** Whether monthly listeners show by default. */
    val defaultShowMonthlyListeners: Boolean
        get() = booleanFlag(KEY_SHOW_MONTHLY_LISTENERS, DEFAULT_SHOW_MONTHLY_LISTENERS)
    /** Whether artist videos show by default. */
    val defaultShowArtistVideo: Boolean
        get() = booleanFlag(KEY_SHOW_ARTIST_VIDEO, DEFAULT_SHOW_ARTIST_VIDEO)
    /** Whether artist background videos show by default. */
    val defaultShowArtistBackgroundVideo: Boolean
        get() = booleanFlag(KEY_SHOW_ARTIST_BACKGROUND_VIDEO, DEFAULT_SHOW_ARTIST_BACKGROUND_VIDEO)
    /** Whether album canvas is enabled by default. */
    val defaultAlbumCanvas: Boolean
        get() = booleanFlag(KEY_ALBUM_CANVAS, DEFAULT_ALBUM_CANVAS)
    /** Whether the proxy is enabled by default. */
    val defaultProxyEnabled: Boolean
        get() = booleanFlag(KEY_PROXY_ENABLED, DEFAULT_PROXY_ENABLED)
    /** Default proxy type for users who have not picked one. */
    val defaultProxyType: String
        get() = try {
            val value = remoteConfig?.getString(KEY_PROXY_TYPE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("DIRECT", "HTTP", "SOCKS")) value else DEFAULT_PROXY_TYPE
        } catch (t: Throwable) {
            DEFAULT_PROXY_TYPE
        }
    /** Whether the LrcLib lyrics provider is enabled by default. */
    val defaultEnableLrcLib: Boolean
        get() = booleanFlag(KEY_ENABLE_LRCLIB, DEFAULT_ENABLE_LRCLIB)
    /** Whether the KuGou lyrics provider is enabled by default. */
    val defaultEnableKugou: Boolean
        get() = booleanFlag(KEY_ENABLE_KUGOU, DEFAULT_ENABLE_KUGOU)
    /** Whether the Better Lyrics provider is enabled by default. */
    val defaultEnableBetterLyrics: Boolean
        get() = booleanFlag(KEY_ENABLE_BETTER_LYRICS, DEFAULT_ENABLE_BETTER_LYRICS)
    /** Whether the SimpMusic lyrics provider is enabled by default. */
    val defaultEnableSimpMusic: Boolean
        get() = booleanFlag(KEY_ENABLE_SIMP_MUSIC, DEFAULT_ENABLE_SIMP_MUSIC)
    /** Whether the YouLyPlus lyrics provider is enabled by default. */
    val defaultEnableYouLyPlus: Boolean
        get() = booleanFlag(KEY_ENABLE_YOU_LY_PLUS, DEFAULT_ENABLE_YOU_LY_PLUS)
    /** Whether the Paxsenix lyrics provider is enabled by default. */
    val defaultEnablePaxsenix: Boolean
        get() = booleanFlag(KEY_ENABLE_PAXSENIX, DEFAULT_ENABLE_PAXSENIX)
    /** Whether romanized lyrics are shown as the main lyrics by default. */
    val defaultLyricsRomanizeAsMain: Boolean
        get() = booleanFlag(KEY_LYRICS_ROMANIZE_AS_MAIN, DEFAULT_LYRICS_ROMANIZE_AS_MAIN)
    /** Default home quick picks source for users who have not picked one. */
    val defaultQuickPicks: String
        get() = try {
            val value = remoteConfig?.getString(KEY_QUICK_PICKS)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("QUICK_PICKS", "LAST_LISTEN")) value else DEFAULT_QUICK_PICKS
        } catch (t: Throwable) {
            DEFAULT_QUICK_PICKS
        }
    /** Default number of songs in Top lists. */
    val defaultTopSize: String
        get() = try {
            remoteConfig?.getString(KEY_TOP_SIZE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_TOP_SIZE
        } catch (t: Throwable) {
            DEFAULT_TOP_SIZE
        }
    /** Whether the home speed dial shows by default. */
    val defaultShowSpeedDial: Boolean
        get() = booleanFlag(KEY_SHOW_SPEED_DIAL, DEFAULT_SHOW_SPEED_DIAL)
    /** Whether home sections are shuffled by default. */
    val defaultRandomizeHomeOrder: Boolean
        get() = booleanFlag(KEY_RANDOMIZE_HOME_ORDER, DEFAULT_RANDOMIZE_HOME_ORDER)
    /** Default IP version for network requests. */
    val defaultIpVersion: String
        get() = try {
            val value = remoteConfig?.getString(KEY_IP_VERSION)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("AUTO", "IPV4", "IPV6")) value else DEFAULT_IP_VERSION
        } catch (t: Throwable) {
            DEFAULT_IP_VERSION
        }
    /** Whether Japanese lyrics are romanized by default. */
    val defaultRomanizeJapanese: Boolean
        get() = booleanFlag(KEY_ROMANIZE_JAPANESE, DEFAULT_ROMANIZE_JAPANESE)
    /** Whether Korean lyrics are romanized by default. */
    val defaultRomanizeKorean: Boolean
        get() = booleanFlag(KEY_ROMANIZE_KOREAN, DEFAULT_ROMANIZE_KOREAN)
    /** Whether Chinese lyrics are romanized by default. */
    val defaultRomanizeChinese: Boolean
        get() = booleanFlag(KEY_ROMANIZE_CHINESE, DEFAULT_ROMANIZE_CHINESE)
    /** Whether Hindi lyrics are romanized by default. */
    val defaultRomanizeHindi: Boolean
        get() = booleanFlag(KEY_ROMANIZE_HINDI, DEFAULT_ROMANIZE_HINDI)
    /** Whether Punjabi lyrics are romanized by default. */
    val defaultRomanizePunjabi: Boolean
        get() = booleanFlag(KEY_ROMANIZE_PUNJABI, DEFAULT_ROMANIZE_PUNJABI)
    /** Whether Russian lyrics are romanized by default. */
    val defaultRomanizeRussian: Boolean
        get() = booleanFlag(KEY_ROMANIZE_RUSSIAN, DEFAULT_ROMANIZE_RUSSIAN)
    /** Whether Ukrainian lyrics are romanized by default. */
    val defaultRomanizeUkrainian: Boolean
        get() = booleanFlag(KEY_ROMANIZE_UKRAINIAN, DEFAULT_ROMANIZE_UKRAINIAN)
    /** Whether Serbian lyrics are romanized by default. */
    val defaultRomanizeSerbian: Boolean
        get() = booleanFlag(KEY_ROMANIZE_SERBIAN, DEFAULT_ROMANIZE_SERBIAN)
    /** Whether Bulgarian lyrics are romanized by default. */
    val defaultRomanizeBulgarian: Boolean
        get() = booleanFlag(KEY_ROMANIZE_BULGARIAN, DEFAULT_ROMANIZE_BULGARIAN)
    /** Whether Belarusian lyrics are romanized by default. */
    val defaultRomanizeBelarusian: Boolean
        get() = booleanFlag(KEY_ROMANIZE_BELARUSIAN, DEFAULT_ROMANIZE_BELARUSIAN)
    /** Whether Kyrgyz lyrics are romanized by default. */
    val defaultRomanizeKyrgyz: Boolean
        get() = booleanFlag(KEY_ROMANIZE_KYRGYZ, DEFAULT_ROMANIZE_KYRGYZ)
    /** Whether Macedonian lyrics are romanized by default. */
    val defaultRomanizeMacedonian: Boolean
        get() = booleanFlag(KEY_ROMANIZE_MACEDONIAN, DEFAULT_ROMANIZE_MACEDONIAN)
    /** Whether Cyrillic lyrics are romanized line by line by default. */
    val defaultRomanizeCyrillicByLine: Boolean
        get() = booleanFlag(KEY_ROMANIZE_CYRILLIC_BY_LINE, DEFAULT_ROMANIZE_CYRILLIC_BY_LINE)
    // v6 — 6. AI Lyrics
    /** Default AI provider for users who have not picked one. */
    val defaultAiProvider: String
        get() = try {
            val value = remoteConfig?.getString(KEY_AI_PROVIDER)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("OpenRouter", "OpenAI", "Perplexity", "Claude", "Gemini", "xAI", "Mistral", "NVIDIA", "Groq", "Puter", "DeepL")) value else DEFAULT_AI_PROVIDER
        } catch (t: Throwable) {
            DEFAULT_AI_PROVIDER
        }
    /** Default AI API base URL. */
    val defaultAiBaseUrl: String
        get() = try {
            remoteConfig?.getString(KEY_AI_BASE_URL)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_AI_BASE_URL
        } catch (t: Throwable) {
            DEFAULT_AI_BASE_URL
        }
    /** Default AI model for users who have not picked one. */
    val defaultAiModel: String
        get() = try {
            remoteConfig?.getString(KEY_AI_MODEL)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_AI_MODEL
        } catch (t: Throwable) {
            DEFAULT_AI_MODEL
        }
    /** Default language lyrics are translated to. */
    val defaultTranslateLanguage: String
        get() = try {
            remoteConfig?.getString(KEY_TRANSLATE_LANGUAGE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_TRANSLATE_LANGUAGE
        } catch (t: Throwable) {
            DEFAULT_TRANSLATE_LANGUAGE
        }
    /** Default lyrics translation mode for users who have not picked one. */
    val defaultTranslateMode: String
        get() = try {
            val value = remoteConfig?.getString(KEY_TRANSLATE_MODE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("Literal", "Transcription")) value else DEFAULT_TRANSLATE_MODE
        } catch (t: Throwable) {
            DEFAULT_TRANSLATE_MODE
        }
    /** Whether lyrics are translated automatically by default. */
    val defaultAutoTranslate: Boolean
        get() = booleanFlag(KEY_AUTO_TRANSLATE, DEFAULT_AUTO_TRANSLATE)
    /** Whether AI recommendations are enabled by default. */
    val defaultAiRecommendations: Boolean
        get() = booleanFlag(KEY_AI_RECOMMENDATIONS, DEFAULT_AI_RECOMMENDATIONS)
    /** Whether a daily playlist is created from the user's taste by default. */
    val defaultCreateFromTasteDaily: Boolean
        get() = booleanFlag(KEY_CREATE_FROM_TASTE_DAILY, DEFAULT_CREATE_FROM_TASTE_DAILY)
    /** Default DeepL translation formality for users who have not picked one. */
    val defaultDeeplFormality: String
        get() = try {
            val value = remoteConfig?.getString(KEY_DEEPL_FORMALITY)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("default", "more", "less")) value else DEFAULT_DEEPL_FORMALITY
        } catch (t: Throwable) {
            DEFAULT_DEEPL_FORMALITY
        }
    // v6 — 7. Privacy
    /** Whether listen history is paused by default. */
    val defaultPauseListenHistory: Boolean
        get() = booleanFlag(KEY_PAUSE_LISTEN_HISTORY, DEFAULT_PAUSE_LISTEN_HISTORY)
    /** Whether search history is paused by default. */
    val defaultPauseSearchHistory: Boolean
        get() = booleanFlag(KEY_PAUSE_SEARCH_HISTORY, DEFAULT_PAUSE_SEARCH_HISTORY)
    /** Whether screenshots are blocked in the app by default. */
    val defaultDisableScreenshots: Boolean
        get() = booleanFlag(KEY_DISABLE_SCREENSHOTS, DEFAULT_DISABLE_SCREENSHOTS)
    // v6 — 8. Storage
    /** Default maximum image cache size in megabytes. */
    val defaultMaxImageCacheSize: Int
        get() = try {
            remoteConfig?.getString(KEY_MAX_IMAGE_CACHE_SIZE)?.toIntOrNull() ?: DEFAULT_MAX_IMAGE_CACHE_SIZE
        } catch (t: Throwable) {
            DEFAULT_MAX_IMAGE_CACHE_SIZE
        }
    /** Default maximum song cache size in megabytes. */
    val defaultMaxSongCacheSize: Int
        get() = try {
            remoteConfig?.getString(KEY_MAX_SONG_CACHE_SIZE)?.toIntOrNull() ?: DEFAULT_MAX_SONG_CACHE_SIZE
        } catch (t: Throwable) {
            DEFAULT_MAX_SONG_CACHE_SIZE
        }
    // v6 — 9. Account
    /** Whether the signed-in account is used for browsing by default. */
    val defaultUseLoginForBrowse: Boolean
        get() = booleanFlag(KEY_USE_LOGIN_FOR_BROWSE, DEFAULT_USE_LOGIN_FOR_BROWSE)
    /** Whether YouTube Music library sync is enabled by default. */
    val defaultYtmSync: Boolean
        get() = booleanFlag(KEY_YTM_SYNC, DEFAULT_YTM_SYNC)
    /** Default source of home recommendations for users who have not picked one. */
    val defaultRecommendationSource: String
        get() = try {
            val value = remoteConfig?.getString(KEY_RECOMMENDATION_SOURCE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("YOUTUBE", "SPOTIFY")) value else DEFAULT_RECOMMENDATION_SOURCE
        } catch (t: Throwable) {
            DEFAULT_RECOMMENDATION_SOURCE
        }
    /** Whether ListenBrainz scrobbling is enabled by default. */
    val defaultListenBrainzEnabled: Boolean
        get() = booleanFlag(KEY_LISTENBRAINZ_ENABLED, DEFAULT_LISTENBRAINZ_ENABLED)
    // v6 — 10. Extensions
    /** Whether extension (add-on) audio is preferred by default. */
    val defaultPreferExtensionAudio: Boolean
        get() = booleanFlag(KEY_PREFER_EXTENSION_AUDIO, DEFAULT_PREFER_EXTENSION_AUDIO)
    /** Default preferred audio add-on id; empty means none. */
    val defaultPreferredAudioAddonId: String
        get() = try {
            remoteConfig?.getString(KEY_PREFERRED_AUDIO_ADDON_ID)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_PREFERRED_AUDIO_ADDON_ID
        } catch (t: Throwable) {
            DEFAULT_PREFERRED_AUDIO_ADDON_ID
        }
    // v6 — 11. System update
    /** Whether the app checks for updates automatically by default. */
    val defaultAutoUpdateCheck: Boolean
        get() = booleanFlag(KEY_AUTO_UPDATE_CHECK, DEFAULT_AUTO_UPDATE_CHECK)
    /** Whether update notifications are shown by default. */
    val defaultUpdateNotifications: Boolean
        get() = booleanFlag(KEY_UPDATE_NOTIFICATIONS, DEFAULT_UPDATE_NOTIFICATIONS)
    /** Whether beta updates are offered by default. */
    val defaultBetaUpdates: Boolean
        get() = booleanFlag(KEY_BETA_UPDATES, DEFAULT_BETA_UPDATES)
    // v6 — 12. Listen Together
    /** Whether Listen Together join requests are auto-approved by default. */
    val defaultTogetherAutoApproval: Boolean
        get() = booleanFlag(KEY_TOGETHER_AUTO_APPROVAL, DEFAULT_TOGETHER_AUTO_APPROVAL)
    /** Whether Listen Together syncs volume across the room by default. */
    val defaultTogetherSyncVolume: Boolean
        get() = booleanFlag(KEY_TOGETHER_SYNC_VOLUME, DEFAULT_TOGETHER_SYNC_VOLUME)
    /** Whether Listen Together smart resync is enabled by default. */
    val defaultTogetherSmartResync: Boolean
        get() = booleanFlag(KEY_TOGETHER_SMART_RESYNC, DEFAULT_TOGETHER_SMART_RESYNC)
    // v6 — 13. Discord
    /** Whether Discord Rich Presence is enabled by default. */
    val defaultDiscordRpcEnabled: Boolean
        get() = booleanFlag(KEY_DISCORD_RPC_ENABLED, DEFAULT_DISCORD_RPC_ENABLED)
    /** Default Discord presence status for users who have not picked one. */
    val defaultDiscordPresenceStatus: String
        get() = try {
            val value = remoteConfig?.getString(KEY_DISCORD_PRESENCE_STATUS)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("online", "idle", "dnd", "streaming")) value else DEFAULT_DISCORD_PRESENCE_STATUS
        } catch (t: Throwable) {
            DEFAULT_DISCORD_PRESENCE_STATUS
        }
    /** Default platform shown in the Discord activity. */
    val defaultDiscordActivityPlatform: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_ACTIVITY_PLATFORM)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_ACTIVITY_PLATFORM
        } catch (t: Throwable) {
            DEFAULT_DISCORD_ACTIVITY_PLATFORM
        }
    /** Default name shown in the Discord activity. */
    val defaultDiscordActivityName: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_ACTIVITY_NAME)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_ACTIVITY_NAME
        } catch (t: Throwable) {
            DEFAULT_DISCORD_ACTIVITY_NAME
        }
    /** Default details line shown in the Discord activity. */
    val defaultDiscordActivityDetails: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_ACTIVITY_DETAILS)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_ACTIVITY_DETAILS
        } catch (t: Throwable) {
            DEFAULT_DISCORD_ACTIVITY_DETAILS
        }
    /** Default state line shown in the Discord activity. */
    val defaultDiscordActivityState: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_ACTIVITY_STATE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_ACTIVITY_STATE
        } catch (t: Throwable) {
            DEFAULT_DISCORD_ACTIVITY_STATE
        }
    /** Whether Discord presence shows while paused by default. */
    val defaultDiscordShowWhenPaused: Boolean
        get() = booleanFlag(KEY_DISCORD_SHOW_WHEN_PAUSED, DEFAULT_DISCORD_SHOW_WHEN_PAUSED)
    /** Default Discord activity type for users who have not picked one. */
    val defaultDiscordActivityType: String
        get() = try {
            val value = remoteConfig?.getString(KEY_DISCORD_ACTIVITY_TYPE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("LISTENING", "PLAYING", "STREAMING", "WATCHING")) value else DEFAULT_DISCORD_ACTIVITY_TYPE
        } catch (t: Throwable) {
            DEFAULT_DISCORD_ACTIVITY_TYPE
        }
    /** Default large image shown in the Discord activity. */
    val defaultDiscordLargeImageType: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_LARGE_IMAGE_TYPE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_LARGE_IMAGE_TYPE
        } catch (t: Throwable) {
            DEFAULT_DISCORD_LARGE_IMAGE_TYPE
        }
    /** Default small image shown in the Discord activity. */
    val defaultDiscordSmallImageType: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_SMALL_IMAGE_TYPE)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_SMALL_IMAGE_TYPE
        } catch (t: Throwable) {
            DEFAULT_DISCORD_SMALL_IMAGE_TYPE
        }
    /** Default custom URL for the Discord large image; empty means none. */
    val defaultDiscordLargeImageCustomUrl: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_LARGE_IMAGE_CUSTOM_URL)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_LARGE_IMAGE_CUSTOM_URL
        } catch (t: Throwable) {
            DEFAULT_DISCORD_LARGE_IMAGE_CUSTOM_URL
        }
    /** Default custom URL for the Discord small image; empty means none. */
    val defaultDiscordSmallImageCustomUrl: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_SMALL_IMAGE_CUSTOM_URL)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_SMALL_IMAGE_CUSTOM_URL
        } catch (t: Throwable) {
            DEFAULT_DISCORD_SMALL_IMAGE_CUSTOM_URL
        }
    /** Whether the first Discord activity button shows by default. */
    val defaultDiscordButton1Enabled: Boolean
        get() = booleanFlag(KEY_DISCORD_BUTTON1_ENABLED, DEFAULT_DISCORD_BUTTON1_ENABLED)
    /** Whether the second Discord activity button shows by default. */
    val defaultDiscordButton2Enabled: Boolean
        get() = booleanFlag(KEY_DISCORD_BUTTON2_ENABLED, DEFAULT_DISCORD_BUTTON2_ENABLED)
    /** Default label of the first Discord activity button. */
    val defaultDiscordButton1Label: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_BUTTON1_LABEL)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_BUTTON1_LABEL
        } catch (t: Throwable) {
            DEFAULT_DISCORD_BUTTON1_LABEL
        }
    /** Default label of the second Discord activity button. */
    val defaultDiscordButton2Label: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_BUTTON2_LABEL)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_BUTTON2_LABEL
        } catch (t: Throwable) {
            DEFAULT_DISCORD_BUTTON2_LABEL
        }
    /** Default link source of the first Discord activity button. */
    val defaultDiscordButton1UrlSource: String
        get() = try {
            val value = remoteConfig?.getString(KEY_DISCORD_BUTTON1_URL_SOURCE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("songurl", "artisturl", "albumurl", "custom")) value else DEFAULT_DISCORD_BUTTON1_URL_SOURCE
        } catch (t: Throwable) {
            DEFAULT_DISCORD_BUTTON1_URL_SOURCE
        }
    /** Default link source of the second Discord activity button. */
    val defaultDiscordButton2UrlSource: String
        get() = try {
            val value = remoteConfig?.getString(KEY_DISCORD_BUTTON2_URL_SOURCE)?.takeIf { it.isNotBlank() }
            if (value != null && value in setOf("songurl", "artisturl", "albumurl", "custom")) value else DEFAULT_DISCORD_BUTTON2_URL_SOURCE
        } catch (t: Throwable) {
            DEFAULT_DISCORD_BUTTON2_URL_SOURCE
        }
    /** Default custom URL of the first Discord activity button; empty means none. */
    val defaultDiscordButton1CustomUrl: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_BUTTON1_CUSTOM_URL)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_BUTTON1_CUSTOM_URL
        } catch (t: Throwable) {
            DEFAULT_DISCORD_BUTTON1_CUSTOM_URL
        }
    /** Default custom URL of the second Discord activity button. */
    val defaultDiscordButton2CustomUrl: String
        get() = try {
            remoteConfig?.getString(KEY_DISCORD_BUTTON2_CUSTOM_URL)?.takeIf { it.isNotBlank() }
                ?: DEFAULT_DISCORD_BUTTON2_CUSTOM_URL
        } catch (t: Throwable) {
            DEFAULT_DISCORD_BUTTON2_CUSTOM_URL
        }
    // v6 — 14. Last.fm
    /** Whether Last.fm scrobbling is enabled by default. */
    val defaultLastFmScrobbling: Boolean
        get() = booleanFlag(KEY_LASTFM_SCROBBLING, DEFAULT_LASTFM_SCROBBLING)
    /** Whether Last.fm now-playing updates are sent by default. */
    val defaultLastFmNowPlaying: Boolean
        get() = booleanFlag(KEY_LASTFM_NOW_PLAYING, DEFAULT_LASTFM_NOW_PLAYING)
    /** Whether likes are sent to Last.fm by default. */
    val defaultLastFmSendLikes: Boolean
        get() = booleanFlag(KEY_LASTFM_SEND_LIKES, DEFAULT_LASTFM_SEND_LIKES)
    /** Minimum song duration in seconds for a scrobble. */
    val defaultScrobbleMinDuration: Int
        get() = try {
            remoteConfig?.getString(KEY_SCROBBLE_MIN_DURATION)?.toIntOrNull() ?: DEFAULT_SCROBBLE_MIN_DURATION
        } catch (t: Throwable) {
            DEFAULT_SCROBBLE_MIN_DURATION
        }
    /** Fraction of the song that must play before scrobbling, from 0 to 1. */
    val defaultScrobbleDelayPercent: Float
        get() = try {
            remoteConfig?.getString(KEY_SCROBBLE_DELAY_PERCENT)?.toFloatOrNull() ?: DEFAULT_SCROBBLE_DELAY_PERCENT
        } catch (t: Throwable) {
            DEFAULT_SCROBBLE_DELAY_PERCENT
        }
    /** Delay in seconds after playback starts before scrobbling. */
    val defaultScrobbleDelaySeconds: Int
        get() = try {
            remoteConfig?.getString(KEY_SCROBBLE_DELAY_SECONDS)?.toIntOrNull() ?: DEFAULT_SCROBBLE_DELAY_SECONDS
        } catch (t: Throwable) {
            DEFAULT_SCROBBLE_DELAY_SECONDS
        }
}
