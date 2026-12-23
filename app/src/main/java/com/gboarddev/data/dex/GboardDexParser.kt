package com.gboarddev.data.dex

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.gboarddev.data.model.ExtractedFlagEntry
import com.gboarddev.data.model.FlagSnapshot
import com.gboarddev.data.model.FlagType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.ZipFile

/**
 * On-device DEX parser for installed Gboard (com.google.android.inputmethod.latin).
 * Reads public base.apk without root/Shizuku and extracts flag names, types,
 * and default values directly from classes*.dex.
 */
object GboardDexParser {

    const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"

    private val FLAG_NAME_REGEX = Regex(
        "^(free_cursor|enable_|disable_|pref_|writing_tools|rambler|magic_compose|clipboard|emoji|voice_|dictation|scrub_|spacebar_|theme_|dynamic_color)[a-z0-9_]{2,110}$"
    )

    enum class GboardChannel(val label: String) {
        RELEASE("Release"),
        BETA("Beta"),
        ALPHA("Alpha"),
        CANARY("Canary"),
        OTHER("Other")
    }

    data class InstalledGboardInfo(
        val versionCode: Long,
        val versionName: String,
        val shortVersion: String,
        val channel: GboardChannel,
        val installSource: String,
        val processName: String,
        val sourceDir: String
    )

    fun getInstalledGboardInfo(context: Context): InstalledGboardInfo? {
        return try {
            val pm = context.packageManager
            val pkg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(GBOARD_PACKAGE, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(GBOARD_PACKAGE, 0)
            }
            val appInfo = pkg.applicationInfo ?: return null
            val vName = pkg.versionName ?: "unknown"
            val shortV = vName.split(".").take(3).joinToString(".")
            val vLow = vName.lowercase()
            val channel = when {
                "beta" in vLow -> GboardChannel.BETA
                "alpha" in vLow -> GboardChannel.ALPHA
                "canary" in vLow || "dev" in vLow -> GboardChannel.CANARY
                "release" in vLow || "preload" in vLow -> GboardChannel.RELEASE
                else -> GboardChannel.OTHER
            }
            val installerPkg = runCatching {
                pm.getInstallSourceInfo(GBOARD_PACKAGE).installingPackageName
            }.getOrNull()
            val sourceLabel = when (installerPkg) {
                "com.android.vending" -> "Google Play"
                "com.aurora.store" -> "Aurora Store"
                null, "" -> "System / Preload"
                else -> installerPkg
            }
            InstalledGboardInfo(
                versionCode = pkg.longVersionCode,
                versionName = vName,
                shortVersion = shortV,
                channel = channel,
                installSource = sourceLabel,
                processName = appInfo.processName ?: GBOARD_PACKAGE,
                sourceDir = appInfo.sourceDir
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun extractSnapshot(context: Context): FlagSnapshot? = withContext(Dispatchers.IO) {
        val info = getInstalledGboardInfo(context) ?: return@withContext null
        val apkFile = File(info.sourceDir)
        if (!apkFile.canRead()) return@withContext null

        val extracted = linkedMapOf<String, ExtractedFlagEntry>()

        ZipFile(apkFile).use { zip ->
            val dexEntries = zip.entries().asSequence()
                .filter { it.name.endsWith(".dex") }
                .sortedBy { it.name }
                .toList()

            for (entry in dexEntries) {
                val bytes = zip.getInputStream(entry).use { it.readBytes() }
                parseDexFlags(bytes, extracted)
            }
        }

        FlagSnapshot(
            versionCode = info.versionCode,
            versionName = info.versionName,
            capturedAtMillis = System.currentTimeMillis(),
            flags = extracted.values.sortedBy { it.name }
        )
    }

    private fun parseDexFlags(
        data: ByteArray,
        out: MutableMap<String, ExtractedFlagEntry>
    ) {
        if (data.size < 112) return
        if (data[0] != 'd'.code.toByte() || data[1] != 'e'.code.toByte() || data[2] != 'x'.code.toByte()) {
            return
        }

        val buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        val stringIdsSize = buf.getInt(56)
        val stringIdsOff = buf.getInt(60)
        if (stringIdsSize <= 0 || stringIdsOff <= 0) return

        val candidateIds = HashMap<Int, String>(1024)
        for (i in 0 until stringIdsSize) {
            val strOff = buf.getInt(stringIdsOff + i * 4)
            if (strOff <= 0 || strOff >= data.size) continue
            val s = readMutf8At(data, strOff)
            if (s != null && s.length in 5..120 && FLAG_NAME_REGEX.matches(s)) {
                candidateIds[i] = s
                out.putIfAbsent(
                    s,
                    ExtractedFlagEntry(
                        name = s,
                        type = inferTypeFromName(s),
                        defaultValue = "—"
                    )
                )
            }
        }

        // Heuristic pass: scan const-string (0x1a) followed by const* instructions
        var i = 0
        val limit = data.size - 16
        while (i < limit) {
            if ((data[i].toInt() and 0xFF) == 0x1A) {
                val strIdx = ((data[i + 2].toInt() and 0xFF) or ((data[i + 3].toInt() and 0xFF) shl 8))
                val flagName = candidateIds[strIdx]
                if (flagName != null) {
                    val inferred = inspectFollowingConsts(data, i + 4, flagName)
                    if (inferred != null) {
                        out[flagName] = inferred
                    }
                }
                i += 4
            } else {
                i += 2
            }
        }
    }

    private fun inspectFollowingConsts(
        data: ByteArray,
        start: Int,
        flagName: String
    ): ExtractedFlagEntry? {
        val end = minOf(data.size - 6, start + 14)
        var pos = start
        while (pos < end) {
            when (data[pos].toInt() and 0xFF) {
                0x13 -> { // const/16
                    val v = (data[pos + 2].toInt() and 0xFF) or (data[pos + 3].toInt() shl 8)
                    return ExtractedFlagEntry(flagName, FlagType.LONG, v.toString())
                }
                0x16 -> { // const-wide/16
                    val v = (data[pos + 2].toInt() and 0xFF) or (data[pos + 3].toInt() shl 8)
                    return ExtractedFlagEntry(flagName, FlagType.LONG, v.toString())
                }
                0x17 -> { // const-wide/32
                    val v = ByteBuffer.wrap(data, pos + 2, 4).order(ByteOrder.LITTLE_ENDIAN).int
                    return ExtractedFlagEntry(flagName, FlagType.LONG, v.toString())
                }
                0x18 -> { // const-wide (8 bytes -> often double for thresholds)
                    if (pos + 10 <= data.size) {
                        val raw = ByteBuffer.wrap(data, pos + 2, 8).order(ByteOrder.LITTLE_ENDIAN).long
                        val d = java.lang.Double.longBitsToDouble(raw)
                        if (d.isFinite() && d in -1e6..1e6 && d != 0.0) {
                            val formatted = if (d % 1.0 == 0.0) d.toLong().toString() else "%.2f".format(d)
                            return ExtractedFlagEntry(flagName, FlagType.DOUBLE, formatted)
                        }
                    }
                }
                0x69 -> break // sput-object reached
            }
            pos += 2
        }
        return null
    }

    private fun inferTypeFromName(name: String): FlagType = when {
        name.startsWith("enable_") || name.startsWith("disable_") || name.endsWith("_enabled") -> FlagType.BOOLEAN
        name.endsWith("_millisec") || name.endsWith("_ms") || name.endsWith("_count") -> FlagType.LONG
        name.endsWith("_ratio") || name.endsWith("_factor") || name.endsWith("_mm") -> FlagType.DOUBLE
        else -> FlagType.UNKNOWN
    }

    private fun readMutf8At(data: ByteArray, offset: Int): String? {
        var pos = offset
        // Skip ULEB128 utf16_size
        while (pos < data.size && (data[pos].toInt() and 0x80) != 0) {
            pos++
        }
        pos++
        if (pos >= data.size) return null

        var end = pos
        val maxEnd = minOf(data.size, pos + 140)
        while (end < maxEnd && data[end] != 0.toByte()) {
            end++
        }
        if (end == pos || end >= data.size) return null
        return String(data, pos, end - pos, Charsets.UTF_8)
    }
}
