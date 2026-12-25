package com.gboarddev.util

import android.content.ComponentName
import android.content.pm.PackageManager
import com.gboarddev.data.dex.GboardDexParser
import rikka.shizuku.Shizuku
import java.util.Locale

sealed interface ShizukuActionResult {
    data object Success : ShizukuActionResult
    data object PermissionRequested : ShizukuActionResult
    data class Error(val message: String) : ShizukuActionResult
}

/**
 * Uses Shizuku (shell UID 2000) to force-stop Gboard after flag edits
 * and optionally enable GboardAccessibilityService on demand.
 */
object ShizukuHelper {

    private const val REQ_CODE = 4201

    fun isAvailable(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    private fun runShell(vararg cmd: String): Pair<Int, String> {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        ).apply { isAccessible = true }

        val proc = method.invoke(null, arrayOf(*cmd), null, null) as Process
        val out = proc.inputStream.bufferedReader().use { it.readText() }.trim()
        val exit = proc.waitFor()
        return exit to out
    }

    fun enableAccessibilityServiceOnDemand(componentFlattened: String): Boolean {
        if (!isAvailable() || !hasPermission()) return false
        return runCatching {
            val targetCn = ComponentName.unflattenFromString(componentFlattened) ?: return false
            val (getExit, rawCurrent) = runShell("settings", "get", "secure", "enabled_accessibility_services")
            if (getExit != 0) return false

            val existing = if (rawCurrent.isBlank() || rawCurrent == "null") {
                mutableListOf()
            } else {
                rawCurrent.split(':').map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
            }

            val alreadyPresent = existing.any { entry ->
                ComponentName.unflattenFromString(entry) == targetCn
            }
            if (!alreadyPresent) {
                existing.add(componentFlattened)
                val joined = existing.joinToString(":")
                val (putExit, _) = runShell("settings", "put", "secure", "enabled_accessibility_services", joined)
                if (putExit != 0) return false
            }

            runShell("settings", "put", "secure", "accessibility_enabled", "1")

            val (verifyExit, verifyRaw) = runShell("settings", "get", "secure", "enabled_accessibility_services")
            if (verifyExit != 0) return false
            verifyRaw.split(':').any { entry ->
                ComponentName.unflattenFromString(entry.trim()) == targetCn
            }
        }.getOrDefault(false)
    }

    fun restartGboard(): ShizukuActionResult {
        val isRu = Locale.getDefault().language.equals("ru", ignoreCase = true)
        if (!isAvailable()) {
            return ShizukuActionResult.Error(
                if (isRu) "Shizuku не запущен" else "Shizuku is not running"
            )
        }
        if (!hasPermission()) {
            runCatching { Shizuku.requestPermission(REQ_CODE) }
            return ShizukuActionResult.PermissionRequested
        }

        return runCatching {
            val (exit, _) = runShell("am", "force-stop", GboardDexParser.GBOARD_PACKAGE)
            if (exit == 0) {
                ShizukuActionResult.Success
            } else {
                ShizukuActionResult.Error("am force-stop exited with $exit")
            }
        }.getOrElse { e ->
            ShizukuActionResult.Error(e.localizedMessage ?: "Shizuku error")
        }
    }
}
