package com.gboarddev.util

import com.gboarddev.data.model.FlagType
import com.gboarddev.data.model.GboardFlag
import com.gboarddev.data.model.PendingFlagAction
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

enum class ProfileFileFormat(val label: String) {
    JSON("JSON"),
    TXT("TXT")
}

data class ParsedProfileResult(
    val format: ProfileFileFormat,
    val title: String?,
    /** Map of flagId -> newValue (null means clear override). */
    val entries: Map<String, String?>,
    val skippedLines: Int = 0
)

data class ProfileImportPreview(
    val sourceName: String,
    val format: ProfileFileFormat,
    val title: String?,
    val entries: Map<String, String?>,
    val toSetOrUpdate: List<PendingFlagAction>,
    val toClearExtra: List<PendingFlagAction>,
    val unchangedCount: Int,
    val unknownFlags: List<String>,
    val warningFlags: List<String>,
    val skippedLines: Int,
    val replaceMode: Boolean = false
)

/**
 * Parses both JSON flag profiles (Time Machine `{"overrides": {...}}` or flat `{"flag": value}`)
 * and plain TXT lists (`flag = value`, supporting `#` / `//` comments and `CLEAR`/`null`).
 */
object FlagProfileImporter {

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val flagIdRegex = Regex("^[A-Za-z0-9_.-]{2,140}$")
    private val lineSepRegex = Regex("^\\s*([A-Za-z0-9_.-]+)\\s*[:=]\\s*(.*?)\\s*$")

    private val knownProblematicFlags = setOf(
        "belka_ui",
        "belka_rounded_keyboard",
        "belka_background",
        "open_quick_settings_from_settings_icon",
        "enable_llm_based_grammar_checker",
        "free_cursor_trackpadlike",
        "super_insert",
        "super_insert_vk",
        "super_insert_enable_nesta_submenu",
        "super_insert_nesta_results",
        "super_insert_browsing_history_results",
        "super_insert_enable_dynamic_multi_view"
    )

    fun parse(rawContent: String, fileNameHint: String? = null): Result<ParsedProfileResult> = runCatching {
        val cleaned = rawContent.removePrefix("\uFEFF").trim()
        require(cleaned.isNotEmpty()) { "File is empty" }

        val looksJson = cleaned.startsWith("{") ||
            fileNameHint?.endsWith(".json", ignoreCase = true) == true

        if (looksJson) {
            parseJson(cleaned)
        } else {
            parseTxt(cleaned)
        }
    }

    private fun parseJson(text: String): ParsedProfileResult {
        val root = jsonParser.parseToJsonElement(text) as? JsonObject
            ?: throw IllegalArgumentException("JSON root must be an object")

        val title = (root["title"] as? JsonPrimitive)?.contentOrNull
        val overridesObj = root["overrides"] as? JsonObject ?: root
        val entries = linkedMapOf<String, String?>()
        var skipped = 0

        for ((rawKey, element) in overridesObj) {
            val key = rawKey.trim()
            if (!flagIdRegex.matches(key)) {
                skipped++
                continue
            }
            val value: String? = when (element) {
                is JsonNull -> null
                is JsonPrimitive -> {
                    val v = element.contentOrNull
                    if (v == null || v.equals("CLEAR", ignoreCase = true) || v.equals("<clear>", ignoreCase = true)) {
                        null
                    } else {
                        v
                    }
                }
                else -> {
                    skipped++
                    continue
                }
            }
            entries[key] = value
        }

        require(entries.isNotEmpty()) { "No valid flags found in JSON" }
        return ParsedProfileResult(
            format = ProfileFileFormat.JSON,
            title = title,
            entries = entries,
            skippedLines = skipped
        )
    }

    private fun parseTxt(text: String): ParsedProfileResult {
        val entries = linkedMapOf<String, String?>()
        var skipped = 0

        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//") || line.startsWith(";")) {
                continue
            }
            val match = lineSepRegex.matchEntire(line)
            if (match == null) {
                skipped++
                continue
            }
            val key = match.groupValues[1].trim()
            if (!flagIdRegex.matches(key)) {
                skipped++
                continue
            }
            val rawVal = match.groupValues[2].trim().trim('"')
            val value: String? = if (
                rawVal.equals("CLEAR", ignoreCase = true) ||
                rawVal.equals("<clear>", ignoreCase = true) ||
                rawVal.equals("null", ignoreCase = true) ||
                rawVal.equals("DEFAULT", ignoreCase = true)
            ) {
                null
            } else {
                rawVal
            }
            entries[key] = value
        }

        require(entries.isNotEmpty()) { "No valid 'flag = value' entries found in TXT" }
        return ParsedProfileResult(
            format = ProfileFileFormat.TXT,
            title = null,
            entries = entries,
            skippedLines = skipped
        )
    }

    fun buildPreview(
        sourceName: String,
        parsed: ParsedProfileResult,
        liveFlags: List<GboardFlag>,
        replaceMode: Boolean = false
    ): ProfileImportPreview {
        val liveMap = liveFlags.associateBy { it.id }
        val toSetOrUpdate = mutableListOf<PendingFlagAction>()
        val unknown = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        var unchanged = 0

        for ((flagId, targetVal) in parsed.entries) {
            val live = liveMap[flagId]
            if (live == null) {
                unknown.add(flagId)
            }
            if (flagId in knownProblematicFlags && targetVal != null) {
                warnings.add(flagId)
            }

            val currentOvr = live?.layers?.overrideValue
            val currentFinal = live?.activeValue ?: "—"
            val isBool = live?.type == FlagType.BOOLEAN ||
                targetVal?.equals("true", ignoreCase = true) == true ||
                targetVal?.equals("false", ignoreCase = true) == true

            if (targetVal == null) {
                if (currentOvr != null) {
                    toSetOrUpdate.add(
                        PendingFlagAction(
                            flagId = flagId,
                            currentValue = currentFinal,
                            newValue = null,
                            isBoolean = isBool
                        )
                    )
                } else {
                    unchanged++
                }
            } else if (currentOvr == targetVal) {
                unchanged++
            } else {
                toSetOrUpdate.add(
                    PendingFlagAction(
                        flagId = flagId,
                        currentValue = currentFinal,
                        newValue = targetVal,
                        isBoolean = isBool
                    )
                )
            }
        }

        val toClearExtra = if (replaceMode) {
            liveFlags
                .filter { it.layers.overrideValue != null && it.id !in parsed.entries }
                .map {
                    PendingFlagAction(
                        flagId = it.id,
                        currentValue = it.layers.overrideValue ?: it.activeValue,
                        newValue = null,
                        isBoolean = it.type == FlagType.BOOLEAN
                    )
                }
        } else {
            emptyList()
        }

        return ProfileImportPreview(
            sourceName = sourceName,
            format = parsed.format,
            title = parsed.title,
            entries = parsed.entries,
            toSetOrUpdate = toSetOrUpdate,
            toClearExtra = toClearExtra,
            unchangedCount = unchanged,
            unknownFlags = unknown,
            warningFlags = warnings,
            skippedLines = parsed.skippedLines,
            replaceMode = replaceMode
        )
    }
}
