package com.example.data.model

import androidx.annotation.Keep
import com.example.localization.AppLanguage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val SUPER_ADMIN_UID = "piceQeEFxLZfpIfDX1ILN8BsQD02"
const val MAX_HEARTS = 5L

enum class UserRole(val key: String) {
    GUEST("guest"),
    USER("user"),
    ADMIN("admin"),
    SUPER_ADMIN("super_admin");

    companion object {
        fun fromKey(raw: String?): UserRole =
            entries.firstOrNull { it.key == raw } ?: USER
    }
}

object AdminPermission {
    const val MANAGE_CATEGORIES = "manage_categories"
    const val MANAGE_LESSONS = "manage_lessons"
    const val MANAGE_QUESTIONS = "manage_questions"
    const val MANAGE_HADITHS = "manage_hadiths"
    const val MANAGE_STORIES = "manage_stories"
    const val MANAGE_NOTICES = "manage_notices"
    const val VIEW_ANALYTICS = "view_analytics"

    val ALL = listOf(
        MANAGE_CATEGORIES,
        MANAGE_LESSONS,
        MANAGE_QUESTIONS,
        MANAGE_HADITHS,
        MANAGE_STORIES,
        MANAGE_NOTICES,
        VIEW_ANALYTICS
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoURL: String = "",
    val preferredLanguage: String = "en",
    val role: String = UserRole.USER.key,
    val permissions: List<String> = emptyList(),
    val xp: Long = 0L,
    val streakCount: Long = 0L,
    val hearts: Long = MAX_HEARTS,
    val completedLessons: List<String> = emptyList(),
    val lastStudyDate: String = "",
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedRole: UserRole
        get() = if (uid == SUPER_ADMIN_UID) UserRole.SUPER_ADMIN else UserRole.fromKey(role)

    val isAdminAccess: Boolean
        get() = resolvedRole == UserRole.SUPER_ADMIN || resolvedRole == UserRole.ADMIN

    fun hasPermission(permission: String): Boolean =
        resolvedRole == UserRole.SUPER_ADMIN ||
            (resolvedRole == UserRole.ADMIN && permissions.contains(permission))
}

@Keep
@IgnoreExtraProperties
data class QuizCategory(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val descriptionEn: String = "",
    val descriptionBn: String = "",
    val iconName: String = "menu_book",
    val iconUrl: String = "",
    val orderIndex: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && titleBn.isNotBlank()) titleBn else titleEn.ifBlank { titleBn }

    fun localizedDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && descriptionBn.isNotBlank()) descriptionBn else descriptionEn.ifBlank { descriptionBn }
}

@Keep
@IgnoreExtraProperties
data class Lesson(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val descriptionEn: String = "",
    val descriptionBn: String = "",
    val levelNumber: Long = 1L,
    val xpReward: Long = 20L,
    val orderIndex: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && titleBn.isNotBlank()) titleBn else titleEn.ifBlank { titleBn }

    fun localizedDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && descriptionBn.isNotBlank()) descriptionBn else descriptionEn.ifBlank { descriptionBn }
}

enum class QuestionType(val key: String) {
    MULTIPLE_CHOICE("MULTIPLE_CHOICE"),
    TRUE_FALSE("TRUE_FALSE"),
    FILL_BLANK("FILL_BLANK");

    companion object {
        fun fromKey(raw: String?): QuestionType =
            entries.firstOrNull { it.key == raw } ?: MULTIPLE_CHOICE
    }
}

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val categoryId: String = "",
    val type: String = QuestionType.MULTIPLE_CHOICE.key,
    val questionEn: String = "",
    val questionBn: String = "",
    val arabicText: String = "",
    val optionsEn: List<String> = emptyList(),
    val optionsBn: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val correctAnswerEn: String = "",
    val correctAnswerBn: String = "",
    val explanationEn: String = "",
    val explanationBn: String = "",
    val referenceSource: String = "",
    val referenceTextEn: String = "",
    val referenceTextBn: String = "",
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedType: QuestionType
        get() = QuestionType.fromKey(type)

    fun localizedQuestion(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && questionBn.isNotBlank()) questionBn else questionEn.ifBlank { questionBn }

    fun localizedOptions(lang: AppLanguage): List<String> {
        val list = if (lang == AppLanguage.BANGLA && optionsBn.isNotEmpty()) optionsBn else optionsEn
        return list.ifEmpty { optionsEn.ifEmpty { optionsBn } }
    }

    fun localizedExplanation(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && explanationBn.isNotBlank()) explanationBn else explanationEn.ifBlank { explanationBn }

    fun localizedReferenceText(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && referenceTextBn.isNotBlank()) referenceTextBn else referenceTextEn.ifBlank { referenceTextBn }

    fun localizedCorrectAnswer(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && correctAnswerBn.isNotBlank()) correctAnswerBn else correctAnswerEn.ifBlank { correctAnswerBn }
}

@Keep
@IgnoreExtraProperties
data class DailyHadith(
    @DocumentId val id: String = "",
    val type: String = "HADITH", // HADITH, AYAH, or DUA
    val topic: String = "",
    val arabicText: String = "",
    val textEn: String = "",
    val textBn: String = "",
    val explanationEn: String = "",
    val explanationBn: String = "",
    val narratorEn: String = "",
    val narratorBn: String = "",
    val collection: String = "",
    val referenceSource: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedText(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && textBn.isNotBlank()) textBn else textEn.ifBlank { textBn }

    fun localizedExplanation(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && explanationBn.isNotBlank()) explanationBn else explanationEn.ifBlank { explanationBn }

    fun localizedNarrator(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && narratorBn.isNotBlank()) narratorBn else narratorEn.ifBlank { narratorBn }
}

@Keep
@IgnoreExtraProperties
data class BookmarkItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val arabicText: String = "",
    val contentEn: String = "",
    val contentBn: String = "",
    val referenceSource: String = "",
    val note: String = "",
    val sourceType: String = "HADITH", // HADITH, AYAH, QUIZ
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && titleBn.isNotBlank()) titleBn else titleEn.ifBlank { titleBn }

    fun localizedContent(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && contentBn.isNotBlank()) contentBn else contentEn.ifBlank { contentBn }
}

@Keep
@IgnoreExtraProperties
data class AiChatSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val language: String = "en",
    val contextSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sender: String = "user", // "user" or "mufti"
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoticeItem(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val bodyEn: String = "",
    val bodyBn: String = "",
    val type: String = "NOTICE", // NOTICE, ANNOUNCEMENT, CHALLENGE, LESSON_UPDATE
    val targetCategoryId: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && titleBn.isNotBlank()) titleBn else titleEn.ifBlank { titleBn }

    fun localizedBody(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && bodyBn.isNotBlank()) bodyBn else bodyEn.ifBlank { bodyBn }
}

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "all", // specific uid or "all"
    val titleEn: String = "",
    val titleBn: String = "",
    val messageEn: String = "",
    val messageBn: String = "",
    val type: String = "ANNOUNCEMENT", // STREAK_REMINDER, NEW_LESSON, CHALLENGE, ANNOUNCEMENT
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && titleBn.isNotBlank()) titleBn else titleEn.ifBlank { titleBn }

    fun localizedMessage(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && messageBn.isNotBlank()) messageBn else messageEn.ifBlank { messageBn }
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val userId: String = "",
    val name: String = "",
    val photoURL: String = "",
    val xp: Long = 0L,
    val streakCount: Long = 0L,
    val completedCount: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class AdminDashboardStats(
    val totalUsers: Int = 0,
    val guestLearners: Int = 0,
    val totalCategories: Int = 0,
    val totalLessons: Int = 0,
    val totalQuestions: Int = 0,
    val totalHadiths: Int = 0,
    val totalStories: Int = 0,
    val activeNotices: Int = 0
)

data class AiMuftiContext(
    val questionText: String = "",
    val arabicText: String = "",
    val explanation: String = "",
    val referenceSource: String = ""
)

@Keep
@IgnoreExtraProperties
data class ProphetStoryChapter(
    val headingEn: String = "",
    val headingBn: String = "",
    val storyEn: String = "",
    val storyBn: String = "",
    val quranRef: String = ""
) {
    fun localizedHeading(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && headingBn.isNotBlank()) headingBn else headingEn.ifBlank { headingBn }

    fun localizedStory(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && storyBn.isNotBlank()) storyBn else storyEn.ifBlank { storyBn }
}

enum class StoryCategory(val key: String) {
    PROPHETS("PROPHETS"),
    SAHABA("SAHABA"),
    QURANIC_STORIES("QURANIC_STORIES"),
    HISTORICAL_LESSONS("HISTORICAL_LESSONS");

    companion object {
        fun fromKey(raw: String?): StoryCategory =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: PROPHETS
    }
}

@Keep
@IgnoreExtraProperties
data class ProphetStory(
    @DocumentId val id: String = "",
    val category: String = StoryCategory.PROPHETS.key,
    val prophetNameEn: String = "",
    val prophetNameBn: String = "",
    val titleEn: String = "",
    val titleBn: String = "",
    val eraOrContextEn: String = "",
    val eraOrContextBn: String = "",
    val summaryEn: String = "",
    val summaryBn: String = "",
    val chapters: List<ProphetStoryChapter> = emptyList(),
    val keyLessonsEn: List<String> = emptyList(),
    val keyLessonsBn: List<String> = emptyList(),
    val primaryReference: String = "",
    val orderIndex: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedCategory: StoryCategory
        get() = StoryCategory.fromKey(category)

    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && prophetNameBn.isNotBlank()) prophetNameBn else prophetNameEn.ifBlank { prophetNameBn }

    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && titleBn.isNotBlank()) titleBn else titleEn.ifBlank { titleBn }

    fun localizedEra(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && eraOrContextBn.isNotBlank()) eraOrContextBn else eraOrContextEn.ifBlank { eraOrContextBn }

    fun localizedSummary(lang: AppLanguage): String =
        if (lang == AppLanguage.BANGLA && summaryBn.isNotBlank()) summaryBn else summaryEn.ifBlank { summaryBn }

    fun localizedLessons(lang: AppLanguage): List<String> {
        val list = if (lang == AppLanguage.BANGLA && keyLessonsBn.isNotEmpty()) keyLessonsBn else keyLessonsEn
        return list.ifEmpty { keyLessonsEn.ifEmpty { keyLessonsBn } }
    }
}

