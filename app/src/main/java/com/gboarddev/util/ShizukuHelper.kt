package com.gboarddev.util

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
 * without requiring root access.
 */
object ShizukuHelper {

    private const val REQ_CODE = 4201

    fun isAvailable(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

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
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            ).apply { isAccessible = true }

            val proc = method.invoke(
                null,
                arrayOf("am", "force-stop", GboardDexParser.GBOARD_PACKAGE),
                null,
                null
            ) as Process

            val exit = proc.waitFor()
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
