/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vela.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import com.vela.app.R
import com.vela.app.constants.AppIcon
import com.vela.app.playback.MusicService
import com.vela.app.utils.IconUtils
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * The mascot logo shown on home-screen widgets.
 *
 * The launcher foreground PNGs (`ic_launcher_lX_foreground`) are opaque —
 * each mascot is painted on a solid background (near-black for L1/L2, cream
 * for L3, white for L4) — so they cannot be used as the widget logo: they
 * paint a solid square ("black box") behind the mascot. The transparent
 * variants here (`widget_mascot_l1..l4`, `drawable-nodpi`) were keyed out of
 * those foregrounds with `make_widget_mascots.py` (border-connected
 * background key, so the enclosed eyes stay opaque and the glow fades out
 * instead of being cut off). The launcher adaptive icons are untouched.
 *
 * The logo is resolved at render time from the launcher icon currently
 * selected in Settings > Appearance ([IconUtils.currentAppIcon] reads the
 * enabled `MainActivityLX` alias), never hardcoded to one mascot — so a
 * widget always shows the mascot matching the launcher icon, including
 * after an icon switch without reinstall.
 */
object WidgetMascotLogo {

    /** Transparent widget mascot artwork for one app-icon variant. */
    @DrawableRes
    fun foregroundRes(icon: AppIcon): Int = when (icon) {
        AppIcon.L1 -> R.drawable.widget_mascot_l1
        AppIcon.L2 -> R.drawable.widget_mascot_l2
        AppIcon.L3 -> R.drawable.widget_mascot_l3
        AppIcon.L4 -> R.drawable.widget_mascot_l4
    }

    /** Transparent widget mascot artwork for the currently selected app icon. */
    @DrawableRes
    fun drawableRes(context: Context): Int =
        foregroundRes(IconUtils.currentAppIcon(context))

    /**
     * Re-render every placed widget with the newly selected mascot.
     *
     * Call this right after [IconUtils.setAppIcon] (the app is in the
     * foreground there, so starting the service is allowed). It works even
     * when nothing is playing and [MusicService] is not running:
     *  1. an `ACTION_APPWIDGET_UPDATE` broadcast to every widget receiver
     *     re-runs `onUpdate` (covers the recognizer and playlist widgets,
     *     which render from their own stored state);
     *  2. [VELAWidgetManager.refreshForIconChange] re-renders all music
     *     widgets from the last known playback state, so they pick up the
     *     new mascot without waiting for the next track/state change;
     *  3. if the service is running, a live refresh also updates positions.
     * Every later widget render resolves the logo from the current selection
     * anyway, so a missed refresh self-heals on the next playback update.
     */
    suspend fun refreshAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val appWidgetManager = AppWidgetManager.getInstance(appContext)
        for (receiver in WIDGET_RECEIVERS) {
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(appContext, receiver))
            if (ids.isEmpty()) continue
            appContext.sendBroadcast(
                Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                    component = ComponentName(appContext, receiver)
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
            )
        }
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                appContext, WidgetManagerEntryPoint::class.java
            )
            entryPoint.velaWidgetManager().refreshForIconChange()
        } catch (_: Exception) {
            // Hilt not ready: the broadcast above and the next playback
            // update still pick up the new icon.
        }
        if (MusicService.isRunning) {
            try {
                appContext.startService(
                    Intent(appContext, MusicService::class.java).apply {
                        action = MusicWidgetReceiver.ACTION_UPDATE_WIDGET
                    }
                )
            } catch (_: Exception) {
                // Service could not be started; widgets still refresh via (1) and (2).
            }
        }
    }

    /** Every AppWidgetProvider that renders a home-screen widget. */
    private val WIDGET_RECEIVERS = listOf(
        MusicWidgetReceiver::class.java,
        TurntableWidgetReceiver::class.java,
        VELAAdaptiveWidgetReceiver::class.java,
        VELAModernWidgetReceiver::class.java,
        VELASquareWidgetReceiver::class.java,
        VELAShowcaseWidgetReceiver::class.java,
        VELASlimWidgetReceiver::class.java,
        VELAVinylWidgetReceiver::class.java,
        VELAVintageWidgetReceiver::class.java,
        PlaylistWidgetReceiver::class.java,
        MusicRecognizerWidgetReceiver::class.java,
    )
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetManagerEntryPoint {
    fun velaWidgetManager(): VELAWidgetManager
}
