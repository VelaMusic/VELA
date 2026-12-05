

package com.vela.app.ui.player

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.view.WindowManager
import android.widget.Toast
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.produceState
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import coil3.size.Size as CoilSize
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.common.Player.STATE_ENDED
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.vela.app.LocalDatabase
import com.vela.app.LocalListenTogetherManager
import com.vela.app.LocalPlayerConnection
import com.vela.app.R
import com.vela.app.constants.AudioQuality
import com.vela.app.constants.AudioQualityKey
import com.vela.app.constants.BackdropBlurAmountKey
import com.vela.app.constants.DisableBlurKey
import com.vela.app.constants.CropAlbumArtKey
import com.vela.app.constants.DarkModeKey
import com.vela.app.constants.HidePlayerThumbnailKey
import com.vela.app.constants.HideStatusBarOnFullscreenKey
import com.vela.app.constants.EnableLyricsThumbnailPlayPauseKey
import com.vela.app.constants.KeepScreenOn
import com.vela.app.constants.ShowSeekButtonsKey
import com.vela.app.playback.seekButtonTarget
import com.vela.app.constants.PlayerBackgroundStyle
import com.vela.app.constants.PlayerBackgroundStyleKey
import com.vela.app.constants.PlayerButtonsStyle
import com.vela.app.constants.PlayerButtonsStyleKey
import com.vela.app.constants.PlayerStyle
import com.vela.app.constants.PlayerStyleKey
import com.vela.app.constants.PlayerHorizontalPadding
import com.vela.app.constants.QueuePeekHeight
import com.vela.app.constants.SliderStyle
import com.vela.app.constants.SliderStyleKey
import com.vela.app.constants.SquigglySliderKey
import com.vela.app.constants.MusicFlowEnabledKey
import com.vela.app.constants.SwipeLyricsKey
import com.vela.app.constants.ThumbnailCornerRadius
import com.vela.app.constants.UseNewPlayerDesignKey
import com.vela.app.db.entities.FormatEntity
import com.vela.app.db.entities.LyricsEntity
import com.vela.app.extensions.SwipeGesture
import com.vela.app.extensions.togglePlayPause
import com.vela.app.extensions.toggleRepeatMode
import com.vela.app.listentogether.RoomRole
import com.vela.app.models.MediaMetadata
import com.vela.app.vela.getConnectedBluetoothDeviceName
import com.vela.app.vela.isBuds
import com.vela.app.vela.isSpeaker
import com.vela.app.vela.AudioDeviceBottomSheet
import com.vela.app.ui.component.BottomSheet
import com.vela.app.ui.component.BottomSheetState
import com.vela.app.ui.component.CastButton
import com.vela.app.ui.component.LocalBottomSheetPageState
import com.vela.app.ui.component.LocalMenuState
import com.vela.app.ui.component.Lyrics
import com.vela.app.ui.component.PlayerSliderTrack
import com.vela.app.ui.component.ResizableIconButton
import com.vela.app.ui.component.SquigglySlider
import com.vela.app.ui.component.WavySlider
import com.vela.app.ui.component.rememberBottomSheetState
import com.vela.app.ui.menu.OldPlayerMenu
import com.vela.app.ui.menu.PlayerMenu
import com.vela.app.ui.component.VolumeSlider
import com.vela.app.ui.screens.settings.DarkMode
import com.vela.app.ui.theme.PlayerColorExtractor
import com.vela.app.ui.theme.PlayerSliderColors
import com.vela.app.ui.utils.ShowMediaInfo
import com.vela.app.ui.utils.ShowOffsetDialog
import com.vela.app.utils.makeTimeString
import com.vela.app.utils.isLocalMediaId
import com.vela.app.utils.rememberEnumPreference
import com.vela.app.utils.rememberPreference
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.media3.common.MediaItem
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.vela.app.applecanvas.AppleMusicCanvasProvider
import com.vela.app.canvas.CanvasArtwork
import com.vela.app.canvas.TidalCanvasProvider
import com.vela.app.spotify.Spotify
import com.vela.app.constants.CanvasThumbnailAnimationKey
import com.vela.app.extensions.metadata
import com.vela.app.ui.player.CanvasArtworkPlaybackCache
import com.vela.app.ui.player.normalizeCanvasArtistName
import com.vela.app.ui.player.normalizeCanvasSongTitle
import com.vela.app.velacanvas.velaCanvasProvider
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Outline
import com.vela.app.extensions.toEnum

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BottomSheetPlayer(
    state: BottomSheetState,
    navController: NavController,
    modifier: Modifier = Modifier,
    pureBlack: Boolean,
) {
    val context = LocalContext.current
    val database = LocalDatabase.current
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val menuState = LocalMenuState.current
    val bottomSheetPageState = LocalBottomSheetPageState.current
    val playerConnection = LocalPlayerConnection.current ?: return

    val (useNewPlayerDesign, onUseNewPlayerDesignChange) = rememberPreference(
        UseNewPlayerDesignKey,
        defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultNewPlayerDesign
    )
    val playerStyle by rememberEnumPreference(
        PlayerStyleKey,
        defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultPlayerStyle.toEnum(defaultValue = PlayerStyle.V4)
    )
    val (musicFlowEnabled) =
        rememberPreference(MusicFlowEnabledKey, defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultSwipeFlowEnabled)
    val showCodecOnPlayer by rememberPreference(com.vela.app.constants.ShowCodecOnPlayerKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultShowCodecOnPlayer)
    val hidePlayerSlider by rememberPreference(com.vela.app.constants.HidePlayerSliderKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultHidePlayerSlider)
    val (hidePlayerThumbnail, onHidePlayerThumbnailChange) = rememberPreference(HidePlayerThumbnailKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultHidePlayerThumbnail)
    val showSeekButtons by rememberPreference(ShowSeekButtonsKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultShowSeekButtons)
    val cropAlbumArt by rememberPreference(CropAlbumArtKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultCropAlbumArt)
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
    val isLocalMedia = mediaMetadata?.id?.isLocalMediaId() == true

    val playerBackgroundPref by rememberEnumPreference(
        key = PlayerBackgroundStyleKey,
        defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultPlayerBackgroundStyle.toEnum(defaultValue = PlayerBackgroundStyle.GLOW_ANIMATED)
    )
    // NomaTune rule: Immersive Extended / Material Extended use a fixed
    // (theme) background — the stored background style does not apply.
    // Apple Music Inspired (useNewPlayerDesign = false) opts out of the
    // immersive overrides, so the stored background applies again.
    val playerBackground =
        if ((playerStyle == PlayerStyle.V8 || playerStyle == PlayerStyle.V9) && useNewPlayerDesign) PlayerBackgroundStyle.DEFAULT
        else playerBackgroundPref
    // The style whose layout the player renders. Apple Music Inspired is
    // the old player design, not a V-style layout: with it on, every style
    // falls back to the shared content, whose transport, title actions and
    // background already follow useNewPlayerDesign. Without this, the
    // V7/V8/V9 layouts ignore the switch entirely and the player looks
    // unchanged.
    val contentStyle = if (useNewPlayerDesign) playerStyle else PlayerStyle.V4
    val playerButtonsStyle by rememberEnumPreference(
        key = PlayerButtonsStyleKey,
        defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultPlayerButtonsStyle.toEnum(defaultValue = PlayerButtonsStyle.DEFAULT)
    )

    val isSystemInDarkTheme = isSystemInDarkTheme()
    val darkTheme by rememberEnumPreference(DarkModeKey, defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultThemeMode.toEnum(defaultValue = DarkMode.AUTO))
    val useDarkTheme = remember(darkTheme, isSystemInDarkTheme) {
        if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
    }

    val dataSaverEnabled by rememberPreference(key = com.vela.app.constants.DataSaverEnabledKey, defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDataSaver)
    // Keep in sync with Thumbnail.kt and AppearanceSettings — default is disabled
    val enableCanvasPref by rememberPreference(CanvasThumbnailAnimationKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultCanvasAnimation)
    val enableCanvas = if (dataSaverEnabled) false else enableCanvasPref
    val disableBlur by rememberPreference(DisableBlurKey, false)
    val backdropBlurAmount by rememberPreference(BackdropBlurAmountKey, defaultValue = 60)
    // NomaTune's V7 backdrop needs a vertical canvas (requireVertical = true).
    val requireVerticalCanvas = playerStyle == PlayerStyle.V7

    val shouldUseDarkButtonColors = remember(playerBackground, useDarkTheme) {
        when (playerBackground) {
            PlayerBackgroundStyle.BLUR, PlayerBackgroundStyle.GRADIENT, PlayerBackgroundStyle.GLOW_ANIMATED, PlayerBackgroundStyle.APPLE_MUSIC, PlayerBackgroundStyle.LIVE_MESH, PlayerBackgroundStyle.LIQUID_GLASS -> true
            PlayerBackgroundStyle.DEFAULT -> useDarkTheme
        }
    }
    val isPlaying by playerConnection.isPlaying.collectAsState()
    val isCrossfading by playerConnection.isCrossfading.collectAsState()
    val isAutomixing by playerConnection.isAutomixing.collectAsState()
    val automixDebug by playerConnection.automixDebugInfo.collectAsState()
    val automixDebugOverlayEnabled by rememberPreference(com.vela.app.constants.AutomixDebugOverlayKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultAutomixDebugOverlay)

    var currentAudioFormat by remember { mutableStateOf<androidx.media3.common.Format?>(null) }
    DisposableEffect(playerConnection, isCrossfading) {
        val playerToListen = playerConnection.player
        val listener = object : Player.Listener {
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                val audioTrack = tracks.groups.firstOrNull { it.type == C.TRACK_TYPE_AUDIO }
                currentAudioFormat = audioTrack?.getTrackFormat(0)
            }
        }
        playerToListen.addListener(listener)
        currentAudioFormat = playerToListen.currentTracks.groups.firstOrNull { it.type == C.TRACK_TYPE_AUDIO }?.getTrackFormat(0)
        onDispose {
            playerToListen.removeListener(listener)
        }
    }
    val swipeLyrics by rememberPreference(SwipeLyricsKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultSwipeLyricsChangeSong)
    val enableLyricsThumbnailPlayPause by rememberPreference(EnableLyricsThumbnailPlayPauseKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultShowPlayPauseOnThumbnail)
    val isKeepScreenOn by rememberPreference(KeepScreenOn, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultKeepScreenOn)
    val keepScreenOn = isPlaying && isKeepScreenOn

    DisposableEffect(playerBackground, playerStyle, state.isExpanded, useDarkTheme, keepScreenOn, mediaMetadata?.id) {
        val window = (context as? android.app.Activity)?.window
        if (window != null && state.isExpanded) {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            
            val isLocal = mediaMetadata?.id?.isLocalMediaId() == true
            if (isLocal || playerStyle == PlayerStyle.V7 || playerStyle == PlayerStyle.V8 || playerBackground in listOf(PlayerBackgroundStyle.BLUR, PlayerBackgroundStyle.GRADIENT, PlayerBackgroundStyle.GLOW_ANIMATED, PlayerBackgroundStyle.APPLE_MUSIC, PlayerBackgroundStyle.LIVE_MESH)) {
                insetsController.isAppearanceLightStatusBars = false
            } else {
                insetsController.isAppearanceLightStatusBars = !useDarkTheme
            }

            if (keepScreenOn && state.isExpanded)
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        
        onDispose {
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.isAppearanceLightStatusBars = !useDarkTheme
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }
    val onBackgroundColor = when (playerBackground) {
        PlayerBackgroundStyle.DEFAULT -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val useBlackBackground =
        remember(isSystemInDarkTheme, darkTheme, pureBlack) {
            val useDarkTheme =
                if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
            useDarkTheme && pureBlack
        }

    val playbackState by playerConnection.playbackState.collectAsState()
    val currentFormatEntity by database.format(mediaMetadata?.id).collectAsState(initial = null)
    val queueTitle by playerConnection.queueTitle.collectAsState()
    val liveCurrentFormatEntity = remember(currentAudioFormat, mediaMetadata?.id) {
        currentAudioFormat?.let { format ->
            FormatEntity(
                id = mediaMetadata?.id ?: "",
                itag = 0,
                mimeType = format.sampleMimeType ?: "",
                codecs = format.codecs ?: "",
                bitrate = format.bitrate,
                sampleRate = format.sampleRate,
                contentLength = 0L,
                loudnessDb = null,
                playbackUrl = null,
            )
        }
    }
    val v7CurrentFormatEntity = liveCurrentFormatEntity ?: currentFormatEntity
    val currentSong by playerConnection.currentSong.collectAsState(initial = null)
    val automix by playerConnection.service.automixItems.collectAsState()
    val repeatMode by playerConnection.repeatMode.collectAsState()
    val currentSongLiked = currentSong?.song?.liked == true
    val canSkipPrevious by playerConnection.canSkipPrevious.collectAsState()
    val canSkipNext by playerConnection.canSkipNext.collectAsState()
    val isMuted by playerConnection.isMuted.collectAsState()
    val playerVolume by playerConnection.service.playerVolume.collectAsState()

    val (audioQuality) = rememberEnumPreference(
        AudioQualityKey,
        defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultAudioQuality.toEnum(defaultValue = AudioQuality.OPUS)
    )
    val sliderStyle by rememberEnumPreference(SliderStyleKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultPlayerSliderStyle.toEnum(defaultValue = SliderStyle.SLIM))
    val squigglySlider by rememberPreference(SquigglySliderKey, defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultSquigglySlider)
    
    
    val listenTogetherManager = LocalListenTogetherManager.current
    val isListenTogetherGuest by listenTogetherManager?.guestPlaybackRestricted?.collectAsState(initial = false) ?: remember { mutableStateOf(false) }
    
    
    val castHandler = remember(playerConnection) {
        try {
            playerConnection.service.castConnectionHandler
        } catch (e: Exception) {
            null
        }
    }
    val isCasting by castHandler?.isCasting?.collectAsState() ?: remember { mutableStateOf(false) }
    val castDeviceName by castHandler?.castDeviceName?.collectAsState() ?: remember { mutableStateOf(null) }
    val castPosition by castHandler?.castPosition?.collectAsState() ?: remember { mutableLongStateOf(0L) }
    val castDuration by castHandler?.castDuration?.collectAsState() ?: remember { mutableLongStateOf(0L) }
    val castIsPlaying by castHandler?.castIsPlaying?.collectAsState() ?: remember { mutableStateOf(false) }
    val castVolume by castHandler?.castVolume?.collectAsState() ?: remember { mutableFloatStateOf(1f) }
    
    
    val effectiveIsPlaying = if (isCasting) castIsPlaying else isPlaying


    
    
    val positionState = remember { mutableLongStateOf(0L) }
    val durationState = remember { mutableLongStateOf(0L) }
    
    
    var position by positionState
    var duration by durationState
    
    val effectivePosition by remember {
        derivedStateOf {
            if (isCasting) {
                castPosition
            } else {
                position
            }
        }
    }
    
    var sliderPosition by remember {
        mutableStateOf<Long?>(null)
    }

    // NomaTune: the play/pause spinner also shows while scrubbing.
    val isLoading = playbackState == Player.STATE_BUFFERING || sliderPosition != null

    val automixDebugOverlay: @Composable () -> Unit = {
        if (automixDebugOverlayEnabled) {
            automixDebug?.let { dbg ->
                val mono = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                )
                Column(
                    modifier = Modifier
                        .padding(horizontal = PlayerHorizontalPadding, vertical = 4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(6.dp)
                ) {
                    Text("AUTOMIX  ${dbg.status}", style = mono, color = Color.White)
                    Text(
                        "out: ${dbg.outBpm?.let { "%.1f bpm".format(it) } ?: "—"}" +
                            (dbg.outConfidence?.let { "  conf %.2f".format(it) } ?: "") +
                            (dbg.outMixOutMs?.takeIf { it > 0 }?.let { "  mixOut ${makeTimeString(it)}" } ?: ""),
                        style = mono, color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        "in:  ${dbg.inBpm?.let { "%.1f bpm".format(it) } ?: "—"}" +
                            (dbg.inConfidence?.let { "  conf %.2f".format(it) } ?: "") +
                            (dbg.inMixInMs?.takeIf { it > 0 }?.let { "  mixIn ${makeTimeString(it)}" } ?: ""),
                        style = mono, color = Color.White.copy(alpha = 0.85f)
                    )
                    if (dbg.triggerTimeMs != null) {
                        val remainingS = ((dbg.triggerTimeMs - (sliderPosition ?: effectivePosition)) / 1000).coerceAtLeast(0)
                        Text(
                            "mix @ ${makeTimeString(dbg.triggerTimeMs)} (in ${remainingS}s)" +
                                (dbg.incomingStartMs?.let { "  from ${makeTimeString(it)}" } ?: "") +
                                (dbg.tempoRatio?.let { "  ×%.3f".format(it) } ?: ""),
                            style = mono, color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }

    var lastManualSeekTime by remember { mutableLongStateOf(0L) }

    // Shared play/pause handler for the player styles: guests mute instead
    // of playing, casting goes through the cast handler.
    val onPlayPauseClick: () -> Unit = {
        if (isListenTogetherGuest) {
            playerConnection.toggleMute()
        } else if (isCasting) {
            if (castIsPlaying) castHandler?.pause() else castHandler?.play()
        } else if (playbackState == STATE_ENDED) {
            playerConnection.player.seekTo(0, 0)
            playerConnection.player.playWhenReady = true
        } else {
            playerConnection.togglePlayPause()
        }
    }

    // Shared seek handlers for the immersive styles' progress sliders
    // (same guest/cast rules as Vela's own slider).
    val onSliderValueChange: (Long) -> Unit = {
        if (!isListenTogetherGuest) {
            sliderPosition = it
        }
    }
    val onSliderValueChangeFinished: () -> Unit = {
        if (!isListenTogetherGuest) {
            sliderPosition?.let {
                if (isCasting) {
                    castHandler?.seekTo(it)
                    lastManualSeekTime = System.currentTimeMillis()
                } else {
                    playerConnection.player.seekTo(it)
                }
                position = it
            }
            sliderPosition = null
        }
    }
    
    var gradientColors by remember {
        mutableStateOf<List<Color>>(emptyList())
    }
    val gradientColorsCache = remember { mutableMapOf<String, List<Color>>() }

    // An automix pick is only a last resort to keep playback going when nothing follows. It must not
    // be appended while the queue of a song that just started is still loading: a one-item queue
    // takes the pick right after the current song, and it then sits in front of the whole radio that
    // arrives a moment later (an unrelated track every time a searched song was skipped).
    LaunchedEffect(canSkipNext, automix.firstOrNull()?.mediaId) {
        if (canSkipNext || automix.isEmpty()) return@LaunchedEffect
        // Let a queue that just started deliver its first page before treating the queue as empty.
        delay(AUTOMIX_APPEND_GRACE_MS)
        if (playerConnection.player.hasNextMediaItem()) return@LaunchedEffect
        playerConnection.service.addToQueueAutomix(automix[0], 0)
    }

    val bluetoothDeviceName by produceState<String?>(initialValue = getConnectedBluetoothDeviceName(context)) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                value = getConnectedBluetoothDeviceName(context)
            }
        }

        val callback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            object : android.media.AudioDeviceCallback() {
                override fun onAudioDevicesAdded(addedDevices: Array<out android.media.AudioDeviceInfo>?) {
                    value = getConnectedBluetoothDeviceName(context)
                }
                override fun onAudioDevicesRemoved(removedDevices: Array<out android.media.AudioDeviceInfo>?) {
                    value = getConnectedBluetoothDeviceName(context)
                }
            }
        } else null

        val filter = IntentFilter().apply {
            addAction(AudioManager.ACTION_HEADSET_PLUG)
            addAction("android.bluetooth.adapter.action.STATE_CHANGED")
            addAction("android.bluetooth.device.action.ACL_CONNECTED")
            addAction("android.bluetooth.device.action.ACL_DISCONNECTED")
            addAction("android.media.AUDIO_BECOMING_NOISY")
        }
        
        context.registerReceiver(receiver, filter)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && callback != null) {
            audioManager.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
        }
        
        awaitDispose {
            context.unregisterReceiver(receiver)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && callback != null) {
                audioManager.unregisterAudioDeviceCallback(callback)
            }
        }
    }

    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxSystemVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat() }
    val systemVolume by produceState(initialValue = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxSystemVolume) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == "android.media.VOLUME_CHANGED_ACTION") {
                    value = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxSystemVolume
                }
            }
        }
        val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        context.registerReceiver(receiver, filter)
        awaitDispose {
            context.unregisterReceiver(receiver)
        }
    }

    val defaultGradientColors = listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant)
    val fallbackColor = MaterialTheme.colorScheme.surface.toArgb()

    LaunchedEffect(mediaMetadata?.id, playerBackground) {
        if (playerBackground == PlayerBackgroundStyle.GRADIENT || playerBackground == PlayerBackgroundStyle.GLOW_ANIMATED) {
            val currentMetadata = mediaMetadata
            if (currentMetadata != null && currentMetadata.thumbnailUrl != null) {
                val cachedColors = gradientColorsCache[currentMetadata.id]
                if (cachedColors != null) {
                    gradientColors = cachedColors
                    return@LaunchedEffect
                }
                withContext(Dispatchers.IO) {
                    val request = ImageRequest.Builder(context)
                        .data(currentMetadata.thumbnailUrl)
                        .size(100, 100)
                        .allowHardware(false)
                        .memoryCacheKey("gradient_${currentMetadata.id}")
                        .build()

                    val result = runCatching { context.imageLoader.execute(request) }.getOrNull()
                    if (result != null) {
                        val bitmap = result.image?.toBitmap()
                        if (bitmap != null) {
                            val palette = withContext(Dispatchers.Default) {
                                Palette.from(bitmap)
                                    .maximumColorCount(8)
                                    .resizeBitmapArea(100 * 100)
                                    .generate()
                            }
                            val extractedColors = if (playerBackground == PlayerBackgroundStyle.GLOW_ANIMATED) {
                                listOfNotNull(
                                    palette.getVibrantColor(fallbackColor).let { Color(it) },
                                    palette.getLightVibrantColor(fallbackColor).let { Color(it) },
                                    palette.getDarkVibrantColor(fallbackColor).let { Color(it) },
                                    palette.getMutedColor(fallbackColor).let { Color(it) },
                                    palette.getLightMutedColor(fallbackColor).let { Color(it) },
                                    palette.getDarkMutedColor(fallbackColor).let { Color(it) }
                                ).distinct()
                            } else {
                                PlayerColorExtractor.extractGradientColors(
                                    palette = palette,
                                    fallbackColor = fallbackColor
                                )
                            }
                            gradientColorsCache[currentMetadata.id] = extractedColors
                            withContext(Dispatchers.Main) { gradientColors = extractedColors }
                        }
                    }
                }
            }
        } else {
            gradientColors = emptyList()
        }
    }

    val TextBackgroundColor by animateColorAsState(
        targetValue = when {
            isLocalMedia || playerStyle == PlayerStyle.V7 || playerStyle == PlayerStyle.V8 -> Color.White
            playerBackground == PlayerBackgroundStyle.DEFAULT -> MaterialTheme.colorScheme.onBackground
            else -> Color.White
        },
        label = "TextBackgroundColor"
    )

    val icBackgroundColor by animateColorAsState(
        targetValue = when {
            isLocalMedia || playerStyle == PlayerStyle.V7 || playerStyle == PlayerStyle.V8 -> Color.Black
            playerBackground == PlayerBackgroundStyle.DEFAULT -> MaterialTheme.colorScheme.surface
            else -> Color.Black
        },
        label = "icBackgroundColor"
    )

    var canvasArtwork by remember(mediaMetadata?.id) { mutableStateOf<CanvasArtwork?>(null) }
    var canvasFetchInFlight by remember(mediaMetadata?.id) { mutableStateOf(false) }

    LaunchedEffect(mediaMetadata?.id, playerBackground, playerStyle, enableCanvas) {
        // Canvas art is also needed by the Immersive / Immersive Extended /
        // Material Extended player backdrops, not just APPLE_MUSIC.
        val canvasStyle = playerStyle == PlayerStyle.V7 || playerStyle == PlayerStyle.V8 || playerStyle == PlayerStyle.V9
        if ((playerBackground != PlayerBackgroundStyle.APPLE_MUSIC && !canvasStyle) || !enableCanvas) {
            canvasArtwork = null
            return@LaunchedEffect
        }
        val item = mediaMetadata ?: return@LaunchedEffect
        
        
        CanvasArtworkPlaybackCache.get(item.id)?.let { cached ->
            if (cached.hasUsableAnimation(requireVerticalCanvas)) {
                canvasArtwork = cached
                return@LaunchedEffect
            }
        }

        if (canvasFetchInFlight) return@LaunchedEffect
        canvasFetchInFlight = true
        
        withContext(Dispatchers.IO) {
            val storefront = Locale.getDefault().country.lowercase(Locale.ROOT).takeIf { it.length == 2 } ?: "us"
            val requestedTitle = item.title
            val requestedArtist = item.artists.joinToString { it.name }
            val requestedAlbum = item.album?.title ?: ""
            
            val s = normalizeCanvasSongTitle(requestedTitle)
            val a = normalizeCanvasArtistName(requestedArtist)
            
            val fetched =
                linkedSetOf(
                    s to a,
                    requestedTitle to a,
                    s to requestedArtist,
                    requestedTitle to requestedArtist,
                )
                    .filter { (song, artist) -> song.isNotBlank() && artist.isNotBlank() }
                    .firstNotNullOfOrNull { (song, artist) ->
                        if (requestedAlbum.isNotBlank()) {
                            AppleMusicCanvasProvider.getByAlbumArtist(
                                album = requestedAlbum,
                                artist = artist,
                                storefront = storefront,
                            )
                                ?.takeIf { it.hasUsableAnimation(requireVerticalCanvas) }
                                ?.let { return@firstNotNullOfOrNull it }
                        }

                        if (!requireVerticalCanvas) {
                            Spotify.getCanvasForSong(title = song, artist = artist)?.let { spotifyUrl ->
                                return@firstNotNullOfOrNull CanvasArtwork(
                                    name = song,
                                    artist = artist,
                                    animated = spotifyUrl,
                                )
                            }
                        }

                        velaCanvasProvider.getBySongArtist(song, artist)
                            ?.takeIf { it.hasUsableAnimation(requireVerticalCanvas) }
                            ?: AppleMusicCanvasProvider.getBySongArtist(song, artist, requestedAlbum, storefront)
                                ?.takeIf { it.hasUsableAnimation(requireVerticalCanvas) }
                            ?: TidalCanvasProvider.getBySongArtist(song, artist, requestedAlbum)
                                ?.takeIf { it.hasUsableAnimation(requireVerticalCanvas) }
                    }

            val validated = fetched?.let { artwork ->
                if (artwork.isYouTubeSnippet) return@let artwork
                val localArtists = splitAndNormalizeArtists(requestedArtist)
                val returnedArtists = splitAndNormalizeArtists(artwork.artist ?: "")
                val artistMatches = localArtists.isNotEmpty() && returnedArtists.isNotEmpty() &&
                    (localArtists.any { local -> returnedArtists.any { it.equals(local, ignoreCase = true) } })

                if (artistMatches) artwork else null
            }

            withContext(Dispatchers.Main) {
                canvasArtwork = validated
                if (validated != null) {
                    CanvasArtworkPlaybackCache.put(item.id, validated)
                }
                canvasFetchInFlight = false
            }
        }
    }

    // NomaTune rule: Immersive / Immersive Extended always use white
    // buttons on black, whatever the button-color setting is.
    val (textButtonColor, iconButtonColor) = if (playerStyle == PlayerStyle.V7 || playerStyle == PlayerStyle.V8) {
        Pair(Color.White, Color.Black)
    } else when {
        isLocalMedia ||
        playerBackground == PlayerBackgroundStyle.BLUR || 
        playerBackground == PlayerBackgroundStyle.GRADIENT ||
        playerBackground == PlayerBackgroundStyle.GLOW_ANIMATED ||
        playerBackground == PlayerBackgroundStyle.APPLE_MUSIC ||
        playerBackground == PlayerBackgroundStyle.LIVE_MESH || playerBackground == PlayerBackgroundStyle.LIQUID_GLASS -> {
            when (playerButtonsStyle) {
                PlayerButtonsStyle.DEFAULT -> Pair(Color.White, Color.Black)
                PlayerButtonsStyle.PRIMARY -> Pair(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.onPrimary
                )
                PlayerButtonsStyle.TERTIARY -> Pair(
                    MaterialTheme.colorScheme.tertiary,
                    MaterialTheme.colorScheme.onTertiary
                )
            }
        }
        else -> {
            when (playerButtonsStyle) {
                PlayerButtonsStyle.DEFAULT ->
                    if (useDarkTheme) Pair(Color.White, Color.Black)
                    else Pair(Color.Black, Color.White)
                PlayerButtonsStyle.PRIMARY -> Pair(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.onPrimary
                )
                PlayerButtonsStyle.TERTIARY -> Pair(
                    MaterialTheme.colorScheme.tertiary,
                    MaterialTheme.colorScheme.onTertiary
                )
            }
        }
    }

    val sleepTimerEnabled =
        remember(
            playerConnection.service.sleepTimer.triggerTime,
            playerConnection.service.sleepTimer.pauseWhenSongEnd
        ) {
            playerConnection.service.sleepTimer.isActive
        }

    var sleepTimerTimeLeft by remember {
        mutableLongStateOf(0L)
    }

    LaunchedEffect(sleepTimerEnabled) {
        if (sleepTimerEnabled) {
            while (isActive) {
                sleepTimerTimeLeft =
                    if (playerConnection.service.sleepTimer.pauseWhenSongEnd) {
                        playerConnection.player.duration - playerConnection.player.currentPosition
                    } else {
                        playerConnection.service.sleepTimer.triggerTime - System.currentTimeMillis()
                    }
                delay(1000L)
            }
        }
    }

    var showSleepTimerDialog by remember {
        mutableStateOf(false)
    }

    var sleepTimerValue by remember {
        mutableFloatStateOf(30f)
    }
    if (showSleepTimerDialog) {
        AlertDialog(
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = { showSleepTimerDialog = false },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.bedtime),
                    contentDescription = null
                )
            },
            title = { Text(stringResource(R.string.sleep_timer)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSleepTimerDialog = false
                        playerConnection.service.sleepTimer.start(sleepTimerValue.roundToInt())
                    },
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSleepTimerDialog = false },
                ) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.minute,
                            sleepTimerValue.roundToInt(),
                            sleepTimerValue.roundToInt()
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                    )

                    Slider(
                        value = sleepTimerValue,
                        onValueChange = { sleepTimerValue = it },
                        valueRange = 5f..120f,
                        steps = (120 - 5) / 5 - 1,
                    )

                    OutlinedIconButton(
                        onClick = {
                            showSleepTimerDialog = false
                            playerConnection.service.sleepTimer.start(-1)
                        },
                    ) {
                        Text(stringResource(R.string.end_of_song))
                    }
                }
            },
        )
    }

    var showChoosePlaylistDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showInlineLyrics by rememberSaveable {
        mutableStateOf(false)
    }

    var isFullScreen by rememberSaveable {
        mutableStateOf(false)
    }

    val hideStatusBarOnFullscreen by rememberPreference(HideStatusBarOnFullscreenKey, defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultHideStatusBarFullscreen)

    DisposableEffect(isFullScreen, hideStatusBarOnFullscreen) {
        val window = (context as? android.app.Activity)?.window
        if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            if (isFullScreen && hideStatusBarOnFullscreen) {
                insetsController.hide(WindowInsetsCompat.Type.statusBars())
                insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                insetsController.show(WindowInsetsCompat.Type.statusBars())
            }
        }
        
        onDispose {
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.show(WindowInsetsCompat.Type.statusBars())
            }
        }
    }

    
    
    
    LaunchedEffect(isPlaying, isCasting) {
        if (!isCasting && isPlaying) {
            while (isActive) {
                delay(100) 
                if (sliderPosition == null) { 
                    position = playerConnection.player.currentPosition
                    duration = playerConnection.player.duration
                }
            }
        }
    }
    
    
    LaunchedEffect(playbackState, mediaMetadata?.id) {
        if (!isCasting) {
            position = playerConnection.player.currentPosition
            duration = playerConnection.player.duration
        }
    }
    
    
    
    LaunchedEffect(isCasting, castPosition, castDuration) {
        if (isCasting && sliderPosition == null) {
            val timeSinceManualSeek = System.currentTimeMillis() - lastManualSeekTime
            if (timeSinceManualSeek > 1500) {
                
                position = castPosition
                if (castDuration > 0) duration = castDuration
            }
        }
    }

    // Dynamic queue peek height, as in the reference player: V9's 72dp
    // pill (+ 42dp sleep chip when the timer runs, + 24dp codec row)
    // and the codec row on other styles do not fit the fixed 64dp peek.
    val dynamicQueuePeekHeight =
        if (playerStyle == PlayerStyle.V9) {
            88.dp +
                (if (showCodecOnPlayer) 24.dp else 0.dp) +
                (if (sleepTimerEnabled) 42.dp else 0.dp)
        } else if (showCodecOnPlayer) {
            88.dp
        } else {
            QueuePeekHeight
        }

    val dismissedBound =
        dynamicQueuePeekHeight +
            WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

    val queueSheetState = rememberBottomSheetState(
        dismissedBound = dismissedBound,
        expandedBound = state.expandedBound,
        collapsedBound = dismissedBound + 1.dp,
        initialAnchor = 1
    )

    val openQueue: () -> Unit = { queueSheetState.expandSoft() }
    val onPlayerVolumeChange: (Float) -> Unit = { fraction ->
        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            (fraction * maxSystemVolume).roundToInt(),
            0
        )
    }

    val bottomSheetBackgroundColor = when {
        playerStyle == PlayerStyle.V7 || playerStyle == PlayerStyle.V8 -> Color.Black
        isLocalMedia -> Color.Black
        playerBackground in listOf(PlayerBackgroundStyle.BLUR, PlayerBackgroundStyle.GRADIENT, PlayerBackgroundStyle.GLOW_ANIMATED, PlayerBackgroundStyle.APPLE_MUSIC) ->
            MaterialTheme.colorScheme.surfaceContainer
        playerBackground == PlayerBackgroundStyle.LIVE_MESH || playerBackground == PlayerBackgroundStyle.LIQUID_GLASS -> Color.Black
        else ->
            if (useBlackBackground) Color.Black
            else MaterialTheme.colorScheme.surfaceContainer
    }

    // Deferred state read: during the bottom-sheet drag, `state.progress` changes every
    // frame. Reading it into a local val (`val backgroundAlpha = ...`) forces a
    // recomposition of this whole content per frame; a lambda read inside
    // graphicsLayer defers it to the render phase and removes the layout jank.
    val backgroundAlphaProvider = remember(state) { { state.progress.coerceIn(0f, 1f) } }
    val showCanvas by remember(state) { derivedStateOf { backgroundAlphaProvider() > 0.01f } }

    BottomSheet(
        state = state,
        modifier = modifier,
        background = {
            val backgroundThumbnailUrl = mediaMetadata?.thumbnailUrl ?: playerConnection.player.currentMediaItem?.mediaMetadata?.artworkUri?.toString()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bottomSheetBackgroundColor)
            ) {
                // Immersive backdrops are painted inside the V7/V8 orientation
                // branches (NomaTune), not behind the whole sheet — so the
                // background slot renders nothing extra for them here.
                if ((playerStyle == PlayerStyle.V7 || playerStyle == PlayerStyle.V8) && useNewPlayerDesign) {
                    // Backdrop lives in the orientation branch below.
                } else when (playerBackground) {
                    PlayerBackgroundStyle.BLUR -> {
                        AnimatedContent(
                            targetState = backgroundThumbnailUrl,
                            transitionSpec = {
                                fadeIn(tween(800)).togetherWith(fadeOut(tween(800)))
                            },
                            label = "blurBackground"
                        ) { thumbnailUrl ->
                            if (thumbnailUrl != null) {
                                Box(modifier = Modifier.graphicsLayer { alpha = backgroundAlphaProvider() }) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(thumbnailUrl)
                                            .size(100, 100)
                                            .allowHardware(false)
                                            .build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .blur(if (useDarkTheme) 150.dp else 100.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.3f))
                                    )
                                }
                            }
                        }
                    }
                    PlayerBackgroundStyle.GRADIENT -> {
                        AnimatedContent(
                            targetState = gradientColors,
                            transitionSpec = {
                                fadeIn(tween(800)).togetherWith(fadeOut(tween(800)))
                            },
                            label = "gradientBackground"
                        ) { colors ->
                            if (colors.isNotEmpty()) {
                                val gradientColorStops = if (colors.size >= 3) {
                                    arrayOf(
                                        0.0f to colors[0],
                                        0.5f to colors[1],
                                        1.0f to colors[2]
                                    )
                                } else {
                                    arrayOf(
                                        0.0f to colors[0],
                                        0.6f to colors[0].copy(alpha = 0.7f),
                                        1.0f to Color.Black
                                    )
                                }
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = backgroundAlphaProvider() }
                                        .background(Brush.verticalGradient(colorStops = gradientColorStops))
                                        .background(Color.Black.copy(alpha = 0.2f))
                                )
                            }
                        }
                    }
                    PlayerBackgroundStyle.GLOW_ANIMATED -> {
                        AnimatedContent(
                            targetState = gradientColors,
                            transitionSpec = {
                                fadeIn(tween(1200)) togetherWith fadeOut(tween(1200))
                            },
                            label = "GlowAnimatedContent"
                        ) { colors ->
                            if (colors.isNotEmpty()) {
                                val infiniteTransition =
                                    rememberInfiniteTransition(label = "GlowAnimation")

                                val progress by infiniteTransition.animateFloat(
                                    initialValue = 0f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(20000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart
                                    ),
                                    label = "glowProgress"
                                )

                                fun rotatedColorAt(index: Int): Color {
                                    val size = colors.size
                                    val idx = index.toFloat() + progress * size
                                    val a = kotlin.math.floor(idx).toInt() % size
                                    val b = (a + 1) % size
                                    val frac = idx - kotlin.math.floor(idx)
                                    return androidx.compose.ui.graphics.lerp(
                                        colors.getOrElse(a) { Color.DarkGray },
                                        colors.getOrElse(b) { Color.DarkGray },
                                        frac
                                    )
                                }

                                fun oscillate(
                                    min: Float,
                                    max: Float,
                                    phase: Float,
                                    speed: Float = 1f
                                ): Float {
                                    val v = kotlin.math.sin(
                                        2f * kotlin.math.PI.toFloat() * (progress * speed + phase)
                                    )
                                    return min + (max - min) * ((v + 1f) * 0.5f)
                                }

                                val color1 = rotatedColorAt(0)
                                val color2 = rotatedColorAt(1)
                                val color3 = rotatedColorAt(2)
                                val color4 = rotatedColorAt(3)
                                val color5 = rotatedColorAt(4)
                                val color6 = rotatedColorAt(5)

                                val o1x = oscillate(0.0f, 1.0f, 0.00f, 1.0f)
                                val o1y = oscillate(0.0f, 0.5f, 0.07f, 1.0f)
                                val r1 = oscillate(0.8f, 1.6f, 0.12f, 1.0f)

                                val o2x = oscillate(1.0f, 0.0f, 0.2f, 1.0f)
                                val o2y = oscillate(0.5f, 1.0f, 0.25f, 1.0f)
                                val r2 = oscillate(0.7f, 1.5f, 0.18f, 1.0f)

                                val o3x = oscillate(0.2f, 0.8f, 0.33f, 1.0f)
                                val o3y = oscillate(0.8f, 0.2f, 0.36f, 1.0f)
                                val r3 = oscillate(0.6f, 1.4f, 0.29f, 1.0f)

                                val o4x = oscillate(0.3f, 0.7f, 0.44f, 1.0f)
                                val o4y = oscillate(0.2f, 0.8f, 0.41f, 1.0f)
                                val r4 = oscillate(0.9f, 1.7f, 0.47f, 1.0f)

                                val o5x = oscillate(0.4f, 0.6f, 0.55f, 1.0f)
                                val o5y = oscillate(0.0f, 1.0f, 0.51f, 1.0f)
                                val r5 = oscillate(0.7f, 1.5f, 0.58f, 1.0f)

                                val o6x = oscillate(0.0f, 1.0f, 0.66f, 1.0f)
                                val o6y = oscillate(0.5f, 0.7f, 0.62f, 1.0f)
                                val r6 = oscillate(0.8f, 1.8f, 0.69f, 1.0f)

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = backgroundAlphaProvider() }
                                        .drawWithCache {
                                            val width = size.width
                                            val height = size.height
                                            val baseColor = Color(0xFF050505)

                                            val brush1 = Brush.radialGradient(
                                                colors = listOf(
                                                    color1.copy(alpha = 0.85f),
                                                    color1.copy(alpha = 0.5f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(width * o1x, height * o1y),
                                                radius = width * r1
                                            )
                                            val brush2 = Brush.radialGradient(
                                                colors = listOf(
                                                    color2.copy(alpha = 0.8f),
                                                    color2.copy(alpha = 0.45f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(width * o2x, height * o2y),
                                                radius = width * r2
                                            )
                                            val brush3 = Brush.radialGradient(
                                                colors = listOf(
                                                    color3.copy(alpha = 0.75f),
                                                    color3.copy(alpha = 0.4f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(width * o3x, height * o3y),
                                                radius = width * r3
                                            )
                                            val brush4 = Brush.radialGradient(
                                                colors = listOf(
                                                    color4.copy(alpha = 0.7f),
                                                    color4.copy(alpha = 0.35f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(width * o4x, height * o4y),
                                                radius = width * r4
                                            )
                                            val brush5 = Brush.radialGradient(
                                                colors = listOf(
                                                    color5.copy(alpha = 0.65f),
                                                    color5.copy(alpha = 0.3f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(width * o5x, height * o5y),
                                                radius = width * r5
                                            )
                                            val brush6 = Brush.radialGradient(
                                                colors = listOf(
                                                    color6.copy(alpha = 0.6f),
                                                    color6.copy(alpha = 0.25f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(width * o6x, height * o6y),
                                                radius = width * r6
                                            )

                                            onDrawBehind {
                                                drawRect(color = baseColor)
                                                drawRect(brush = brush1)
                                                drawRect(brush = brush2)
                                                drawRect(brush = brush3)
                                                drawRect(brush = brush4)
                                                drawRect(brush = brush5)
                                                drawRect(brush = brush6)
                                            }
                                        }
                                )
                            }
                        }
                    }
                    PlayerBackgroundStyle.APPLE_MUSIC -> {
                        AnimatedContent(
                            targetState = backgroundThumbnailUrl,
                            transitionSpec = {
                                fadeIn(tween(1200)).togetherWith(fadeOut(tween(1200)))
                            },
                            label = "appleMusicBackground"
                        ) { thumbnailUrl ->
                            if (thumbnailUrl != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = backgroundAlphaProvider() }
                                ) {
                                    
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(thumbnailUrl)
                                            .size(128, 128) 
                                            .allowHardware(false)
                                            .build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .blur(150.dp)
                                    )

                                    
                                    
                                    val clearArtworkAlpha by animateFloatAsState(
                                        targetValue = if (showInlineLyrics) 0f else 1f,
                                        animationSpec = tween(500),
                                        label = "clearArtworkAlpha"
                                    )
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(0.65f) 
                                            .alpha(clearArtworkAlpha)
                                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                                            .drawWithContent {
                                                drawContent()
                                                
                                                drawRect(
                                                    brush = Brush.verticalGradient(
                                                        colorStops = arrayOf(
                                                            0.00f to Color.Black,
                                                            0.70f to Color.Black,
                                                            0.88f to Color.Black.copy(alpha = 0.4f),
                                                            1.00f to Color.Transparent,
                                                        )
                                                    ),
                                                    blendMode = BlendMode.DstIn
                                                )
                                            }
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(thumbnailUrl)
                                                .size(CoilSize.ORIGINAL)
                                                .build(),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )

                                        if (enableCanvas && canvasArtwork != null && showCanvas) {
                                            CanvasArtworkPlayer(
                                                primaryUrl = canvasArtwork?.animated,
                                                fallbackUrl = canvasArtwork?.videoUrl,
                                                isPlaying = isPlaying,
                                                clipStartMs = canvasArtwork?.clipStartMs,
                                                clipEndMs = canvasArtwork?.clipEndMs,
                                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Black.copy(alpha = 0.05f),
                                                        Color.Black.copy(alpha = 0.4f)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                        }
                    }
                    PlayerBackgroundStyle.LIVE_MESH, PlayerBackgroundStyle.LIQUID_GLASS -> {
                        val infiniteTransition = rememberInfiniteTransition(label = "liveMeshRotation")
                        
                        val anchorRotation by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = -360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(80000, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "anchorRotation"
                        )
                        
                        val fastRotation by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(40000, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "fastRotation"
                        )
                        
                        val slowRotation by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(60000, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "slowRotation"
                        )

                        AnimatedContent(
                            targetState = backgroundThumbnailUrl,
                            transitionSpec = {
                                fadeIn(tween(1500)).togetherWith(fadeOut(tween(1500)))
                            },
                            label = "liveMeshBackground"
                        ) { thumbnailUrl ->
                            if (thumbnailUrl != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            alpha = backgroundAlphaProvider()

                                            scaleX = 1.7f
                                            scaleY = 1.7f
                                        }
                                ) {
                                    val matrix = remember { 
                                        val m = ColorMatrix()
                                        m.setToSaturation(1.8f) 
                                        m
                                    }
                                    val colorFilter = ColorFilter.colorMatrix(matrix)

                                    
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(thumbnailUrl)
                                            .size(128, 128) 
                                            .allowHardware(false)
                                            .build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        colorFilter = colorFilter,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .blur(100.dp)
                                            .graphicsLayer { rotationZ = anchorRotation }
                                    )

                                    
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(thumbnailUrl)
                                            .size(128, 128) 
                                            .allowHardware(false)
                                            .build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        colorFilter = colorFilter,
                                        alignment = Alignment.TopStart,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .blur(120.dp)
                                            .graphicsLayer { 
                                                rotationZ = fastRotation
                                                alpha = 0.6f
                                            }
                                    )

                                    
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(thumbnailUrl)
                                            .size(128, 128) 
                                            .allowHardware(false)
                                            .build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        colorFilter = colorFilter,
                                        alignment = Alignment.BottomEnd,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .blur(120.dp)
                                            .graphicsLayer { 
                                                rotationZ = slowRotation
                                                alpha = 0.5f
                                            }
                                    )
                                    
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.2f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Transparent,
                                                        Color.Black.copy(alpha = 0.25f)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                        }
                    }
                    PlayerBackgroundStyle.DEFAULT -> {
                        
                    }
                }
            }
        },
        onDismiss = {
            playerConnection.service.clearAutomix()
            playerConnection.player.stop()
            playerConnection.player.clearMediaItems()
        },
        collapsedContent = {
            MiniPlayer(
                positionState = positionState,
                durationState = durationState,
                onClick = { state.expandSoft() }
            )
        },
    ) {
        val controlsContent: @Composable ColumnScope.(MediaMetadata) -> Unit = { mediaMetadata ->
            val playPauseRoundness by animateDpAsState(
                targetValue = if (isPlaying) 24.dp else 36.dp,
                animationSpec = tween(durationMillis = 90, easing = LinearEasing),
                label = "playPauseRoundness",
            )

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PlayerHorizontalPadding),
            ) {
                AnimatedContent(
                    targetState = showInlineLyrics,
                    label = "ThumbnailAnimation"
                ) { showLyrics ->
                    if (showLyrics) {
                        Row {
                            if (hidePlayerThumbnail) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(ThumbnailCornerRadius))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_vela_symbol),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(32.dp),
                                        tint = textButtonColor.copy(alpha = 0.7f)
                                    )
                                }
                            } else {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(ThumbnailCornerRadius))
                                        .clickable(enabled = isFullScreen && enableLyricsThumbnailPlayPause) {
                                            playerConnection.togglePlayPause()
                                        }
                                ) {
                                    AsyncImage(
                                        model = mediaMetadata.thumbnailUrl,
                                        contentDescription = null,
                                        contentScale = if (cropAlbumArt) ContentScale.Crop else ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    if (isFullScreen && enableLyricsThumbnailPlayPause) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = if (isPlaying) 0f else 0.4f))
                                        )

                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = !isPlaying,
                                            enter = fadeIn(),
                                            exit = fadeOut()
                                        ) {
                                            Icon(
                                                painter = painterResource(
                                                    if (playbackState == Player.STATE_ENDED) R.drawable.replay
                                                    else R.drawable.play
                                                ),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                    } else {
                        Spacer(modifier = Modifier.width(0.dp))
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .SwipeGesture(
                            enabled = isFullScreen && swipeLyrics,
                            onSwipeRight = { playerConnection.seekToPrevious() },
                            onSwipeLeft = { playerConnection.seekToNext() }
                        )
                ) {
                    if (musicFlowEnabled && !useNewPlayerDesign) {
                        Surface(
                            onClick = {
                                // Collapse first, then navigate — the same order
                                // the bottom-nav tab uses. Navigating first
                                // tears the sheet down in the same frame the
                                // collapse animation starts, so a tap can
                                // leave the player gone with the flow screen
                                // still on its black first frame.
                                if (state.isExpanded) state.collapseSoft()
                                navController.navigate("music_flow") { launchSingleTop = true }
                            },
                            shape = CircleShape,
                            color = TextBackgroundColor.copy(alpha = 0.12f),
                            contentColor = TextBackgroundColor,
                            border = BorderStroke(1.dp, TextBackgroundColor.copy(alpha = 0.2f)),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.swipe_vertical),
                                    contentDescription = null,
                                    tint = TextBackgroundColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.music_flow),
                                    style =
                                    MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        letterSpacing = 0.2.sp
                                    ),
                                    color = TextBackgroundColor
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = mediaMetadata.title,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "",
                    ) { title ->
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = TextBackgroundColor,
                            modifier =
                            Modifier
                                .basicMarquee()
                                .combinedClickable(
                                    enabled = true,
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() },
                                    onClick = {
                                        mediaMetadata.album?.let { album ->
                                            state.snapTo(state.collapsedBound)
                                            navController.navigate("album/${album.id}")
                                        }
                                    },
                                    onLongClick = {
                                        val clip = ClipData.newPlainText(context.getString(R.string.copied_title), title)
                                        clipboardManager.setPrimaryClip(clip)
                                        Toast
                                            .makeText(context, context.getString(R.string.copied_title), Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                )
                            ,
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    if (isCasting && castDeviceName != null && !useNewPlayerDesign) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.cast_connected),
                                contentDescription = null,
                                tint = TextBackgroundColor.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Casting to $castDeviceName",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextBackgroundColor.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {

                        if (mediaMetadata.artists.any { it.name.isNotBlank() }) {
                            val annotatedString = buildAnnotatedString {
                                mediaMetadata.artists.forEachIndexed { index, artist ->
                                    val tag = "artist_${artist.id.orEmpty()}"
                                    pushStringAnnotation(tag = tag, annotation = artist.id.orEmpty())
                                    withStyle(SpanStyle(color = TextBackgroundColor, fontSize = 16.sp)) {
                                        append(artist.name)
                                    }
                                    pop()
                                    if (index != mediaMetadata.artists.lastIndex) append(", ")
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .basicMarquee()
                                    .padding(end = 12.dp)
                            ) {
                                var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
                                var clickOffset by remember { mutableStateOf<Offset?>(null) }
                                Text(
                                    text = annotatedString,
                                    style = MaterialTheme.typography.titleMedium.copy(color = TextBackgroundColor),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    onTextLayout = { layoutResult = it },
                                    modifier = Modifier
                                        .pointerInput(Unit) {
                                            awaitPointerEventScope {
                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val tapPosition = event.changes.firstOrNull()?.position
                                                    if (tapPosition != null) {
                                                        clickOffset = tapPosition
                                                    }
                                                }
                                            }
                                        }
                                        .combinedClickable(
                                            enabled = true,
                                            indication = null,
                                            interactionSource = remember { MutableInteractionSource() },
                                            onClick = {
                                                val tapPosition = clickOffset
                                                val layout = layoutResult
                                                if (tapPosition != null && layout != null) {
                                                    val offset = layout.getOffsetForPosition(tapPosition)
                                                    annotatedString
                                                        .getStringAnnotations(offset, offset)
                                                        .firstOrNull()
                                                        ?.let { ann ->
                                                            val artistId = ann.item
                                                            if (artistId.isNotBlank()) {
                                                                navController.navigate("artist/$artistId")
                                                                state.collapseSoft()
                                                            }
                                                        }
                                                }
                                            },
                                            onLongClick = {
                                                val clip =
                                                    ClipData.newPlainText(
                                                        context.getString(R.string.copied_artist),
                                                        annotatedString
                                                    )
                                                clipboardManager.setPrimaryClip(clip)
                                                Toast
                                                    .makeText(
                                                        context,
                                                        context.getString(R.string.copied_artist),
                                                        Toast.LENGTH_SHORT
                                                    )
                                                    .show()
                                            }
                                        )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                if (useNewPlayerDesign) {
                    // Title actions per player style, ported from
                    // NomaTune's PlayerTopActions (same sizes, shapes and
                    // container colors). Share uses Vela's velamusic.in link;
                    // download is NOT a title action here — it lives in the
                    // player menu. In lyrics mode the two slots keep Vela's
                    // fullscreen / lyrics-menu buttons (lyrics out of scope).
                    val isLiked = currentSong?.song?.liked == true
                    val shareClick: () -> Unit = {
                        val intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "https://velamusic.in/watch?v=${mediaMetadata.id}"
                            )
                        }
                        context.startActivity(Intent.createChooser(intent, null))
                    }
                    val menuClick: () -> Unit = {
                        menuState.show {
                            PlayerMenu(
                                mediaMetadata = mediaMetadata,
                                navController = navController,
                                playerBottomSheetState = state,
                                sleepTimerEnabled = sleepTimerEnabled,
                                onSleepTimerClick = {
                                    if (playerConnection.service.sleepTimer.isActive) {
                                        playerConnection.service.sleepTimer.clear()
                                    } else {
                                        showSleepTimerDialog = true
                                    }
                                },
                                onShowDetailsDialog = {
                                    mediaMetadata.id.let {
                                        bottomSheetPageState.show {
                                            ShowMediaInfo(it)
                                        }
                                    }
                                },
                                onDismiss = menuState::dismiss,
                            )
                        }
                    }
                    if (playerStyle == PlayerStyle.V7 || playerStyle == PlayerStyle.V8 || playerStyle == PlayerStyle.V9) {
                        // NomaTune renders no title actions for V7/V8/V9.
                    } else {
                    val actionStyle = when (playerStyle) {
                        PlayerStyle.V1 -> PlayerActionStyle(
                            size = 40.dp, iconSize = 24.dp,
                            containerColor = textButtonColor, contentColor = iconButtonColor,
                            firstShape = RoundedCornerShape(24.dp),
                            secondShape = RoundedCornerShape(24.dp),
                        )
                        PlayerStyle.V2 -> PlayerActionStyle(
                            size = 42.dp, iconSize = 24.dp,
                            containerColor = textButtonColor, contentColor = iconButtonColor,
                            firstShape = RoundedCornerShape(
                                topStart = 50.dp, bottomStart = 50.dp,
                                topEnd = 10.dp, bottomEnd = 10.dp
                            ),
                            secondShape = RoundedCornerShape(
                                topStart = 10.dp, bottomStart = 10.dp,
                                topEnd = 50.dp, bottomEnd = 50.dp
                            ),
                        )
                        PlayerStyle.V3 -> PlayerActionStyle(
                            size = 36.dp, iconSize = 20.dp,
                            containerColor = Color.Transparent,
                            contentColor = TextBackgroundColor.copy(alpha = 0.7f),
                            firstShape = RoundedCornerShape(12.dp),
                            secondShape = RoundedCornerShape(12.dp),
                        )
                        PlayerStyle.V4 -> PlayerActionStyle(
                            size = 44.dp, iconSize = 22.dp,
                            containerColor = TextBackgroundColor.copy(alpha = 0.12f),
                            contentColor = TextBackgroundColor,
                            firstShape = RoundedCornerShape(14.dp),
                            secondShape = RoundedCornerShape(14.dp),
                        )
                        PlayerStyle.V6 -> PlayerActionStyle(
                            size = 42.dp, iconSize = 20.dp,
                            containerColor = TextBackgroundColor.copy(alpha = 0.12f),
                            contentColor = TextBackgroundColor,
                            firstShape = RoundedCornerShape(
                                topStart = 50.dp, bottomStart = 50.dp,
                                topEnd = 6.dp, bottomEnd = 6.dp
                            ),
                            secondShape = RoundedCornerShape(50),
                        )
                        else -> PlayerActionStyle(
                            size = 44.dp, iconSize = 22.dp,
                            containerColor = TextBackgroundColor.copy(alpha = 0.12f),
                            contentColor = TextBackgroundColor,
                            firstShape = RoundedCornerShape(14.dp),
                            secondShape = RoundedCornerShape(14.dp),
                        )
                    }
                    val actionButtonSize = actionStyle.size
                    val actionButtonIconSize = actionStyle.iconSize
                    val actionContainerColor = actionStyle.containerColor
                    val actionContentColor = actionStyle.contentColor
                    val shareShape = actionStyle.firstShape
                    val favShape = actionStyle.secondShape
                    val actionSpacing = when (playerStyle) {
                        PlayerStyle.V1 -> 12.dp
                        PlayerStyle.V2 -> 12.dp
                        PlayerStyle.V3 -> 6.dp
                        PlayerStyle.V4 -> 10.dp
                        PlayerStyle.V6 -> 8.dp
                        else -> 12.dp
                    }
                    // Liked-state styling, per NomaTune: V3 error 0.9 tint,
                    // V4 error container 0.25 + error tint, V6 error
                    // container 0.18 + error tint; V2 always iconButtonColor.
                    val favContainerColor = when (playerStyle) {
                        PlayerStyle.V4 -> if (isLiked) MaterialTheme.colorScheme.error.copy(alpha = 0.25f) else actionContainerColor
                        PlayerStyle.V6 -> if (isLiked) MaterialTheme.colorScheme.error.copy(alpha = 0.18f) else actionContainerColor
                        else -> actionContainerColor
                    }
                    val favContentColor = when (playerStyle) {
                        PlayerStyle.V3 -> if (isLiked) MaterialTheme.colorScheme.error.copy(alpha = 0.9f) else actionContentColor
                        PlayerStyle.V4, PlayerStyle.V6 -> if (isLiked) MaterialTheme.colorScheme.error else actionContentColor
                        else -> actionContentColor
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(actionSpacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedContent(targetState = showInlineLyrics, label = "ShareButton") { showLyrics ->
                            if (showLyrics) {
                                FilledIconButton(
                                    onClick = { isFullScreen = !isFullScreen },
                                    shape = shareShape,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = actionContainerColor,
                                        contentColor = actionContentColor,
                                    ),
                                    modifier = Modifier.size(actionButtonSize),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.fullscreen),
                                        contentDescription = null,
                                        modifier = Modifier.size(actionButtonIconSize)
                                    )
                                }
                            } else {
                                FilledIconButton(
                                    onClick = shareClick,
                                    shape = shareShape,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = actionContainerColor,
                                        contentColor = actionContentColor,
                                    ),
                                    modifier = Modifier.size(actionButtonSize),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.share),
                                        contentDescription = null,
                                        modifier = Modifier.size(actionButtonIconSize)
                                    )
                                }
                            }
                        }

                        AnimatedContent(targetState = showInlineLyrics, label = "LikeButton") { showLyrics ->
                            if (showLyrics) {
                                val currentLyrics by playerConnection.currentLyrics.collectAsState(initial = null)
                                FilledIconButton(
                                    onClick = {
                                        menuState.show {
                                            com.vela.app.ui.menu.LyricsMenu(
                                                lyricsProvider = { currentLyrics },
                                                songProvider = { currentSong?.song },
                                                mediaMetadataProvider = { mediaMetadata },
                                                onDismiss = menuState::dismiss,
                                                onShowOffsetDialog = {
                                                    bottomSheetPageState.show {
                                                        ShowOffsetDialog(
                                                            songProvider = { currentSong?.song }
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    },
                                    shape = favShape,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = actionContainerColor,
                                        contentColor = actionContentColor,
                                    ),
                                    modifier = Modifier.size(actionButtonSize),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.more_horiz),
                                        contentDescription = null,
                                        modifier = Modifier.size(actionButtonIconSize)
                                    )
                                }
                            } else if (playerStyle == PlayerStyle.V1) {
                                // V1 has no like button here (it lives in the
                                // transport); the second button is the menu.
                                FilledIconButton(
                                    onClick = menuClick,
                                    shape = favShape,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = actionContainerColor,
                                        contentColor = actionContentColor,
                                    ),
                                    modifier = Modifier.size(actionButtonSize),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.more_horiz),
                                        contentDescription = null,
                                        modifier = Modifier.size(actionButtonIconSize)
                                    )
                                }
                            } else {
                                // Plain favourite drawable, as in NomaTune —
                                // not the burst-animated heart.
                                FilledIconButton(
                                    onClick = playerConnection::toggleLike,
                                    shape = favShape,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = favContainerColor,
                                        contentColor = favContentColor,
                                    ),
                                    modifier = Modifier.size(actionButtonSize),
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            if (isLiked) R.drawable.favorite
                                            else R.drawable.favorite_border
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(actionButtonIconSize)
                                    )
                                }
                            }
                        }

                        // Third button (menu) for V4/V6. In lyrics mode the
                        // second slot already shows the lyrics menu, so this
                        // renders only in normal playback.
                        if ((playerStyle == PlayerStyle.V4 || playerStyle == PlayerStyle.V6) && !showInlineLyrics) {
                            FilledIconButton(
                                onClick = menuClick,
                                shape = if (playerStyle == PlayerStyle.V6) RoundedCornerShape(
                                    topStart = 6.dp, bottomStart = 6.dp,
                                    topEnd = 50.dp, bottomEnd = 50.dp
                                ) else favShape,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = actionContainerColor,
                                    contentColor = actionContentColor,
                                ),
                                modifier = Modifier.size(actionButtonSize),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_horiz),
                                    contentDescription = null,
                                    modifier = Modifier.size(actionButtonIconSize)
                                )
                            }
                        }
                    }
                    }

                } else {
                    AnimatedContent(targetState = showInlineLyrics, label = "DownloadButton") { showLyrics ->
                        if (showLyrics) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(textButtonColor.copy(alpha = 0.2f))
                                    .clickable { isFullScreen = !isFullScreen },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.fullscreen),
                                    contentDescription = null,
                                    tint = textButtonColor,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(24.dp),
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(textButtonColor.copy(alpha = 0.2f))
                                    .clickable {
                                        menuState.show {
                                            OldPlayerMenu(
                                                mediaMetadata = mediaMetadata,
                                                navController = navController,
                                                playerBottomSheetState = state,
                                                onShowDetailsDialog = {
                                                    mediaMetadata.id.let {
                                                        bottomSheetPageState.show {
                                                           ShowMediaInfo(it)
                                                        }
                                                    }
                                                },
                                                onDismiss = menuState::dismiss
                                            )
                                        }
                                    },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_vert),
                                    contentDescription = null,
                                    tint = textButtonColor,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(24.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.size(12.dp))

                    AnimatedContent(targetState = showInlineLyrics, label = "LikeButton") { showLyrics ->
                        if (showLyrics) {
                            val currentLyrics by playerConnection.currentLyrics.collectAsState(initial = null)
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(textButtonColor.copy(alpha = 0.2f))
                                    .clickable {
                                        menuState.show {
                                            com.vela.app.ui.menu.LyricsMenu(
                                                lyricsProvider = { currentLyrics },
                                                songProvider = { currentSong?.song },
                                                mediaMetadataProvider = { mediaMetadata },
                                                onDismiss = menuState::dismiss,
                                                onShowOffsetDialog = {
                                                    bottomSheetPageState.show {
                                                        ShowOffsetDialog(
                                                            songProvider = { currentSong?.song }
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_horiz),
                                    contentDescription = null,
                                    tint = textButtonColor,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(24.dp),
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(textButtonColor.copy(alpha = 0.2f))
                                    .clickable(onClick = playerConnection::toggleLike),
                            ) {
                                Icon(
                                    painter = painterResource(
                                        if (currentSong?.song?.liked == true)
                                            R.drawable.favorite
                                        else R.drawable.favorite_border
                                    ),
                                    contentDescription = null,
                                    tint = textButtonColor,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(24.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (useNewPlayerDesign) 12.dp else 20.dp))

            when (sliderStyle) {
                SliderStyle.DEFAULT -> {
                    Slider(
                        value = (sliderPosition ?: effectivePosition).toFloat(),
                        valueRange = 0f..(if (duration == C.TIME_UNSET) 0f else duration.toFloat()),
                        onValueChange = {
                            if (!isListenTogetherGuest) {
                                sliderPosition = it.toLong()
                            }
                        },
                        onValueChangeFinished = {
                            if (!isListenTogetherGuest) {
                                sliderPosition?.let {
                                    if (isCasting) {
                                        castHandler?.seekTo(it)
                                        lastManualSeekTime = System.currentTimeMillis()
                                    } else {
                                        playerConnection.player.seekTo(it)
                                    }
                                    position = it
                                }
                                sliderPosition = null
                            }
                        },
                        enabled = !isListenTogetherGuest,
                        colors = PlayerSliderColors.getSliderColors(
                            activeColor = if (useNewPlayerDesign) textButtonColor else textButtonColor.copy(alpha = 0.7f),
                            playerBackground = playerBackground,
                            useDarkTheme = useDarkTheme
                        ),
                        modifier = Modifier.padding(horizontal = PlayerHorizontalPadding),
                    )
                }

                SliderStyle.WAVY -> {
                    if (squigglySlider) {
                        SquigglySlider(
                            value = (sliderPosition ?: effectivePosition).toFloat(),
                            valueRange = 0f..(if (duration == C.TIME_UNSET) 0f else duration.toFloat()),
                            onValueChange = {
                                sliderPosition = it.toLong()
                            },
                            onValueChangeFinished = {
                                sliderPosition?.let {
                                    if (isCasting) {
                                        castHandler?.seekTo(it)
                                        lastManualSeekTime = System.currentTimeMillis()
                                    } else {
                                        playerConnection.player.seekTo(it)
                                    }
                                    position = it
                                }
                                sliderPosition = null
                            },
                            modifier = Modifier.padding(horizontal = PlayerHorizontalPadding),
                            colors = PlayerSliderColors.getSliderColors(
                                activeColor = if (useNewPlayerDesign) textButtonColor else textButtonColor.copy(alpha = 0.7f),
                                playerBackground = playerBackground,
                                useDarkTheme = useDarkTheme
                            ),
                            isPlaying = effectiveIsPlaying,
                        )
                    } else {
                        WavySlider(
                            value = (sliderPosition ?: effectivePosition).toFloat(),
                            valueRange = 0f..(if (duration == C.TIME_UNSET) 0f else duration.toFloat()),
                            onValueChange = {
                                sliderPosition = it.toLong()
                            },
                            onValueChangeFinished = {
                                sliderPosition?.let {
                                    if (isCasting) {
                                        castHandler?.seekTo(it)
                                        lastManualSeekTime = System.currentTimeMillis()
                                    } else {
                                        playerConnection.player.seekTo(it)
                                    }
                                    position = it
                                }
                                sliderPosition = null
                            },
                            colors = PlayerSliderColors.getSliderColors(
                                activeColor = if (useNewPlayerDesign) textButtonColor else textButtonColor.copy(alpha = 0.7f),
                                playerBackground = playerBackground,
                                useDarkTheme = useDarkTheme
                            ),
                            modifier = Modifier.padding(horizontal = PlayerHorizontalPadding),
                            isPlaying = effectiveIsPlaying
                        )
                    }
                }

                SliderStyle.SLIM -> {
                    val trackInteractionSource = remember { MutableInteractionSource() }
                    val isTrackDragged by trackInteractionSource.collectIsDraggedAsState()
                    val isTrackPressed by trackInteractionSource.collectIsPressedAsState()
                    val isTrackActive = (isTrackDragged || isTrackPressed) && !useNewPlayerDesign

                    val trackHeight by animateDpAsState(
                        targetValue = if (isTrackActive) 16.dp else 10.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "trackHeight"
                    )

                    Slider(
                        value = (sliderPosition ?: effectivePosition).toFloat(),
                        valueRange = 0f..(if (duration == C.TIME_UNSET) 0f else duration.toFloat()),
                        onValueChange = {
                            if (!isListenTogetherGuest) {
                                sliderPosition = it.toLong()
                            }
                        },
                        onValueChangeFinished = {
                            if (!isListenTogetherGuest) {
                                sliderPosition?.let {
                                    if (isCasting) {
                                        castHandler?.seekTo(it)
                                        lastManualSeekTime = System.currentTimeMillis()
                                    } else {
                                        playerConnection.player.seekTo(it)
                                    }
                                    position = it
                                }
                                sliderPosition = null
                            }
                        },
                        enabled = !isListenTogetherGuest,
                        interactionSource = trackInteractionSource,
                        thumb = { Spacer(modifier = Modifier.size(0.dp)) },
                        track = { sliderState ->
                            PlayerSliderTrack(
                                sliderState = sliderState,
                                trackHeight = trackHeight,
                                colors = PlayerSliderColors.getSliderColors(
                                    activeColor = if (useNewPlayerDesign) textButtonColor else textButtonColor.copy(alpha = 0.7f),
                                    playerBackground = playerBackground,
                                    useDarkTheme = useDarkTheme
                                )
                            )
                        },
                        modifier = Modifier.padding(horizontal = PlayerHorizontalPadding)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PlayerHorizontalPadding + 4.dp),
            ) {
                Text(
                    text = makeTimeString(sliderPosition ?: effectivePosition),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextBackgroundColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    val formatText = remember(currentAudioFormat, currentFormatEntity) {
                        val localAudioFormat = currentAudioFormat
                        val localFormatEntity = currentFormatEntity
                        val codecStr = localAudioFormat?.sampleMimeType?.substringAfter("audio/")?.uppercase() ?: localFormatEntity?.codecs?.uppercase() ?: ""
                        // The saved format of a lossless song can be one of a past YouTube play: a song
                        // preloaded from the addon starts without saving its own. FLAC never runs at
                        // a YouTube bitrate, so that figure is not shown.
                        val entityCodecs = localFormatEntity?.codecs?.lowercase() ?: ""
                        val losslessWithStaleEntity = (codecStr == "FLAC" || codecStr == "ALAC") &&
                            !(entityCodecs.contains("flac") || entityCodecs.contains("alac"))
                        var bitrateStr = ""
                        if (!losslessWithStaleEntity && localFormatEntity?.bitrate != null && localFormatEntity.bitrate > 0) {
                            bitrateStr = "${localFormatEntity.bitrate / 1000} kbps"
                        } else if (localAudioFormat?.bitrate != null && localAudioFormat.bitrate > 0) {
                            bitrateStr = "${localAudioFormat.bitrate / 1000} kbps"
                        } else if ((codecStr == "FLAC" || codecStr == "ALAC") && (localAudioFormat?.sampleRate ?: 0) > 0) {
                            // Lossless without a known bitrate: its sample rate says more.
                            bitrateStr = "%.1f kHz".format(java.util.Locale.ROOT, localAudioFormat!!.sampleRate / 1000f)
                                .replace(".0 kHz", " kHz")
                        }
                        listOf(codecStr, bitrateStr).filter { it.isNotEmpty() }.joinToString(" • ")
                    }

                    val isBuffering = playbackState == androidx.media3.common.Player.STATE_BUFFERING

                    // Beat-synced automix countdown: beats left until the planned mix point,
                    // ticking with playback position and pulsing at the track's tempo.
                    val mixBeatMs = automixDebug?.outBpm?.takeIf { it > 0f }?.let { 60_000f / it } ?: 500f
                    val mixBeatsLeft = automixDebug?.triggerTimeMs?.let {
                        kotlin.math.ceil((it - (sliderPosition ?: effectivePosition)) / mixBeatMs).toInt()
                    }
                    val mixCountdownActive = !isCrossfading && mixBeatsLeft != null && mixBeatsLeft in 1..16

                    val shouldShowCodecBox = showCodecOnPlayer && (formatText.isNotEmpty() || isBuffering) || isCrossfading || mixCountdownActive
                    if (sleepTimerEnabled || shouldShowCodecBox) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(TextBackgroundColor.copy(alpha = 0.08f))
                                .border(
                                    width = 0.5.dp,
                                    color = TextBackgroundColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .clickable(enabled = sleepTimerEnabled) {
                                    showSleepTimerDialog = true
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            val codecBoxState = when {
                                sleepTimerEnabled -> 0
                                isCrossfading -> 1
                                mixCountdownActive -> 4
                                isBuffering -> 2
                                else -> 3
                            }
                            AnimatedContent(
                                targetState = codecBoxState,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                                },
                                label = "QualityTimerSwitcher"
                            ) { state ->
                                when (state) {
                                    0 -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.sleep_timer),
                                                contentDescription = null,
                                                tint = TextBackgroundColor.copy(alpha = 0.8f),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = makeTimeString(sleepTimerTimeLeft.coerceAtLeast(0)),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 1.5.sp
                                                ),
                                                color = TextBackgroundColor.copy(alpha = 0.8f),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                    1 -> {
                                        val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "ShiningCrossfade")
                                        val alpha by infiniteTransition.animateFloat(
                                            initialValue = 0.3f,
                                            targetValue = 1f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(800, easing = LinearEasing),
                                                repeatMode = RepeatMode.Reverse
                                            ),
                                            label = "CrossfadeAlpha"
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(if (isAutomixing) R.drawable.graphic_eq else R.drawable.sync),
                                                contentDescription = if (isAutomixing) "Automixing" else "Crossfading",
                                                tint = TextBackgroundColor.copy(alpha = alpha),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = stringResource(if (isAutomixing) R.string.automixing else R.string.crossfading),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 1.sp
                                                ),
                                                color = TextBackgroundColor.copy(alpha = alpha),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                    2 -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            androidx.compose.material3.CircularProgressIndicator(
                                                modifier = Modifier.size(10.dp),
                                                color = TextBackgroundColor.copy(alpha = 0.8f),
                                                strokeWidth = 1.5.dp
                                            )
                                            Text(
                                                text = stringResource(R.string.loading),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 1.sp
                                                ),
                                                color = TextBackgroundColor.copy(alpha = 0.8f),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                    3 -> {
                                        Text(
                                            text = formatText,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp,
                                                fontSize = 10.sp
                                            ),
                                            color = TextBackgroundColor.copy(alpha = 0.8f),
                                            maxLines = 1,
                                        )
                                    }
                                    4 -> {
                                        val beatTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "MixCountdownBeat")
                                        val beatAlpha by beatTransition.animateFloat(
                                            initialValue = 1f,
                                            targetValue = 0.35f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(mixBeatMs.toInt().coerceIn(200, 1000), easing = LinearEasing),
                                                repeatMode = RepeatMode.Restart
                                            ),
                                            label = "MixCountdownAlpha"
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.graphic_eq),
                                                contentDescription = null,
                                                tint = TextBackgroundColor.copy(alpha = beatAlpha),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.automix_mix_in, mixBeatsLeft ?: 0),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 1.5.sp
                                                ),
                                                color = TextBackgroundColor.copy(alpha = beatAlpha),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = if (duration != C.TIME_UNSET) makeTimeString(duration) else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextBackgroundColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }

            automixDebugOverlay()

            Spacer(Modifier.height(12.dp))

            Column {
                if (showSeekButtons) {
                    SeekButtons(
                        enabled = !isListenTogetherGuest &&
                            (if (isCasting) castDuration > 0
                            else playerConnection.player.isCurrentMediaItemSeekable),
                        color = TextBackgroundColor,
                        onSeek = { offsetMs ->
                            val currentPosition =
                                if (isCasting) castPosition else playerConnection.player.currentPosition
                            val currentDuration =
                                if (isCasting) castDuration else playerConnection.player.duration
                            playerConnection.seekTo(
                                seekButtonTarget(
                                    currentPosition, currentDuration, offsetMs
                                )
                            )
                        }
                    )
                }
                if (useNewPlayerDesign) {
                    // Transport per player style, ported from NomaTune.
                    PlayerPlaybackControls(
                        playerDesignStyle = playerStyle,
                        playbackState = playbackState,
                        isPlaying = effectiveIsPlaying,
                        isLoading = isLoading,
                        repeatMode = repeatMode,
                        canSkipPrevious = canSkipPrevious && !isListenTogetherGuest,
                        canSkipNext = canSkipNext && !isListenTogetherGuest,
                        textButtonColor = textButtonColor,
                        iconButtonColor = iconButtonColor,
                        textBackgroundColor = TextBackgroundColor,
                        icBackgroundColor = icBackgroundColor,
                        playPauseRoundness = playPauseRoundness,
                        playerConnection = playerConnection,
                        currentSongLiked = currentSongLiked,
                        onPreviousClick = playerConnection::seekToPrevious,
                        onPlayPauseClick = onPlayPauseClick,
                        onNextClick = playerConnection::seekToNext,
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PlayerHorizontalPadding),
                    ) {




















                        Box(modifier = Modifier.weight(1f)) {
                            ResizableIconButton(
                                icon = R.drawable.apple_skip_previous,
                                enabled = canSkipPrevious && !isListenTogetherGuest,
                                color = TextBackgroundColor,
                                modifier =
                            Modifier
                                .size(48.dp)
                                .align(Alignment.Center)
                                .alpha(if (isListenTogetherGuest) 0.5f else 1f),
                                onClick = playerConnection::seekToPrevious,
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Box(
                            modifier =
                            Modifier
                                .size(100.dp) 
                                .clip(RoundedCornerShape(playPauseRoundness))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (isListenTogetherGuest) {
                                        playerConnection.toggleMute()
                                        return@clickable
                                    }
                                    if (isCasting) {
                                        if (castIsPlaying) {
                                            castHandler?.pause()
                                        } else {
                                            castHandler?.play()
                                        }
                                    } else if (playbackState == STATE_ENDED) {
                                        playerConnection.player.seekTo(0, 0)
                                        playerConnection.player.playWhenReady = true
                                    } else {
                                        playerConnection.player.togglePlayPause()
                                    }
                                },
                        ) {
                            Image(
                                painter =
                                painterResource(
                                    if (isListenTogetherGuest) {
                                        if (isMuted) R.drawable.volume_off else R.drawable.volume_up
                                    } else if (playbackState ==
                                        STATE_ENDED
                                    ) {
                                        R.drawable.replay
                                    } else if (effectiveIsPlaying) {
                                        R.drawable.pause_applemusic
                                    } else {
                                        R.drawable.play_applemusic
                                    },
                                ),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(TextBackgroundColor),
                                modifier =
                                Modifier
                                    .align(Alignment.Center)
                                    .size(72.dp),
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Box(modifier = Modifier.weight(1f)) {
                            ResizableIconButton(
                                icon = R.drawable.apple_skip_next,
                                enabled = canSkipNext && !isListenTogetherGuest,
                                color = TextBackgroundColor,
                                modifier =
                            Modifier
                                .size(48.dp)
                                .align(Alignment.Center)
                                .alpha(if (isListenTogetherGuest) 0.5f else 1f),
                                onClick = playerConnection::seekToNext,
                            )
                        }













                    }

                    if (!hidePlayerSlider) {
                        Spacer(modifier = Modifier.height(8.dp)) 

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = PlayerHorizontalPadding)
                        ) {
                            val volumeInteractionSource = remember { MutableInteractionSource() }
                            val isVolumeDragged by volumeInteractionSource.collectIsDraggedAsState()
                            val isVolumePressed by volumeInteractionSource.collectIsPressedAsState()
                            val isVolumeActive = isVolumeDragged || isVolumePressed

                            
                            var dragVolume by remember { mutableFloatStateOf(systemVolume) }
                            
                            
                            val scope = rememberCoroutineScope()
                            
                            LaunchedEffect(systemVolume) {
                                if (!isVolumeActive) dragVolume = systemVolume
                            }

                            
                            val animatedSystemVolume by animateFloatAsState(
                                targetValue = systemVolume,
                                animationSpec = tween(150, easing = LinearOutSlowInEasing),
                                label = "animatedSystemVolume"
                            )
                            
                            val volume = if (isCasting) castVolume else {
                                if (isVolumeActive) dragVolume else animatedSystemVolume
                            }
                            
                            val volumeTrackHeight by animateDpAsState(
                                targetValue = if (isVolumeActive) 16.dp else 10.dp,
                                animationSpec = spring(
                                    dampingRatio = 0.7f, 
                                    stiffness = 600f 
                                ),
                                label = "volumeTrackHeight"
                            )

                            val volumeIconScale by animateFloatAsState(
                                targetValue = if (isVolumeActive) 1.15f else 1f,
                                animationSpec = spring(
                                    dampingRatio = 0.7f,
                                    stiffness = 600f
                                ),
                                label = "volumeIconScale"
                            )

                            Icon(
                                painter = painterResource(R.drawable.volume_mute),
                                contentDescription = null,
                                tint = textButtonColor,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer(scaleX = volumeIconScale, scaleY = volumeIconScale)
                            )

                            Spacer(Modifier.width(12.dp))

                            Slider(
                                value = volume,
                                onValueChange = { newVolume ->
                                    dragVolume = newVolume
                                    if (isCasting) {
                                        castHandler?.setVolume(newVolume)
                                    } else {
                                        scope.launch(Dispatchers.Default) {
                                            val newStep = (newVolume * maxSystemVolume).roundToInt()
                                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newStep, 0)
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                interactionSource = volumeInteractionSource,
                                thumb = {},
                                track = { sliderState ->
                                    PlayerSliderTrack(
                                        sliderState = sliderState,
                                        colors = SliderDefaults.colors(
                                            activeTrackColor = textButtonColor.copy(alpha = 0.7f),
                                            inactiveTrackColor = textButtonColor.copy(alpha = 0.15f)
                                        ),
                                        trackHeight = volumeTrackHeight
                                    )
                                }
                            )

                            Spacer(Modifier.width(12.dp))

                            Icon(
                                painter = painterResource(R.drawable.volume_up),
                                contentDescription = null,
                                tint = textButtonColor,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer(scaleX = volumeIconScale, scaleY = volumeIconScale)
                            )
                        }
                    }

                    val displayBluetoothName = remember(bluetoothDeviceName) {
                        if (bluetoothDeviceName != null) bluetoothDeviceName else bluetoothDeviceName
                    }
                    
                    var lastNonNullName by remember { mutableStateOf<String?>(null) }
                    LaunchedEffect(bluetoothDeviceName) {
                        if (bluetoothDeviceName != null) lastNonNullName = bluetoothDeviceName
                    }

                    AnimatedVisibility(
                        visible = !useNewPlayerDesign && bluetoothDeviceName != null,
                        enter = fadeIn(tween(400)) + expandVertically(tween(400)),
                        exit = fadeOut(tween(400)) + shrinkVertically(tween(400)),
                        label = "BluetoothInfoVisibility"
                    ) {
                        val nameToShow = bluetoothDeviceName ?: lastNonNullName
                        Column {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    painter = painterResource(
                                        when {
                                            isSpeaker(nameToShow) -> R.drawable.speaker_applemusic
                                            isBuds(nameToShow) -> R.drawable.apple_airpods
                                            else -> R.drawable.apple_headset
                                        }
                                    ),
                                    contentDescription = null,
                                    tint = textButtonColor.copy(alpha = 0.7f),
                                    modifier = Modifier.size(
                                        when {
                                            isSpeaker(nameToShow) -> 18.dp
                                            isBuds(nameToShow) -> 20.dp
                                            else -> 16.dp
                                        }
                                    )
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = nameToShow ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textButtonColor.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        
        val bottomPadding by animateDpAsState(
            targetValue = if (isFullScreen) 0.dp else queueSheetState.collapsedBound,
            label = "bottomPadding"
        )
        when (LocalConfiguration.current.orientation) {
            Configuration.ORIENTATION_LANDSCAPE -> {
                when (contentStyle) {
                    PlayerStyle.V7 -> {
                        AnimatedContent(
                            targetState = showInlineLyrics,
                            label = "Lyrics",
                            transitionSpec = { fadeIn() togetherWith fadeOut() }
                        ) { showLyrics ->
                            if (showLyrics) {
                                Box(
                                    contentAlignment = Alignment.TopCenter,
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    InlineLyricsView(
                                        mediaMetadata = mediaMetadata,
                                        showLyrics = true,
                                        positionProvider = { effectivePosition }
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    V7PlayerBackdrop(
                                        thumbnailUrl = mediaMetadata?.thumbnailUrl,
                                        canvasStaticUrl = canvasArtwork?.static,
                                        canvasPrimaryUrl = canvasArtwork?.animatedVertical,
                                        canvasFallbackUrl = canvasArtwork?.videoUrlVertical,
                                        isPlaying = isPlaying,
                                        disableBlur = disableBlur,
                                        backdropBlurAmount = backdropBlurAmount,
                                        label = "v7BackdropLandscape",
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = bottomPadding)
                                            .windowInsetsPadding(
                                                WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                                            )
                                            .nestedScroll(state.preUpPostDownNestedScrollConnection),
                                    ) {
                                        mediaMetadata?.let { metadata ->
                                            V8PlayerControlsContent(
                                                mediaMetadata = metadata,
                                                queueTitle = null,
                                                playbackState = playbackState,
                                                isPlaying = effectiveIsPlaying,
                                                isLoading = isLoading,
                                                canSkipPrevious = canSkipPrevious,
                                                canSkipNext = canSkipNext,
                                                currentSongLiked = currentSongLiked,
                                                sliderPosition = sliderPosition,
                                                position = position,
                                                duration = duration,
                                                volume = systemVolume,
                                                currentFormat = v7CurrentFormatEntity,
                                                playerConnection = playerConnection,
                                                navController = navController,
                                                state = state,
                                                menuState = menuState,
                                                bottomSheetPageState = bottomSheetPageState,
                                                onSliderValueChange = onSliderValueChange,
                                                onSliderValueChangeFinished = onSliderValueChangeFinished,
                                                onVolumeChange = onPlayerVolumeChange,
                                                landscape = true,
                                                sleepTimerEnabled = sleepTimerEnabled,
                                                onSleepTimerClick = {
                                                    if (playerConnection.service.sleepTimer.isActive) {
                                                        playerConnection.service.sleepTimer.clear()
                                                    } else {
                                                        showSleepTimerDialog = true
                                                    }
                                                },
                                                onPlayPauseClickOverride = onPlayPauseClick,
                                            )
                                        }

                                        Spacer(Modifier.height(16.dp))
                                    }
                                }
                            }
                        }
                    }
                    PlayerStyle.V8 -> {
                        AnimatedContent(
                            targetState = showInlineLyrics,
                            label = "Lyrics",
                            transitionSpec = { fadeIn() togetherWith fadeOut() }
                        ) { showLyrics ->
                            if (showLyrics) {
                                Box(
                                    contentAlignment = Alignment.TopCenter,
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    InlineLyricsView(
                                        mediaMetadata = mediaMetadata,
                                        showLyrics = true,
                                        positionProvider = { effectivePosition }
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    V8PlayerBackdrop(
                                        thumbnailUrl = mediaMetadata?.thumbnailUrl,
                                        backdropBlurAmount = backdropBlurAmount,
                                    )

                                    mediaMetadata?.let { metadata ->
                                        V8PlayerContent(
                                            mediaMetadata = metadata,
                                            queueTitle = queueTitle,
                                            playbackState = playbackState,
                                            isPlaying = effectiveIsPlaying,
                                            isLoading = isLoading,
                                            canSkipPrevious = canSkipPrevious,
                                            canSkipNext = canSkipNext,
                                            currentSongLiked = currentSongLiked,
                                            sliderPosition = sliderPosition,
                                            position = position,
                                            duration = duration,
                                            volume = systemVolume,
                                            playerConnection = playerConnection,
                                            navController = navController,
                                            state = state,
                                            menuState = menuState,
                                            bottomSheetPageState = bottomSheetPageState,
                                            currentFormat = currentFormatEntity,
                                            canvasPrimaryUrl = canvasArtwork?.preferredAnimationUrl,
                                            canvasFallbackUrl = canvasArtwork?.videoUrl,
                                            onSliderValueChange = onSliderValueChange,
                                            onSliderValueChangeFinished = onSliderValueChangeFinished,
                                            onVolumeChange = onPlayerVolumeChange,
                                            landscape = true,
                                            sleepTimerEnabled = sleepTimerEnabled,
                                            onSleepTimerClick = {
                                                if (playerConnection.service.sleepTimer.isActive) {
                                                    playerConnection.service.sleepTimer.clear()
                                                } else {
                                                    showSleepTimerDialog = true
                                                }
                                            },
                                            onPlayPauseClickOverride = onPlayPauseClick,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(bottom = bottomPadding)
                                                .windowInsetsPadding(
                                                    WindowInsets.systemBars.only(
                                                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                                                    ),
                                                )
                                                .nestedScroll(state.preUpPostDownNestedScrollConnection),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    PlayerStyle.V9 -> {
                        AnimatedContent(
                            targetState = showInlineLyrics,
                            label = "Lyrics",
                            transitionSpec = { fadeIn() togetherWith fadeOut() }
                        ) { showLyrics ->
                            if (showLyrics) {
                                Box(
                                    contentAlignment = Alignment.TopCenter,
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    InlineLyricsView(
                                        mediaMetadata = mediaMetadata,
                                        showLyrics = true,
                                        positionProvider = { effectivePosition }
                                    )
                                    Surface(
                                        onClick = { showInlineLyrics = false },
                                        shape = CircleShape,
                                        color = textButtonColor.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 56.dp, end = 16.dp)
                                            .size(56.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.close),
                                                contentDescription = null,
                                                tint = TextBackgroundColor,
                                                modifier = Modifier.size(26.dp),
                                            )
                                        }
                                    }
                                }
                            } else {
                                mediaMetadata?.let { metadata ->
                                    V9PlayerContent(
                                        mediaMetadata = metadata,
                                        playbackState = playbackState,
                                        isPlaying = effectiveIsPlaying,
                                        isLoading = isLoading,
                                        canSkipPrevious = canSkipPrevious,
                                        canSkipNext = canSkipNext,
                                        sliderPosition = sliderPosition,
                                        position = position,
                                        duration = duration,
                                        playerConnection = playerConnection,
                                        navController = navController,
                                        state = state,
                                        textBackgroundColor = TextBackgroundColor,
                                        textButtonColor = textButtonColor,
                                        iconButtonColor = iconButtonColor,
                                        canvasPrimaryUrl = canvasArtwork?.preferredAnimationUrl,
                                        canvasFallbackUrl = canvasArtwork?.videoUrl,
                                        onCollapseClick = { state.collapseSoft() },
                                        onQueueClick = openQueue,
                                        onLyricsClick = { showInlineLyrics = !showInlineLyrics },
                                        onSleepTimerClick = {
                                            if (playerConnection.service.sleepTimer.isActive) {
                                                playerConnection.service.sleepTimer.clear()
                                            } else {
                                                showSleepTimerDialog = true
                                            }
                                        },
                                        onSliderValueChange = onSliderValueChange,
                                        onSliderValueChangeFinished = onSliderValueChangeFinished,
                                        landscape = true,
                                        onPlayPauseClickOverride = onPlayPauseClick,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(bottom = bottomPadding)
                                            .windowInsetsPadding(
                                                WindowInsets.systemBars.only(
                                                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                                                ),
                                            )
                                            .nestedScroll(state.preUpPostDownNestedScrollConnection),
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                
                    Row(
                        modifier = Modifier
                            .windowInsetsPadding(
                                WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
                            )
                            .padding(bottom = bottomPadding + 48.dp)
                            .fillMaxSize()
                    ) {
                        val screenWidth = LocalConfiguration.current.screenWidthDp
                        val thumbnailSize = (screenWidth * 0.4).dp
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                        ) {
                            val currentSliderPosition by rememberUpdatedState(sliderPosition)
                            val sliderPositionProvider = remember { { currentSliderPosition } }
                            val isExpandedProvider = remember(state) { { state.isExpanded } }
                            AnimatedContent(
                                targetState = showInlineLyrics,
                                label = "Lyrics",
                                transitionSpec = { fadeIn() togetherWith fadeOut() }
                            ) { showLyrics ->
                                if (showLyrics) {
                                    InlineLyricsView(
                                        mediaMetadata = mediaMetadata,
                                        showLyrics = showLyrics,
                                        positionProvider = { effectivePosition }
                                    )
                                } else {
                                    Thumbnail(
                                        sliderPositionProvider = sliderPositionProvider,
                                        modifier = Modifier.size(thumbnailSize).animateContentSize(),
                                        isPlayerExpanded = isExpandedProvider,
                                        isLandscape = true,
                                        isListenTogetherGuest = isListenTogetherGuest
                                    )
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(if (showInlineLyrics) 0.65f else 1f, false)
                                .animateContentSize()
                                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top))
                        ) {
                            Spacer(Modifier.weight(1f))

                            mediaMetadata?.let {
                                controlsContent(it)
                            }

                            Spacer(Modifier.weight(1f))
                        }
                    }
                                }
                }
            }

            else -> {
                when (contentStyle) {
                    PlayerStyle.V7 -> {
                        AnimatedContent(
                            targetState = showInlineLyrics,
                            label = "Lyrics",
                            transitionSpec = { fadeIn() togetherWith fadeOut() }
                        ) { showLyrics ->
                            if (showLyrics) {
                                Box(
                                    contentAlignment = Alignment.TopCenter,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = bottomPadding),
                                ) {
                                    InlineLyricsView(
                                        mediaMetadata = mediaMetadata,
                                        showLyrics = true,
                                        positionProvider = { effectivePosition }
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    V7PlayerBackdrop(
                                        thumbnailUrl = mediaMetadata?.thumbnailUrl,
                                        canvasStaticUrl = canvasArtwork?.static,
                                        canvasPrimaryUrl = canvasArtwork?.animatedVertical,
                                        canvasFallbackUrl = canvasArtwork?.videoUrlVertical,
                                        isPlaying = isPlaying,
                                        disableBlur = disableBlur,
                                        backdropBlurAmount = backdropBlurAmount,
                                        label = "v7BackdropPortrait",
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = bottomPadding)
                                            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                                            .nestedScroll(state.preUpPostDownNestedScrollConnection),
                                    ) {
                                        mediaMetadata?.let { metadata ->
                                            V8PlayerControlsContent(
                                                mediaMetadata = metadata,
                                                queueTitle = null,
                                                playbackState = playbackState,
                                                isPlaying = effectiveIsPlaying,
                                                isLoading = isLoading,
                                                canSkipPrevious = canSkipPrevious,
                                                canSkipNext = canSkipNext,
                                                currentSongLiked = currentSongLiked,
                                                sliderPosition = sliderPosition,
                                                position = position,
                                                duration = duration,
                                                volume = systemVolume,
                                                currentFormat = v7CurrentFormatEntity,
                                                playerConnection = playerConnection,
                                                navController = navController,
                                                state = state,
                                                menuState = menuState,
                                                bottomSheetPageState = bottomSheetPageState,
                                                onSliderValueChange = onSliderValueChange,
                                                onSliderValueChangeFinished = onSliderValueChangeFinished,
                                                onVolumeChange = onPlayerVolumeChange,
                                                sleepTimerEnabled = sleepTimerEnabled,
                                                onSleepTimerClick = {
                                                    if (playerConnection.service.sleepTimer.isActive) {
                                                        playerConnection.service.sleepTimer.clear()
                                                    } else {
                                                        showSleepTimerDialog = true
                                                    }
                                                },
                                                onPlayPauseClickOverride = onPlayPauseClick,
                                            )
                                        }

                                        Spacer(Modifier.height(24.dp))
                                    }
                                }
                            }
                        }
                    }
                    PlayerStyle.V8 -> {
                        AnimatedContent(
                            targetState = showInlineLyrics,
                            label = "Lyrics",
                            transitionSpec = { fadeIn() togetherWith fadeOut() }
                        ) { showLyrics ->
                            if (showLyrics) {
                                Box(
                                    contentAlignment = Alignment.TopCenter,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = bottomPadding),
                                ) {
                                    InlineLyricsView(
                                        mediaMetadata = mediaMetadata,
                                        showLyrics = true,
                                        positionProvider = { effectivePosition }
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    V8PlayerBackdrop(
                                        thumbnailUrl = mediaMetadata?.thumbnailUrl,
                                        backdropBlurAmount = backdropBlurAmount,
                                    )

                                    mediaMetadata?.let { metadata ->
                                        V8PlayerContent(
                                            mediaMetadata = metadata,
                                            queueTitle = queueTitle,
                                            playbackState = playbackState,
                                            isPlaying = effectiveIsPlaying,
                                            isLoading = isLoading,
                                            canSkipPrevious = canSkipPrevious,
                                            canSkipNext = canSkipNext,
                                            currentSongLiked = currentSongLiked,
                                            sliderPosition = sliderPosition,
                                            position = position,
                                            duration = duration,
                                            volume = systemVolume,
                                            playerConnection = playerConnection,
                                            navController = navController,
                                            state = state,
                                            menuState = menuState,
                                            bottomSheetPageState = bottomSheetPageState,
                                            currentFormat = currentFormatEntity,
                                            canvasPrimaryUrl = canvasArtwork?.preferredAnimationUrl,
                                            canvasFallbackUrl = canvasArtwork?.videoUrl,
                                            onSliderValueChange = onSliderValueChange,
                                            onSliderValueChangeFinished = onSliderValueChangeFinished,
                                            onVolumeChange = onPlayerVolumeChange,
                                            sleepTimerEnabled = sleepTimerEnabled,
                                            onSleepTimerClick = {
                                                if (playerConnection.service.sleepTimer.isActive) {
                                                    playerConnection.service.sleepTimer.clear()
                                                } else {
                                                    showSleepTimerDialog = true
                                                }
                                            },
                                            onPlayPauseClickOverride = onPlayPauseClick,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(bottom = bottomPadding)
                                                .windowInsetsPadding(
                                                    WindowInsets.systemBars.only(
                                                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                                                    ),
                                                )
                                                .nestedScroll(state.preUpPostDownNestedScrollConnection),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    PlayerStyle.V9 -> {
                        AnimatedContent(
                            targetState = showInlineLyrics,
                            label = "Lyrics",
                            transitionSpec = { fadeIn() togetherWith fadeOut() }
                        ) { showLyrics ->
                            if (showLyrics) {
                                Box(
                                    contentAlignment = Alignment.TopCenter,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = bottomPadding),
                                ) {
                                    InlineLyricsView(
                                        mediaMetadata = mediaMetadata,
                                        showLyrics = true,
                                        positionProvider = { effectivePosition }
                                    )
                                    Surface(
                                        onClick = { showInlineLyrics = false },
                                        shape = CircleShape,
                                        color = textButtonColor.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 56.dp, end = 16.dp)
                                            .size(56.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.close),
                                                contentDescription = null,
                                                tint = TextBackgroundColor,
                                                modifier = Modifier.size(26.dp),
                                            )
                                        }
                                    }
                                }
                            } else {
                                mediaMetadata?.let { metadata ->
                                    V9PlayerContent(
                                        mediaMetadata = metadata,
                                        playbackState = playbackState,
                                        isPlaying = effectiveIsPlaying,
                                        isLoading = isLoading,
                                        canSkipPrevious = canSkipPrevious,
                                        canSkipNext = canSkipNext,
                                        sliderPosition = sliderPosition,
                                        position = position,
                                        duration = duration,
                                        playerConnection = playerConnection,
                                        navController = navController,
                                        state = state,
                                        textBackgroundColor = TextBackgroundColor,
                                        textButtonColor = textButtonColor,
                                        iconButtonColor = iconButtonColor,
                                        canvasPrimaryUrl = canvasArtwork?.preferredAnimationUrl,
                                        canvasFallbackUrl = canvasArtwork?.videoUrl,
                                        onCollapseClick = { state.collapseSoft() },
                                        onQueueClick = openQueue,
                                        onLyricsClick = { showInlineLyrics = !showInlineLyrics },
                                        onSleepTimerClick = {
                                            if (playerConnection.service.sleepTimer.isActive) {
                                                playerConnection.service.sleepTimer.clear()
                                            } else {
                                                showSleepTimerDialog = true
                                            }
                                        },
                                        onSliderValueChange = onSliderValueChange,
                                        onSliderValueChangeFinished = onSliderValueChangeFinished,
                                        onPlayPauseClickOverride = onPlayPauseClick,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(bottom = bottomPadding)
                                            .windowInsetsPadding(
                                                WindowInsets.systemBars.only(
                                                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                                                ),
                                            )
                                            .nestedScroll(state.preUpPostDownNestedScrollConnection),
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier =
                        Modifier
                            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                            .padding(bottom = bottomPadding)
                            .animateContentSize(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f),
                        ) {
                            val currentSliderPosition by rememberUpdatedState(sliderPosition)
                            val sliderPositionProvider = remember { { currentSliderPosition } }
                            val isExpandedProvider = remember(state) { { state.isExpanded } }
                            AnimatedContent(
                                targetState = showInlineLyrics,
                                label = "Lyrics",
                                transitionSpec = { fadeIn() togetherWith fadeOut() }
                            ) { showLyrics ->
                                if (showLyrics) {
                                    InlineLyricsView(
                                        mediaMetadata = mediaMetadata,
                                        showLyrics = showLyrics,
                                        positionProvider = { effectivePosition }
                                    )
                                } else {
                                    Thumbnail(
                                        sliderPositionProvider = sliderPositionProvider,
                                        modifier = Modifier.nestedScroll(state.preUpPostDownNestedScrollConnection),
                                        isPlayerExpanded = isExpandedProvider,
                                        isListenTogetherGuest = isListenTogetherGuest
                                    )
                                }
                            }
                        }

                        mediaMetadata?.let {
                            controlsContent(it)
                        }

                        Spacer(Modifier.height(if (useNewPlayerDesign) 30.dp else 8.dp))
                    }
                                }
                }
            }
        }

        AnimatedVisibility(
            visible = !isFullScreen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            Queue(
                state = queueSheetState,
                playerBottomSheetState = state,
            navController = navController,
            background =
            if (useBlackBackground) {
                Color.Black
            } else {
                MaterialTheme.colorScheme.surface 
            },
            onBackgroundColor = onBackgroundColor,
            TextBackgroundColor = TextBackgroundColor,
            textButtonColor = textButtonColor,
            iconButtonColor = iconButtonColor,
            pureBlack = pureBlack,
            showInlineLyrics = showInlineLyrics,
            playerBackground = playerBackground,
            playerStyle = playerStyle,
            showCodecOnPlayer = showCodecOnPlayer,
            onToggleLyrics = {
                showInlineLyrics = !showInlineLyrics
            },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InlineLyricsView(
    mediaMetadata: MediaMetadata?,
    showLyrics: Boolean,
    positionProvider: () -> Long
) {
    val playerConnection = LocalPlayerConnection.current ?: return
    val currentLyrics by playerConnection.currentLyrics.collectAsState(initial = null)
    val lyrics = remember(currentLyrics) { currentLyrics?.lyrics?.trim() }
    val context = LocalContext.current
    val database = LocalDatabase.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(mediaMetadata?.id, currentLyrics) {
        if (mediaMetadata != null && currentLyrics == null) {
            delay(500)
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val existing = database.lyrics(mediaMetadata.id).firstOrNull()
                    if (existing != null) return@launch
                    val entryPoint = EntryPointAccessors.fromApplication(
                        context.applicationContext,
                        com.vela.app.di.LyricsHelperEntryPoint::class.java
                    )
                    val lyricsHelper = entryPoint.lyricsHelper()
                    val fetchedLyricsWithProvider = lyricsHelper.getLyrics(mediaMetadata)
                    database.query {
                        upsert(LyricsEntity(mediaMetadata.id, fetchedLyricsWithProvider.lyrics ?: "", fetchedLyricsWithProvider.providerName))
                    }
                } catch (e: Exception) {
                    
                }
            }
        }
    }

    Box (
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        when {
            lyrics == null -> {
                ContainedLoadingIndicator()
            }
            lyrics == LyricsEntity.LYRICS_NOT_FOUND -> {
                Text(
                    text = stringResource(R.string.lyrics_not_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
            else -> {
                val lyricsContent: @Composable () -> Unit = {
                    Lyrics(
                        sliderPositionProvider = positionProvider,
                        modifier = Modifier.padding(horizontal = 24.dp),
                        showLyrics = showLyrics
                    )
                }
                ProvideTextStyle(
                    value = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                ) {
                    lyricsContent()
                }
            }
        }
    }
}


@Composable
fun MoreActionsButton(
    mediaMetadata: MediaMetadata,
    navController: NavController,
    state: BottomSheetState,
    textButtonColor: Color,
    iconButtonColor: Color,
    sleepTimerEnabled: Boolean = false,
    onSleepTimerClick: (() -> Unit)? = null,
) {
    val menuState = LocalMenuState.current
    val bottomSheetPageState = LocalBottomSheetPageState.current

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(textButtonColor)
            .clickable {
                menuState.show {
                    PlayerMenu(
                        mediaMetadata = mediaMetadata,
                        navController = navController,
                        playerBottomSheetState = state,
                        sleepTimerEnabled = sleepTimerEnabled,
                        onSleepTimerClick = onSleepTimerClick,
                        onShowDetailsDialog = {
                            mediaMetadata.id.let {
                                bottomSheetPageState.show {
                                    ShowMediaInfo(it)
                                }
                            }
                        },
                        onDismiss = menuState::dismiss
                    )
                }
            }
    ) {
        Image(
            painter = painterResource(R.drawable.more_vert),
            contentDescription = null,
            colorFilter = ColorFilter.tint(iconButtonColor)
        )
    }
}

@Composable
private fun PlayerMoreMenuButton(
    mediaMetadata: MediaMetadata,
    navController: NavController,
    state: BottomSheetState,
    textButtonColor: Color,
    iconButtonColor: Color,
    sleepTimerEnabled: Boolean = false,
    onSleepTimerClick: (() -> Unit)? = null,
) {
    val menuState = LocalMenuState.current
    val bottomSheetPageState = LocalBottomSheetPageState.current

    Box(
        contentAlignment = Alignment.Center,
        modifier =
        Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(textButtonColor)
            .clickable {
                menuState.show {
                    PlayerMenu(
                        mediaMetadata = mediaMetadata,
                        navController = navController,
                        playerBottomSheetState = state,
                        sleepTimerEnabled = sleepTimerEnabled,
                        onSleepTimerClick = onSleepTimerClick,
                        onShowDetailsDialog = {
                            mediaMetadata.id.let {
                                bottomSheetPageState.show {
                                    ShowMediaInfo(it)
                                }
                            }
                        },
                        onDismiss = menuState::dismiss,
                    )
                }
            },
    ) {
        Image(
            painter = painterResource(R.drawable.more_horiz),
            contentDescription = null,
            colorFilter = ColorFilter.tint(iconButtonColor),
        )
    }
}

/** How long an empty queue waits for a page that just started before an automix pick fills in. */
private const val AUTOMIX_APPEND_GRACE_MS = 3_000L
