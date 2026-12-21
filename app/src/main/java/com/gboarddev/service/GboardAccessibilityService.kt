package com.gboarddev.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
 * - Flag row -> Button "Edit" OR ImageButton desc="Clear override"
 * - "Edit flag" dialog -> EditText + Button id="android:id/button1" ("Edit")
 * - Or Button "Clear all overrides"
 */
class GboardAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastActionTime = 0L
    private var stepStage = Stage.NAVIGATE_TO_EDITOR

    private enum class Stage {
        NAVIGATE_TO_EDITOR,
        TYPED_QUERY,
        IN_EDIT_DIALOG,
        COOLDOWN
    }

    @Suppress("DEPRECATION")
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val task = FlagApplier.peekTask() ?: run {
            stepStage = Stage.NAVIGATE_TO_EDITOR
            return
        }

        if (System.currentTimeMillis() - FlagApplier.activeTaskStartedAt > 15_000L) {
            FlagApplier.clearQueue()
            stepStage = Stage.NAVIGATE_TO_EDITOR
            returnToApp(getString(R.string.a11y_timeout_toast, task.flagId))
            return
        }

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != GboardDexParser.GBOARD_PACKAGE) return

        val now = System.currentTimeMillis()
        if (now - lastActionTime < 280L) return

        // Always detect if the "Edit flag" dialog is currently open
        val isEditDialogOpen = findNodeByExactText(root, "Edit flag") != null ||
            findNodeById(root, "android:id/button1") != null

        if (isEditDialogOpen && stepStage != Stage.COOLDOWN) {
            if (task.isClearAllOverrides) {
                findNodeById(root, "android:id/button1")?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                completeCurrentTask()
                lastActionTime = now
                return
            }
            val targetVal = task.newValue ?: ""
            // Handle CheckBox for boolean flags if present
            if (task.isBoolean) {
                val cb = findFirst(root) { it.className?.toString()?.contains("CheckBox") == true }
                val wantChecked = targetVal.equals("true", ignoreCase = true)
                if (cb != null && cb.isChecked != wantChecked) {
                    cb.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    lastActionTime = now
                    return
                }
            }
            // Also set EditText value if needed (for long/double/string or if no checkbox)
            val dialogEdit = findFirst(root) {
                it.className?.toString()?.contains("EditText") == true
            }
            if (dialogEdit != null && dialogEdit.text?.toString() != targetVal) {
                setNodeText(dialogEdit, targetVal)
                lastActionTime = now
                return
            }
            // Confirm with android:id/button1 ("Edit" / "OK")
            val confirmBtn = findNodeById(root, "android:id/button1")
            if (confirmBtn != null) {
                confirmBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                completeCurrentTask()
                lastActionTime = now
            }
            return
        }

        when (stepStage) {
            Stage.NAVIGATE_TO_EDITOR -> {
                // Step 1: If we are in Developer options, click "Flag Editor"
                val flagEditorRow = findClickableByText(root, "Flag Editor")
                if (flagEditorRow != null) {
                    flagEditorRow.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    lastActionTime = now
                    return
                }

                // Step 2: Inside Flag Editor — handle Clear All Overrides
                if (task.isClearAllOverrides) {
                    val clearAllBtn = findClickableByText(root, "Clear all overrides")
                    if (clearAllBtn != null) {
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
                        }, 500L)
                    }
                    return
                }

                // Step 3: Find search EditText ("Search flag by keywords") and type flagId
                val searchInput = findFirst(root) {
                    it.className?.toString()?.contains("EditText") == true
                }
                if (searchInput != null) {
                    setNodeText(searchInput, task.flagId)
                    stepStage = Stage.TYPED_QUERY
                    lastActionTime = now
                }
            }

            Stage.TYPED_QUERY -> {
                val flagLabel = findNodeByExactText(root, task.flagId)
                if (flagLabel != null) {
                    val container = findFlagCardParent(flagLabel)
                    if (task.isClearOverride) {
                        val clearBtn = findOverrideClearButton(container)
                        if (clearBtn != null) {
                            clearBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        }
                        completeCurrentTask()
                        lastActionTime = now
                    } else {
                        val editBtn = findFirst(container) {
                            it.isClickable && it.text?.toString()?.equals("Edit", ignoreCase = true) == true
                        }
                        if (editBtn != null) {
                            editBtn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                            stepStage = Stage.IN_EDIT_DIALOG
                            lastActionTime = now
                        }
                    }
                }
            }

            Stage.IN_EDIT_DIALOG, Stage.COOLDOWN -> Unit
        }
    }

    private fun completeCurrentTask() {
        stepStage = Stage.COOLDOWN
        val next = FlagApplier.popAndAdvance()
        if (next != null) {
            handler.postDelayed({
                stepStage = Stage.NAVIGATE_TO_EDITOR
                // Trigger re-evaluation on current window for next flag in batch
                onAccessibilityEvent(null)
            }, 350L)
        } else {
            handler.postDelayed({
                stepStage = Stage.NAVIGATE_TO_EDITOR
                if (ShizukuHelper.isAvailable() && ShizukuHelper.hasPermission()) {
                    ShizukuHelper.restartGboard()
                }
                FlagApplier.onBatchCompletedCallback?.invoke()
                FlagApplier.onBatchCompletedCallback = null
                returnToApp(getString(R.string.a11y_applied_toast))
            }, 350L)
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
        repeat(3) {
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
        FlagApplier.clearQueue()
        stepStage = Stage.NAVIGATE_TO_EDITOR
    }
}
