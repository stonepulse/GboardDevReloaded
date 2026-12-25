package com.gboarddev.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gboarddev.R
import com.gboarddev.data.db.TimeMachineManager
import com.gboarddev.data.dex.GboardDexParser
import com.gboarddev.data.model.FlagCategory
import com.gboarddev.data.model.FlagDiffResult
import com.gboarddev.data.model.FlagRiskLevel
import com.gboarddev.data.model.GboardFlag
import com.gboarddev.data.model.KnowledgeSource
import com.gboarddev.data.model.PendingFlagAction
import com.gboarddev.data.model.PopularFeature
import com.gboarddev.data.model.TimeMachineSnapshot
import com.gboarddev.ui.components.ConnectedMorphButtonGroup
import com.gboarddev.ui.components.ExpressiveActionSplitButton
import com.gboarddev.ui.components.ExpressiveFloatingNavDock
import com.gboarddev.ui.components.ExpressiveGroupedItemSurface
import com.gboarddev.ui.components.ExpressiveHeroActionButton
import com.gboarddev.ui.components.ExpressiveLoadingBadge
import com.gboarddev.ui.components.ExpressiveMorphChip
import com.gboarddev.ui.icons.AppIcons
import com.gboarddev.ui.theme.LocalM3EEmphasizedTypography
import com.gboarddev.ui.theme.M3ETokens
import com.gboarddev.util.AppLanguage
import com.gboarddev.util.IconThemeMode
import com.gboarddev.util.ProfileImportPreview
import com.gboarddev.util.FlagApplier
import com.gboarddev.util.GboardLauncher
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class SemanticPalette(
    val safeBg: Color,
    val safeFg: Color,
    val cautionBg: Color,
    val cautionFg: Color,
    val dangerBg: Color,
    val dangerFg: Color,
    val verifiedBg: Color,
    val verifiedFg: Color,
    val autoBg: Color,
    val autoFg: Color,
    val overrideBg: Color,
    val overrideFg: Color,
    val overrideBorder: Color,
    val pendingBg: Color,
    val pendingFg: Color,
    val pendingBorder: Color,
    val topApplyBeforeBg: Color,
    val topApplyBeforeFg: Color,
    val topAppliedAfterBg: Color,
    val topAppliedAfterFg: Color
)

private val LocalSemanticPalette = staticCompositionLocalOf<SemanticPalette?> { null }

@Composable
private fun rememberSemanticPalette(): SemanticPalette {
    LocalSemanticPalette.current?.let { return it }
    val dark = isSystemInDarkTheme()
    return remember(dark) { buildSemanticPalette(dark) }
}

private fun buildSemanticPalette(dark: Boolean): SemanticPalette = if (dark) {
            SemanticPalette(
                safeBg = Color(0xFF143D24),
                safeFg = Color(0xFF81C995),
                cautionBg = Color(0xFF3E2908),
                cautionFg = Color(0xFFFDD663),
                dangerBg = Color(0xFF471616),
                dangerFg = Color(0xFFF28B82),
                verifiedBg = Color(0xFF1B5E20),
                verifiedFg = Color(0xFFA5D6A7),
                autoBg = Color(0xFF283044),
                autoFg = Color(0xFFB4C5FF),
                overrideBg = Color(0xFF1D2D54),
                overrideFg = Color(0xFF9BB8FF),
                overrideBorder = Color(0xFF5D8BFF),
                pendingBg = Color(0xFF422C08),
                pendingFg = Color(0xFFFFD66B),
                pendingBorder = Color(0xFFF9AB00),
                topApplyBeforeBg = Color(0xFFF9AB00),
                topApplyBeforeFg = Color(0xFF1F1300),
                topAppliedAfterBg = Color(0xFF1E8E3E),
                topAppliedAfterFg = Color(0xFFFFFFFF)
            )
        } else {
            SemanticPalette(
                safeBg = Color(0xFFE6F4EA),
                safeFg = Color(0xFF137333),
                cautionBg = Color(0xFFFEF7E0),
                cautionFg = Color(0xFFB06000),
                dangerBg = Color(0xFFFCE8E6),
                dangerFg = Color(0xFFC5221F),
                verifiedBg = Color(0xFFD7F2DF),
                verifiedFg = Color(0xFF0D652D),
                autoBg = Color(0xFFE8EDFA),
                autoFg = Color(0xFF3949AB),
                overrideBg = Color(0xFFE5EDFF),
                overrideFg = Color(0xFF1B3A9E),
                overrideBorder = Color(0xFF3B6EF6),
                pendingBg = Color(0xFFFFF3D6),
                pendingFg = Color(0xFF8A4B00),
                pendingBorder = Color(0xFFE37400),
                topApplyBeforeBg = Color(0xFFE37400),
                topApplyBeforeFg = Color(0xFFFFFFFF),
                topAppliedAfterBg = Color(0xFF188038),
                topAppliedAfterFg = Color(0xFFFFFFFF)
            )
        }

private data class FlagVisualTone(
    val accent: Color,
    val containerBg: Color,
    val contentFg: Color
)

private fun resolveFlagVisualTone(
    flag: GboardFlag,
    pendingAction: PendingFlagAction?,
    palette: SemanticPalette
): FlagVisualTone {
    val risk = flag.riskLevel()
    return when {
        pendingAction != null -> FlagVisualTone(palette.pendingBorder, palette.pendingBg, palette.pendingFg)
        flag.isOverriddenInGboard -> FlagVisualTone(palette.overrideBorder, palette.overrideBg, palette.overrideFg)
        risk == FlagRiskLevel.DANGEROUS -> FlagVisualTone(palette.dangerFg, palette.dangerBg, palette.dangerFg)
        risk == FlagRiskLevel.SAFE -> FlagVisualTone(palette.safeFg, palette.safeBg, palette.safeFg)
        else -> FlagVisualTone(palette.cautionFg, palette.cautionBg, palette.cautionFg)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GboardDevApp(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val palette = rememberSemanticPalette()
    val emph = LocalM3EEmphasizedTypography.current
    val flagsListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var isPullRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(state.diagnostics.lastSyncedAtMillis) {
        if (isPullRefreshing) isPullRefreshing = false
    }

    val isListScrolled by remember {
        derivedStateOf {
            flagsListState.firstVisibleItemIndex > 0 ||
                flagsListState.firstVisibleItemScrollOffset > 90
        }
    }

    val appBarBg by animateColorAsState(
        targetValue = if (isListScrolled && state.selectedTab == MainTab.CATEGORIES) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = M3ETokens.defaultEffects(),
        label = "topBarBg"
    )

    val fabCorner by animateDpAsState(
        targetValue = if (state.isSearchOpen) 28.dp else M3ETokens.CornerLarge,
        animationSpec = M3ETokens.fastSpatial(),
        label = "fabCorner"
    )

    CompositionLocalProvider(LocalSemanticPalette provides palette) {
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = appBarBg,
                        scrolledContainerColor = appBarBg
                    ),
                    title = {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = emph.titleLargeEmphasized,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                state.gboardInfo?.let { gb ->
                                    GboardChannelBadge(channel = gb.channel, palette = palette)
                                }
                            }
                            val versionPrefix = state.gboardInfo?.let { "Gboard ${it.shortVersion} • " }.orEmpty()
                            val sub = if (state.diagnostics.isLiveFromShizuku) {
                                versionPrefix + stringResource(
                                    R.string.status_live_shizuku,
                                    state.diagnostics.totalFlags,
                                    state.diagnostics.activeOverridesCount
                                )
                            } else {
                                versionPrefix + stringResource(R.string.status_offline_cache, state.allFlags.size)
                            }
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.diagnostics.isLiveFromShizuku) palette.safeFg
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        val hasPending = state.pendingActions.isNotEmpty()
                        val (btnBg, btnFg) = when {
                            hasPending -> palette.topApplyBeforeBg to palette.topApplyBeforeFg
                            state.justAppliedHighlight -> palette.topAppliedAfterBg to palette.topAppliedAfterFg
                            else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                        }
                        val btnLabel = when {
                            hasPending -> stringResource(R.string.top_btn_apply, state.pendingActions.size)
                            state.justAppliedHighlight -> stringResource(R.string.top_btn_applied)
                            else -> stringResource(R.string.top_btn_refresh)
                        }

                        ExpressiveActionSplitButton(
                            label = btnLabel,
                            containerColor = btnBg,
                            contentColor = btnFg,
                            hasPending = hasPending,
                            onPrimaryClick = { vm.setReviewDialogVisible(true) },
                            onRereadLive = { vm.refreshAll(showLoader = false) },
                            onRestartGboard = { vm.restartGboardViaShizuku() },
                            onClearQueue = { vm.clearPendingQueue() }
                        )
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                // Playground is shown ONLY on the first tab (Flags / Categories)
                if (state.selectedTab == MainTab.CATEGORIES) {
                    CollapsiblePlaygroundBar(
                        text = state.playgroundText,
                        onTextChange = vm::updatePlaygroundText,
                        isScrolledCompact = isListScrolled
                    )
                }

                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ExpressiveLoadingBadge(size = 56.dp)
                            Spacer(Modifier.height(14.dp))
                            Text(
                                stringResource(R.string.analyzing_dex),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = {
                            fadeIn(M3ETokens.defaultEffects()) togetherWith fadeOut(M3ETokens.defaultEffects())
                        },
                        label = "tabContent",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            MainTab.CATEGORIES -> CategoriesScreen(
                                state = state,
                                listState = flagsListState,
                                isRefreshing = isPullRefreshing,
                                onRefresh = {
                                    isPullRefreshing = true
                                    vm.refreshAll(showLoader = false)
                                },
                                onSearchChange = vm::updateSearch,
                                onSearchNameOnlyChange = vm::setSearchNameOnly,
                                onCloseSearch = { vm.setSearchOpen(false) },
                                onCategorySelect = vm::selectCategory,
                                onSpecialFilterSelect = vm::selectSpecialFilter,
                                onFlagClick = vm::openFlagDetail
                            )
                            MainTab.POPULAR -> PopularFeaturesScreen(
                                features = state.popularFeatures,
                                onOpenFlag = vm::openFlagById,
                                onStageFeature = vm::stagePopularFeature
                            )
                            MainTab.DIFF -> DiffScreen(
                                gboardInfo = state.gboardInfo,
                                diff = state.latestDiff,
                                snapshotsCount = state.snapshots.size,
                                watchlistPatterns = state.watchlistPatterns,
                                onAddWatchPattern = vm::addWatchPattern,
                                onRemoveWatchPattern = vm::removeWatchPattern,
                                onFlagClick = vm::openFlagById,
                                onRefresh = { vm.refreshAll(showLoader = false) }
                            )
                            MainTab.TIME_MACHINE -> TimeMachineScreen(
                                snapshots = state.timeMachineSnapshots,
                                liveOverridesCount = state.diagnostics.activeOverridesCount,
                                onCreateSnapshot = vm::createManualSnapshot,
                                onRequestRestore = vm::openRestoreConfirmation,
                                onRequestResetAll = { vm.setResetAllDialogVisible(true) },
                                onExportSnapshot = { snap ->
                                    GboardLauncher.copyToClipboard(
                                        context,
                                        "Time Machine JSON",
                                        vm.exportTimeMachineJson(snap)
                                    )
                                },
                                onDeleteSnapshot = vm::deleteTimeMachineSnapshot
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                shizukuAvailable = state.shizukuAvailable,
                                shizukuHasPermission = state.shizukuHasPermission,
                                accessibilityEnabled = state.accessibilityEnabled,
                                isMinimalIcon = state.isMinimalIcon,
                                iconThemeMode = state.iconThemeMode,
                                appLanguage = state.appLanguage,
                                kbUpdatedAt = state.kbUpdatedAt,
                                kbSyncStatus = state.kbSyncStatus,
                                isSyncingKb = state.isSyncingKb,
                                otaUrl = state.otaUrl,
                                onOpenAccessibilitySettings = { FlagApplier.openAccessibilitySettings(context) },
                                onSwitchIconStyle = vm::switchIconStyle,
                                onSwitchIconTheme = vm::switchIconTheme,
                                onSelectLanguage = vm::setAppLanguage,
                                onRefreshShizuku = vm::refreshShizukuStatus,
                                onRestartGboard = vm::restartGboardViaShizuku,
                                onSyncKb = vm::syncKnowledgeBase,
                                onClearNotes = vm::clearAllUserNotes,
                                onPickProfileFile = vm::onProfileFilePicked
                            )
                        }
                    }
                }
            }
        }

        // Morphing Search FAB floating cleanly above the bottom dock on the Flags tab
        if (state.selectedTab == MainTab.CATEGORIES && !state.isLoading) {
            FloatingActionButton(
                onClick = { vm.setSearchOpen(!state.isSearchOpen) },
                shape = RoundedCornerShape(fabCorner),
                containerColor = if (state.isSearchOpen) MaterialTheme.colorScheme.tertiaryContainer
                else MaterialTheme.colorScheme.primaryContainer,
                contentColor = if (state.isSearchOpen) MaterialTheme.colorScheme.onTertiaryContainer
                else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = 110.dp)
            ) {
                if (state.isSearchOpen) {
                    Text("✕", style = emph.titleMediumEmphasized)
                } else {
                    Icon(
                        imageVector = AppIcons.Search,
                        contentDescription = stringResource(R.string.search_fab_desc)
                    )
                }
            }
        }

        // Floating M3 Expressive navigation dock
        ExpressiveFloatingNavDock(
            selectedTab = state.selectedTab,
            onSelectTab = vm::selectTab,
            onReselectCurrentTab = { tab ->
                if (tab == MainTab.CATEGORIES) {
                    scope.launch { flagsListState.animateScrollToItem(0) }
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
    }

    // Top Apply / Sync Confirmation Popup Modal
    if (state.isReviewDialogVisible) {
        ApplyReviewDialog(
            state = state,
            onConfirmApply = vm::confirmSnapshotAndApply,
            onRemoveItem = vm::removePendingAction,
            onClearQueue = vm::clearPendingQueue,
            onRereadLive = {
                vm.setReviewDialogVisible(false)
                vm.refreshAll(showLoader = false)
            },
            onForceRestart = {
                vm.setReviewDialogVisible(false)
                vm.restartGboardViaShizuku()
            },
            onDismiss = { vm.setReviewDialogVisible(false) }
        )
    }

    // Time Machine One-Action Restore Confirmation Dialog
    val restoreTarget = state.activeRestoreTarget
    if (restoreTarget != null) {
        val plan = remember(restoreTarget, state.allFlags) {
            vm.computeOptimalRestorePlan(restoreTarget)
        }
        TimeMachineRestoreDialog(
            snapshot = restoreTarget,
            plan = plan,
            onConfirm = { vm.confirmRestoreSnapshot(restoreTarget) },
            onDismiss = { vm.openRestoreConfirmation(null) }
        )
    }

    if (state.isResetAllDialogVisible) {
        ResetAllToDefaultDialog(
            liveOverridesCount = state.diagnostics.activeOverridesCount,
            onConfirm = vm::confirmSnapshotAndResetAllOverrides,
            onDismiss = { vm.setResetAllDialogVisible(false) }
        )
    }

    val importPreview = state.profileImportPreview
    if (importPreview != null) {
        ProfileImportPreviewDialog(
            preview = importPreview,
            onToggleReplace = vm::setProfileImportReplaceMode,
            onStageOnly = { vm.stageImportedProfile(importPreview) },
            onApplyNow = { vm.applyImportedProfileNow(importPreview) },
            onDismiss = vm::dismissProfileImportPreview
        )
    }

    val activeFlag = state.activeFlagDetail
    if (activeFlag != null) {
        val pendingForFlag = state.pendingActions.find { it.flagId == activeFlag.id }
        val tone = resolveFlagVisualTone(activeFlag, pendingForFlag, palette)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { vm.openFlagDetail(null) },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = M3ETokens.CornerExtraLarge, topEnd = M3ETokens.CornerExtraLarge),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .width(52.dp)
                            .height(5.dp),
                        shape = CircleShape,
                        color = tone.accent
                    ) {}
                }
            }
        ) {
            FlagDetailSheet(
                flag = activeFlag,
                pendingAction = pendingForFlag,
                existingNote = state.userNotes[activeFlag.id].orEmpty(),
                onSaveNote = { note -> vm.saveUserNote(activeFlag.id, note) },
                onWatchFlag = { vm.addWatchPattern(activeFlag.id) },
                onDependencyClick = { depId -> vm.openFlagById(depId) },
                onCopy = { GboardLauncher.copyToClipboard(context, "Flag", activeFlag.id) },
                onStageChange = { newVal ->
                    vm.stageFlagChange(activeFlag, newVal)
                    vm.openFlagDetail(null)
                },
                onStageClearOverride = {
                    vm.stageFlagChange(activeFlag, null)
                    vm.openFlagDetail(null)
                }
            )
        }
    }
}

@Composable
private fun CollapsiblePlaygroundBar(
    text: String,
    onTextChange: (String) -> Unit,
    isScrolledCompact: Boolean
) {
    var isFocused by remember { mutableStateOf(false) }
    var forceExpanded by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val compact = isScrolledCompact && !isFocused && !forceExpanded

    if (compact) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .animateContentSize(animationSpec = M3ETokens.defaultSpatial()),
            shape = RoundedCornerShape(M3ETokens.CornerLargeIncreased),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { forceExpanded = true }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = AppIcons.Keyboard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = text.ifBlank { stringResource(R.string.playground_compact) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .animateContentSize()
                .focusRequester(focusRequester)
                .onFocusChanged { fs ->
                    isFocused = fs.isFocused
                    if (!fs.isFocused && isScrolledCompact) {
                        forceExpanded = false
                    }
                },
            leadingIcon = {
                Icon(
                    imageVector = AppIcons.Keyboard,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = if (text.isNotEmpty()) {
                {
                    IconButton(onClick = { onTextChange("") }) {
                        Text("✕", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else null,
            label = { Text(stringResource(R.string.playground_label)) },
            placeholder = { Text(stringResource(R.string.playground_placeholder)) },
            maxLines = 2,
            shape = MaterialTheme.shapes.large
        )
    }
}

@Composable
private fun ApplyReviewDialog(
    state: MainUiState,
    onConfirmApply: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearQueue: () -> Unit,
    onRereadLive: () -> Unit,
    onForceRestart: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = rememberSemanticPalette()
    val pending = state.pendingActions

    if (pending.isEmpty()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.review_no_pending_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${state.gboardVersionName}\n" +
                            stringResource(
                                R.string.live_stats_summary,
                                state.diagnostics.totalFlags,
                                state.diagnostics.activeOverridesCount,
                                state.diagnostics.phenotypeCount
                            ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (state.diagnostics.dependencyWarnings.isNotEmpty()) {
                        Text(
                            text = stringResource(
                                R.string.dep_warnings_header,
                                state.diagnostics.dependencyWarnings.size
                            ) + "\n" + state.diagnostics.dependencyWarnings.take(4).joinToString("\n"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.dangerFg
                        )
                    }
                    OutlinedButton(onClick = onForceRestart, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.review_restart_btn))
                    }
                }
            },
            confirmButton = {
                Button(onClick = onRereadLive) {
                    Text(stringResource(R.string.review_reread_btn))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.review_cancel))
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.review_modal_title, pending.size)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val shizukuReady = state.shizukuAvailable && state.shizukuHasPermission
                val canAuto = state.accessibilityEnabled || shizukuReady
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (canAuto) palette.safeBg else palette.cautionBg
                ) {
                    Text(
                        text = when {
                            state.accessibilityEnabled -> stringResource(R.string.review_method_auto)
                            shizukuReady -> stringResource(R.string.review_method_ondemand)
                            else -> stringResource(R.string.review_method_manual)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (canAuto) palette.safeFg else palette.cautionFg,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                pending.forEach { act ->
                    val isClearAll = act.isClearAllOverrides
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isClearAll) palette.dangerBg else palette.pendingBg
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isClearAll) {
                                        stringResource(R.string.clear_all_action_label)
                                    } else {
                                        act.flagId
                                    },
                                    fontFamily = if (isClearAll) FontFamily.Default else FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isClearAll) palette.dangerFg else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = when {
                                        isClearAll -> act.currentValue
                                        act.isClearOverride -> "${act.currentValue} → ${stringResource(R.string.clear_override_action)}"
                                        else -> "${act.currentValue} → ${act.newValue}"
                                    },
                                    color = if (isClearAll) palette.dangerFg else palette.pendingFg,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            TextButton(onClick = { onRemoveItem(act.flagId) }) {
                                Text("✕")
                            }
                        }
                    }
                }

                TextButton(onClick = onClearQueue) {
                    Text(stringResource(R.string.review_clear_queue), color = palette.dangerFg)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmApply,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.topApplyBeforeBg,
                    contentColor = palette.topApplyBeforeFg
                ),
                modifier = Modifier.height(44.dp)
            ) {
                Text(
                    stringResource(R.string.review_confirm_btn),
                    style = LocalM3EEmphasizedTypography.current.labelLargeEmphasized
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.review_cancel))
            }
        }
    )
}

@Composable
private fun GboardChannelBadge(
    channel: GboardDexParser.GboardChannel,
    palette: SemanticPalette
) {
    val (bg, fg) = when (channel) {
        GboardDexParser.GboardChannel.RELEASE -> palette.safeBg to palette.safeFg
        GboardDexParser.GboardChannel.BETA -> palette.cautionBg to palette.cautionFg
        GboardDexParser.GboardChannel.ALPHA -> palette.autoBg to palette.autoFg
        GboardDexParser.GboardChannel.CANARY -> palette.dangerBg to palette.dangerFg
        GboardDexParser.GboardChannel.OTHER -> palette.overrideBg to palette.overrideFg
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = channel.label.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoriesScreen(
    state: MainUiState,
    listState: LazyListState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSearchNameOnlyChange: (Boolean) -> Unit,
    onCloseSearch: () -> Unit,
    onCategorySelect: (FlagCategory?) -> Unit,
    onSpecialFilterSelect: (SpecialFilter) -> Unit,
    onFlagClick: (GboardFlag) -> Unit
) {
    val pendingMap = remember(state.pendingActions) {
        state.pendingActions.associateBy { it.flagId }
    }
    val overriddenCount = state.diagnostics.activeOverridesCount
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(state.isSearchOpen) {
        if (state.isSearchOpen) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val filtered = remember(
        state.allFlags,
        state.selectedCategory,
        state.specialFilter,
        state.searchQuery,
        state.searchNameOnly,
        pendingMap
    ) {
        val q = state.searchQuery.trim()
        state.allFlags.filter { flag ->
            val matchCat = when {
                state.specialFilter == SpecialFilter.PENDING -> flag.id in pendingMap
                state.specialFilter == SpecialFilter.OVERRIDDEN -> flag.isOverriddenInGboard
                state.selectedCategory != null -> flag.category == state.selectedCategory
                else -> true
            }
            val matchQuery = when {
                q.isEmpty() -> true
                state.searchNameOnly -> flag.id.contains(q, ignoreCase = true)
                else -> flag.id.contains(q, ignoreCase = true) ||
                    flag.localizedDescription().contains(q, ignoreCase = true)
            }
            matchCat && matchQuery
        }.sortedWith(
            compareBy<GboardFlag>(
                // Modified flags (pending or active OVERRIDE) always float to the top alphabetically
                { !(it.id in pendingMap || it.isOverriddenInGboard) },
                { it.id.lowercase() }
            )
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Distinct elevated Search panel toggled by the bottom-right Search FAB
        AnimatedVisibility(visible = state.isSearchOpen || state.searchQuery.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester),
                        leadingIcon = { Icon(AppIcons.Search, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (state.searchQuery.isNotEmpty()) onSearchChange("")
                                    else onCloseSearch()
                                }
                            ) {
                                Text("✕", style = MaterialTheme.typography.labelLarge)
                            }
                        },
                        placeholder = { Text(stringResource(R.string.search_hint)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large
                    )
                    Spacer(Modifier.height(8.dp))
                    ConnectedMorphButtonGroup(
                        options = listOf(
                            false to stringResource(R.string.search_scope_both),
                            true to stringResource(R.string.search_scope_name_only)
                        ),
                        selected = state.searchNameOnly,
                        onSelect = onSearchNameOnlyChange
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.pendingActions.isNotEmpty()) {
                ExpressiveMorphChip(
                    label = stringResource(R.string.pending_filter, state.pendingActions.size),
                    selected = state.specialFilter == SpecialFilter.PENDING,
                    onClick = { onSpecialFilterSelect(SpecialFilter.PENDING) },
                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            ExpressiveMorphChip(
                label = stringResource(R.string.all_flags, state.allFlags.size),
                selected = state.specialFilter == SpecialFilter.NONE && state.selectedCategory == null,
                onClick = { onCategorySelect(null) }
            )
            if (overriddenCount > 0) {
                ExpressiveMorphChip(
                    label = stringResource(R.string.overridden_filter, overriddenCount),
                    selected = state.specialFilter == SpecialFilter.OVERRIDDEN,
                    onClick = { onSpecialFilterSelect(SpecialFilter.OVERRIDDEN) },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            FlagCategory.entries.forEach { cat ->
                ExpressiveMorphChip(
                    label = cat.localizedTitle(),
                    selected = state.specialFilter == SpecialFilter.NONE && state.selectedCategory == cat,
                    onClick = { onCategorySelect(cat) },
                    leadingIcon = {
                        Icon(
                            imageVector = when (cat) {
                                FlagCategory.TRACKPAD -> AppIcons.Trackpad
                                FlagCategory.WRITING_TOOLS -> AppIcons.WritingTools
                                FlagCategory.RAMBLER_VOICE -> AppIcons.Rambler
                                FlagCategory.THEMES_UI -> AppIcons.VisualTweaks
                                FlagCategory.EXPERIMENTS -> AppIcons.Popular
                                else -> AppIcons.Keyboard
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }

        val pullState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullState,
                    isRefreshing = isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            },
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 22.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }, contentType = { "flag_card" }) { flag ->
                    FlagCard(
                        flag = flag,
                        pendingAction = pendingMap[flag.id],
                        onClick = { onFlagClick(flag) }
                    )
                }
            }

            if (filtered.size > 15) {
                ExpressiveFastScroller(
                    listState = listState,
                    items = filtered,
                    pendingIds = pendingMap.keys,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(bottom = 96.dp)
                )
            }
        }
    }
}

/**
 * Material 3 Expressive draggable fast scrollbar with spring thumb enlargement
 * and floating alphabet / override indicator bubble.
 */
@Composable
private fun ExpressiveFastScroller(
    listState: LazyListState,
    items: List<GboardFlag>,
    pendingIds: Set<String>,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var dragTargetIndex by remember { mutableIntStateOf(-1) }

    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) 14.dp else 6.dp,
        animationSpec = M3ETokens.fastSpatial(),
        label = "thumbWidth"
    )
    val thumbHeight by animateDpAsState(
        targetValue = if (isDragging) 64.dp else 44.dp,
        animationSpec = M3ETokens.fastSpatial(),
        label = "thumbHeight"
    )

    val listFractionState = remember(items.size) {
        derivedStateOf {
            if (items.size <= 1) 0f
            else (listState.firstVisibleItemIndex.toFloat() / (items.size - 1).coerceAtLeast(1))
                .coerceIn(0f, 1f)
        }
    }
    val bubbleChar by remember(items, pendingIds) {
        derivedStateOf {
            if (items.isEmpty()) ""
            else {
                val frac = if (isDragging) dragFraction else listFractionState.value
                val idx = (frac * (items.size - 1)).roundToInt().coerceIn(0, items.lastIndex)
                val flag = items[idx]
                if (flag.id in pendingIds || flag.isOverriddenInGboard) "★"
                else flag.id.firstOrNull()?.uppercaseChar()?.toString().orEmpty()
            }
        }
    }

    // Single deduplicated scroll driver — eliminates coroutine churn & drag jank across 2,100+ items
    LaunchedEffect(isDragging, items.size) {
        if (!isDragging || items.isEmpty()) return@LaunchedEffect
        snapshotFlow { dragTargetIndex }
            .filter { it >= 0 }
            .distinctUntilChanged()
            .collectLatest { idx ->
                listState.scrollToItem(idx.coerceIn(0, items.lastIndex))
            }
    }

    LaunchedEffect(bubbleChar, isDragging) {
        if (isDragging && bubbleChar.isNotEmpty()) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 12.dp, horizontal = 2.dp)
            .width(34.dp)
            .pointerInput(items.size) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val trackPx = size.height.toFloat().coerceAtLeast(1f)
                        val frac = (offset.y / trackPx).coerceIn(0f, 1f)
                        dragFraction = frac
                        dragTargetIndex = (frac * (items.size - 1)).roundToInt()
                    },
                    onDragEnd = {
                        isDragging = false
                        dragTargetIndex = -1
                    },
                    onDragCancel = {
                        isDragging = false
                        dragTargetIndex = -1
                    },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val trackPx = size.height.toFloat().coerceAtLeast(1f)
                        val frac = (change.position.y / trackPx).coerceIn(0f, 1f)
                        dragFraction = frac
                        dragTargetIndex = (frac * (items.size - 1)).roundToInt()
                    }
                )
            }
    ) {
        val trackHeightPx = with(density) { (maxHeight - thumbHeight).coerceAtLeast(1.dp).toPx() }
        val bubbleOffsetXPx = with(density) { -44.dp.roundToPx() }
        val thumbOffsetXPx = with(density) { -2.dp.roundToPx() }

        // Floating index bubble while dragging (offset read in layout phase -> zero drag recomposition)
        if (isDragging && bubbleChar.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset {
                        val frac = if (isDragging) dragFraction else listFractionState.value
                        IntOffset(bubbleOffsetXPx, (frac * trackHeightPx).roundToInt())
                    }
                    .size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 6.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = bubbleChar,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Draggable pill thumb (offset read in layout phase -> locked 120 fps scrubbing)
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset {
                    val frac = if (isDragging) dragFraction else listFractionState.value
                    IntOffset(thumbOffsetXPx, (frac * trackHeightPx).roundToInt())
                }
                .width(thumbWidth)
                .height(thumbHeight),
            shape = CircleShape,
            color = if (isDragging) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        ) {}
    }
}

@Composable
private fun FlagCard(
    flag: GboardFlag,
    pendingAction: PendingFlagAction? = null,
    onClick: () -> Unit
) {
    val palette = rememberSemanticPalette()
    val hasPending = pendingAction != null
    val hasLiveOverride = flag.isOverriddenInGboard

    val risk = remember(flag.id, flag.source, flag.category) { flag.riskLevel() }
    val (riskBg, riskFg) = when (risk) {
        FlagRiskLevel.SAFE -> palette.safeBg to palette.safeFg
        FlagRiskLevel.CAUTION -> palette.cautionBg to palette.cautionFg
        FlagRiskLevel.DANGEROUS -> palette.dangerBg to palette.dangerFg
    }

    val cardColor = when {
        hasPending -> palette.pendingBg
        hasLiveOverride -> palette.overrideBg
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderStroke = when {
        hasPending -> BorderStroke(1.8.dp, palette.pendingBorder)
        hasLiveOverride -> BorderStroke(1.4.dp, palette.overrideBorder)
        else -> null
    }
    val accentBarColor = when {
        hasPending -> palette.pendingBorder
        hasLiveOverride -> palette.overrideBorder
        risk == FlagRiskLevel.DANGEROUS -> palette.dangerFg
        risk == FlagRiskLevel.SAFE -> palette.safeFg
        else -> palette.cautionFg
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(M3ETokens.CornerLargeIncreased),
        border = borderStroke,
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentBarColor)
            )
            Column(modifier = Modifier.padding(14.dp).weight(1f)) {
                Text(
                    text = flag.id,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    softWrap = true
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (flag.source == KnowledgeSource.VERIFIED) palette.verifiedBg else palette.autoBg
                    ) {
                        Text(
                            text = if (flag.source == KnowledgeSource.VERIFIED) "Verified" else "Auto",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (flag.source == KnowledgeSource.VERIFIED) palette.verifiedFg else palette.autoFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = riskBg) {
                        Text(
                            text = risk.localizedLabel(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = riskFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (pendingAction != null) {
                        Surface(shape = RoundedCornerShape(8.dp), color = palette.pendingBorder) {
                            Text(
                                text = stringResource(
                                    R.string.pending_arrow,
                                    pendingAction.currentValue.take(12),
                                    (pendingAction.newValue ?: "CLEAR").take(12)
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else if (hasLiveOverride) {
                        Surface(shape = RoundedCornerShape(8.dp), color = palette.overrideBorder) {
                            Text(
                                text = stringResource(
                                    R.string.modified_arrow,
                                    flag.layers.overrideValue.orEmpty().take(16)
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = flag.localizedDescription(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.active_label, flag.activeValue.take(22)),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (hasLiveOverride) palette.overrideFg else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.default_label, flag.defaultValue.take(18)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (flag.dependencies.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.deps_count, flag.dependencies.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.cautionFg
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlagDetailSheet(
    flag: GboardFlag,
    pendingAction: PendingFlagAction?,
    existingNote: String,
    onSaveNote: (String) -> Unit,
    onWatchFlag: () -> Unit,
    onDependencyClick: (String) -> Unit,
    onCopy: () -> Unit,
    onStageChange: (String) -> Unit,
    onStageClearOverride: () -> Unit
) {
    val palette = rememberSemanticPalette()
    val tone = resolveFlagVisualTone(flag, pendingAction, palette)
    val risk = remember(flag.id, flag.source, flag.category) { flag.riskLevel() }
    val (riskBg, riskFg) = when (risk) {
        FlagRiskLevel.SAFE -> palette.safeBg to palette.safeFg
        FlagRiskLevel.CAUTION -> palette.cautionBg to palette.cautionFg
        FlagRiskLevel.DANGEROUS -> palette.dangerBg to palette.dangerFg
    }
    var customValue by remember(flag.id, pendingAction) {
        mutableStateOf(pendingAction?.newValue ?: flag.activeValue)
    }
    var noteDraft by remember(flag.id, existingNote) { mutableStateOf(existingNote) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        // Material 3 Expressive tonal hero card matching the list card's color coding
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, tone.accent.copy(alpha = 0.7f)),
            colors = CardDefaults.cardColors(containerColor = tone.containerBg)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(tone.accent)
                )
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = flag.id,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${flag.category.localizedTitle()} • ${flag.type.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = tone.contentFg
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (flag.source == KnowledgeSource.VERIFIED) palette.verifiedBg else palette.autoBg
                        ) {
                            Text(
                                text = if (flag.source == KnowledgeSource.VERIFIED) "Verified" else "Auto",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (flag.source == KnowledgeSource.VERIFIED) palette.verifiedFg else palette.autoFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        val riskChipBg = if (riskBg == tone.containerBg) {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                        } else {
                            riskBg
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = riskChipBg) {
                            Text(
                                text = risk.localizedLabel(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = riskFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (pendingAction != null) {
                            Surface(shape = RoundedCornerShape(8.dp), color = palette.pendingBorder) {
                                Text(
                                    text = stringResource(
                                        R.string.pending_arrow,
                                        pendingAction.currentValue.take(12),
                                        (pendingAction.newValue ?: "CLEAR").take(12)
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else if (flag.isOverriddenInGboard) {
                            Surface(shape = RoundedCornerShape(8.dp), color = palette.overrideBorder) {
                                Text(
                                    text = stringResource(
                                        R.string.modified_arrow,
                                        flag.layers.overrideValue.orEmpty().take(16)
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = flag.localizedDescription(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Exact Flag Value Layers — M3 Expressive grouped tonal stack (outer=20dp, inner=4dp)
        Spacer(Modifier.height(14.dp))
        Text(stringResource(R.string.layers_section_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        val sysOrOem = flag.layers.systemSettingValue ?: flag.layers.oemValue
        val layerCount = if (sysOrOem != null) 5 else 4
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ExpressiveGroupedItemSurface(
                index = 0,
                count = layerCount,
                outerRadius = M3ETokens.CornerLargeIncreased,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    LayerValueRow(
                        label = stringResource(R.string.layer_active),
                        value = flag.activeValue,
                        accent = palette.safeFg
                    )
                }
            }
            ExpressiveGroupedItemSurface(
                index = 1,
                count = layerCount,
                outerRadius = M3ETokens.CornerLargeIncreased,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.layer_override),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = flag.layers.overrideValue ?: "—",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (flag.layers.overrideValue != null) palette.overrideFg
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (flag.layers.overrideValue != null) {
                        Surface(
                            shape = RoundedCornerShape(M3ETokens.CornerMedium),
                            color = palette.dangerBg,
                            contentColor = palette.dangerFg,
                            modifier = Modifier
                                .height(38.dp)
                                .clickable(onClick = onStageClearOverride)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.clear_override_action),
                                    style = LocalM3EEmphasizedTypography.current.labelLargeEmphasized,
                                    color = palette.dangerFg,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            ExpressiveGroupedItemSurface(
                index = 2,
                count = layerCount,
                outerRadius = M3ETokens.CornerLargeIncreased,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    LayerValueRow(
                        label = stringResource(R.string.layer_phenotype),
                        value = flag.layers.phenotypeValue ?: "—"
                    )
                }
            }
            ExpressiveGroupedItemSurface(
                index = 3,
                count = layerCount,
                outerRadius = M3ETokens.CornerLargeIncreased,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    LayerValueRow(
                        label = stringResource(R.string.layer_default),
                        value = flag.layers.defaultValue ?: flag.defaultValue
                    )
                }
            }
            if (sysOrOem != null) {
                ExpressiveGroupedItemSurface(
                    index = 4,
                    count = layerCount,
                    outerRadius = M3ETokens.CornerLargeIncreased,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        LayerValueRow(
                            label = stringResource(R.string.layer_system),
                            value = sysOrOem
                        )
                    }
                }
            }
        }

        if (flag.dependencies.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text(stringResource(R.string.dependencies), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                flag.dependencies.forEach { dep ->
                    AssistChip(
                        onClick = { onDependencyClick(dep.targetFlagId) },
                        leadingIcon = {
                            Icon(AppIcons.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("${dep.targetFlagId} = ${dep.requiredValue}") }
                    )
                }
            }
        }

        if (flag.dependents.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.dependents), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                flag.dependents.forEach { depId ->
                    AssistChip(
                        onClick = { onDependencyClick(depId) },
                        leadingIcon = {
                            Icon(AppIcons.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(depId) }
                    )
                }
            }
        }

        if (flag.presets.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.presets_label), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                flag.presets.forEach { preset ->
                    val isSelected = customValue == preset
                    val isDefault = preset == flag.defaultValue
                    val (bg, fg) = when {
                        preset == "true" -> palette.safeBg to palette.safeFg
                        preset == "false" -> palette.dangerBg to palette.dangerFg
                        isSelected && !isDefault -> palette.overrideBg to palette.overrideFg
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurface
                    }
                    ExpressiveMorphChip(
                        label = if (isDefault) "$preset •" else preset,
                        selected = isSelected,
                        onClick = { customValue = preset },
                        selectedContainerColor = bg,
                        selectedContentColor = fg,
                        unselectedContainerColor = bg,
                        unselectedContentColor = fg,
                        borderColor = if (isDefault) palette.overrideBorder.copy(alpha = 0.55f) else Color.Transparent,
                        selectedBorderColor = palette.overrideBorder,
                        monoFont = true
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = customValue,
            onValueChange = { customValue = it },
            label = { Text(stringResource(R.string.value_for_backup)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                label = { Text(stringResource(R.string.note_label)) },
                modifier = Modifier.weight(1f),
                maxLines = 2
            )
            FilledTonalButton(onClick = { onSaveNote(noteDraft) }) {
                Text(stringResource(R.string.save))
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onWatchFlag,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Text(stringResource(R.string.watchlist_add), maxLines = 1)
            }
            OutlinedButton(
                onClick = onCopy,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Icon(AppIcons.Copy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.copy), maxLines = 1)
            }
        }
        Spacer(Modifier.height(10.dp))
        ExpressiveHeroActionButton(
            text = stringResource(R.string.queue_btn),
            onClick = { onStageChange(customValue) },
            height = 52.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LayerValueRow(label: String, value: String, accent: Color? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (accent != null) FontWeight.Bold else FontWeight.Medium,
            color = accent ?: MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TimeMachineScreen(
    snapshots: List<TimeMachineSnapshot>,
    liveOverridesCount: Int,
    onCreateSnapshot: (String) -> Unit,
    onRequestRestore: (TimeMachineSnapshot) -> Unit,
    onRequestResetAll: () -> Unit,
    onExportSnapshot: (TimeMachineSnapshot) -> Unit,
    onDeleteSnapshot: (String) -> Unit
) {
    val palette = rememberSemanticPalette()
    var labelDraft by remember { mutableStateOf("") }
    val fmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(stringResource(R.string.tm_title), style = LocalM3EEmphasizedTypography.current.headlineMediumEmphasized)
            Text(
                stringResource(R.string.tm_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Card(shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.tm_live_overrides_count, liveOverridesCount),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = labelDraft,
                        onValueChange = { labelDraft = it },
                        label = { Text(stringResource(R.string.tm_name_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))
                    ExpressiveHeroActionButton(
                        text = stringResource(R.string.tm_create_now),
                        onClick = {
                            onCreateSnapshot(labelDraft)
                            labelDraft = ""
                        },
                        height = 50.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.5.dp, palette.dangerFg.copy(alpha = 0.7f)),
                colors = CardDefaults.cardColors(containerColor = palette.dangerBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.tm_reset_card_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.dangerFg
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.tm_reset_card_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    ExpressiveHeroActionButton(
                        text = stringResource(R.string.tm_reset_open_btn),
                        onClick = onRequestResetAll,
                        height = 46.dp,
                        containerColor = palette.dangerFg,
                        contentColor = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        items(snapshots.size, key = { snapshots[it].id }) { idx ->
            val snap = snapshots[idx]
            ExpressiveGroupedItemSurface(
                index = idx,
                count = snapshots.size,
                outerRadius = 24.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = snap.title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (snap.isAutoBeforeApply) palette.cautionBg else palette.verifiedBg
                        ) {
                            Text(
                                text = if (snap.isAutoBeforeApply) stringResource(R.string.tm_auto_badge)
                                else stringResource(R.string.tm_manual_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (snap.isAutoBeforeApply) palette.cautionFg else palette.verifiedFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${fmt.format(Date(snap.createdAtMillis))} • ${snap.gboardVersion} • ${snap.overrides.size} OVERRIDE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (snap.triggerSummary.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = snap.triggerSummary,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExpressiveHeroActionButton(
                            text = stringResource(R.string.tm_restore_btn),
                            onClick = { onRequestRestore(snap) },
                            height = 44.dp,
                            modifier = Modifier.weight(1.15f)
                        )
                        FilledTonalButton(
                            onClick = { onExportSnapshot(snap) },
                            modifier = Modifier.height(40.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(stringResource(R.string.backup_export), maxLines = 1)
                        }
                        TextButton(
                            onClick = { onDeleteSnapshot(snap.id) },
                            modifier = Modifier.height(40.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text(
                                stringResource(R.string.backup_delete),
                                color = palette.dangerFg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeMachineRestoreDialog(
    snapshot: TimeMachineSnapshot,
    plan: TimeMachineManager.RestorePlan,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = rememberSemanticPalette()
    val actions = plan.actions

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tm_restore_confirm_title)) },
        text = {
            if (actions.isEmpty()) {
                Text(stringResource(R.string.tm_already_identical))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${snapshot.title}\n" +
                            stringResource(R.string.tm_restore_delta_info, plan.deltaCount),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    val isReplay = plan.strategy == TimeMachineManager.RestoreStrategy.CLEAR_ALL_AND_REPLAY
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isReplay) palette.verifiedBg else palette.autoBg
                    ) {
                        Text(
                            text = if (isReplay) {
                                stringResource(
                                    R.string.tm_strategy_clear_replay,
                                    plan.targetOverridesCount,
                                    plan.estimatedSeconds
                                )
                            } else {
                                stringResource(
                                    R.string.tm_strategy_delta,
                                    actions.size,
                                    plan.estimatedSeconds
                                )
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isReplay) palette.verifiedFg else palette.autoFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    actions.take(25).forEach { act ->
                        Text(
                            text = if (act.isClearAllOverrides) {
                                "• ${stringResource(R.string.clear_all_action_label)}"
                            } else {
                                "• ${act.flagId}: ${act.currentValue} → ${act.newValue ?: "CLEAR"}"
                            },
                            fontFamily = if (act.isClearAllOverrides) FontFamily.Default else FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (actions.isNotEmpty()) {
                Button(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        stringResource(R.string.tm_restore_btn),
                        style = LocalM3EEmphasizedTypography.current.labelLargeEmphasized
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.review_cancel))
            }
        }
    )
}

@Composable
private fun ResetAllToDefaultDialog(
    liveOverridesCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = rememberSemanticPalette()
    var guardChecked by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.tm_reset_dialog_title),
                color = palette.dangerFg
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.tm_reset_dialog_body, liveOverridesCount),
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.dangerBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { guardChecked = !guardChecked }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = guardChecked,
                            onCheckedChange = { guardChecked = it }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.tm_reset_guard_check),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = guardChecked,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.dangerFg,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(44.dp)
            ) {
                Text(
                    stringResource(R.string.tm_reset_confirm_btn),
                    style = LocalM3EEmphasizedTypography.current.labelLargeEmphasized
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.review_cancel))
            }
        }
    )
}

@Composable
private fun PopularFeaturesScreen(
    features: List<PopularFeature>,
    onOpenFlag: (String) -> Unit,
    onStageFeature: (PopularFeature) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.popular_title),
                style = LocalM3EEmphasizedTypography.current.headlineMediumEmphasized
            )
            Text(
                text = stringResource(R.string.popular_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(features, key = { it.id }) { feature ->
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = feature.localizedTitle(),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = feature.stability.localizedLabel(),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = feature.localizedSummary(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    feature.steps.forEach { step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFlag(step.flagId) }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${step.flagId} → ${step.targetValue}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ExpressiveHeroActionButton(
                        text = stringResource(R.string.queue_all_btn, feature.steps.size),
                        onClick = { onStageFeature(feature) },
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiffScreen(
    gboardInfo: GboardDexParser.InstalledGboardInfo?,
    diff: FlagDiffResult?,
    snapshotsCount: Int,
    watchlistPatterns: List<String>,
    onAddWatchPattern: (String) -> Unit,
    onRemoveWatchPattern: (String) -> Unit,
    onFlagClick: (String) -> Unit,
    onRefresh: () -> Unit
) {
    val palette = rememberSemanticPalette()
    var watchDraft by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.diff_title), style = LocalM3EEmphasizedTypography.current.headlineMediumEmphasized)
                    Text(
                        text = stringResource(R.string.diff_snapshots, snapshotsCount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ExpressiveHeroActionButton(
                    text = stringResource(R.string.diff_refresh),
                    onClick = onRefresh,
                    height = 44.dp
                )
            }
        }

        if (gboardInfo != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.gboard_info_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            GboardChannelBadge(channel = gboardInfo.channel, palette = palette)
                        }
                        HorizontalDivider()
                        LayerValueRow(stringResource(R.string.gboard_version_label), gboardInfo.versionName)
                        LayerValueRow(stringResource(R.string.gboard_build_label), gboardInfo.versionCode.toString())
                        LayerValueRow(stringResource(R.string.gboard_source_label), gboardInfo.installSource)
                        LayerValueRow(stringResource(R.string.gboard_process_label), gboardInfo.processName)
                    }
                }
            }
        }

        item {
            Card(shape = MaterialTheme.shapes.large) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        stringResource(R.string.watchlist_title, watchlistPatterns.size),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        watchlistPatterns.forEach { p ->
                            InputChip(
                                selected = true,
                                onClick = { onRemoveWatchPattern(p) },
                                label = { Text(p, fontFamily = FontFamily.Monospace) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = watchDraft,
                            onValueChange = { watchDraft = it },
                            placeholder = { Text(stringResource(R.string.watchlist_hint)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        FilledTonalButton(
                            onClick = {
                                onAddWatchPattern(watchDraft)
                                watchDraft = ""
                            }
                        ) {
                            Text(stringResource(R.string.watchlist_add))
                        }
                    }
                }
            }
        }

        if (diff == null) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            stringResource(R.string.diff_empty_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.diff_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "${diff.oldVersionName} → ${diff.newVersionName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                Text(
                    stringResource(R.string.diff_changed, diff.changed.size),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(diff.changed) { ch ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFlagClick(ch.name) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(ch.name, fontFamily = FontFamily.Monospace)
                        Text(
                            "${ch.oldDefault} → ${ch.newDefault}",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            item {
                Text(
                    stringResource(R.string.diff_added, diff.added.size),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(diff.added.take(50)) { added ->
                Text(
                    text = "+ ${added.name} (${added.defaultValue})",
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFlagClick(added.name) }
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    shizukuAvailable: Boolean,
    shizukuHasPermission: Boolean,
    accessibilityEnabled: Boolean,
    isMinimalIcon: Boolean,
    iconThemeMode: IconThemeMode,
    appLanguage: AppLanguage,
    kbUpdatedAt: String,
    kbSyncStatus: String?,
    isSyncingKb: Boolean,
    otaUrl: String,
    onOpenAccessibilitySettings: () -> Unit,
    onSwitchIconStyle: (Boolean) -> Unit,
    onSwitchIconTheme: (IconThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRefreshShizuku: () -> Unit,
    onRestartGboard: () -> Unit,
    onSyncKb: (String) -> Unit,
    onClearNotes: () -> Unit,
    onPickProfileFile: (android.net.Uri) -> Unit
) {
    val palette = rememberSemanticPalette()
    var editableUrl by remember(otaUrl) { mutableStateOf(otaUrl) }
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onPickProfileFile(uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(stringResource(R.string.settings_title), style = LocalM3EEmphasizedTypography.current.headlineMediumEmphasized)
        }
        item {
            // Services group (outer=24dp, inner=4dp)
            val shizukuConnected = shizukuAvailable && shizukuHasPermission
            val autoReady = accessibilityEnabled || shizukuConnected
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ExpressiveGroupedItemSurface(index = 0, count = 2) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.a11y_section_title),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(M3ETokens.CornerSmall),
                                color = if (autoReady) palette.safeBg else palette.dangerBg
                            ) {
                                Text(
                                    text = "● " + when {
                                        accessibilityEnabled -> stringResource(R.string.status_connected_idle)
                                        shizukuConnected -> stringResource(R.string.status_on_demand)
                                        else -> stringResource(R.string.status_disconnected)
                                    },
                                    style = LocalM3EEmphasizedTypography.current.labelMediumEmphasized,
                                    color = if (autoReady) palette.safeFg else palette.dangerFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (!accessibilityEnabled && shizukuConnected) stringResource(R.string.a11y_ondemand_desc)
                            else stringResource(R.string.a11y_service_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onRefreshShizuku,
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text(stringResource(R.string.diff_refresh), maxLines = 1)
                            }
                            ExpressiveHeroActionButton(
                                text = stringResource(R.string.a11y_open_settings),
                                onClick = onOpenAccessibilitySettings,
                                height = 46.dp,
                                containerColor = if (!autoReady) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (!autoReady) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                ExpressiveGroupedItemSurface(index = 1, count = 2) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.shizuku_section),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(M3ETokens.CornerSmall),
                                color = when {
                                    shizukuConnected -> palette.safeBg
                                    shizukuAvailable -> palette.cautionBg
                                    else -> palette.dangerBg
                                }
                            ) {
                                Text(
                                    text = "● " + if (shizukuConnected) stringResource(R.string.status_connected)
                                    else stringResource(R.string.status_disconnected),
                                    style = LocalM3EEmphasizedTypography.current.labelMediumEmphasized,
                                    color = when {
                                        shizukuConnected -> palette.safeFg
                                        shizukuAvailable -> palette.cautionFg
                                        else -> palette.dangerFg
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                shizukuConnected -> stringResource(R.string.shizuku_status_ok)
                                shizukuAvailable -> stringResource(R.string.shizuku_status_no_perm)
                                else -> stringResource(R.string.shizuku_status_down)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (shizukuConnected) palette.safeFg else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.shizuku_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onRefreshShizuku,
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text(stringResource(R.string.diff_refresh), maxLines = 1)
                            }
                            ExpressiveHeroActionButton(
                                text = stringResource(R.string.shizuku_test_restart),
                                onClick = onRestartGboard,
                                height = 46.dp,
                                containerColor = if (!shizukuConnected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (!shizukuConnected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
        item {
            // Personalization group (Language + Icon Style with ConnectedMorphButtonGroup)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ExpressiveGroupedItemSurface(index = 0, count = 2) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.language_section_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        ConnectedMorphButtonGroup(
                            options = listOf(
                                AppLanguage.SYSTEM to stringResource(R.string.lang_system),
                                AppLanguage.RU to stringResource(R.string.lang_ru),
                                AppLanguage.EN to stringResource(R.string.lang_en)
                            ),
                            selected = appLanguage,
                            onSelect = onSelectLanguage
                        )
                    }
                }
                ExpressiveGroupedItemSurface(index = 1, count = 2) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.icon_style_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        ConnectedMorphButtonGroup(
                            options = listOf(
                                false to stringResource(R.string.icon_regular),
                                true to stringResource(R.string.icon_minimal)
                            ),
                            selected = isMinimalIcon,
                            onSelect = onSwitchIconStyle
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(stringResource(R.string.icon_theme_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        ConnectedMorphButtonGroup(
                            options = listOf(
                                IconThemeMode.AUTO to stringResource(R.string.icon_theme_auto),
                                IconThemeMode.LIGHT to stringResource(R.string.icon_theme_light),
                                IconThemeMode.DARK to stringResource(R.string.icon_theme_dark)
                            ),
                            selected = iconThemeMode,
                            onSelect = onSwitchIconTheme
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.icon_theme_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            // Safety + Knowledge Base OTA group
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ExpressiveGroupedItemSurface(
                    index = 0,
                    count = 2,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.safety_title), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.safety_body), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                ExpressiveGroupedItemSurface(index = 1, count = 2) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.kb_ota_title), style = MaterialTheme.typography.titleMedium)
                            if (isSyncingKb) {
                                ExpressiveLoadingBadge(size = 28.dp)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(
                                R.string.kb_version,
                                kbUpdatedAt.ifBlank { stringResource(R.string.kb_builtin) }
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (kbSyncStatus != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(kbSyncStatus, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editableUrl,
                            onValueChange = { editableUrl = it },
                            label = { Text(stringResource(R.string.kb_url_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(10.dp))
                        ExpressiveHeroActionButton(
                            text = if (isSyncingKb) stringResource(R.string.kb_syncing)
                            else stringResource(R.string.kb_sync_btn),
                            onClick = { onSyncKb(editableUrl) },
                            enabled = !isSyncingKb,
                            height = 48.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onClearNotes,
                border = BorderStroke(1.dp, palette.dangerFg.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text(
                    stringResource(R.string.clear_notes_btn),
                    color = palette.dangerFg
                )
            }
        }
        item {
            ExpressiveGroupedItemSurface(index = 0, count = 1) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        stringResource(R.string.import_profile_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.import_profile_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    ExpressiveHeroActionButton(
                        text = stringResource(R.string.import_profile_btn),
                        onClick = {
                            filePicker.launch(
                                arrayOf(
                                    "application/json",
                                    "text/plain",
                                    "text/*",
                                    "*/*"
                                )
                            )
                        },
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileImportPreviewDialog(
    preview: ProfileImportPreview,
    onToggleReplace: (Boolean) -> Unit,
    onStageOnly: () -> Unit,
    onApplyNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = rememberSemanticPalette()
    val totalActions = preview.toSetOrUpdate.size + preview.toClearExtra.size

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(stringResource(R.string.import_dialog_title))
                Text(
                    text = preview.sourceName,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.import_dialog_meta, preview.format.label, preview.entries.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    stringResource(
                        R.string.import_dialog_stats,
                        preview.toSetOrUpdate.size,
                        preview.toClearExtra.size,
                        preview.unchangedCount
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (preview.skippedLines > 0) {
                    Text(
                        stringResource(R.string.import_dialog_skipped, preview.skippedLines),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ConnectedMorphButtonGroup(
                    options = listOf(
                        false to stringResource(R.string.import_dialog_mode_merge),
                        true to stringResource(R.string.import_dialog_mode_replace)
                    ),
                    selected = preview.replaceMode,
                    onSelect = onToggleReplace
                )

                if (preview.warningFlags.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.cautionBg
                    ) {
                        Text(
                            text = stringResource(
                                R.string.import_dialog_warnings,
                                preview.warningFlags.size,
                                preview.warningFlags.take(5).joinToString(", ")
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.cautionFg,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (preview.unknownFlags.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.dangerBg
                    ) {
                        Text(
                            text = stringResource(
                                R.string.import_dialog_unknown,
                                preview.unknownFlags.size,
                                preview.unknownFlags.take(5).joinToString(", ")
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.dangerFg,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (totalActions == 0) {
                    Text(
                        stringResource(R.string.import_dialog_nothing),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.safeFg
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            (preview.toSetOrUpdate + preview.toClearExtra).take(8).forEach { act ->
                                Text(
                                    text = "${act.flagId} → ${act.newValue ?: "CLEAR"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (totalActions > 8) {
                                Text(
                                    text = "… +${totalActions - 8}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onApplyNow,
                enabled = totalActions > 0
            ) {
                Text(stringResource(R.string.import_dialog_apply_now))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.overlay_cancel_btn))
                }
                if (totalActions > 0) {
                    OutlinedButton(onClick = onStageOnly) {
                        Text(stringResource(R.string.import_dialog_stage_only))
                    }
                }
            }
        }
    )
}
