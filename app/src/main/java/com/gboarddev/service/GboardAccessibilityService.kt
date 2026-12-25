package com.gboarddev.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.gboarddev.R
import com.gboarddev.data.dex.GboardDexParser
import com.gboarddev.data.dex.ShizukuFlagReader
import com.gboarddev.data.model.PendingFlagAction
import com.gboarddev.util.FlagApplier
import com.gboarddev.util.GboardLauncher
import com.gboarddev.util.ShizukuHelper
import kotlinx.coroutines.runBlocking
import java.util.concurrent.Executors

/**
 * Zero-debounce event-driven turbo engine for Gboard's FlagEditorFragment:
 * - Covers Gboard seamlessly with a lightweight pure-View TYPE_ACCESSIBILITY_OVERLAY curtain
 * - Uses multi-window lookup (windows + rootInActiveWindow) so AlertDialogs under the overlay
 *   are always detected immediately
 * - Uses exact regex search (^flagId$) so the target card always renders at position 0
 * - Uses structural, language-independent View selectors (Button / ImageButton / CheckBox /
 *   EditText / android:id/button1)
 * - Runs Clear all overrides with zero dialog wait (verified in Gboard DEX)
 * - Chains batches in a single FlagEditor session and verifies via Shizuku dumpsys
 */
class GboardAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val bgExecutor = Executors.newSingleThreadExecutor()
    private lateinit var overlay: ApplyingOverlayController

    private var stepStage = Stage.NAVIGATE_TO_EDITOR
    private var lastActionKey: String = ""
    private var lastActionAt: Long = 0L
    private var editClickedAt: Long = 0L
    private var isFinishing = false
    private var autoDisableAfterBatch = false
    private val executedActions = mutableListOf<PendingFlagAction>()

    private val watchdogRunnable = Runnable { processCurrentWindow() }
    private val orphanDisableRunnable = Runnable {
        if (autoDisableAfterBatch && !isFinishing && FlagApplier.peekTask() == null) {
            finalizeOnDemandDisable()
        }
    }

    private enum class Stage {
        NAVIGATE_TO_EDITOR,
        TYPED_QUERY,
        IN_EDIT_DIALOG,
        COOLDOWN
    }

    companion object {
        private const val TAG = "GboardA11y"
        private const val DEDUPE_MS = 220L
        private const val WATCHDOG_MS = 160L
        private const val TASK_TIMEOUT_MS = 15_000L
        private val REGEX_META = Regex("""([\\.\^$|?*+()\[\]{}])""")
    }

    private fun enterActiveMode() {
        runCatching {
            val info = serviceInfo ?: return
            info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            info.flags = AccessibilityServiceInfo.DEFAULT or
                AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            info.notificationTimeout = 30L
            info.packageNames = arrayOf(GboardDexParser.GBOARD_PACKAGE)
            serviceInfo = info
            Log.d(TAG, "Entered ACTIVE mode")
        }
    }

    private fun enterIdleMode() {
        runCatching {
            val info = serviceInfo ?: return
            info.eventTypes = 0
            info.flags = 0
            info.notificationTimeout = 0L
            info.packageNames = arrayOf(GboardDexParser.GBOARD_PACKAGE)
            serviceInfo = info
            Log.d(TAG, "Entered IDLE sleep mode (events=0, flags=0)")
        }
    }

    private fun finalizeOnDemandDisable() {
        handler.removeCallbacks(orphanDisableRunnable)
        enterIdleMode()
        if (autoDisableAfterBatch) {
            autoDisableAfterBatch = false
            FlagApplier.disableServiceAfterBatch = false
            Log.d(TAG, "Auto-disabling on-demand AccessibilityService via disableSelf()")
            runCatching { disableSelf() }
        }
    }

    private fun beginBatch(total: Int, first: PendingFlagAction) {
        handler.removeCallbacks(orphanDisableRunnable)
        isFinishing = false
        synchronized(executedActions) { executedActions.clear() }
        resetActionState()
        autoDisableAfterBatch = FlagApplier.disableServiceAfterBatch
        enterActiveMode()
        Log.d(TAG, "Batch started: total=$total first=${first.flagId} -> ${first.newValue ?: "CLEAR"} autoDisable=$autoDisableAfterBatch")
        overlay.show(total, first, onCancel = { cancelBatch() })
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        FlagApplier.isServiceConnected = true
        FlagApplier.cancelOnDemandTimeout()
        overlay = ApplyingOverlayController(this)
        FlagApplier.onBatchStartedHook = { total, first ->
            beginBatch(total, first)
        }
        val pending = FlagApplier.peekTask()
        if (pending != null) {
            beginBatch(FlagApplier.totalTasksInBatch.coerceAtLeast(1), pending)
            GboardLauncher.openFlagEditor(applicationContext, null, noAnimation = true)
            handler.postDelayed(orphanDisableRunnable, TASK_TIMEOUT_MS + 3_000L)
        } else {
            autoDisableAfterBatch = false
            enterIdleMode()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (isFinishing || FlagApplier.peekTask() == null) return
        processCurrentWindow()
    }

    private fun scheduleWatchdog(delayMs: Long = WATCHDOG_MS) {
        handler.removeCallbacks(watchdogRunnable)
        if (!isFinishing && FlagApplier.peekTask() != null) {
            handler.postDelayed(watchdogRunnable, delayMs)
        }
    }

    private fun resetActionState() {
        stepStage = Stage.NAVIGATE_TO_EDITOR
        lastActionKey = ""
        lastActionAt = 0L
        editClickedAt = 0L
    }

    private fun canRunAction(key: String): Boolean {
        val now = System.currentTimeMillis()
        if (key == lastActionKey && now - lastActionAt < DEDUPE_MS) {
            scheduleWatchdog(DEDUPE_MS - (now - lastActionAt) + 15L)
            return false
        }
        lastActionKey = key
        lastActionAt = now
        return true
    }

    private fun getGboardRoots(): List<AccessibilityNodeInfo> {
        val roots = mutableListOf<AccessibilityNodeInfo>()
        runCatching {
            val interactive = windows
            if (interactive != null) {
                for (w in interactive) {
                    val r = w.root ?: continue
                    if (r.packageName?.toString() == GboardDexParser.GBOARD_PACKAGE) {
                        roots.add(r)
                    }
                }
            }
        }
        val active = rootInActiveWindow
        if (active != null && active.packageName?.toString() == GboardDexParser.GBOARD_PACKAGE) {
            if (roots.none { it == active }) {
                roots.add(active)
            }
        }
        return roots
    }

    @Suppress("DEPRECATION")
    private fun processCurrentWindow() {
        if (isFinishing) return
        val task = FlagApplier.peekTask() ?: run {
            resetActionState()
            handler.removeCallbacks(watchdogRunnable)
            return
        }

        if (System.currentTimeMillis() - FlagApplier.activeTaskStartedAt > TASK_TIMEOUT_MS) {
            Log.w(TAG, "Timeout for task=${task.flagId} stage=$stepStage")
            abortWithToast(getString(R.string.a11y_timeout_toast, task.flagId))
            return
        }

        val gboardRoots = getGboardRoots()
        if (gboardRoots.isEmpty()) {
            scheduleWatchdog()
            return
        }

        // 1. Check ALL Gboard windows for an active "Edit flag" AlertDialog (android:id/button1)
        val dialogRoot = gboardRoots.firstOrNull { r ->
            findNodeById(r, "android:id/button1") != null
        }

        if (dialogRoot != null && stepStage != Stage.COOLDOWN) {
            val confirmBtn = findNodeById(dialogRoot, "android:id/button1")
            if (task.isClearAllOverrides) {
                if (canRunAction("dlg_clear_all")) {
                    Log.d(TAG, "Confirming Clear all dialog button1")
                    confirmBtn?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    completeCurrentTask()
                }
                return
            }

            val targetVal = task.newValue.orEmpty()
            val cb = findFirst(dialogRoot) {
                it.className?.toString()?.contains("CheckBox") == true
            }
            if (task.isBoolean && cb != null) {
                val wantChecked = targetVal.equals("true", ignoreCase = true)
                if (cb.isChecked != wantChecked) {
                    if (canRunAction("cb_${task.flagId}_$wantChecked")) {
                        Log.d(TAG, "Toggling CheckBox: ${cb.isChecked} -> $wantChecked for ${task.flagId}")
                        cb.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        scheduleWatchdog(120L)
                    }
                    return
                }
            } else {
                val dialogEdit = findFirst(dialogRoot) {
                    it.className?.toString()?.contains("EditText") == true
                }
                if (dialogEdit != null) {
                    val curText = dialogEdit.text?.toString()?.trim()
                    if (curText != targetVal) {
                        if (canRunAction("edit_${task.flagId}_$targetVal")) {
                            Log.d(TAG, "Setting EditText: $curText -> $targetVal for ${task.flagId}")
                            setNodeText(dialogEdit, targetVal)
                            scheduleWatchdog(120L)
                        }
                        return
                    }
                }
            }

            if (confirmBtn != null && canRunAction("confirm_${task.flagId}_$targetVal")) {
                Log.d(TAG, "Clicking dialog confirm button1 for ${task.flagId}=$targetVal")
                confirmBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                completeCurrentTask()
            } else if (confirmBtn == null) {
                scheduleWatchdog()
            }
            return
        }

        // Pick the main FlagEditor / Developer options window root
        val root = gboardRoots.firstOrNull { r ->
            findFirst(r) { it.className?.toString()?.contains("EditText") == true } != null
        } ?: gboardRoots.first()

        when (stepStage) {
            Stage.NAVIGATE_TO_EDITOR -> {
                val searchInput = findFirst(root) {
                    it.className?.toString()?.contains("EditText") == true
                }

                // Fallback: if Gboard opened Developer options instead of FlagEditor directly
                if (searchInput == null) {
                    val flagEditorRow = findClickableByText(root, "Flag Editor")
                    if (flagEditorRow != null) {
                        if (canRunAction("click_flag_editor_row")) {
                            Log.d(TAG, "Fallback: clicking Flag Editor row in Developer options")
                            flagEditorRow.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                            scheduleWatchdog(180L)
                        }
                    } else {
                        scheduleWatchdog()
                    }
                    return
                }

                // Clear all overrides: executes immediately in Gboard DEX with NO confirmation dialog
                if (task.isClearAllOverrides) {
                    val clearAllBtn = findClearAllButton(root)
                    if (clearAllBtn != null && canRunAction("clear_all_btn")) {
                        Log.d(TAG, "Clicking Clear all overrides button (no dialog expected)")
                        clearAllBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        stepStage = Stage.COOLDOWN
                        handler.removeCallbacks(watchdogRunnable)
                        handler.postDelayed({
                            if (!isFinishing && FlagApplier.peekTask()?.isClearAllOverrides == true) {
                                completeCurrentTask()
                            }
                        }, 100L)
                    } else {
                        scheduleWatchdog()
                    }
                    return
                }

                val regexQuery = exactRegexQuery(task.flagId)
                if (canRunAction("search_$regexQuery")) {
                    Log.d(TAG, "Setting regex search query: $regexQuery")
                    setNodeText(searchInput, regexQuery)
                    stepStage = Stage.TYPED_QUERY
                    scheduleWatchdog(120L)
                }
            }

            Stage.TYPED_QUERY -> {
                val flagLabel = findNodeByExactText(root, task.flagId)
                if (flagLabel != null) {
                    val container = findFlagCardParent(flagLabel)
                    if (task.isClearOverride) {
                        val clearBtn = findOverrideClearButton(container)
                        if (clearBtn != null) {
                            if (canRunAction("clear_override_${task.flagId}")) {
                                Log.d(TAG, "Clicking OVERRIDE clear ImageButton for ${task.flagId}")
                                clearBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                                completeCurrentTask()
                            }
                        } else {
                            // No OVERRIDE row exists — already clear
                            Log.d(TAG, "No OVERRIDE row found for ${task.flagId}, skipping")
                            completeCurrentTask()
                        }
                    } else {
                        // Structural selector: true clickable Button inside the flag card (excludes ImageButton)
                        val editBtn = findFirst(container) { isTextButton(it) }
                        if (editBtn != null) {
                            if (canRunAction("open_edit_${task.flagId}")) {
                                Log.d(TAG, "Clicking Edit button for ${task.flagId}")
                                editBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                                editClickedAt = System.currentTimeMillis()
                                stepStage = Stage.IN_EDIT_DIALOG
                                scheduleWatchdog(120L)
                            }
                        } else {
                            scheduleWatchdog()
                        }
                    }
                } else {
                    val regexQuery = exactRegexQuery(task.flagId)
                    val searchInput = findFirst(root) {
                        it.className?.toString()?.contains("EditText") == true
                    }
                    if (searchInput != null && searchInput.text?.toString() != regexQuery) {
                        if (canRunAction("retry_search_$regexQuery")) {
                            Log.d(TAG, "Re-applying regex search query: $regexQuery")
                            setNodeText(searchInput, regexQuery)
                        }
                    }
                    scheduleWatchdog(120L)
                }
            }

            Stage.IN_EDIT_DIALOG -> {
                if (editClickedAt > 0L && System.currentTimeMillis() - editClickedAt > 900L) {
                    stepStage = Stage.TYPED_QUERY
                    lastActionKey = ""
                    editClickedAt = 0L
                }
                scheduleWatchdog(100L)
            }
            Stage.COOLDOWN -> Unit
        }
    }

    private fun completeCurrentTask() {
        stepStage = Stage.COOLDOWN
        handler.removeCallbacks(watchdogRunnable)
        val finished = FlagApplier.peekTask()
        if (finished != null) {
            synchronized(executedActions) { executedActions.add(finished) }
        }
        val next = FlagApplier.popAndAdvance()
        val total = FlagApplier.totalTasksInBatch
        val done = FlagApplier.completedTasksInBatch

        if (next != null && finished != null) {
            overlay.recordCompletedAndAdvance(
                completedAction = finished,
                completed = done,
                total = total,
                nextAction = next
            )
            handler.postDelayed({
                if (!isFinishing) {
                    resetActionState()
                    processCurrentWindow()
                }
            }, 70L)
        } else {
            if (finished != null) {
                overlay.recordLastCompleted(finished, total)
            }
            finishBatch()
        }
    }

    private fun finishBatch() {
        isFinishing = true
        handler.removeCallbacks(watchdogRunnable)
        val batchCopy = synchronized(executedActions) {
            executedActions.toList().also { executedActions.clear() }
        }
        val callback = FlagApplier.onBatchCompletedCallback
        FlagApplier.clearQueue()
        resetActionState()

        val hasShizuku = ShizukuHelper.isAvailable() && ShizukuHelper.hasPermission()
        enterIdleMode()
        overlay.showRestarting()

        bgExecutor.execute {
            if (hasShizuku) {
                // Give Gboard's AlertDialog OnClickListener time to enqueue the override write
                Thread.sleep(350L)
                // Send SettingsActivity through onPause/onStop so SharedPreferences fsyncs to disk
                handler.post {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    bringAppToFront()
                }
                Thread.sleep(450L)
                runCatching { ShizukuHelper.restartGboard() }
                Thread.sleep(700L)
                handler.post {
                    overlay.showVerifying()
                }

                val reader = ShizukuFlagReader(applicationContext)
                var liveFlags = emptyList<com.gboarddev.data.model.ExtractedFlagEntry>()
                for (attempt in 1..3) {
                    liveFlags = runCatching {
                        runBlocking { reader.readCurrentState() }.flags
                    }.getOrDefault(emptyList())
                    if (liveFlags.isNotEmpty()) break
                    if (attempt < 3) Thread.sleep(500L)
                }

                val isClearAll = batchCopy.any { it.isClearAllOverrides }
                val summaryText: String
                val detailLines: List<String>
                val allVerified: Boolean

                if (isClearAll) {
                    val remaining = liveFlags.count { it.layers.overrideValue != null }
                    allVerified = liveFlags.isNotEmpty() && remaining == 0
                    summaryText = if (allVerified) {
                        getString(R.string.overlay_verified_clear_all)
                    } else {
                        getString(R.string.overlay_verified_partial, 0, 1, remaining.coerceAtLeast(1))
                    }
                    detailLines = emptyList()
                } else {
                    val liveMap = liveFlags.associateBy { it.name }
                    val failed = mutableListOf<String>()
                    var okCount = 0
                    for (act in batchCopy) {
                        val live = liveMap[act.flagId]
                        val ok = when {
                            live == null -> false
                            act.isClearOverride -> live.layers.overrideValue == null
                            else -> live.layers.overrideValue == act.newValue ||
                                live.layers.finalValue == act.newValue
                        }
                        if (ok) okCount++ else failed.add("• ${act.flagId}")
                    }
                    allVerified = failed.isEmpty()
                    summaryText = if (allVerified) {
                        getString(R.string.overlay_verified_all, okCount, batchCopy.size)
                    } else {
                        getString(R.string.overlay_verified_partial, okCount, batchCopy.size, failed.size)
                    }
                    detailLines = failed.take(5)
                }

                Log.d(TAG, "Verification result: allVerified=$allVerified summary=$summaryText")

                handler.post {
                    callback?.invoke()
                    overlay.showVerifiedResult(
                        summaryText = summaryText,
                        detailLines = detailLines,
                        allVerified = allVerified,
                        onDismiss = {
                            overlay.hide()
                            isFinishing = false
                            finalizeOnDemandDisable()
                        }
                    )
                }
            } else {
                Thread.sleep(350L)
                handler.post {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    handler.postDelayed({
                        bringAppToFront()
                        callback?.invoke()
                        overlay.showVerifiedResult(
                            summaryText = getString(R.string.overlay_verified_no_shizuku, batchCopy.size),
                            detailLines = emptyList(),
                            allVerified = true,
                            onDismiss = {
                                overlay.hide()
                                isFinishing = false
                                finalizeOnDemandDisable()
                            }
                        )
                    }, 60L)
                }
            }
        }
    }

    private fun cancelBatch() {
        Log.d(TAG, "Batch cancelled by user")
        isFinishing = false
        handler.removeCallbacks(watchdogRunnable)
        val callback = FlagApplier.onBatchCompletedCallback
        FlagApplier.clearQueue()
        resetActionState()
        overlay.hide()
        performGlobalAction(GLOBAL_ACTION_BACK)
        handler.postDelayed({
            bringAppToFront()
            finalizeOnDemandDisable()
        }, 60L)
        callback?.invoke()
    }

    private fun abortWithToast(message: String) {
        isFinishing = false
        handler.removeCallbacks(watchdogRunnable)
        FlagApplier.clearQueue()
        resetActionState()
        overlay.hide()
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
        performGlobalAction(GLOBAL_ACTION_BACK)
        handler.postDelayed({
            bringAppToFront()
            finalizeOnDemandDisable()
        }, 60L)
    }

    private fun bringAppToFront() {
        val launch = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
        }
        if (launch != null) {
            runCatching { startActivity(launch) }
        } else {
            performGlobalAction(GLOBAL_ACTION_BACK)
        }
    }

    private fun exactRegexQuery(flagId: String): String {
        val escaped = REGEX_META.replace(flagId) { "\\${it.value}" }
        return "^$escaped$"
    }

    private fun setNodeText(node: AccessibilityNodeInfo, text: String) {
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    /**
     * Finds "Clear all overrides" structurally: the first clickable Button appearing
     * BEFORE the search EditText in DFS order, with text fallback.
     */
    private fun findClearAllButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var foundBeforeEdit: AccessibilityNodeInfo? = null
        var sawEditText = false

        fun walk(node: AccessibilityNodeInfo) {
            if (foundBeforeEdit != null || sawEditText) return
            val cls = node.className?.toString().orEmpty()
            if (cls.contains("EditText")) {
                sawEditText = true
                return
            }
            if (isTextButton(node)) {
                foundBeforeEdit = node
                return
            }
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                walk(child)
                if (foundBeforeEdit != null || sawEditText) return
            }
        }

        walk(root)
        return foundBeforeEdit ?: findClickableByText(root, "Clear all overrides")
    }

    private fun findFlagCardParent(flagTextNode: AccessibilityNodeInfo): AccessibilityNodeInfo {
        var cur: AccessibilityNodeInfo = flagTextNode
        repeat(5) {
            val p = cur.parent ?: return cur
            if (findFirst(p) { isTextButton(it) } != null) {
                return p
            }
            cur = p
        }
        return cur
    }

    private fun isTextButton(node: AccessibilityNodeInfo): Boolean {
        val cls = node.className?.toString().orEmpty()
        return node.isClickable && cls.endsWith("Button") && !cls.contains("ImageButton")
    }

    /**
     * Structural selector: finds the "OVERRIDE" row inside the card container and
     * picks the clickable ImageButton in that exact row (never touches PHENOTYPE).
     */
    private fun findOverrideClearButton(container: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val overrideLabel = findNodeByExactText(container, "OVERRIDE") ?: return null
        val rowParent = overrideLabel.parent ?: return null
        return findFirst(rowParent) {
            it.isClickable && it.className?.toString()?.contains("ImageButton") == true
        }
    }

    private fun findNodeByExactText(root: AccessibilityNodeInfo, exact: String): AccessibilityNodeInfo? {
        return findFirst(root) {
            it.className?.toString()?.contains("EditText") != true &&
                it.text?.toString()?.trim() == exact
        }
    }

    private fun findNodeById(root: AccessibilityNodeInfo, id: String): AccessibilityNodeInfo? {
        return findFirst(root) { it.viewIdResourceName == id }
    }

    private fun findClickableByText(root: AccessibilityNodeInfo, text: String): AccessibilityNodeInfo? {
        for (n in root.findAccessibilityNodeInfosByText(text)) {
            if (n.className?.toString()?.contains("EditText") == true) continue
            var cur: AccessibilityNodeInfo? = n
            while (cur != null) {
                if (cur.isClickable) return cur
                cur = cur.parent
            }
        }
        return null
    }

    private fun findFirst(
        node: AccessibilityNodeInfo,
        predicate: (AccessibilityNodeInfo) -> Boolean
    ): AccessibilityNodeInfo? {
        if (predicate(node)) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findFirst(child, predicate)
            if (found != null) return found
        }
        return null
    }

    override fun onInterrupt() {
        handler.removeCallbacks(watchdogRunnable)
        handler.removeCallbacks(orphanDisableRunnable)
        FlagApplier.clearQueue()
        resetActionState()
        enterIdleMode()
        if (::overlay.isInitialized) overlay.hide()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        handler.removeCallbacks(orphanDisableRunnable)
        FlagApplier.isServiceConnected = false
        FlagApplier.onBatchStartedHook = null
        if (::overlay.isInitialized) overlay.hide()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        handler.removeCallbacks(watchdogRunnable)
        handler.removeCallbacks(orphanDisableRunnable)
        FlagApplier.isServiceConnected = false
        FlagApplier.onBatchStartedHook = null
        if (::overlay.isInitialized) overlay.hide()
        bgExecutor.shutdownNow()
        super.onDestroy()
    }
}
