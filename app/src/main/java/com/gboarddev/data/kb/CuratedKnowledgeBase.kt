package com.gboarddev.data.kb

import com.gboarddev.data.model.ExtractedFlagEntry
import com.gboarddev.data.model.FlagCategory
import com.gboarddev.data.model.FlagDiagnosticReport
import com.gboarddev.data.model.FlagType
import com.gboarddev.data.model.GboardFlag
import com.gboarddev.data.model.KnowledgeSource
import com.gboarddev.data.model.LiveFlagLayers

/**
 * Merges offline/OTA curated KnowledgeBaseBundle + user notes + live Shizuku
 * FlagManager V5 layers, and validates dependencies & active overrides.
 */
object CuratedKnowledgeBase {

    fun mergeWithExtracted(
        bundle: KnowledgeBaseBundle,
        userNotes: Map<String, String>,
        extracted: List<ExtractedFlagEntry>
    ): List<GboardFlag> {
        val kbFlags = bundle.flags.associateBy { it.id }

        val dependentsIndex = mutableMapOf<String, MutableList<String>>()
        for (vf in kbFlags.values) {
            for (dep in vf.dependencies) {
                dependentsIndex.getOrPut(dep.targetFlagId) { mutableListOf() }.add(vf.id)
            }
        }

        val merged = linkedMapOf<String, GboardFlag>()

        for (entry in extracted) {
            val curated = kbFlags[entry.name]
            val deps = dependentsIndex[entry.name].orEmpty()
            val note = userNotes[entry.name]

            if (curated != null) {
                val cat = curated.category
                merged[entry.name] = curated.copy(
                    type = if (entry.type != FlagType.UNKNOWN) entry.type else curated.type,
                    defaultValue = entry.layers.defaultValue
                        ?: (if (entry.defaultValue != "—") entry.defaultValue else curated.defaultValue),
                    descriptionRu = note ?: curated.descriptionRu.ifBlank { autoDescribeRu(cat, entry.name) },
                    descriptionEn = note ?: curated.descriptionEn.ifBlank { autoDescribeEn(cat, entry.name) },
                    source = if (note != null) KnowledgeSource.VERIFIED else curated.source,
                    presets = curated.presets.ifEmpty { defaultPresetsFor(entry.type, entry.name) },
                    dependents = deps,
                    layers = entry.layers
                )
            } else {
                val category = categorizeByName(entry.name)
                merged[entry.name] = GboardFlag(
                    id = entry.name,
                    type = entry.type,
                    defaultValue = entry.defaultValue,
                    category = category,
                    descriptionRu = note ?: autoDescribeRu(category, entry.name),
                    descriptionEn = note ?: autoDescribeEn(category, entry.name),
                    source = if (note != null) KnowledgeSource.VERIFIED else KnowledgeSource.AUTO,
                    presets = defaultPresetsFor(entry.type, entry.name),
                    dependents = deps,
                    layers = entry.layers
                )
            }
        }

        // Include all KB flags (2,124+) even when offline without live Shizuku read
        for ((id, vf) in kbFlags) {
            if (id !in merged) {
                merged[id] = vf.copy(
                    descriptionRu = userNotes[id] ?: vf.descriptionRu.ifBlank { autoDescribeRu(vf.category, id) },
                    descriptionEn = userNotes[id] ?: vf.descriptionEn.ifBlank { autoDescribeEn(vf.category, id) },
                    presets = vf.presets.ifEmpty { defaultPresetsFor(vf.type, id) },
                    dependents = dependentsIndex[id].orEmpty(),
                    layers = LiveFlagLayers(defaultValue = vf.defaultValue)
                )
            }
        }

        return merged.values.sortedBy { it.id }
    }

    fun runDiagnostics(
        flags: List<GboardFlag>,
        isLiveFromShizuku: Boolean,
        syncedAtMillis: Long
    ): FlagDiagnosticReport {
        val byId = flags.associateBy { it.id }
        var overridesCount = 0
        var phenotypeCount = 0
        val warnings = mutableListOf<String>()

        val isRu = java.util.Locale.getDefault().language.equals("ru", ignoreCase = true)
        val knownDeadOrIncompatible = mapOf(
            "belka_ui" to ("только Android XR" to "Android XR only"),
            "belka_rounded_keyboard" to ("только Android XR" to "Android XR only"),
            "belka_background" to ("только Android XR" to "Android XR only"),
            "open_quick_settings_from_settings_icon" to ("ломает кнопку настроек в 18.8.4" to "breaks Settings gear in 18.8.4"),
            "enable_llm_based_grammar_checker" to ("защищён от переопределения (allowOverride=false)" to "read-only (allowOverride=false)"),
            "free_cursor_trackpadlike" to ("прыгает в центр экрана без CursorAnchorInfo" to "falls back to screen center without CursorAnchorInfo"),
            "super_insert" to ("не работает на экранной клавиатуре (нет Luzs)" to "unavailable on virtual keyboard (missing Luzs)"),
            "super_insert_vk" to ("не работает на экранной клавиатуре (нет Luzs)" to "unavailable on virtual keyboard (missing Luzs)"),
            "super_insert_enable_nesta_submenu" to ("зависит от вырезанного Super Insert" to "depends on removed Super Insert"),
            "super_insert_nesta_results" to ("зависит от вырезанного Super Insert" to "depends on removed Super Insert"),
            "super_insert_browsing_history_results" to ("зависит от вырезанного Super Insert" to "depends on removed Super Insert"),
            "super_insert_enable_dynamic_multi_view" to ("зависит от вырезанного Super Insert" to "depends on removed Super Insert"),
            "enable_muse" to ("заблокировано сервером (пустой API-ключ)" to "server-blocked (empty API key)"),
            "enable_llm_prediction" to ("удалён из сборки 18.8.4" to "removed from 18.8.4")
        )

        for (flag in flags) {
            val ovr = flag.layers.overrideValue
            if (ovr != null) overridesCount++
            if (flag.layers.phenotypeValue != null) phenotypeCount++

            // Lint known incompatible / XR-only / dead / broken overrides
            if (ovr != null) {
                val reason = knownDeadOrIncompatible[flag.id]
                if (reason != null && ovr != "false") {
                    warnings.add(
                        if (isRu) "${flag.id}: ${reason.first}"
                        else "${flag.id}: ${reason.second}"
                    )
                }
                if (flag.id == "free_cursor_entry_grace_enabled" && ovr == "true") {
                    warnings.add(
                        if (isRu) "free_cursor_entry_grace_enabled=true включает задержку выхода 750/350 мс"
                        else "free_cursor_entry_grace_enabled=true enables 750/350 ms exit grace delay"
                    )
                }
                if (flag.id == "writing_tools_v2_prompt_download_language_code" && ovr.contains(",")) {
                    warnings.add(
                        if (isRu) "writing_tools_v2_prompt_download_language_code='$ovr' ломает загрузку промптов (нужно 'en')"
                        else "writing_tools_v2_prompt_download_language_code='$ovr' breaks prompt downloads (use 'en')"
                    )
                }
                val baseline = flag.layers.phenotypeValue ?: flag.layers.defaultValue
                if (baseline != null && ovr == baseline) {
                    warnings.add(
                        if (isRu) "${flag.id}: избыточный override (совпадает с $baseline)"
                        else "${flag.id}: redundant override (matches $baseline)"
                    )
                }
            }

            // Check dependency consistency when user explicitly overrode a flag to true
            if (flag.dependencies.isNotEmpty() && ovr == "true") {
                for (dep in flag.dependencies) {
                    val parent = byId[dep.targetFlagId] ?: continue
                    if (!parent.activeValue.equals(dep.requiredValue, ignoreCase = true)) {
                        val msg = if (isRu) {
                            "${flag.id} требует ${dep.targetFlagId} = ${dep.requiredValue} (сейчас ${parent.activeValue})"
                        } else {
                            "${flag.id} requires ${dep.targetFlagId} = ${dep.requiredValue} (currently ${parent.activeValue})"
                        }
                        warnings.add(msg)
                    }
                }
            }
        }

        return FlagDiagnosticReport(
            totalFlags = flags.size,
            activeOverridesCount = overridesCount,
            phenotypeCount = phenotypeCount,
            isLiveFromShizuku = isLiveFromShizuku,
            lastSyncedAtMillis = syncedAtMillis,
            dependencyWarnings = warnings
        )
    }

    fun categorizeByName(name: String): FlagCategory {
        val n = name.lowercase()
        return when {
            "free_cursor" in n || "scrub" in n || "spacebar" in n || "cursor_" in n -> FlagCategory.TRACKPAD
            "writing_tools" in n || "writing_helper" in n || "enable_writing" in n ||
                "proofread" in n || "magic_compose" in n || "muse" in n || "llm" in n ||
                "smart_reply" in n || "jarvis" in n || "genai" in n -> FlagCategory.WRITING_TOOLS
            "rambler" in n || "voice" in n || "dictation" in n || "speech" in n ||
                "nga" in n || "audio" in n -> FlagCategory.RAMBLER_VOICE
            "theme" in n || "color" in n || "dynamic_art" in n || "animation" in n ||
                "toolbar" in n || "keycodes" in n || "simplified_header" in n ||
                "access_point" in n || "pill" in n || "highlight" in n ||
                "google_sans" in n || "font" in n || "belka" in n || "gm3" in n ||
                "rounded" in n || "blur" in n || "border" in n -> FlagCategory.THEMES_UI
            "auto_correction" in n || "spell" in n || "multiword" in n ||
                "inline_suggestion" in n || "enable_pk" in n || "pk_" in n ||
                "dynamic_lm" in n || "conv2query" in n || "biasing" in n ||
                "super_insert" in n || "undo_" in n -> FlagCategory.TYPING_AUTOCORRECT
            "emoji" in n || "emojify" in n || "clipboard" in n ||
                "sticker" in n || "gif" in n || "emoticon" in n || "expression" in n -> FlagCategory.EMOJI_CLIPBOARD
            "experiment" in n || "_exp_" in n || "canary" in n || "dogfood" in n ||
                "prototype" in n || "enable_new_" in n || "tflite" in n ||
                "p13n" in n || "disable_if" in n || "fallback" in n -> FlagCategory.EXPERIMENTS
            else -> FlagCategory.SYSTEM_OTHER
        }
    }

    private fun defaultPresetsFor(type: FlagType, name: String): List<String> = when (type) {
        FlagType.BOOLEAN -> listOf("true", "false")
        FlagType.DOUBLE -> listOf("0.0", "0.5", "1.0", "1.5", "2.0", "24.0")
        FlagType.LONG -> if ("millis" in name || name.endsWith("_ms")) {
            listOf("0", "150", "350", "750", "1200", "2000")
        } else {
            listOf("0", "1", "2", "5", "10", "30")
        }
        FlagType.STRING -> if ("language" in name || "locale" in name) {
            listOf("en,ru", "en-US,ru-RU")
        } else emptyList()
        else -> emptyList()
    }

    private fun autoDescribeRu(category: FlagCategory, name: String): String =
        "Флаг раздела «${category.titleRu}»: ${name.replace('_', ' ')}."

    private fun autoDescribeEn(category: FlagCategory, name: String): String =
        "${category.titleEn} flag: ${name.replace('_', ' ')}."
}
