package com.example.data.content

import android.content.Context
import android.util.Log
import com.example.data.model.Lesson
import com.example.data.model.QuestionType
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.InputStream

class QuizCatalogRepository(
    private val appContext: Context? = null
) {
    private val loadMutex = Mutex()

    @Volatile
    private var cachedQuestions: List<QuizQuestion>? = null

    @Volatile
    private var cachedByLesson: Map<String, List<QuizQuestion>>? = null

    suspend fun getCatalog(): List<QuizQuestion> {
        cachedQuestions?.let { return it }
        return loadMutex.withLock {
            cachedQuestions?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                loadFromAssetsOrFallback()
            }
            cachedQuestions = loaded
            cachedByLesson = loaded.groupBy { it.lessonId }
            loaded
        }
    }

    fun getCachedOrFallback(): List<QuizQuestion> =
        cachedQuestions ?: CuratedQuizLibrary.allCuratedFallbackQuestions()

    fun getCategories(): List<QuizCategory> = CuratedQuizLibrary.bundles.map { it.category }

    fun getLessons(): List<Lesson> = buildAll80Lessons()

    fun getQuestionsForLesson(lessonId: String): List<QuizQuestion> {
        val byLesson = cachedByLesson
        if (byLesson != null) {
            return byLesson[lessonId].orEmpty()
        }
        return getCachedOrFallback().filter { it.lessonId == lessonId }
    }

    fun getQuestionsForTopic(topic: String, requestedCount: Int = 6): List<QuizQuestion> {
        val all = cachedQuestions
        if (all.isNullOrEmpty()) {
            return CuratedQuizLibrary.getQuestionsForTopic(topic, requestedCount)
        }
        val clean = topic.trim().lowercase()
        val maxWanted = requestedCount.coerceIn(3, 30)
        val catId = inferCategoryId(clean)

        val queryTokens = clean
            .split(Regex("[\\s,!.?؟/()]+"))
            .filter { it.length >= 3 && it !in stopWords }

        val textMatched = if (queryTokens.isNotEmpty()) {
            all.mapNotNull { q ->
                val hay = "${q.questionEn} ${q.questionBn} ${q.explanationEn} ${q.referenceSource}".lowercase()
                val score = queryTokens.count { hay.contains(it) }
                if (score > 0) q to score else null
            }.sortedByDescending { it.second }.map { it.first }
        } else {
            emptyList()
        }

        val catMatched = if (catId != null) {
            all.filter { it.categoryId == catId }.shuffled()
        } else {
            emptyList()
        }

        val pool = (textMatched + catMatched + all.shuffled()).distinctBy { it.id }
        return pool.take(maxWanted)
    }

    private fun loadFromAssetsOrFallback(): List<QuizQuestion> {
        val ctx = appContext ?: return CuratedQuizLibrary.allCuratedFallbackQuestions()
        val parsed = runCatching {
            ctx.assets.open(ASSET_FILE_NAME).use { stream ->
                parseQuestionsJsonStream(stream)
            }
        }.onFailure { err ->
            Log.e("QuizCatalogRepo", "Failed to load $ASSET_FILE_NAME, falling back", err)
        }.getOrNull()

        return if (!parsed.isNullOrEmpty()) {
            parsed
        } else {
            CuratedQuizLibrary.allCuratedFallbackQuestions()
        }
    }

    companion object {
        const val ASSET_FILE_NAME = "questions_1000.json"

        private val stopWords = setOf(
            "the", "and", "for", "with", "story", "of", "islam", "islamic", "quiz",
            "about", "from", "prophet", "nabi", "কাহিনী", "ইসলামিক", "কুইজ"
        )

        private val level1LessonIds = mapOf(
            "cur_cat_prophets" to "cur_les_prophets",
            "cur_cat_hadith" to "cur_les_hadith",
            "cur_cat_quran" to "cur_les_quran",
            "cur_cat_seerah" to "cur_les_seerah",
            "cur_cat_fiqh" to "cur_les_fiqh",
            "cur_cat_sahaba" to "cur_les_sahaba",
            "cur_cat_dua" to "cur_les_dua",
            "cur_cat_akhlaq" to "cur_les_akhlaq"
        )

        fun buildAll80Lessons(): List<Lesson> {
            val out = ArrayList<Lesson>(80)
            CuratedQuizLibrary.bundles.forEach { bundle ->
                val cat = bundle.category
                val baseLesson = bundle.lesson
                // Level 1 keeps exact canonical ID for existing learner progress compatibility
                out.add(baseLesson)
                val suffix = cat.id.removePrefix("cur_cat_")
                for (lvl in 2..10) {
                    val lvlLong = lvl.toLong()
                    out.add(
                        Lesson(
                            id = "cur_les_${suffix}_$lvl",
                            categoryId = cat.id,
                            titleEn = "${cat.titleEn} — Level $lvl",
                            titleBn = "${cat.titleBn} — ধাপ $lvl",
                            descriptionEn = "Level $lvl progressive mastery in ${cat.titleEn}",
                            descriptionBn = "${cat.titleBn} বিষয়ক ধাপ $lvl ধারাবাহিক অনুশীলন",
                            levelNumber = lvlLong,
                            xpReward = 25L + (lvlLong * 5L),
                            orderIndex = lvlLong - 1L,
                            published = true
                        )
                    )
                }
            }
            return out
        }

        private fun inferCategoryId(q: String): String? = when {
            "prophet" in q || "qisas" in q || "nabi" in q || "নবী" in q ||
                "adam" in q || "idris" in q || "nuh" in q || "hud" in q || "salih" in q ||
                "ibrahim" in q || "lut" in q || "ismail" in q || "ishaq" in q || "yaqub" in q ||
                "yusuf" in q || "ayyub" in q || "shuayb" in q || "shu'ayb" in q ||
                "musa" in q || "harun" in q || "dhul-kifl" in q || "dawud" in q ||
                "sulaiman" in q || "ilyas" in q || "yasa" in q || "yunus" in q ||
                "zakariyya" in q || "yahya" in q || "isa" in q || "asiyah" in q -> "cur_cat_prophets"
            "hadith" in q || "sunnah" in q || "bukhari" in q || "muslim" in q ||
                "tirmidhi" in q || "হাদীস" in q || "বুখারী" in q -> "cur_cat_hadith"
            "quran" in q || "tafsir" in q || "kahf" in q || "khidr" in q || "luqman" in q ||
                "dhul-qarnayn" in q || "maryam" in q || "ukhdud" in q ||
                "surah" in q || "কুরআন" in q || "কাহাফ" in q || "লুকমান" in q -> "cur_cat_quran"
            "seerah" in q || "muhammad" in q || "hijrah" in q || "badr" in q || "uhud" in q ||
                "khandaq" in q || "hudaybiyyah" in q || "makkah" in q || "thawr" in q ||
                "সীরাত" in q || "মুহাম্মাদ" in q || "হিজরত" in q || "বদর" in q -> "cur_cat_seerah"
            "fiqh" in q || "salah" in q || "pillar" in q || "zakat" in q || "fast" in q ||
                "ramadan" in q || "hajj" in q || "umrah" in q || "নামাজ" in q || "রোজা" in q -> "cur_cat_fiqh"
            "sahaba" in q || "companion" in q || "abu bakr" in q || "umar" in q || "uthman" in q ||
                "ali" in q || "khadijah" in q || "aisha" in q || "bilal" in q || "salman" in q ||
                "khalid" in q || "fatimah" in q || "mu'akhah" in q || "সাহাবা" in q || "আবু বকর" in q || "উমর" in q -> "cur_cat_sahaba"
            "dua" in q || "adhkar" in q || "dhikr" in q || "repentance" in q || "দোয়া" in q || "জিকির" in q -> "cur_cat_dua"
            "akhlaq" in q || "character" in q || "moral" in q || "patience" in q || "family" in q ||
                "আখলাক" in q || "চরিত্র" in q -> "cur_cat_akhlaq"
            else -> null
        }

        fun parseQuestionsJsonStream(stream: InputStream): List<QuizQuestion> {
            val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (raw.isBlank()) return emptyList()
            val array = JSONArray(raw)
            val result = ArrayList<QuizQuestion>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { "cur_q_${i + 1}" }
                val qEn = obj.optString("questionEn").trim()
                val qBn = obj.optString("questionBn").trim()
                if (qEn.isBlank() && qBn.isBlank()) continue

                val optEnArr = obj.optJSONArray("optionsEn")
                val optEn = ArrayList<String>(optEnArr?.length() ?: 0)
                if (optEnArr != null) {
                    for (j in 0 until optEnArr.length()) {
                        optEn.add(optEnArr.optString(j))
                    }
                }

                val optBnArr = obj.optJSONArray("optionsBn")
                val optBn = ArrayList<String>(optBnArr?.length() ?: 0)
                if (optBnArr != null) {
                    for (j in 0 until optBnArr.length()) {
                        optBn.add(optBnArr.optString(j))
                    }
                }

                result.add(
                    QuizQuestion(
                        id = id,
                        lessonId = obj.optString("lessonId"),
                        categoryId = obj.optString("categoryId"),
                        type = obj.optString("type").ifBlank { QuestionType.MULTIPLE_CHOICE.key },
                        questionEn = qEn,
                        questionBn = qBn,
                        arabicText = obj.optString("arabicText"),
                        optionsEn = optEn,
                        optionsBn = optBn,
                        correctIndex = obj.optLong("correctIndex", 0L),
                        correctAnswerEn = obj.optString("correctAnswerEn"),
                        correctAnswerBn = obj.optString("correctAnswerBn"),
                        explanationEn = obj.optString("explanationEn"),
                        explanationBn = obj.optString("explanationBn"),
                        referenceSource = obj.optString("referenceSource"),
                        referenceTextEn = obj.optString("referenceTextEn"),
                        referenceTextBn = obj.optString("referenceTextBn"),
                        orderIndex = obj.optLong("orderIndex", i.toLong())
                    )
                )
            }
            return result
        }
    }
}
