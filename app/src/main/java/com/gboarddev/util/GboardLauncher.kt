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
    private const val DEV_FRAGMENT =
        "com.google.android.apps.inputmethod.latin.preference.DeveloperSettingsFragment"

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, context.getString(R.string.copied_toast, text), Toast.LENGTH_SHORT).show()
    }

    /**
     * Opens Gboard's DeveloperSettingsFragment using the exact ENTER_PREF_HEADER
     * + FRAGMENT_HEADER_PREFERENCE_KEY extras used by Gboard's SettingsActivity,
     * with FLAG_ACTIVITY_CLEAR_TASK so an existing root Gboard settings screen
     * cannot swallow the navigation.
     */
    fun openFlagEditor(context: Context, flagToCopy: String? = null) {
        if (!flagToCopy.isNullOrBlank()) {
            copyToClipboard(context, "Gboard Flag", flagToCopy)
        }

        val devHeaderResId = runCatching {
            val res = context.packageManager.getResourcesForApplication(GboardDexParser.GBOARD_PACKAGE)
            res.getIdentifier(
                "settings_header_developer_options",
                "string",
                GboardDexParser.GBOARD_PACKAGE
            )
        }.getOrDefault(0)

        val intent = Intent().apply {
            component = ComponentName(GboardDexParser.GBOARD_PACKAGE, SETTINGS_ACTIVITY)
            if (devHeaderResId != 0) {
                putExtra("ENTER_PREF_HEADER", devHeaderResId)
            }
            putExtra("FRAGMENT_HEADER_PREFERENCE_KEY", "settings_header_developer_options>root")
            putExtra(":settings:fragment_args_key", "gboard_hub_open_developer_options")
            putExtra(":android:show_fragment", DEV_FRAGMENT)
            putExtra(":settings:show_fragment", DEV_FRAGMENT)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }

        runCatching {
            context.startActivity(intent)
        }.onFailure {
            val fallback = Intent("android.settings.INPUT_METHOD_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }
}
