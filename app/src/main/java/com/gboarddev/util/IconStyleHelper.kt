package com.gboarddev.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object IconStyleHelper {

    private const val ALIAS_REGULAR = "com.gboarddev.MainActivityRegular"
    private const val ALIAS_MINIMAL = "com.gboarddev.MainActivityMinimal"

    fun isMinimalEnabled(context: Context): Boolean {
        val pm = context.packageManager
        val state = pm.getComponentEnabledSetting(
            ComponentName(context.packageName, ALIAS_MINIMAL)
        )
        return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    }

    fun setIconStyle(context: Context, minimal: Boolean) {
        val pm = context.packageManager
        val regularComp = ComponentName(context.packageName, ALIAS_REGULAR)
        val minimalComp = ComponentName(context.packageName, ALIAS_MINIMAL)

        pm.setComponentEnabledSetting(
            regularComp,
            if (minimal) PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            else PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        pm.setComponentEnabledSetting(
            minimalComp,
            if (minimal) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    }
}
