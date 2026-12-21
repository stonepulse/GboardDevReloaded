package com.gboarddev.data.model

import kotlinx.serialization.Serializable
import java.util.Locale

private fun isRussianLocale(): Boolean =
    Locale.getDefault().language.equals("ru", ignoreCase = true)

@Serializable
enum class FlagCategory(
    val titleRu: String,
    val titleEn: String,
    val subtitleRu: String,
    val subtitleEn: String
) {
    TRACKPAD(
        "Трекпад и курсор",
        "Trackpad & Cursor",
        "Free Cursor, скроллинг и задержка выхода",
        "Free Cursor, scrolling & exit delay"
    ),
    WRITING_TOOLS(
        "Writing Tools и AI",
        "Writing Tools & AI",
        "Рерайт, проверка стиля, Muse и LLM",
        "Rewrite, proofread, Muse & LLM"
    ),
    RAMBLER_VOICE(
        "Rambler и голос",
        "Rambler & Voice",
        "Голосовой ввод, Rambler и диктовка",
        "Voice typing, Rambler & dictation"
    ),
    THEMES_UI(
        "Темы, клавиши и вид",
        "Themes, Keys & UI",
        "Google Sans Flex, Belka UI, анимации, клавиши",
        "Google Sans Flex, Belka UI, animations & keys"
    ),
    TYPING_AUTOCORRECT(
        "Ввод и автоисправление",
        "Typing & Autocorrect",
        "Автокоррекция, подсказки, физ. клавиатура",
        "Autocorrect, inline suggestions & physical KB"
    ),
    EMOJI_CLIPBOARD(
        "Эмодзи, стикеры и буфер",
        "Emoji & Clipboard",
        "Emoji Kitchen, Emojify, буфер обмена",
        "Emoji Kitchen, Emojify & clipboard"
    ),
    EXPERIMENTS(
        "Эксперименты",
        "Experiments",
        "A/B-тесты, canary/beta и новые функции",
        "A/B tests, canary/beta & experimental features"
    ),
    SYSTEM_OTHER(
        "Система и телеметрия",
        "System & Telemetry",
        "Промо-баннеры, логи и внутренние флаги",
        "Banners, logging & internal flags"
    );

    fun localizedTitle(): String = if (isRussianLocale()) titleRu else titleEn
}

@Serializable
enum class FlagType {
    BOOLEAN, LONG, DOUBLE, STRING, UNKNOWN
}

@Serializable
enum class KnowledgeSource {
    VERIFIED, AUTO
}

@Serializable
enum class FlagRiskLevel(val labelRu: String, val labelEn: String) {
    SAFE("Безопасно", "Safe"),
    CAUTION("Осторожно", "Caution"),
    DANGEROUS("Опасно", "Risky");

    fun localizedLabel(): String = if (isRussianLocale()) labelRu else labelEn
}

@Serializable
data class FlagDependency(
    val targetFlagId: String,
    val requiredValue: String,
    val reasonRu: String = "",
    val reasonEn: String = ""
) {
    fun localizedReason(): String =
        if (isRussianLocale()) reasonRu.ifBlank { reasonEn } else reasonEn.ifBlank { reasonRu }
}

@Serializable
data class LiveFlagLayers(
    val finalValue: String? = null,
    val defaultValue: String? = null,
    val phenotypeValue: String? = null,
    val overrideValue: String? = null,
    val systemSettingValue: String? = null,
    val oemValue: String? = null
)

@Serializable
data class GboardFlag(
    val id: String,
    val type: FlagType = FlagType.UNKNOWN,
    val defaultValue: String = "—",
    val category: FlagCategory = FlagCategory.SYSTEM_OTHER,
    val descriptionRu: String = "",
    val descriptionEn: String = "",
    val source: KnowledgeSource = KnowledgeSource.AUTO,
    val presets: List<String> = emptyList(),
    val dependencies: List<FlagDependency> = emptyList(),
    val dependents: List<String> = emptyList(),
    val layers: LiveFlagLayers = LiveFlagLayers()
) {
    val activeValue: String
        get() = layers.finalValue ?: layers.overrideValue ?: layers.phenotypeValue ?: defaultValue

    val isOverriddenInGboard: Boolean
        get() = layers.overrideValue != null

    fun localizedDescription(): String =
        if (isRussianLocale()) descriptionRu.ifBlank { descriptionEn }
        else descriptionEn.ifBlank { descriptionRu }

    fun riskLevel(): FlagRiskLevel {
        val n = id.lowercase()
        return when {
            category == FlagCategory.EXPERIMENTS ||
                category == FlagCategory.SYSTEM_OTHER ||
                "backend" in n || "tflite" in n || "disable_if" in n ||
                "fallback" in n || "keycodes" in n || "debug" in n -> FlagRiskLevel.DANGEROUS
            category == FlagCategory.THEMES_UI ||
                category == FlagCategory.EMOJI_CLIPBOARD ||
                "haptic" in n || "animation" in n || "clipboard" in n -> FlagRiskLevel.SAFE
            else -> FlagRiskLevel.CAUTION
        }
    }
}

@Serializable
data class ExtractedFlagEntry(
    val name: String,
    val type: FlagType,
    val defaultValue: String,
    val layers: LiveFlagLayers = LiveFlagLayers()
)

@Serializable
data class FlagSnapshot(
    val versionCode: Long,
    val versionName: String,
    val capturedAtMillis: Long,
    val flags: List<ExtractedFlagEntry>
)

@Serializable
data class ChangedFlagDefault(
    val name: String,
    val type: FlagType,
    val oldDefault: String,
    val newDefault: String
)

@Serializable
data class FlagDiffResult(
    val oldVersionName: String,
    val newVersionName: String,
    val added: List<ExtractedFlagEntry>,
    val removed: List<ExtractedFlagEntry>,
    val changed: List<ChangedFlagDefault>
)

@Serializable
enum class FeatureStability(val labelRu: String, val labelEn: String) {
    STABLE("Стабильно", "Stable"),
    BETA("Бета", "Beta"),
    EXPERIMENTAL("Эксперимент", "Experimental");

    fun localizedLabel(): String = if (isRussianLocale()) labelRu else labelEn
}

@Serializable
data class FeatureFlagStep(
    val flagId: String,
    val targetValue: String,
    val noteRu: String = "",
    val noteEn: String = ""
)

@Serializable
data class PopularFeature(
    val id: String,
    val titleRu: String,
    val titleEn: String = "",
    val summaryRu: String,
    val summaryEn: String = "",
    val stability: FeatureStability,
    val category: FlagCategory,
    val steps: List<FeatureFlagStep>
) {
    fun localizedTitle(): String =
        if (isRussianLocale()) titleRu.ifBlank { titleEn } else titleEn.ifBlank { titleRu }

    fun localizedSummary(): String =
        if (isRussianLocale()) summaryRu.ifBlank { summaryEn } else summaryEn.ifBlank { summaryRu }
}

/**
 * Pending flag modification in the staging queue before user confirms Apply.
 * If newValue == null, this action deletes (clears) the existing OVERRIDE in Gboard.
 */
@Serializable
data class PendingFlagAction(
    val flagId: String,
    val currentValue: String,
    val newValue: String?,
    val isBoolean: Boolean = false
) {
    val isClearOverride: Boolean get() = newValue == null
    val isClearAllOverrides: Boolean get() = flagId == CLEAR_ALL_SENTINEL

    companion object {
        const val CLEAR_ALL_SENTINEL = "__CLEAR_ALL_OVERRIDES__"
    }
}

@Serializable
data class TimeMachineSnapshot(
    val id: String,
    val title: String,
    val createdAtMillis: Long,
    val gboardVersion: String,
    val isAutoBeforeApply: Boolean,
    val triggerSummary: String = "",
    val overrides: Map<String, String>
)

data class FlagDiagnosticReport(
    val totalFlags: Int = 0,
    val activeOverridesCount: Int = 0,
    val phenotypeCount: Int = 0,
    val isLiveFromShizuku: Boolean = false,
    val lastSyncedAtMillis: Long = 0L,
    val dependencyWarnings: List<String> = emptyList()
)
