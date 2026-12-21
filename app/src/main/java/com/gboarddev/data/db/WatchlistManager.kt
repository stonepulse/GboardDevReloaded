package com.gboarddev.data.db

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.gboarddev.data.model.FlagDiffResult
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Locale

/**
 * Manages user-subscribed flag prefixes (e.g. "free_cursor_") or exact flag IDs
 * and filters FlagDiffResult / sends local notifications when watched flags change.
 */
class WatchlistManager(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val file = File(context.filesDir, "watchlist.json")

    fun loadPatterns(): List<String> {
        if (!file.exists()) return listOf("free_cursor_", "enable_writing_tools", "enable_rambler")
        return runCatching {
            json.decodeFromString<List<String>>(file.readText())
        }.getOrElse { emptyList() }
    }

    fun addPattern(pattern: String): List<String> {
        val clean = pattern.trim()
        if (clean.isEmpty()) return loadPatterns()
        val updated = (loadPatterns() + clean).distinct()
        file.writeText(json.encodeToString(updated))
        return updated
    }

    fun removePattern(pattern: String): List<String> {
        val updated = loadPatterns().filterNot { it == pattern }
        file.writeText(json.encodeToString(updated))
        return updated
    }

    fun matches(flagName: String, patterns: List<String> = loadPatterns()): Boolean {
        return patterns.any { p ->
            flagName.startsWith(p, ignoreCase = true) || flagName.equals(p, ignoreCase = true)
        }
    }

    fun notifyWatchedChanges(diff: FlagDiffResult) {
        val patterns = loadPatterns()
        val hitCount =
            diff.added.count { matches(it.name, patterns) } +
                diff.changed.count { matches(it.name, patterns) } +
                diff.removed.count { matches(it.name, patterns) }

        if (hitCount == 0) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = "gboard_watchlist"
        val isRu = Locale.getDefault().language.equals("ru", ignoreCase = true)

        val channel = NotificationChannel(
            channelId,
            if (isRu) "Обновления флагов Gboard" else "Gboard Flag Updates",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        nm.createNotificationChannel(channel)

        val title = if (isRu) {
            "Gboard ${diff.newVersionName}: изменились флаги из Watchlist"
        } else {
            "Gboard ${diff.newVersionName}: watched flags changed"
        }
        val text = if (isRu) {
            "Затронуто флагов: $hitCount. Откройте Diff версий для деталей."
        } else {
            "$hitCount watched flag(s) changed. Open Version Diff for details."
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .build()

        nm.notify(1001, notification)
    }
}
