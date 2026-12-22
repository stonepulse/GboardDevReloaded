package com.gboarddev.util

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.TextUtils
import com.gboarddev.data.model.PendingFlagAction
import com.gboarddev.service.GboardAccessibilityService
import java.util.ArrayDeque

/**
 * Non-root flag applier orchestrating GboardAccessibilityService for
 * single or batch flag updates & override removals in FlagEditorFragment.
 */
object FlagApplier {

    private val queue = ArrayDeque<PendingFlagAction>()
    @Volatile
    var activeTaskStartedAt: Long = 0L
        private set

    @Volatile
    var totalTasksInBatch: Int = 0
        private set

    @Volatile
    var completedTasksInBatch: Int = 0
        private set

    @Volatile
    var onBatchStartedHook: ((total: Int, first: PendingFlagAction) -> Unit)? = null

    @Volatile
    var onBatchCompletedCallback: (() -> Unit)? = null

    fun isAccessibilityEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager
        val activeList = runCatching {
            am?.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        }.getOrNull().orEmpty()
        val targetClass = GboardAccessibilityService::class.java.name
        if (activeList.any { it.resolveInfo?.serviceInfo?.name == targetClass && it.resolveInfo?.serviceInfo?.packageName == context.packageName }) {
            return true
        }
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':').apply { setString(enabled) }
        while (splitter.hasNext()) {
            val cn = android.content.ComponentName.unflattenFromString(splitter.next()) ?: continue
            if (cn.packageName == context.packageName && cn.className == targetClass) return true
        }
        return false
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun executeBatch(
        context: Context,
        actions: List<PendingFlagAction>,
        onCompleted: () -> Unit
    ): Boolean {
        if (actions.isEmpty()) return false
        if (!isAccessibilityEnabled(context)) {
            GboardLauncher.openFlagEditor(context, actions.first().flagId)
            return false
        }
        synchronized(queue) {
            queue.clear()
            queue.addAll(actions)
            totalTasksInBatch = actions.size
            completedTasksInBatch = 0
            activeTaskStartedAt = System.currentTimeMillis()
            onBatchCompletedCallback = onCompleted
        }
        onBatchStartedHook?.invoke(actions.size, actions.first())
        GboardLauncher.openFlagEditor(context, null, noAnimation = true)
        return true
    }

    fun peekTask(): PendingFlagAction? = synchronized(queue) { queue.peekFirst() }

    fun popAndAdvance(): PendingFlagAction? = synchronized(queue) {
        if (queue.isNotEmpty()) {
            queue.removeFirst()
            completedTasksInBatch += 1
        }
        activeTaskStartedAt = System.currentTimeMillis()
        queue.peekFirst()
    }

    fun clearQueue() = synchronized(queue) {
        queue.clear()
        totalTasksInBatch = 0
        completedTasksInBatch = 0
        activeTaskStartedAt = 0L
        onBatchCompletedCallback = null
    }
}
