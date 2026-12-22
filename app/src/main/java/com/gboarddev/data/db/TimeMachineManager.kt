package com.gboarddev.data.db

import android.content.Context
import com.gboarddev.data.model.FlagType
import com.gboarddev.data.model.GboardFlag
import com.gboarddev.data.model.PendingFlagAction
import com.gboarddev.data.model.TimeMachineSnapshot
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

/**
 * Apple Time Machine style snapshot & rollback manager for Gboard OVERRIDE states.
 * Automatically captures snapshots right before applying changes and computes
 * minimal restore deltas for one-confirm rollback.
 */
class TimeMachineManager(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private val file = File(context.filesDir, "time_machine_snapshots.json")

    companion object {
        const val MAX_SNAPSHOTS = 40
    }

    fun loadAll(): List<TimeMachineSnapshot> {
        if (!file.exists()) return emptyList()
        return runCatching {
            json.decodeFromString<List<TimeMachineSnapshot>>(file.readText())
                .sortedByDescending { it.createdAtMillis }
        }.getOrElse { emptyList() }
    }

    fun createSnapshot(
        title: String,
        gboardVersion: String,
        isAutoBeforeApply: Boolean,
        triggerSummary: String,
        currentOverrides: Map<String, String>
    ): List<TimeMachineSnapshot> {
        val snap = TimeMachineSnapshot(
            id = UUID.randomUUID().toString().take(8),
            title = title,
            createdAtMillis = System.currentTimeMillis(),
            gboardVersion = gboardVersion,
            isAutoBeforeApply = isAutoBeforeApply,
            triggerSummary = triggerSummary,
            overrides = currentOverrides
        )
        val updated = (listOf(snap) + loadAll()).take(MAX_SNAPSHOTS)
        file.writeText(json.encodeToString(updated))
        return updated
    }

    fun deleteSnapshot(id: String): List<TimeMachineSnapshot> {
        val updated = loadAll().filterNot { it.id == id }
        file.writeText(json.encodeToString(updated))
        return updated
    }

    /**
     * Computes the exact delta needed to transform [currentLiveOverrides]
     * back into [target.overrides]:
     * - overrides present in target with different/missing current value -> set to target value
     * - overrides present currently that did NOT exist in target -> clear override (newValue = null)
     */
    fun computeRestoreDelta(
        target: TimeMachineSnapshot,
        currentFlags: List<GboardFlag>
    ): List<PendingFlagAction> {
        val flagMap = currentFlags.associateBy { it.id }
        val currentOverrides = currentFlags
            .mapNotNull { f -> f.layers.overrideValue?.let { f.id to it } }
            .toMap()

        val actions = mutableListOf<PendingFlagAction>()

        // 1. Restore values that existed in target snapshot
        for ((fid, targetVal) in target.overrides) {
            val curVal = currentOverrides[fid]
            if (curVal != targetVal) {
                val f = flagMap[fid]
                val isBool = f?.type == FlagType.BOOLEAN ||
                    targetVal.equals("true", true) ||
                    targetVal.equals("false", true)
                actions.add(
                    PendingFlagAction(
                        flagId = fid,
                        currentValue = curVal ?: (f?.activeValue ?: "—"),
                        newValue = targetVal,
                        isBoolean = isBool
                    )
                )
            }
        }

        // 2. Clear overrides that were added AFTER the target snapshot
        for ((fid, curVal) in currentOverrides) {
            if (fid !in target.overrides) {
                actions.add(
                    PendingFlagAction(
                        flagId = fid,
                        currentValue = curVal,
                        newValue = null,
                        isBoolean = false
                    )
                )
            }
        }

        return actions.sortedBy { it.flagId }
    }

    enum class RestoreStrategy { DELTA, CLEAR_ALL_AND_REPLAY }

    data class RestorePlan(
        val strategy: RestoreStrategy,
        val actions: List<PendingFlagAction>,
        val deltaCount: Int,
        val targetOverridesCount: Int,
        val estimatedSeconds: Float
    )

    /**
     * Picks the shortest execution path to restore [target]:
     * - DELTA: edit/clear only changed flags
     * - CLEAR_ALL_AND_REPLAY: 1-click Clear all overrides + write only target overrides
     */
    fun computeOptimalRestorePlan(
        target: TimeMachineSnapshot,
        currentFlags: List<GboardFlag>
    ): RestorePlan {
        val delta = computeRestoreDelta(target, currentFlags)
        if (delta.isEmpty()) {
            return RestorePlan(
                strategy = RestoreStrategy.DELTA,
                actions = emptyList(),
                deltaCount = 0,
                targetOverridesCount = target.overrides.size,
                estimatedSeconds = 0f
            )
        }

        val flagMap = currentFlags.associateBy { it.id }
        val replayActions = buildList {
            add(
                PendingFlagAction(
                    flagId = PendingFlagAction.CLEAR_ALL_SENTINEL,
                    currentValue = "${currentFlags.count { it.layers.overrideValue != null }} overrides",
                    newValue = null,
                    isBoolean = false
                )
            )
            target.overrides.entries.sortedBy { it.key }.forEach { (fid, targetVal) ->
                val f = flagMap[fid]
                val isBool = f?.type == FlagType.BOOLEAN ||
                    targetVal.equals("true", true) ||
                    targetVal.equals("false", true)
                add(
                    PendingFlagAction(
                        flagId = fid,
                        currentValue = f?.defaultValue ?: "—",
                        newValue = targetVal,
                        isBoolean = isBool
                    )
                )
            }
        }

        val useReplay = replayActions.size < delta.size
        val chosen = if (useReplay) replayActions else delta
        val estSec = chosen.size * 0.45f + 0.4f
        return RestorePlan(
            strategy = if (useReplay) RestoreStrategy.CLEAR_ALL_AND_REPLAY else RestoreStrategy.DELTA,
            actions = chosen,
            deltaCount = delta.size,
            targetOverridesCount = target.overrides.size,
            estimatedSeconds = estSec
        )
    }

    fun exportSnapshotJson(snapshot: TimeMachineSnapshot): String =
        json.encodeToString(snapshot)
}
