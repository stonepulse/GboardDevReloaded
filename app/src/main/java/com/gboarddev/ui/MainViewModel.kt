package com.gboarddev.ui

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gboarddev.R
import com.gboarddev.data.db.FlagDiffEngine
import com.gboarddev.data.db.TimeMachineManager
import com.gboarddev.data.db.WatchlistManager
import com.gboarddev.data.dex.GboardDexParser
import com.gboarddev.data.dex.ShizukuFlagReader
import com.gboarddev.data.kb.CuratedKnowledgeBase
import com.gboarddev.data.kb.KnowledgeBaseRepository
import com.gboarddev.data.kb.OtaSyncResult
import com.gboarddev.data.model.FlagCategory
import com.gboarddev.data.model.FlagDiagnosticReport
import com.gboarddev.data.model.FlagDiffResult
import com.gboarddev.data.model.FlagSnapshot
import com.gboarddev.data.model.FlagType
import com.gboarddev.data.model.GboardFlag
import com.gboarddev.data.model.PendingFlagAction
import com.gboarddev.data.model.PopularFeature
import com.gboarddev.data.model.TimeMachineSnapshot
import com.gboarddev.util.AppLanguage
import com.gboarddev.util.FlagApplier
import com.gboarddev.util.FlagProfileImporter
import com.gboarddev.util.IconStyleHelper
import com.gboarddev.util.IconThemeMode
import com.gboarddev.util.ParsedProfileResult
import com.gboarddev.util.ProfileImportPreview
import com.gboarddev.util.LanguageHelper
import com.gboarddev.util.ShizukuActionResult
import com.gboarddev.util.ShizukuHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MainTab(val titleRes: Int) {
    CATEGORIES(R.string.tab_categories),
    POPULAR(R.string.tab_popular),
    DIFF(R.string.tab_diff),
    TIME_MACHINE(R.string.tab_time_machine),
    SETTINGS(R.string.tab_settings)
}

enum class SpecialFilter {
    NONE,
    OVERRIDDEN,
    PENDING
}

data class MainUiState(
    val isLoading: Boolean = true,
    val isSyncingKb: Boolean = false,
    val kbUpdatedAt: String = "",
    val kbSyncStatus: String? = null,
    val otaUrl: String = "",
    val gboardVersionName: String = "",
    val gboardVersionCode: Long = 0L,
    val gboardInfo: GboardDexParser.InstalledGboardInfo? = null,
    val selectedTab: MainTab = MainTab.CATEGORIES,
    val selectedCategory: FlagCategory? = null,
    val specialFilter: SpecialFilter = SpecialFilter.NONE,
    val searchQuery: String = "",
    val isSearchOpen: Boolean = false,
    val searchNameOnly: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val allFlags: List<GboardFlag> = emptyList(),
    val diagnostics: FlagDiagnosticReport = FlagDiagnosticReport(),
    val popularFeatures: List<PopularFeature> = emptyList(),
    val snapshots: List<FlagSnapshot> = emptyList(),
    val latestDiff: FlagDiffResult? = null,
    val watchlistPatterns: List<String> = emptyList(),
    val pendingActions: List<PendingFlagAction> = emptyList(),
    val justAppliedHighlight: Boolean = false,
    val isReviewDialogVisible: Boolean = false,
    val timeMachineSnapshots: List<TimeMachineSnapshot> = emptyList(),
    val activeRestoreTarget: TimeMachineSnapshot? = null,
    val isResetAllDialogVisible: Boolean = false,
    val activeFlagDetail: GboardFlag? = null,
    val userNotes: Map<String, String> = emptyMap(),
    val shizukuAvailable: Boolean = false,
    val shizukuHasPermission: Boolean = false,
    val accessibilityEnabled: Boolean = false,
    val isMinimalIcon: Boolean = false,
    val iconThemeMode: IconThemeMode = IconThemeMode.AUTO,
    val profileImportPreview: ProfileImportPreview? = null,
    val playgroundText: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val diffEngine = FlagDiffEngine(application)
    private val kbRepo = KnowledgeBaseRepository(application)
    private val watchlistManager = WatchlistManager(application)
    private val liveReader = ShizukuFlagReader(application)
    private val timeMachine = TimeMachineManager(application)

    private val _uiState = MutableStateFlow(MainUiState(otaUrl = kbRepo.getOtaUrl()))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var lastLiveReadAt = 0L

    init {
        refreshAll(showLoader = true)
    }

    fun onAppResumed() {
        val ctx = getApplication<Application>()
        _uiState.update {
            it.copy(
                shizukuAvailable = ShizukuHelper.isAvailable(),
                shizukuHasPermission = ShizukuHelper.hasPermission(),
                accessibilityEnabled = FlagApplier.isAccessibilityEnabled(ctx)
            )
        }
        // Automatically re-read live flags when returning to app (throttled to 2.5s)
        val now = System.currentTimeMillis()
        if (now - lastLiveReadAt > 2_500L) {
            refreshAll(showLoader = false)
        }
    }

    fun refreshAll(showLoader: Boolean = false) {
        viewModelScope.launch {
            if (showLoader) {
                _uiState.update { it.copy(isLoading = true) }
            }
            val ctx = getApplication<Application>()
            val info = GboardDexParser.getInstalledGboardInfo(ctx)
            val prevSnapshots = diffEngine.loadAllSnapshots()

            // 1. Live FlagManager V5 read via Shizuku (2,118 flags + OVERRIDE / PHENOTYPE / DEFAULT)
            val liveResult = liveReader.readCurrentState()
            lastLiveReadAt = System.currentTimeMillis()

            val extractedFlags = if (liveResult.flags.isNotEmpty()) {
                liveResult.flags
            } else {
                GboardDexParser.extractSnapshot(ctx)?.flags.orEmpty()
            }

            if (info != null && extractedFlags.isNotEmpty()) {
                val snap = FlagSnapshot(
                    versionCode = info.versionCode,
                    versionName = info.versionName,
                    capturedAtMillis = System.currentTimeMillis(),
                    flags = extractedFlags
                )
                val isNewVersion = prevSnapshots.none { it.versionCode == snap.versionCode }
                diffEngine.saveSnapshot(snap)
                val allSnaps = diffEngine.loadAllSnapshots()
                val diff = if (allSnaps.size >= 2) {
                    diffEngine.computeDiff(older = allSnaps[1], newer = allSnaps[0])
                } else null
                if (isNewVersion && diff != null) {
                    watchlistManager.notifyWatchedChanges(diff)
                }
            }

            val allSnapshots = diffEngine.loadAllSnapshots()
            val diff = if (allSnapshots.size >= 2) {
                diffEngine.computeDiff(older = allSnapshots[1], newer = allSnapshots[0])
            } else null

            val bundle = kbRepo.loadBundle()
            val notes = kbRepo.loadUserNotes()
            val mergedFlags = CuratedKnowledgeBase.mergeWithExtracted(
                bundle = bundle,
                userNotes = notes,
                extracted = extractedFlags
            )

            val diagnostics = CuratedKnowledgeBase.runDiagnostics(
                flags = mergedFlags,
                isLiveFromShizuku = liveResult.isLiveFromShizuku,
                syncedAtMillis = liveResult.capturedAtMillis
            )

            // Refresh activeFlagDetail if open
            val refreshedDetail = _uiState.value.activeFlagDetail?.let { open ->
                mergedFlags.find { it.id == open.id }
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    kbUpdatedAt = bundle.updatedAt,
                    otaUrl = kbRepo.getOtaUrl(),
                    gboardVersionName = info?.versionName ?: ctx.getString(R.string.gboard_not_found),
                    gboardVersionCode = info?.versionCode ?: 0L,
                    gboardInfo = info,
                    allFlags = mergedFlags,
                    diagnostics = diagnostics,
                    popularFeatures = bundle.popularFeatures,
                    snapshots = allSnapshots,
                    latestDiff = diff,
                    watchlistPatterns = watchlistManager.loadPatterns(),
                    timeMachineSnapshots = timeMachine.loadAll(),
                    activeFlagDetail = refreshedDetail,
                    userNotes = notes,
                    shizukuAvailable = ShizukuHelper.isAvailable(),
                    shizukuHasPermission = ShizukuHelper.hasPermission(),
                    accessibilityEnabled = FlagApplier.isAccessibilityEnabled(ctx),
                    isMinimalIcon = IconStyleHelper.getCurrentConfig(ctx).first,
                    iconThemeMode = IconStyleHelper.getCurrentConfig(ctx).second,
                    appLanguage = LanguageHelper.getCurrentLanguage(ctx)
                )
            }
        }
    }

    fun stageFlagChange(flag: GboardFlag, newValue: String?) {
        val isBool = flag.type == FlagType.BOOLEAN ||
            newValue?.equals("true", true) == true ||
            newValue?.equals("false", true) == true
        val action = PendingFlagAction(
            flagId = flag.id,
            currentValue = flag.activeValue,
            newValue = newValue,
            isBoolean = isBool
        )
        _uiState.update { state ->
            val updated = state.pendingActions.filterNot { it.flagId == flag.id } + action
            state.copy(pendingActions = updated, justAppliedHighlight = false)
        }
    }

    fun stagePopularFeature(feature: PopularFeature) {
        val map = _uiState.value.allFlags.associateBy { it.id }
        val newActions = feature.steps.map { step ->
            val f = map[step.flagId]
            val isBool = f?.type == FlagType.BOOLEAN ||
                step.targetValue.equals("true", true) ||
                step.targetValue.equals("false", true)
            PendingFlagAction(
                flagId = step.flagId,
                currentValue = f?.activeValue ?: "—",
                newValue = step.targetValue,
                isBoolean = isBool
            )
        }
        val newIds = newActions.map { it.flagId }.toSet()
        _uiState.update { state ->
            state.copy(
                pendingActions = state.pendingActions.filterNot { it.flagId in newIds } + newActions,
                justAppliedHighlight = false,
                isReviewDialogVisible = true
            )
        }
    }

    fun removePendingAction(flagId: String) {
        _uiState.update { state ->
            state.copy(pendingActions = state.pendingActions.filterNot { it.flagId == flagId })
        }
    }

    fun clearPendingQueue() {
        _uiState.update { it.copy(pendingActions = emptyList(), isReviewDialogVisible = false) }
    }

    fun setReviewDialogVisible(visible: Boolean) {
        val ctx = getApplication<Application>()
        _uiState.update {
            it.copy(
                isReviewDialogVisible = visible,
                accessibilityEnabled = FlagApplier.isAccessibilityEnabled(ctx),
                shizukuAvailable = ShizukuHelper.isAvailable(),
                shizukuHasPermission = ShizukuHelper.hasPermission()
            )
        }
    }

    fun confirmSnapshotAndApply() {
        val state = _uiState.value
        val actions = state.pendingActions
        if (actions.isEmpty()) return

        val ctx = getApplication<Application>()
        val isRu = Locale.getDefault().language.equals("ru", ignoreCase = true)

        // 1. Automatic Time Machine snapshot of all current OVERRIDEs before applying
        val currentOverrides = state.allFlags
            .mapNotNull { f -> f.layers.overrideValue?.let { f.id to it } }
            .toMap()

        val timeFmt = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault()).format(Date())
        val autoTitle = if (isRu) "До изменения (${actions.size}) • $timeFmt"
        else "Pre-apply (${actions.size}) • $timeFmt"
        val summary = actions.joinToString(", ") {
            "${it.flagId}=${it.newValue ?: "CLEAR"}"
        }.take(140)

        val updatedTm = timeMachine.createSnapshot(
            title = autoTitle,
            gboardVersion = state.gboardVersionName,
            isAutoBeforeApply = true,
            triggerSummary = summary,
            currentOverrides = currentOverrides
        )

        _uiState.update {
            it.copy(
                timeMachineSnapshots = updatedTm,
                isReviewDialogVisible = false
            )
        }

        // 2. Execute batch via FlagApplier
        val startedAuto = FlagApplier.executeBatch(ctx, actions) {
            markAppliedAndRefresh()
        }

        if (startedAuto) {
            _uiState.update { it.copy(pendingActions = emptyList()) }
        } else {
            // Manual fallback opened FlagEditor & copied first flag
            markAppliedHighlightOnly()
        }
    }

    private fun markAppliedAndRefresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(pendingActions = emptyList(), justAppliedHighlight = true) }
            delay(150L)
            refreshAll(showLoader = false)
            delay(4000L)
            _uiState.update {
                it.copy(
                    justAppliedHighlight = false,
                    accessibilityEnabled = FlagApplier.isAccessibilityEnabled(getApplication())
                )
            }
        }
    }

    private fun markAppliedHighlightOnly() {
        viewModelScope.launch {
            _uiState.update { it.copy(justAppliedHighlight = true) }
            delay(3500L)
            _uiState.update { it.copy(justAppliedHighlight = false) }
        }
    }

    // --- Time Machine manual & restore ---
    fun createManualSnapshot(customLabel: String) {
        val state = _uiState.value
        val isRu = Locale.getDefault().language.equals("ru", ignoreCase = true)
        val timeFmt = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date())
        val title = customLabel.trim().ifBlank {
            if (isRu) "Снимок $timeFmt" else "Snapshot $timeFmt"
        }
        val currentOverrides = state.allFlags
            .mapNotNull { f -> f.layers.overrideValue?.let { f.id to it } }
            .toMap()

        val updated = timeMachine.createSnapshot(
            title = title,
            gboardVersion = state.gboardVersionName,
            isAutoBeforeApply = false,
            triggerSummary = "${currentOverrides.size} OVERRIDE",
            currentOverrides = currentOverrides
        )
        _uiState.update { it.copy(timeMachineSnapshots = updated) }
    }

    fun deleteTimeMachineSnapshot(id: String) {
        _uiState.update { it.copy(timeMachineSnapshots = timeMachine.deleteSnapshot(id)) }
    }

    fun exportTimeMachineJson(snap: TimeMachineSnapshot): String =
        timeMachine.exportSnapshotJson(snap)

    fun openRestoreConfirmation(snap: TimeMachineSnapshot?) {
        _uiState.update { it.copy(activeRestoreTarget = snap) }
    }

    fun setResetAllDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(isResetAllDialogVisible = visible) }
    }

    fun confirmSnapshotAndResetAllOverrides() {
        val state = _uiState.value
        val ctx = getApplication<Application>()
        val isRu = Locale.getDefault().language.equals("ru", ignoreCase = true)
        val currentOverrides = state.allFlags
            .mapNotNull { f -> f.layers.overrideValue?.let { f.id to it } }
            .toMap()

        val timeFmt = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault()).format(Date())
        val snapTitle = if (isRu) "Перед сбросом на Default • $timeFmt"
        else "Before Reset to Default • $timeFmt"

        val updatedTm = timeMachine.createSnapshot(
            title = snapTitle,
            gboardVersion = state.gboardVersionName,
            isAutoBeforeApply = true,
            triggerSummary = "${currentOverrides.size} OVERRIDE → DEFAULT",
            currentOverrides = currentOverrides
        )

        _uiState.update {
            it.copy(
                timeMachineSnapshots = updatedTm,
                isResetAllDialogVisible = false,
                pendingActions = emptyList()
            )
        }

        val clearAllTask = PendingFlagAction(
            flagId = PendingFlagAction.CLEAR_ALL_SENTINEL,
            currentValue = "${currentOverrides.size} overrides",
            newValue = null
        )
        FlagApplier.executeBatch(ctx, listOf(clearAllTask)) {
            markAppliedAndRefresh()
        }
    }

    fun computeRestoreDelta(snap: TimeMachineSnapshot): List<PendingFlagAction> =
        timeMachine.computeRestoreDelta(snap, _uiState.value.allFlags)

    fun computeOptimalRestorePlan(snap: TimeMachineSnapshot): TimeMachineManager.RestorePlan =
        timeMachine.computeOptimalRestorePlan(snap, _uiState.value.allFlags)

    fun confirmRestoreSnapshot(snap: TimeMachineSnapshot) {
        val plan = computeOptimalRestorePlan(snap)
        _uiState.update {
            it.copy(
                activeRestoreTarget = null,
                pendingActions = plan.actions,
                isReviewDialogVisible = plan.actions.isNotEmpty()
            )
        }
    }

    fun restartGboardViaShizuku() {
        val ctx = getApplication<Application>()
        val isRu = Locale.getDefault().language.equals("ru", ignoreCase = true)
        val msg = when (val res = ShizukuHelper.restartGboard()) {
            ShizukuActionResult.Success -> {
                refreshAll(showLoader = false)
                if (isRu) "Gboard перезапущен и флаги перечитаны" else "Gboard restarted & flags synced"
            }
            ShizukuActionResult.PermissionRequested ->
                if (isRu) "Подтвердите доступ в окне Shizuku" else "Grant permission in Shizuku prompt"
            is ShizukuActionResult.Error -> res.message
        }
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
    }

    fun refreshShizukuStatus() {
        refreshAll(showLoader = false)
    }

    fun switchIconStyle(minimal: Boolean) {
        val theme = _uiState.value.iconThemeMode
        IconStyleHelper.scheduleIconConfig(getApplication(), minimal = minimal, themeMode = theme)
        _uiState.update { it.copy(isMinimalIcon = minimal) }
    }

    fun switchIconTheme(themeMode: IconThemeMode) {
        val minimal = _uiState.value.isMinimalIcon
        IconStyleHelper.scheduleIconConfig(getApplication(), minimal = minimal, themeMode = themeMode)
        _uiState.update { it.copy(iconThemeMode = themeMode) }
    }

    fun clearAllUserNotes() {
        _uiState.value.userNotes.keys.toList().forEach { kbRepo.saveUserNote(it, "") }
        refreshAll(showLoader = false)
    }

    fun addWatchPattern(pattern: String) {
        _uiState.update { it.copy(watchlistPatterns = watchlistManager.addPattern(pattern)) }
    }

    fun removeWatchPattern(pattern: String) {
        _uiState.update { it.copy(watchlistPatterns = watchlistManager.removePattern(pattern)) }
    }

    fun syncKnowledgeBase(customUrl: String? = null) {
        viewModelScope.launch {
            if (!customUrl.isNullOrBlank()) kbRepo.setOtaUrl(customUrl)
            _uiState.update { it.copy(isSyncingKb = true, kbSyncStatus = null) }
            val isRu = Locale.getDefault().language.equals("ru", ignoreCase = true)
            val result = kbRepo.syncFromNetwork(kbRepo.getOtaUrl())
            val statusText = when (result) {
                is OtaSyncResult.Updated ->
                    if (isRu) "База обновлена (${result.updatedAt}, флагов: ${result.flagCount})"
                    else "Base updated (${result.updatedAt}, flags: ${result.flagCount})"
                OtaSyncResult.AlreadyUpToDate ->
                    if (isRu) "Установлена актуальная версия базы" else "Knowledge base is up to date"
                is OtaSyncResult.Error -> "OTA error: ${result.message}"
            }
            _uiState.update { it.copy(isSyncingKb = false, kbSyncStatus = statusText) }
            if (result is OtaSyncResult.Updated) refreshAll(showLoader = false)
        }
    }

    fun saveUserNote(flagId: String, note: String) {
        kbRepo.saveUserNote(flagId, note)
        refreshAll(showLoader = false)
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectCategory(category: FlagCategory?) {
        _uiState.update { it.copy(selectedCategory = category, specialFilter = SpecialFilter.NONE) }
    }

    fun selectSpecialFilter(filter: SpecialFilter) {
        _uiState.update { it.copy(specialFilter = filter, selectedCategory = null) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSearchOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isSearchOpen = open,
                searchQuery = if (!open) "" else it.searchQuery
            )
        }
    }

    fun setSearchNameOnly(nameOnly: Boolean) {
        _uiState.update { it.copy(searchNameOnly = nameOnly) }
    }

    fun setAppLanguage(language: AppLanguage) {
        LanguageHelper.setLanguage(getApplication(), language)
        _uiState.update { it.copy(appLanguage = language) }
    }

    fun openFlagDetail(flag: GboardFlag?) {
        _uiState.update { it.copy(activeFlagDetail = flag) }
    }

    fun openFlagById(flagId: String) {
        val found = _uiState.value.allFlags.find { it.id == flagId }
        if (found != null) {
            _uiState.update { it.copy(activeFlagDetail = found) }
        }
    }

    private var lastParsedProfile: ParsedProfileResult? = null
    private var lastParsedProfileName: String = ""

    fun onProfileFilePicked(uri: Uri) {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    var displayName = uri.lastPathSegment.orEmpty().substringAfterLast('/')
                    ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                        if (c.moveToFirst()) {
                            displayName = c.getString(0) ?: displayName
                        }
                    }
                    val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Unable to open file")
                    displayName.ifBlank { "profile" } to FlagProfileImporter.parse(text, displayName).getOrThrow()
                }
            }
            loaded.onSuccess { (name, parsed) ->
                lastParsedProfile = parsed
                lastParsedProfileName = name
                val preview = FlagProfileImporter.buildPreview(
                    sourceName = name,
                    parsed = parsed,
                    liveFlags = _uiState.value.allFlags,
                    replaceMode = false
                )
                _uiState.update { it.copy(profileImportPreview = preview) }
            }.onFailure { err ->
                Toast.makeText(
                    ctx,
                    ctx.getString(R.string.import_error_toast, err.message ?: "unknown"),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun setProfileImportReplaceMode(replaceMode: Boolean) {
        val parsed = lastParsedProfile ?: return
        val preview = FlagProfileImporter.buildPreview(
            sourceName = lastParsedProfileName,
            parsed = parsed,
            liveFlags = _uiState.value.allFlags,
            replaceMode = replaceMode
        )
        _uiState.update { it.copy(profileImportPreview = preview) }
    }

    fun dismissProfileImportPreview() {
        lastParsedProfile = null
        lastParsedProfileName = ""
        _uiState.update { it.copy(profileImportPreview = null) }
    }

    fun stageImportedProfile(preview: ProfileImportPreview) {
        val combined = preview.toSetOrUpdate + preview.toClearExtra
        if (combined.isEmpty()) {
            dismissProfileImportPreview()
            return
        }
        val merged = _uiState.value.pendingActions.toMutableList()
        for (act in combined) {
            val idx = merged.indexOfFirst { it.flagId == act.flagId }
            if (idx >= 0) merged[idx] = act else merged.add(act)
        }
        dismissProfileImportPreview()
        _uiState.update { it.copy(pendingActions = merged, isReviewDialogVisible = true) }
    }

    fun applyImportedProfileNow(preview: ProfileImportPreview) {
        val combined = preview.toSetOrUpdate + preview.toClearExtra
        dismissProfileImportPreview()
        if (combined.isEmpty()) return
        val state = _uiState.value
        val ctx = getApplication<Application>()
        val isRu = Locale.getDefault().language.equals("ru", ignoreCase = true)
        val currentOverrides = state.allFlags
            .mapNotNull { f -> f.layers.overrideValue?.let { f.id to it } }
            .toMap()
        val timeFmt = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault()).format(Date())
        val autoTitle = if (isRu) "Перед импортом (${preview.sourceName}) • $timeFmt"
        else "Before import (${preview.sourceName}) • $timeFmt"
        val updatedTm = timeMachine.createSnapshot(
            title = autoTitle,
            gboardVersion = state.gboardVersionName,
            isAutoBeforeApply = true,
            triggerSummary = "${preview.format.label} • ${combined.size} ops",
            currentOverrides = currentOverrides
        )
        _uiState.update { it.copy(timeMachineSnapshots = updatedTm, isReviewDialogVisible = false) }
        val startedAuto = FlagApplier.executeBatch(ctx, combined) {
            markAppliedAndRefresh()
        }
        if (!startedAuto) {
            markAppliedHighlightOnly()
        }
    }

    fun updatePlaygroundText(text: String) {
        _uiState.update { it.copy(playgroundText = text) }
    }
}
