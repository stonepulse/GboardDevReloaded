package com.gboarddev.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import com.gboarddev.data.model.PendingFlagAction
import com.gboarddev.service.GboardAccessibilityService
import java.util.ArrayDeque
import java.util.concurrent.Executors

/**
 * Non-root flag applier orchestrating GboardAccessibilityService for
 * single or batch flag updates & override removals in FlagEditorFragment.
 *
 * Supports two zero-overhead modes:
 * - Mode A (service enabled manually): sleeps with eventTypes=0/flags=0 between batches.
 * - Mode B (Shizuku on-demand): enables service strictly for the batch, then calls disableSelf().
 */
object FlagApplier {

    private val queue = ArrayDeque<PendingFlagAction>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val onDemandExecutor = Executors.newSingleThreadExecutor()
    private var onDemandTimeoutRunnable: Runnable? = null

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
    var isServiceConnected: Boolean = false

    @Volatile
    var disableServiceAfterBatch: Boolean = false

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
        if (activeList.any {
                it.resolveInfo?.serviceInfo?.name == targetClass &&
                    it.resolveInfo?.serviceInfo?.packageName == context.packageName
            }
        ) {
            return true
        }
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':').apply { setString(enabled) }
        while (splitter.hasNext()) {
            val cn = ComponentName.unflattenFromString(splitter.next()) ?: continue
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

    fun cancelOnDemandTimeout() {
        onDemandTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        onDemandTimeoutRunnable = null
    }

    fun executeBatch(
        context: Context,
        actions: List<PendingFlagAction>,
        onCompleted: () -> Unit
    ): Boolean {
        if (actions.isEmpty()) return false
        val appContext = context.applicationContext

        // Case 1: AccessibilityService is already enabled (Mode A: idle sleep -> active)
        if (isAccessibilityEnabled(appContext)) {
            cancelOnDemandTimeout()
            disableServiceAfterBatch = false
            synchronized(queue) {
                queue.clear()
                queue.addAll(actions)
                totalTasksInBatch = actions.size
                completedTasksInBatch = 0
                activeTaskStartedAt = System.currentTimeMillis()
                onBatchCompletedCallback = onCompleted
            }
            onBatchStartedHook?.invoke(actions.size, actions.first())
            GboardLauncher.openFlagEditor(appContext, null, noAnimation = true)
            return true
        }

        // Case 2: Service is off, Shizuku is available (Mode B: on-demand enable -> batch -> disableSelf)
        if (ShizukuHelper.isAvailable() && ShizukuHelper.hasPermission()) {
            synchronized(queue) {
                queue.clear()
                queue.addAll(actions)
                totalTasksInBatch = actions.size
                completedTasksInBatch = 0
                activeTaskStartedAt = System.currentTimeMillis()
                onBatchCompletedCallback = onCompleted
            }
            disableServiceAfterBatch = true

            val firstFlag = actions.first().flagId
            cancelOnDemandTimeout()
            val timeout = Runnable {
                if (!isServiceConnected && peekTask() != null) {
                    disableServiceAfterBatch = false
                    clearQueue()
                    GboardLauncher.openFlagEditor(appContext, firstFlag)
                }
            }
            onDemandTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, 3500L)

            val component = "${appContext.packageName}/${GboardAccessibilityService::class.java.name}"
            onDemandExecutor.execute {
                val ok = ShizukuHelper.enableAccessibilityServiceOnDemand(component)
                if (!ok) {
                    mainHandler.post {
                        cancelOnDemandTimeout()
                        disableServiceAfterBatch = false
                        clearQueue()
                        GboardLauncher.openFlagEditor(appContext, firstFlag)
                    }
                }
            }
            return true
        }

        // Case 3: Manual fallback (neither Accessibility nor Shizuku active)
        GboardLauncher.openFlagEditor(appContext, actions.first().flagId)
        return false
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
