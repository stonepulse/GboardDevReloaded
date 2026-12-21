package com.gboarddev.data.db

import android.content.Context
import com.gboarddev.data.model.ChangedFlagDefault
import com.gboarddev.data.model.FlagDiffResult
import com.gboarddev.data.model.FlagSnapshot
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Stores per-version Gboard flag snapshots locally and computes diffs
 * between previous and current Gboard versions.
 */
class FlagDiffEngine(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    private val snapshotsDir = File(context.filesDir, "snapshots").apply { mkdirs() }

    fun saveSnapshot(snapshot: FlagSnapshot) {
        val file = File(snapshotsDir, "gboard_${snapshot.versionCode}.json")
        file.writeText(json.encodeToString(snapshot))
    }

    fun loadAllSnapshots(): List<FlagSnapshot> {
        return snapshotsDir.listFiles { f -> f.extension == "json" }
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString<FlagSnapshot>(file.readText()) }.getOrNull()
            }
            ?.sortedByDescending { it.versionCode }
            ?: emptyList()
    }

    fun computeDiff(older: FlagSnapshot, newer: FlagSnapshot): FlagDiffResult {
        val oldMap = older.flags.associateBy { it.name }
        val newMap = newer.flags.associateBy { it.name }

        val added = newer.flags.filter { it.name !in oldMap }
        val removed = older.flags.filter { it.name !in newMap }
        val changed = newer.flags.mapNotNull { newEntry ->
            val oldEntry = oldMap[newEntry.name] ?: return@mapNotNull null
            if (oldEntry.defaultValue != newEntry.defaultValue &&
                oldEntry.defaultValue != "—" &&
                newEntry.defaultValue != "—"
            ) {
                ChangedFlagDefault(
                    name = newEntry.name,
                    type = newEntry.type,
                    oldDefault = oldEntry.defaultValue,
                    newDefault = newEntry.defaultValue
                )
            } else {
                null
            }
        }

        return FlagDiffResult(
            oldVersionName = older.versionName,
            newVersionName = newer.versionName,
            added = added,
            removed = removed,
            changed = changed
        )
    }
}
