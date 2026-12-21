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
     * Verified live on Pixel 11 Pro XL (Gboard 18.8.4 beta):
     * Uses Intent #2 from original Gboard_Dev's `openDeveloperOptionsAndExit`:
     * omits ENTER_PREF_HEADER / FRAGMENT_HEADER_PREFERENCE_KEY (which crash with
     * Resources$NotFoundException when resource IDs change across Gboard builds)
     * and passes gboard_hub_open_developer_options=true + DeveloperSettingsFragment.
     */
    fun openFlagEditor(context: Context, flagToCopy: String? = null) {
        if (!flagToCopy.isNullOrBlank()) {
            copyToClipboard(context, "Gboard Flag", flagToCopy)
        }

        val intent = Intent().apply {
            component = ComponentName(GboardDexParser.GBOARD_PACKAGE, SETTINGS_ACTIVITY)
            putExtra(":settings:fragment_args_key", "settings_header_developer_options>root")
            putExtra(":android:show_fragment", DEV_FRAGMENT)
            putExtra(":settings:show_fragment", DEV_FRAGMENT)
            putExtra("gboard_hub_open_developer_options", true)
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
