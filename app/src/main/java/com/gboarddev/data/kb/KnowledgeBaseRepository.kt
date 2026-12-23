package com.gboarddev.data.kb

import android.content.Context
import androidx.core.content.edit
import com.gboarddev.R
import com.gboarddev.data.model.GboardFlag
import com.gboarddev.data.model.PopularFeature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class KnowledgeBaseBundle(
    val schemaVersion: Int = 1,
    val updatedAt: String = "",
    val flags: List<GboardFlag> = emptyList(),
    val popularFeatures: List<PopularFeature> = emptyList()
)

sealed interface OtaSyncResult {
    data class Updated(val updatedAt: String, val flagCount: Int) : OtaSyncResult
    data object AlreadyUpToDate : OtaSyncResult
    data class Error(val message: String) : OtaSyncResult
}

/**
 * Offline-first knowledge base repository:
 * 1. Bundled assets/knowledge_base.json (always available offline)
 * 2. OTA cache filesDir/kb_cache.json (updated from GitHub/CDN with ETag)
 * 3. User notes filesDir/user_notes.json (never overwritten by OTA)
 */
class KnowledgeBaseRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private val cacheFile = File(context.filesDir, "kb_cache.json")
    private val etagFile = File(context.filesDir, "kb_cache.etag")
    private val userNotesFile = File(context.filesDir, "user_notes.json")
    private val prefs = context.getSharedPreferences("kb_prefs", Context.MODE_PRIVATE)

    companion object {
        const val DEFAULT_OTA_URL =
            "https://raw.githubusercontent.com/stonepulse/gboard-flags-db/main/knowledge_base.json"
    }

    fun getOtaUrl(): String =
        prefs.getString("ota_url", DEFAULT_OTA_URL) ?: DEFAULT_OTA_URL

    fun setOtaUrl(url: String) {
        prefs.edit { putString("ota_url", url.trim()) }
    }

    fun loadBundle(): KnowledgeBaseBundle {
        val cached = if (cacheFile.exists()) {
            runCatching { json.decodeFromString<KnowledgeBaseBundle>(cacheFile.readText()) }.getOrNull()
        } else null

        val bundled = runCatching {
            context.assets.open("knowledge_base.json").bufferedReader().use {
                json.decodeFromString<KnowledgeBaseBundle>(it.readText())
            }
        }.getOrNull() ?: KnowledgeBaseBundle()

        return if (cached != null && cached.schemaVersion >= bundled.schemaVersion) {
            cached
        } else {
            bundled
        }
    }

    fun loadUserNotes(): Map<String, String> {
        if (!userNotesFile.exists()) return emptyMap()
        return runCatching {
            json.decodeFromString<Map<String, String>>(userNotesFile.readText())
        }.getOrElse { emptyMap() }
    }

    fun saveUserNote(flagId: String, note: String) {
        val notes = loadUserNotes().toMutableMap()
        val trimmed = note.trim()
        if (trimmed.isEmpty()) {
            notes.remove(flagId)
        } else {
            notes[flagId] = trimmed
        }
        userNotesFile.writeText(json.encodeToString(notes))
    }

    suspend fun syncFromNetwork(urlString: String = getOtaUrl()): OtaSyncResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                    if (etagFile.exists() && cacheFile.exists()) {
                        setRequestProperty("If-None-Match", etagFile.readText().trim())
                    }
                }
                try {
                    val code = conn.responseCode
                    if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                        return@withContext OtaSyncResult.AlreadyUpToDate
                    }
                    if (code !in 200..299) {
                        return@withContext OtaSyncResult.Error("HTTP $code")
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val parsed = json.decodeFromString<KnowledgeBaseBundle>(body)

                    val tmp = File(context.filesDir, "kb_cache.tmp")
                    tmp.writeText(body)
                    tmp.renameTo(cacheFile)

                    conn.getHeaderField("ETag")?.let { etagFile.writeText(it) }
                    OtaSyncResult.Updated(parsed.updatedAt, parsed.flags.size)
                } finally {
                    conn.disconnect()
                }
            }.getOrElse { e ->
                OtaSyncResult.Error(e.localizedMessage ?: context.getString(R.string.network_error))
            }
        }
}
