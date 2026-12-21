package com.gboarddev.service

import android.accessibilityservice.AccessibilityService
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
import com.gboarddev.util.FlagApplier
import com.gboarddev.util.ShizukuHelper

/**
 * Automates Gboard's real Developer options -> "Flag Editor" -> FlagEditorFragment:
 * - Search EditText ("Search flag by keywords")
 * - Flag card -> Button "Edit" OR ImageButton desc="Clear override"
 * - "Edit flag" dialog -> CheckBox / EditText + Button id="android:id/button1" ("Edit")
 * - Or Button "Clear all overrides"
 *
 * Uses a self-healing pulse timer so dropped events during debounce never stall the state machine.
 */
class GboardAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastActionTime = 0L
    private var stepStage = Stage.NAVIGATE_TO_EDITOR

    private val pulseRunnable = Runnable { processCurrentWindow() }

    private enum class Stage {
        NAVIGATE_TO_EDITOR,
        TYPED_QUERY,
        IN_EDIT_DIALOG,
        COOLDOWN
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        processCurrentWindow()
    }

    private fun schedulePulse(delayMs: Long = 360L) {
        handler.removeCallbacks(pulseRunnable)
        if (FlagApplier.peekTask() != null) {
            handler.postDelayed(pulseRunnable, delayMs)
        }
    }

    @Suppress("DEPRECATION")
    private fun processCurrentWindow() {
        val task = FlagApplier.peekTask() ?: run {
            stepStage = Stage.NAVIGATE_TO_EDITOR
            handler.removeCallbacks(pulseRunnable)
            return
        }

        if (System.currentTimeMillis() - FlagApplier.activeTaskStartedAt > 15_000L) {
            Log.w("GboardA11y", "Timeout for task=${task.flagId} stage=$stepStage")
            FlagApplier.clearQueue()
            stepStage = Stage.NAVIGATE_TO_EDITOR
            handler.removeCallbacks(pulseRunnable)
            returnToApp(getString(R.string.a11y_timeout_toast, task.flagId))
            return
        }

        val root = rootInActiveWindow ?: run {
            schedulePulse(350L)
            return
        }
        if (root.packageName?.toString() != GboardDexParser.GBOARD_PACKAGE) {
            schedulePulse(400L)
            return
        }

        val now = System.currentTimeMillis()
        if (now - lastActionTime < 280L) {
            schedulePulse(300L)
            return
        }

        // 1. Check if the "Edit flag" dialog (or confirmation alert) is currently open
        val confirmBtn = findNodeById(root, "android:id/button1")
        val isEditDialogOpen = findNodeByExactText(root, "Edit flag") != null || confirmBtn != null

        if (isEditDialogOpen && stepStage != Stage.COOLDOWN) {
            if (task.isClearAllOverrides) {
                Log.d("GboardA11y", "Confirming Clear all overrides dialog")
                confirmBtn?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                completeCurrentTask()
                lastActionTime = now
                return
            }

            val targetVal = task.newValue ?: ""
            val cb = findFirst(root) { it.className?.toString()?.contains("CheckBox") == true }
            if (task.isBoolean && cb != null) {
                val wantChecked = targetVal.equals("true", ignoreCase = true)
                if (cb.isChecked != wantChecked) {
                    Log.d("GboardA11y", "Toggling CheckBox in Edit flag dialog: ${cb.isChecked} -> $wantChecked")
                    cb.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    lastActionTime = now
                    schedulePulse(350L)
                    return
                }
            } else {
                val dialogEdit = findFirst(root) {
                    it.className?.toString()?.contains("EditText") == true
                }
                if (dialogEdit != null) {
                    val curText = dialogEdit.text?.toString()?.trim()
                    if (curText != targetVal) {
                        Log.d("GboardA11y", "Setting EditText in Edit flag dialog: $curText -> $targetVal")
                        setNodeText(dialogEdit, targetVal)
                        lastActionTime = now
                        schedulePulse(350L)
                        return
                    }
                }
            }

            if (confirmBtn != null) {
                Log.d("GboardA11y", "Clicking confirm button1 (${confirmBtn.text}) for ${task.flagId}=$targetVal")
                confirmBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                completeCurrentTask()
                lastActionTime = now
            } else {
                schedulePulse(350L)
            }
            return
        }

        when (stepStage) {
            Stage.NAVIGATE_TO_EDITOR -> {
                // Step A: In Developer options, click "Flag Editor"
                val flagEditorRow = findClickableByText(root, "Flag Editor")
                if (flagEditorRow != null) {
                    Log.d("GboardA11y", "Clicking Flag Editor row")
                    flagEditorRow.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    lastActionTime = now
                    schedulePulse(450L)
                    return
                }

                // Step B: Inside Flag Editor — handle Clear All Overrides
                if (task.isClearAllOverrides) {
                    val clearAllBtn = findClickableByText(root, "Clear all overrides")
                    if (clearAllBtn != null) {
                        Log.d("GboardA11y", "Clicking Clear all overrides")
                        clearAllBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        stepStage = Stage.IN_EDIT_DIALOG
                        lastActionTime = now
                        handler.postDelayed({
                            if (FlagApplier.peekTask()?.isClearAllOverrides == true) {
                                rootInActiveWindow?.let { r ->
                                    findNodeById(r, "android:id/button1")
                                        ?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                                }
                                completeCurrentTask()
                            }
                        }, 550L)
                    } else {
                        schedulePulse(400L)
                    }
                    return
                }

                // Step C: Inside Flag Editor — type flagId into "Search flag by keywords" EditText
                val searchInput = findFirst(root) {
                    it.className?.toString()?.contains("EditText") == true
                }
                if (searchInput != null) {
                    Log.d("GboardA11y", "Typing search query: ${task.flagId}")
                    searchInput.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
                    setNodeText(searchInput, task.flagId)
                    stepStage = Stage.TYPED_QUERY
                    lastActionTime = now
                    schedulePulse(450L)
                } else {
                    schedulePulse(400L)
                }
            }

            Stage.TYPED_QUERY -> {
                val flagLabel = findNodeByExactText(root, task.flagId)
                if (flagLabel != null) {
                    val container = findFlagCardParent(flagLabel)
                    if (task.isClearOverride) {
                        val clearBtn = findOverrideClearButton(container)
                        if (clearBtn != null) {
                            Log.d("GboardA11y", "Clicking Clear override for ${task.flagId}")
                            clearBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        }
                        completeCurrentTask()
                        lastActionTime = now
                    } else {
                        val editBtn = findFirst(container) {
                            it.isClickable && it.text?.toString()?.equals("Edit", ignoreCase = true) == true
                        }
                        if (editBtn != null) {
                            Log.d("GboardA11y", "Clicking Edit button for ${task.flagId}")
                            editBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                            stepStage = Stage.IN_EDIT_DIALOG
                            lastActionTime = now
                            schedulePulse(400L)
                        } else {
                            schedulePulse(350L)
                        }
                    }
                } else {
                    // Re-verify search box text in case first ACTION_SET_TEXT was ignored
                    val searchInput = findFirst(root) {
                        it.className?.toString()?.contains("EditText") == true
                    }
                    if (searchInput != null && searchInput.text?.toString() != task.flagId) {
                        setNodeText(searchInput, task.flagId)
                        lastActionTime = now
                    }
                    schedulePulse(400L)
                }
            }

            Stage.IN_EDIT_DIALOG -> schedulePulse(350L)
            Stage.COOLDOWN -> Unit
        }
    }

    private fun completeCurrentTask() {
        stepStage = Stage.COOLDOWN
        handler.removeCallbacks(pulseRunnable)
        val next = FlagApplier.popAndAdvance()
        if (next != null) {
            handler.postDelayed({
                stepStage = Stage.NAVIGATE_TO_EDITOR
                processCurrentWindow()
            }, 400L)
        } else {
            handler.postDelayed({
                stepStage = Stage.NAVIGATE_TO_EDITOR
                if (ShizukuHelper.isAvailable() && ShizukuHelper.hasPermission()) {
                    ShizukuHelper.restartGboard()
                }
                FlagApplier.onBatchCompletedCallback?.invoke()
                FlagApplier.onBatchCompletedCallback = null
                returnToApp(getString(R.string.a11y_applied_toast))
            }, 420L)
        }
    }

    private fun returnToApp(toastMessage: String) {
        Toast.makeText(applicationContext, toastMessage, Toast.LENGTH_SHORT).show()
        val launch = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        if (launch != null) {
            startActivity(launch)
        } else {
            performGlobalAction(GLOBAL_ACTION_BACK)
        }
    }

    private fun setNodeText(node: AccessibilityNodeInfo, text: String) {
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    private fun findFlagCardParent(flagTextNode: AccessibilityNodeInfo): AccessibilityNodeInfo {
        var cur: AccessibilityNodeInfo = flagTextNode
        repeat(4) {
            val p = cur.parent ?: return cur
            if (findFirst(p) { it.text?.toString()?.equals("Edit", true) == true } != null) {
                return p
            }
            cur = p
        }
        return cur
    }

    private fun findOverrideClearButton(container: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val overrideLabel = findNodeByExactText(container, "OVERRIDE")
        val rowParent = overrideLabel?.parent ?: container
        return findFirst(rowParent) {
            it.isClickable &&
                it.contentDescription?.toString()?.equals("Clear override", ignoreCase = true) == true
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
        handler.removeCallbacks(pulseRunnable)
        FlagApplier.clearQueue()
        stepStage = Stage.NAVIGATE_TO_EDITOR
    }
}
