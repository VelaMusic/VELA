package com.vela.app.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.vela.app.constants.AppIcon

object IconUtils {
    /** Launcher aliases for the four mascot app icons (L1 is the default). */
    private val mascotAliases = mapOf(
        AppIcon.L1 to "com.vela.app.MainActivityL1",
        AppIcon.L2 to "com.vela.app.MainActivityL2",
        AppIcon.L3 to "com.vela.app.MainActivityL3",
        AppIcon.L4 to "com.vela.app.MainActivityL4",
    )

    /**
     * Enable exactly the alias for [icon] and disable every other launcher entry.
     *
     * Component names are fully qualified with the package name: passing a bare
     * class name (".MainActivityL1") makes PackageManager resolve it against the
     * wrong package and the switch silently does nothing (or crashes on some
     * devices). Always use the "com.vela.app.*" form.
     */
    fun setAppIcon(context: Context, icon: AppIcon) {
        val pm = context.packageManager
        for ((value, alias) in mascotAliases) {
            pm.setComponentEnabledSetting(
                ComponentName(context, alias),
                if (value == icon) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }

    /** The mascot icon currently enabled as the launcher entry (L1 if none). */
    fun currentAppIcon(context: Context): AppIcon {
        val pm = context.packageManager
        for ((value, alias) in mascotAliases) {
            if (pm.getComponentEnabledSetting(ComponentName(context, alias)) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            ) return value
        }
        return AppIcon.L1
    }

    /**
     * Enforce the stored icon choice at startup. Only writes when the enabled
     * launcher entry does not match [icon]. No-op when already correct, so cold
     * starts never flicker the launcher.
     *
     * Effective enabled state: an explicitly-set component wins; otherwise the
     * manifest default applies (L1 enabled, everything else disabled).
     */
    fun reconcileAppIcon(context: Context, icon: AppIcon) {
        val pm = context.packageManager
        fun isEffectivelyEnabled(alias: String, manifestDefault: Boolean): Boolean {
            return when (pm.getComponentEnabledSetting(ComponentName(context, alias))) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
                else -> manifestDefault
            }
        }
        val mascotOk = mascotAliases.all { (value, alias) ->
            isEffectivelyEnabled(alias, value == AppIcon.L1) == (value == icon)
        }
        if (!mascotOk) setAppIcon(context, icon)
    }
}
