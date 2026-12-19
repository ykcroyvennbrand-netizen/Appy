package com.example.data.content

import android.content.Context
import android.util.Log
import com.example.data.model.ProphetStory
import com.example.data.model.ProphetStoryChapter
import com.example.data.model.StoryCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.InputStream

class StoryCatalogRepository(
    private val appContext: Context? = null
) {
    private val loadMutex = Mutex()

    @Volatile
    private var cachedStories: List<ProphetStory>? = null

    suspend fun getCatalog(): List<ProphetStory> {
        cachedStories?.let { return it }
        return loadMutex.withLock {
            cachedStories?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                loadAndMergeCatalog()
            }
            cachedStories = loaded
            loaded
        }
    }

    fun getCachedOrFallback(): List<ProphetStory> =
        cachedStories ?: enrichProphetParts(CuratedProphetStoriesPart2.all)

    suspend fun filterStories(
        extraRemote: List<ProphetStory>,
        category: StoryCategory?,
        query: String
    ): List<ProphetStory> = withContext(Dispatchers.Default) {
        val base = getCatalog()
        val combined = if (extraRemote.isEmpty()) {
            base
        } else {
            mergeDistinctStories(extraRemote + base)
        }

        val cleanQuery = query.trim().lowercase()
        val tokens = if (cleanQuery.isNotBlank()) {
            cleanQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
        } else {
            emptyList()
        }

        combined.filter { story ->
            val catMatch = category == null || story.resolvedCategory == category
            if (!catMatch) return@filter false
            if (tokens.isEmpty()) return@filter true

            val blob = buildString(256) {
                append(story.prophetNameEn).append(' ')
                append(story.prophetNameBn).append(' ')
                append(story.titleEn).append(' ')
                append(story.titleBn).append(' ')
                append(story.eraOrContextEn).append(' ')
                append(story.eraOrContextBn).append(' ')
                append(story.summaryEn).append(' ')
                append(story.summaryBn).append(' ')
                append(story.primaryReference)
            }.lowercase()

            tokens.all { blob.contains(it) }
        }
    }

    private fun loadAndMergeCatalog(): List<ProphetStory> {
        val partProphets = enrichProphetParts(CuratedProphetStoriesPart2.all)
        val assetStories = loadFromAssetsOrEmpty()
        return mergeDistinctStories(partProphets + assetStories)
    }

    private fun loadFromAssetsOrEmpty(): List<ProphetStory> {
        val ctx = appContext ?: return emptyList()
        return runCatching {
            ctx.assets.open(ASSET_FILE_NAME).use { stream ->
                parseStoriesJsonStream(stream)
            }
        }.onFailure { err ->
            Log.e("StoryCatalogRepo", "Failed to load $ASSET_FILE_NAME", err)
        }.getOrDefault(emptyList())
    }

    companion object {
        const val ASSET_FILE_NAME = "stories_library.json"

        fun canonicalKey(story: ProphetStory): String =
            story.prophetNameEn
                .trim()
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { story.id.ifBlank { story.titleEn.hashCode().toString() } }

        private fun enrichProphetParts(stories: List<ProphetStory>): List<ProphetStory> =
            stories.map { s ->
                if (s.eraOrContextEn.isNotBlank()) {
                    s
                } else {
                    s.copy(
                        category = StoryCategory.PROPHETS.key,
                        eraOrContextEn = "Quranic Prophet (Qisas al-Anbiya)",
                        eraOrContextBn = "কুরআনে বর্ণিত নবী (কাসাসুল আম্বিয়া)"
                    )
                }
            }

        private fun mergeDistinctStories(items: List<ProphetStory>): List<ProphetStory> {
            val seen = HashSet<String>(items.size)
            val out = ArrayList<ProphetStory>(items.size)
            for (story in items) {
                val key = story.prophetNameEn.trim().lowercase().ifBlank { story.titleEn.trim().lowercase() }
                if (key.isNotBlank() && seen.add(key)) {
                    out.add(story)
                }
            }
            // Keep clean category grouping: PROPHETS, SAHABA, QURANIC_STORIES, HISTORICAL_LESSONS
            val order = mapOf(
                StoryCategory.PROPHETS to 0,
                StoryCategory.SAHABA to 1,
                StoryCategory.QURANIC_STORIES to 2,
                StoryCategory.HISTORICAL_LESSONS to 3
            )
            return out.sortedBy { order[it.resolvedCategory] ?: 99 }
        }

        fun parseStoriesJsonStream(stream: InputStream): List<ProphetStory> {
            val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (raw.isBlank()) return emptyList()
            val array = JSONArray(raw)
            val result = ArrayList<ProphetStory>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val nameEn = obj.optString("prophetNameEn").trim()
                if (nameEn.isBlank()) continue

                val chaptersArr = obj.optJSONArray("chapters")
                val chapters = ArrayList<ProphetStoryChapter>(chaptersArr?.length() ?: 0)
                if (chaptersArr != null) {
                    for (j in 0 until chaptersArr.length()) {
                        val cObj = chaptersArr.optJSONObject(j) ?: continue
                        chapters.add(
                            ProphetStoryChapter(
                                headingEn = cObj.optString("headingEn"),
                                headingBn = cObj.optString("headingBn"),
                                storyEn = cObj.optString("storyEn"),
                                storyBn = cObj.optString("storyBn"),
                                quranRef = cObj.optString("quranRef")
                            )
                        )
                    }
                }

                val lessonsEnArr = obj.optJSONArray("keyLessonsEn")
                val lessonsEn = ArrayList<String>(lessonsEnArr?.length() ?: 0)
                if (lessonsEnArr != null) {
                    for (j in 0 until lessonsEnArr.length()) {
                        lessonsEnArr.optString(j).takeIf { it.isNotBlank() }?.let { lessonsEn.add(it) }
                    }
                }

                val lessonsBnArr = obj.optJSONArray("keyLessonsBn")
                val lessonsBn = ArrayList<String>(lessonsBnArr?.length() ?: 0)
                if (lessonsBnArr != null) {
                    for (j in 0 until lessonsBnArr.length()) {
                        lessonsBnArr.optString(j).takeIf { it.isNotBlank() }?.let { lessonsBn.add(it) }
                    }
                }

                result.add(
                    ProphetStory(
                        id = "story_${i + 100}",
                        category = obj.optString("category").ifBlank { StoryCategory.PROPHETS.key },
                        prophetNameEn = nameEn,
                        prophetNameBn = obj.optString("prophetNameBn"),
                        titleEn = obj.optString("titleEn"),
                        titleBn = obj.optString("titleBn"),
                        eraOrContextEn = obj.optString("eraOrContextEn"),
                        eraOrContextBn = obj.optString("eraOrContextBn"),
                        summaryEn = obj.optString("summaryEn"),
                        summaryBn = obj.optString("summaryBn"),
                        primaryReference = obj.optString("primaryReference"),
                        chapters = chapters,
                        keyLessonsEn = lessonsEn,
                        keyLessonsBn = lessonsBn,
                        active = true
                    )
                )
            }
            return result
        }
    }
}
