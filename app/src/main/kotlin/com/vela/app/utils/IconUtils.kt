package com.vela.app.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.vela.app.constants.AppIcon

object IconUtils {
    /** Launcher uses the current default icon (no legacy variant active). */
    const val LEGACY_OFF = -1
    /** The original legacy icon design (MainActivityLegacy). */
    const val LEGACY_CLASSIC = 0
    /** Additional legacy icon designs (MainActivityLegacy1..3). */
    const val LEGACY_VARIANT_1 = 1
    const val LEGACY_VARIANT_2 = 2
    const val LEGACY_VARIANT_3 = 3

    /** Launcher aliases for the four mascot app icons (L1 is the default). */
    private val mascotAliases = mapOf(
        AppIcon.L1 to "com.vela.app.MainActivityL1",
        AppIcon.L2 to "com.vela.app.MainActivityL2",
        AppIcon.L3 to "com.vela.app.MainActivityL3",
        AppIcon.L4 to "com.vela.app.MainActivityL4",
    )

    private val legacyAliases = mapOf(
        LEGACY_CLASSIC to "com.vela.app.MainActivityLegacy",
        LEGACY_VARIANT_1 to "com.vela.app.MainActivityLegacy1",
        LEGACY_VARIANT_2 to "com.vela.app.MainActivityLegacy2",
        LEGACY_VARIANT_3 to "com.vela.app.MainActivityLegacy3",
    )

    /**
     * Retired launcher entries: the old wave-mark alias and the static L1 alias.
     * These must stay disabled — the mascot aliases above are the only launcher
     * entries now. The old wave-mark icon is never enabled by any path here.
     */
    private val retiredAliases = listOf(
        "com.vela.app.MainActivityAlias",
        "com.vela.app.MainActivityStatic",
    ) + legacyAliases.values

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
        for (alias in retiredAliases) {
            pm.setComponentEnabledSetting(
                ComponentName(context, alias),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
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
     * launcher entry does not match [icon] — e.g. right after the update that
     * retired the old wave-mark alias, or on a device whose icon was toggled
     * before. No-op when already correct, so cold starts never flicker the
     * launcher.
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
        val retiredOk = retiredAliases.all { alias ->
            !isEffectivelyEnabled(alias, false)
        }
        if (!mascotOk || !retiredOk) setAppIcon(context, icon)
    }

    /**
     * True when a legacy icon alias is the currently enabled launcher entry.
     * Used to migrate devices that selected a legacy icon before the legacy
     * variants were removed: their enabled alias points at a stub now, and the
     * app switches them back to the chosen mascot icon on first launch.
     */
    fun legacyIconActive(context: Context): Boolean {
        val pm = context.packageManager
        return legacyAliases.values.any { alias ->
            pm.getComponentEnabledSetting(ComponentName(context, alias)) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
    }

    /** True when the retired wave-mark alias is still the enabled launcher entry. */
    fun oldIconActive(context: Context): Boolean {
        val pm = context.packageManager
        return pm.getComponentEnabledSetting(
            ComponentName(context, "com.vela.app.MainActivityAlias")
        ) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    }

    /**
     * Backwards-compatible entry point. The dynamic/static split and the legacy
     * variants were replaced by the mascot set, so requesting the default
     * restores the default mascot (L1); requesting a legacy variant enables
     * that legacy alias only (kept for devices mid-migration).
     */
    fun setIcon(context: Context, isDynamic: Boolean, legacyVariant: Int) {
        if (legacyVariant == LEGACY_OFF) {
            setAppIcon(context, AppIcon.L1)
            return
        }
        val alias = legacyAliases[legacyVariant] ?: return
        val pm = context.packageManager
        for ((_, mascotAlias) in mascotAliases) {
            pm.setComponentEnabledSetting(
                ComponentName(context, mascotAlias),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
        for (retired in retiredAliases) {
            pm.setComponentEnabledSetting(
                ComponentName(context, retired),
                if (retired == alias) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }

    /** Backwards-compatible boolean overload: legacy on/off with the classic design. */
    @Deprecated("Use setAppIcon(context, icon) instead", ReplaceWith(
        "setIcon(context, isDynamic, if (isLegacy) LEGACY_CLASSIC else LEGACY_OFF)")
    )
    fun setIcon(context: Context, isDynamic: Boolean, isLegacy: Boolean) =
        setIcon(context, isDynamic, if (isLegacy) LEGACY_CLASSIC else LEGACY_OFF)
}
