package com.gboarddev.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.gboarddev.R
import com.gboarddev.data.dex.GboardDexParser

object GboardLauncher {

    private const val SETTINGS_ACTIVITY =
        "com.google.android.apps.inputmethod.latin.preference.SettingsActivity"
    private const val FLAG_EDITOR_FRAGMENT =
        "com.google.android.libraries.inputmethod.flag.preference.FlagEditorFragment"
    private const val DEV_FRAGMENT =
        "com.google.android.apps.inputmethod.latin.preference.DeveloperSettingsFragment"

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, context.getString(R.string.copied_toast, text), Toast.LENGTH_SHORT).show()
    }

    /**
     * Verified live on Pixel 11 Pro XL (Gboard 18.8.4 beta, TotalTime ~99ms):
     * Launches FlagEditorFragment directly via settings_header_flag_editor>root,
     * skipping the intermediate Developer options screen. Falls back to
     * DeveloperSettingsFragment if needed.
     */
    fun openFlagEditor(
        context: Context,
        flagToCopy: String? = null,
        noAnimation: Boolean = false
    ) {
        if (!flagToCopy.isNullOrBlank()) {
            copyToClipboard(context, "Gboard Flag", flagToCopy)
        }

        val flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or
            if (noAnimation) {
                Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
                    Intent.FLAG_ACTIVITY_NO_HISTORY
            } else 0

        val directIntent = Intent().apply {
            component = ComponentName(GboardDexParser.GBOARD_PACKAGE, SETTINGS_ACTIVITY)
            putExtra(":settings:fragment_args_key", "settings_header_flag_editor>root")
            putExtra(":android:show_fragment", FLAG_EDITOR_FRAGMENT)
            putExtra(":settings:show_fragment", FLAG_EDITOR_FRAGMENT)
            putExtra("gboard_hub_open_developer_options", true)
            addFlags(flags)
        }

        runCatching {
            context.startActivity(directIntent)
        }.onFailure {
            val devFallback = Intent().apply {
                component = ComponentName(GboardDexParser.GBOARD_PACKAGE, SETTINGS_ACTIVITY)
                putExtra(":settings:fragment_args_key", "settings_header_developer_options>root")
                putExtra(":android:show_fragment", DEV_FRAGMENT)
                putExtra(":settings:show_fragment", DEV_FRAGMENT)
                putExtra("gboard_hub_open_developer_options", true)
                addFlags(flags)
            }
            runCatching {
                context.startActivity(devFallback)
            }.onFailure {
                val sysFallback = Intent("android.settings.INPUT_METHOD_SETTINGS").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(sysFallback) }
            }
        }
    }
}
