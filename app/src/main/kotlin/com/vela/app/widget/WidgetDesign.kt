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

package com.vela.app.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.material3.ColorProviders
import androidx.glance.unit.ColorProvider
import java.io.File
import com.vela.app.MainActivity
import com.vela.app.R

@Immutable
internal data class WidgetPlaybackState(
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val artPath: String?,
    val isAvailable: Boolean,
    val dominantColor: Int?,
    val playbackPosition: Float,
)

@Immutable
internal data class WidgetPalette(
    val surface: ColorProvider,
    val onSurface: ColorProvider,
    val onSurfaceVariant: ColorProvider,
    val primaryContainer: ColorProvider,
    val onPrimaryContainer: ColorProvider,
    val secondaryContainer: ColorProvider,
    val onSecondaryContainer: ColorProvider,
    val progress: ColorProvider,
    val progressTrack: ColorProvider,
    val artworkFallback: ColorProvider,
)

internal fun Preferences.toWidgetPlaybackState(context: Context): WidgetPlaybackState {
    val isAvailable = this[MusicWidgetKeys.IS_AVAILABLE] ?: false
    val rawTitle = this[MusicWidgetKeys.TRACK_TITLE].orEmpty()
    val rawArtist = this[MusicWidgetKeys.TRACK_ARTIST].orEmpty()

    return WidgetPlaybackState(
        title = rawTitle.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.no_track_playing),
        artist = when {
            !isAvailable -> context.getString(R.string.widget_tap_to_open)
            rawArtist.isNotBlank() -> rawArtist
            else -> context.getString(R.string.unknown_artist)
        },
        isPlaying = this[MusicWidgetKeys.IS_PLAYING] ?: false,
        artPath = this[MusicWidgetKeys.ART_PATH],
        isAvailable = isAvailable,
        dominantColor = this[MusicWidgetKeys.DOMINANT_COLOR],
        playbackPosition = (this[MusicWidgetKeys.PLAYBACK_POSITION] ?: 0f).coerceIn(0f, 1f),
    )
}

@Composable
internal fun rememberWidgetPalette(dominantColor: Int?): WidgetPalette {
    // Match Epsilon Music's Material You widget language: tonal surfaces,
    // purple primary controls, readable on-surface text, and a neutral progress track.
    // Artwork remains the focal point and never recolors the whole widget.
    return remember {
        WidgetPalette(
            surface = GlanceTheme.colors.secondaryContainer,
            onSurface = GlanceTheme.colors.onSecondaryContainer,
            onSurfaceVariant = GlanceTheme.colors.onSurfaceVariant,
            primaryContainer = GlanceTheme.colors.primaryContainer,
            onPrimaryContainer = GlanceTheme.colors.onPrimaryContainer,
            secondaryContainer = GlanceTheme.colors.secondaryContainer,
            onSecondaryContainer = GlanceTheme.colors.onSecondaryContainer,
            progress = GlanceTheme.colors.primary,
            progressTrack = GlanceTheme.colors.surfaceVariant,
            artworkFallback = GlanceTheme.colors.secondaryContainer,
        )
    }
}

@Composable
internal fun WidgetArtwork(
    artPath: String?,
    context: Context,
    contentDescription: String,
    targetSize: Dp,
    cornerRadius: Dp,
    palette: WidgetPalette,
    modifier: GlanceModifier = GlanceModifier,
    fallbackIconSize: Dp = targetSize * 0.54f,
) {
    val bitmap = remember(artPath, targetSize) {
        artPath?.let { WidgetArtworkCache.decode(it, context, targetSize) }
    }

    Box(modifier = modifier) {
        if (bitmap != null) {
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(cornerRadius),
            )
        } else {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(cornerRadius)
                    .background(palette.artworkFallback),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.music_note),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(palette.onSurfaceVariant),
                    modifier = GlanceModifier.size(fallbackIconSize),
                )
            }
        }
    }
}

@Composable
internal fun WidgetControlButton(
    modifier: GlanceModifier,
    action: Action,
    @DrawableRes icon: Int,
    contentDescription: String,
    backgroundColor: ColorProvider,
    contentColor: ColorProvider,
    cornerRadius: Dp,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier = modifier
            .background(backgroundColor)
            .cornerRadius(cornerRadius)
            .clickable(action),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(icon),
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(contentColor),
            modifier = GlanceModifier.size(iconSize),
        )
    }
}


internal fun openVelaAction(context: Context): Action =
    actionStartActivity(
        Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
    )

internal fun playPauseAction(): Action = actionRunCallback<PlayPauseAction>()

internal fun skipNextAction(): Action = actionRunCallback<SkipNextAction>()

internal fun skipPreviousAction(): Action = actionRunCallback<SkipPrevAction>()

internal object VelaWidgetColors {
    // Epsilon Music-inspired Material 3 palette, with separate light and dark
    // schemes so widgets follow the device's appearance setting.
    val providers = ColorProviders(
        light = lightColorScheme(
            primary = Color(0xFF6750A4),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD0BCFF),
            onPrimaryContainer = Color(0xFF21005D),
            secondary = Color(0xFF625B71),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFEADDFF),
            onSecondaryContainer = Color(0xFF21005D),
            surface = Color(0xFFFFFBFE),
            onSurface = Color(0xFF1D1B20),
            onSurfaceVariant = Color(0xFF49454F),
            surfaceVariant = Color(0xFFCAC4D0),
        ),
        dark = darkColorScheme(
            primary = Color(0xFFD0BCFF),
            onPrimary = Color(0xFF381E72),
            primaryContainer = Color(0xFF4F378B),
            onPrimaryContainer = Color(0xFFEADDFF),
            secondary = Color(0xFFCCC2DC),
            onSecondary = Color(0xFF332D41),
            secondaryContainer = Color(0xFF4A4458),
            onSecondaryContainer = Color(0xFFE6E0E9),
            surface = Color(0xFF141218),
            onSurface = Color(0xFFE6E0E9),
            onSurfaceVariant = Color(0xFFCAC4D0),
            surfaceVariant = Color(0xFF49454F),
        ),
    )
}

@Composable
internal fun WidgetExpressiveControlPill(
    state: WidgetPlaybackState,
    palette: WidgetPalette,
    context: Context,
    modifier: GlanceModifier = GlanceModifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(palette.secondaryContainer)
            .cornerRadius(25.dp),
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WidgetControlButton(
                modifier = GlanceModifier.size(44.dp),
                action = skipPreviousAction(),
                icon = R.drawable.skip_previous,
                contentDescription = context.getString(R.string.widget_previous),
                backgroundColor = ColorProvider(Color.Transparent),
                contentColor = palette.onSecondaryContainer,
                cornerRadius = 22.dp,
            )
            WidgetControlButton(
                modifier = GlanceModifier
                    .defaultWeight()
                    .height(44.dp),
                action = playPauseAction(),
                icon = if (state.isPlaying) R.drawable.pause else R.drawable.play,
                contentDescription = context.getString(
                    if (state.isPlaying) R.string.widget_pause else R.string.play,
                ),
                backgroundColor = palette.primaryContainer,
                contentColor = palette.onPrimaryContainer,
                cornerRadius = if (state.isPlaying) 13.dp else 22.dp,
                iconSize = 26.dp,
            )
            WidgetControlButton(
                modifier = GlanceModifier.size(44.dp),
                action = skipNextAction(),
                icon = R.drawable.skip_next,
                contentDescription = context.getString(R.string.next),
                backgroundColor = ColorProvider(Color.Transparent),
                contentColor = palette.onSecondaryContainer,
                cornerRadius = 22.dp,
            )
        }
    }
}

private object WidgetArtworkCache {
    private const val CacheSizeBytes = 4 * 1024 * 1024

    private val cache = object : LruCache<String, Bitmap>(CacheSizeBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun decode(path: String, context: Context, targetSize: Dp): Bitmap? {
        val file = File(path)
        if (!file.exists() || file.length() == 0L) return null

        val targetPx = (targetSize.value * context.resources.displayMetrics.density)
            .toInt()
            .coerceAtLeast(64)
        val cacheKey = "${file.absolutePath}:${file.lastModified()}:$targetPx"
        cache.get(cacheKey)?.let { return it }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds, targetPx, targetPx)
        }
        return BitmapFactory.decodeFile(file.absolutePath, options)?.also {
            cache.put(cacheKey, it)
        }
    }
}

private fun calculateInSampleSize(
    options: BitmapFactory.Options,
    requestedWidth: Int,
    requestedHeight: Int,
): Int {
    var sampleSize = 1
    val width = options.outWidth
    val height = options.outHeight

    if (height > requestedHeight || width > requestedWidth) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while (halfHeight / sampleSize >= requestedHeight && halfWidth / sampleSize >= requestedWidth) {
            sampleSize *= 2
        }
    }

    return sampleSize.coerceAtLeast(1)
}

private fun Color.isDark(): Boolean =
    red * 0.299f + green * 0.587f + blue * 0.114f < 0.52f

private fun Color.blendWith(other: Color, fraction: Float): Color {
    val clampedFraction = fraction.coerceIn(0f, 1f)
    val inverse = 1f - clampedFraction
    return Color(
        red = red * inverse + other.red * clampedFraction,
        green = green * inverse + other.green * clampedFraction,
        blue = blue * inverse + other.blue * clampedFraction,
        alpha = alpha * inverse + other.alpha * clampedFraction,
    )
}

