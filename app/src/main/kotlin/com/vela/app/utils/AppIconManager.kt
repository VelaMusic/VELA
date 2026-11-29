package com.vela.app.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.vela.app.R
import com.vela.app.constants.AppIcon
import com.vela.app.constants.AppIconKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first

/**
 * Switches the launcher icon between the mascot variants (L1-L4) and the
 * legacy Aurora wave mark, using one activity-alias per icon. The alias that
 * is enabled owns the MAIN/LAUNCHER intent-filter; MainActivity itself has
 * no LAUNCHER category, so exactly one alias must stay enabled at all times.
 */
object AppIconManager {
    private fun aliasName(icon: AppIcon): String =
        when (icon) {
            AppIcon.L1 -> ".LauncherL1"
            AppIcon.L2 -> ".LauncherL2"
            AppIcon.L3 -> ".LauncherL3"
            AppIcon.L4 -> ".LauncherL4"
            AppIcon.LEGACY -> ".LauncherLegacy"
        }

    /**
     * Full-square artwork used for the settings picker thumbnails. Must be
     * the *_foreground PNGs: R.mipmap.ic_launcher_l1 etc. resolve at runtime
     * (API 26+) to the adaptive-icon XML in mipmap-anydpi-v26, i.e. an
     * AdaptiveIconDrawable, which Compose's painterResource rejects with
     * "Only VectorDrawables and rasterized asset types are supported".
     * The foreground PNGs have no same-named XML, so they always load as
     * BitmapDrawable. (Launcher/manifest use of @mipmap/ic_launcher_l1 is
     * unaffected — the launcher wants the adaptive icon.)
     */
    fun iconRes(icon: AppIcon): Int =
        when (icon) {
            AppIcon.L1 -> R.mipmap.ic_launcher_l1_foreground
            AppIcon.L2 -> R.mipmap.ic_launcher_l2_foreground
            AppIcon.L3 -> R.mipmap.ic_launcher_l3_foreground
            AppIcon.L4 -> R.mipmap.ic_launcher_l4_foreground
            AppIcon.LEGACY -> R.mipmap.ic_launcher_foreground
        }

    fun currentIcon(context: Context): AppIcon {
        val pm = context.packageManager
        return AppIcon.entries.firstOrNull { icon ->
            pm.getComponentEnabledSetting(componentName(context, icon)) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } ?: AppIcon.L1
    }

    fun setAppIcon(context: Context, icon: AppIcon) {
        val pm = context.packageManager
        for (entry in AppIcon.entries) {
            pm.setComponentEnabledSetting(
                componentName(context, entry),
                if (entry == icon) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                },
                PackageManager.DONT_KILL_APP,
            )
        }
    }

    /**
     * ComponentName does NOT resolve a leading-dot class name against the
     * package (that resolution only happens when the manifest is parsed), so
     * ComponentName(context, ".LauncherL1") looks up the literal class
     * ".LauncherL1" and PackageManager throws "Component class .LauncherL1
     * does not exist". Always qualify with the package name.
     */
    private fun componentName(context: Context, icon: AppIcon): ComponentName =
        ComponentName(context.packageName, "${context.packageName}${aliasName(icon)}")

    /** Re-applies the stored icon choice (L1 when nothing is stored yet). */
    suspend fun syncIconFromPreference(context: Context) {
        val stored = context.dataStore.data.first()[AppIconKey]
        val savedIcon = stored?.let { runCatching { AppIcon.valueOf(it) }.getOrNull() }
        // Legacy is no longer offered in Settings; migrate existing installs to the current default.
        val icon = savedIcon?.takeUnless { it == AppIcon.LEGACY } ?: AppIcon.L1
        if (savedIcon != icon) {
            context.dataStore.edit { preferences ->
                preferences[AppIconKey] = icon.name
            }
        }
        setAppIcon(context, icon)
    }
}
