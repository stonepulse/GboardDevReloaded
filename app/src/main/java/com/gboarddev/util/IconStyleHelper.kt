package com.gboarddev.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class IconThemeMode {
    AUTO,
    LIGHT,
    DARK
}

object IconStyleHelper {

    private const val ALIAS_REGULAR_AUTO = "com.gboarddev.MainActivityRegular"
    private const val ALIAS_MINIMAL_AUTO = "com.gboarddev.MainActivityMinimal"
    private const val ALIAS_REGULAR_LIGHT = "com.gboarddev.MainActivityRegularLight"
    private const val ALIAS_REGULAR_DARK = "com.gboarddev.MainActivityRegularDark"
    private const val ALIAS_MINIMAL_LIGHT = "com.gboarddev.MainActivityMinimalLight"
    private const val ALIAS_MINIMAL_DARK = "com.gboarddev.MainActivityMinimalDark"

    private val ALL_ALIASES = listOf(
        ALIAS_REGULAR_AUTO to (false to IconThemeMode.AUTO),
        ALIAS_MINIMAL_AUTO to (true to IconThemeMode.AUTO),
        ALIAS_REGULAR_LIGHT to (false to IconThemeMode.LIGHT),
        ALIAS_REGULAR_DARK to (false to IconThemeMode.DARK),
        ALIAS_MINIMAL_LIGHT to (true to IconThemeMode.LIGHT),
        ALIAS_MINIMAL_DARK to (true to IconThemeMode.DARK)
    )

    @Volatile
    private var pendingConfig: Pair<Boolean, IconThemeMode>? = null

    private fun getAppliedConfig(context: Context): Pair<Boolean, IconThemeMode> {
        val pm = context.packageManager
        for ((alias, config) in ALL_ALIASES) {
            val state = pm.getComponentEnabledSetting(ComponentName(context.packageName, alias))
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return config
            }
        }
        return false to IconThemeMode.AUTO
    }

    fun getCurrentConfig(context: Context): Pair<Boolean, IconThemeMode> =
        pendingConfig ?: getAppliedConfig(context)

    fun scheduleIconConfig(context: Context, minimal: Boolean, themeMode: IconThemeMode) {
        val desired = minimal to themeMode
        pendingConfig = if (desired == getAppliedConfig(context)) null else desired
    }

    fun applyPendingIfNeeded(context: Context) {
        val target = pendingConfig ?: return
        pendingConfig = null
        if (target != getAppliedConfig(context)) {
            setIconConfig(context, minimal = target.first, themeMode = target.second)
        }
    }

    fun isMinimalEnabled(context: Context): Boolean = getCurrentConfig(context).first

    fun setIconStyle(context: Context, minimal: Boolean) {
        val currentTheme = getCurrentConfig(context).second
        setIconConfig(context, minimal = minimal, themeMode = currentTheme)
    }

    fun setIconTheme(context: Context, themeMode: IconThemeMode) {
        val currentMinimal = getCurrentConfig(context).first
        setIconConfig(context, minimal = currentMinimal, themeMode = themeMode)
    }

    /**
     * Enables the target alias FIRST, then disables all other 5 aliases so launchers
     * never drop the shortcut or retain a stale Day/Night cached bitmap.
     */
    fun setIconConfig(context: Context, minimal: Boolean, themeMode: IconThemeMode) {
        val targetAlias = when {
            !minimal && themeMode == IconThemeMode.AUTO -> ALIAS_REGULAR_AUTO
            minimal && themeMode == IconThemeMode.AUTO -> ALIAS_MINIMAL_AUTO
            !minimal && themeMode == IconThemeMode.LIGHT -> ALIAS_REGULAR_LIGHT
            !minimal && themeMode == IconThemeMode.DARK -> ALIAS_REGULAR_DARK
            minimal && themeMode == IconThemeMode.LIGHT -> ALIAS_MINIMAL_LIGHT
            else -> ALIAS_MINIMAL_DARK
        }
        val pm = context.packageManager
        pm.setComponentEnabledSetting(
            ComponentName(context.packageName, targetAlias),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        for ((alias, _) in ALL_ALIASES) {
            if (alias == targetAlias) continue
            pm.setComponentEnabledSetting(
                ComponentName(context.packageName, alias),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}
