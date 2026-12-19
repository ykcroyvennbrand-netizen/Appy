package com.example.data.content

import android.content.Context
import android.util.Log
import com.example.data.model.DailyHadith
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.InputStream

data class TopicCount(
    val topic: String,
    val count: Int
)

class HadithCatalogRepository(
    private val appContext: Context? = null
) {
    private val loadMutex = Mutex()

    @Volatile
    private var cachedCatalog: List<DailyHadith>? = null

    @Volatile
    private var cachedIndex: List<Pair<DailyHadith, String>>? = null

    suspend fun getCatalog(): List<DailyHadith> {
        cachedCatalog?.let { return it }
        return loadMutex.withLock {
            cachedCatalog?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                loadFromAssetsOrFallback()
            }
            cachedCatalog = loaded
            cachedIndex = loaded.map { h -> h to buildSearchBlob(h) }
            loaded
        }
    }

    fun getCachedOrFallback(): List<DailyHadith> =
        cachedCatalog ?: CuratedHadithLibrary.allDailyHadiths()

    suspend fun searchAndFilter(
        extraRemote: List<DailyHadith>,
        extraFetched: List<DailyHadith>,
        topic: String,
        query: String
    ): List<DailyHadith> = withContext(Dispatchers.Default) {
        val base = getCatalog()
        val combined = if (extraRemote.isEmpty() && extraFetched.isEmpty()) {
            base
        } else {
            mergeDistinct(extraRemote + extraFetched + base)
        }

        val indexed = if (extraRemote.isEmpty() && extraFetched.isEmpty() && cachedIndex != null) {
            cachedIndex!!
        } else {
            combined.map { h -> h to buildSearchBlob(h) }
        }

        filterIndexed(indexed, topic, query)
    }

    fun computeTopicsWithCounts(items: List<DailyHadith>): List<TopicCount> {
        val counts = LinkedHashMap<String, Int>()
        items.forEach { h ->
            val t = h.topic.trim().ifBlank { "General Sunnah" }
            counts[t] = (counts[t] ?: 0) + 1
        }
        return counts.entries
            .sortedByDescending { it.value }
            .map { TopicCount(it.key, it.value) }
    }

    private fun loadFromAssetsOrFallback(): List<DailyHadith> {
        val ctx = appContext ?: return CuratedHadithLibrary.allDailyHadiths()
        val parsed = runCatching {
            ctx.assets.open(ASSET_FILE_NAME).use { stream ->
                parseHadithJsonStream(stream)
            }
        }.onFailure { err ->
            Log.e("HadithCatalogRepo", "Failed to load $ASSET_FILE_NAME, falling back", err)
        }.getOrNull()

        return if (!parsed.isNullOrEmpty()) {
            parsed
        } else {
            CuratedHadithLibrary.allDailyHadiths()
        }
    }

    companion object {
        const val ASSET_FILE_NAME = "hadiths_1000.json"
        const val PAGE_SIZE = 25

        fun parseHadithJsonStream(stream: InputStream): List<DailyHadith> {
            val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (raw.isBlank()) return emptyList()
            val array = JSONArray(raw)
            val result = ArrayList<DailyHadith>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { "hadith_${i + 1}" }
                val textEn = obj.optString("textEn").trim()
                val textBn = obj.optString("textBn").trim()
                if (textEn.isBlank() && textBn.isBlank()) continue
                result.add(
                    DailyHadith(
                        id = id,
                        type = obj.optString("type").ifBlank { "HADITH" },
                        topic = obj.optString("topic").ifBlank { "General Sunnah" },
                        arabicText = obj.optString("arabicText"),
                        textEn = textEn,
                        textBn = textBn,
                        explanationEn = obj.optString("explanationEn"),
                        explanationBn = obj.optString("explanationBn"),
                        narratorEn = obj.optString("narratorEn"),
                        narratorBn = obj.optString("narratorBn"),
                        collection = obj.optString("collection"),
                        referenceSource = obj.optString("referenceSource"),
                        active = true
                    )
                )
            }
            return result
        }

        fun buildSearchBlob(h: DailyHadith): String = buildString(256) {
            append(h.topic).append(' ')
            append(h.collection).append(' ')
            append(h.narratorEn).append(' ')
            append(h.narratorBn).append(' ')
            append(h.referenceSource).append(' ')
            append(h.textEn).append(' ')
            append(h.textBn).append(' ')
            append(h.explanationEn).append(' ')
            append(h.explanationBn).append(' ')
            append(h.arabicText)
        }.lowercase()

        fun mergeDistinct(items: List<DailyHadith>): List<DailyHadith> =
            items.distinctBy { h ->
                val textKey = h.textEn.ifBlank { h.textBn }.trim().take(70).lowercase()
                val refKey = h.referenceSource.trim().lowercase()
                if (textKey.isNotBlank()) "$textKey|$refKey" else h.id
            }

        fun filterIndexed(
            indexed: List<Pair<DailyHadith, String>>,
            topic: String,
            query: String
        ): List<DailyHadith> {
            val cleanTopic = topic.trim()
            val hasTopicFilter = cleanTopic.isNotBlank() && !cleanTopic.equals("ALL", ignoreCase = true)
            val topicLower = cleanTopic.lowercase()
            val topicTokens = if (hasTopicFilter) {
                topicLower.split(" ", "&", "/").map { it.trim() }.filter { it.length >= 3 }
            } else {
                emptyList()
            }

            val cleanQuery = query.trim().lowercase()
            val queryTokens = if (cleanQuery.isNotBlank()) {
                cleanQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
            } else {
                emptyList()
            }

            if (!hasTopicFilter && queryTokens.isEmpty()) {
                return indexed.map { it.first }
            }

            val hasExactBucket = hasTopicFilter && indexed.any { it.first.topic.equals(cleanTopic, ignoreCase = true) }

            val out = ArrayList<DailyHadith>(indexed.size / 4 + 16)
            for ((hadith, blob) in indexed) {
                if (hasTopicFilter) {
                    val exactTopic = hadith.topic.equals(cleanTopic, ignoreCase = true)
                    if (hasExactBucket) {
                        if (!exactTopic) continue
                    } else {
                        val tokenMatch = exactTopic || topicTokens.any { blob.contains(it) }
                        if (!tokenMatch) continue
                    }
                }
                if (queryTokens.isNotEmpty()) {
                    var allMatch = true
                    for (token in queryTokens) {
                        if (!blob.contains(token)) {
                            allMatch = false
                            break
                        }
                    }
                    if (!allMatch) continue
                }
                out.add(hadith)
            }
            return out
        }
    }
}
