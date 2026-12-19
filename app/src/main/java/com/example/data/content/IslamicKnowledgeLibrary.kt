package com.example.data.content

import com.example.data.model.DailyHadith
import com.example.data.model.Lesson
import com.example.data.model.ProphetStory
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import java.util.Calendar

object IslamicKnowledgeLibrary {

    @Volatile
    private var attachedHadithRepo: HadithCatalogRepository? = null

    @Volatile
    private var attachedStoryRepo: StoryCatalogRepository? = null

    @Volatile
    private var attachedQuizRepo: QuizCatalogRepository? = null

    fun attachCatalogs(
        hadithRepo: HadithCatalogRepository,
        storyRepo: StoryCatalogRepository,
        quizRepo: QuizCatalogRepository
    ) {
        attachedHadithRepo = hadithRepo
        attachedStoryRepo = storyRepo
        attachedQuizRepo = quizRepo
    }

    fun getDailyReflection(): DailyHadith {
        val all = getAllDailyHadiths()
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return all[dayIndex % all.size]
    }

    fun getHadiths(topic: String, excludeRefs: List<String> = emptyList()): List<DailyHadith> {
        val all = getAllDailyHadiths()
        val excludeSet = excludeRefs.map { it.trim().lowercase() }.toSet()
        val clean = topic.trim().lowercase()
        val matched = if (clean.isBlank() || clean == "all") {
            all
        } else {
            all.filter { h ->
                h.topic.equals(topic.trim(), ignoreCase = true) ||
                    h.textEn.lowercase().contains(clean) ||
                    h.textBn.lowercase().contains(clean)
            }.ifEmpty { CuratedHadithLibrary.getHadiths(topic, excludeRefs) }
        }
        return matched.filter { it.referenceSource.trim().lowercase() !in excludeSet }
    }

    fun getAllDailyHadiths(): List<DailyHadith> =
        attachedHadithRepo?.getCachedOrFallback() ?: CuratedHadithLibrary.allDailyHadiths()

    fun getAllProphetStories(): List<ProphetStory> =
        attachedStoryRepo?.getCachedOrFallback() ?: CuratedProphetStoriesPart2.all

    fun findProphetStory(query: String): ProphetStory? {
        val allStories = getAllProphetStories()
        val q = query.trim().lowercase()
        if (q.isBlank()) return allStories.firstOrNull() ?: CuratedProphetStoriesPart2.muhammad
        return allStories.firstOrNull { story ->
            val en = story.prophetNameEn.lowercase()
            val bn = story.prophetNameBn.lowercase()
            val title = story.titleEn.lowercase()
            en.contains(q) || q.contains(en.removePrefix("prophet ").substringBefore(" (")) ||
                bn.contains(q) || title.contains(q)
        }
    }

    fun getCuratedCategories(): List<QuizCategory> =
        attachedQuizRepo?.getCategories() ?: CuratedQuizLibrary.bundles.map { it.category }

    fun getCuratedLessons(): List<Lesson> =
        attachedQuizRepo?.getLessons() ?: QuizCatalogRepository.buildAll80Lessons()

    fun getCuratedBundles(): List<CuratedCurriculumBundle> {
        val lessons = getCuratedLessons()
        val allQuestions = getAllQuizQuestions()
        val byCat = CuratedQuizLibrary.bundles.associateBy { it.category.id }
        val byLesson = allQuestions.groupBy { it.lessonId }
        return lessons.mapNotNull { lesson ->
            val cat = byCat[lesson.categoryId]?.category ?: return@mapNotNull null
            CuratedCurriculumBundle(
                category = cat,
                lesson = lesson,
                questions = byLesson[lesson.id].orEmpty()
            )
        }
    }

    fun getAllQuizQuestions(): List<QuizQuestion> =
        attachedQuizRepo?.getCachedOrFallback() ?: CuratedQuizLibrary.allCuratedFallbackQuestions()

    fun getQuestionsForLesson(lessonId: String): List<QuizQuestion> {
        val repoQuestions = attachedQuizRepo?.getQuestionsForLesson(lessonId).orEmpty()
        if (repoQuestions.isNotEmpty()) return repoQuestions
        return CuratedQuizLibrary.bundles.firstOrNull { it.lesson.id == lessonId }?.questions.orEmpty()
    }

    fun getQuizQuestions(topic: String, count: Int = 6): List<QuizQuestion> =
        attachedQuizRepo?.getQuestionsForTopic(topic, count)
            ?: CuratedQuizLibrary.getQuestionsForTopic(topic, count)
}
