package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.LearningRepository
import com.example.data.firebase.UserRepository
import com.example.data.firebase.VaultAndNoticeRepository
import com.example.data.firebase.unwrapFirestoreThrowable
import com.example.data.model.AiMuftiContext
import com.example.data.model.BookmarkItem
import com.example.data.model.Lesson
import com.example.data.model.MAX_HEARTS
import com.example.data.model.QuestionType
import com.example.data.model.QuizQuestion
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.localization.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizSessionState(
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val fillBlankAnswer: String = "",
    val hasSubmitted: Boolean = false,
    val isCurrentCorrect: Boolean = false,
    val correctCount: Int = 0,
    val heartsRemaining: Long = MAX_HEARTS,
    val isOutOfHearts: Boolean = false,
    val isCompleted: Boolean = false,
    val earnedXp: Long = 0L,
    val newStreak: Long = 0L,
    val bookmarkedQuestionIds: Set<String> = emptySet(),
    val errorMessage: String? = null
)

class QuizViewModel(
    private val currentUserId: String,
    private val lesson: Lesson,
    private val initialHearts: Long,
    learningRepository: LearningRepository? = null,
    private val userRepository: UserRepository? = null,
    private val vaultRepository: VaultAndNoticeRepository? = null,
    private val preloadedQuestions: List<QuizQuestion>? = null,
    private val fallbackQuestions: List<QuizQuestion> = emptyList(),
    private val onOfflineQuizFinished: ((lessonId: String, earnedXp: Long, heartsRemaining: Long) -> Unit)? = null,
    private val onOfflineBookmark: ((BookmarkItem) -> Unit)? = null
) : ViewModel() {

    val questionsState: StateFlow<UiState<List<QuizQuestion>>> =
        if (preloadedQuestions != null) {
            kotlinx.coroutines.flow.flowOf<UiState<List<QuizQuestion>>>(UiState.Success(preloadedQuestions))
                .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(preloadedQuestions))
        } else if (learningRepository == null) {
            kotlinx.coroutines.flow.flowOf<UiState<List<QuizQuestion>>>(UiState.Success(fallbackQuestions))
                .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(fallbackQuestions))
        } else {
            learningRepository.observeQuestionsByLesson(lesson.id)
                .map<List<QuizQuestion>, UiState<List<QuizQuestion>>> { remote ->
                    val merged = (remote + fallbackQuestions)
                        .distinctBy { q -> q.questionEn.trim().lowercase().ifBlank { q.id } }
                    UiState.Success(merged)
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error)
                    Log.w("QuizViewModel", "Error loading questions", root)
                    if (fallbackQuestions.isNotEmpty()) {
                        emit(UiState.Success(fallbackQuestions))
                    } else {
                        emit(UiState.Error(root.localizedMessage ?: "Failed to load questions"))
                    }
                }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000L),
                    if (fallbackQuestions.isNotEmpty()) UiState.Success(fallbackQuestions) else UiState.Loading
                )
        }

    private val _session = MutableStateFlow(
        QuizSessionState(heartsRemaining = initialHearts.coerceAtLeast(1L).coerceAtMost(MAX_HEARTS))
    )
    val session: StateFlow<QuizSessionState> = _session.asStateFlow()

    fun selectOption(index: Int) {
        if (_session.value.hasSubmitted) return
        _session.update { it.copy(selectedOptionIndex = index) }
    }

    fun updateFillBlankAnswer(text: String) {
        if (_session.value.hasSubmitted) return
        _session.update { it.copy(fillBlankAnswer = text) }
    }

    fun submitAnswer(question: QuizQuestion, language: AppLanguage) {
        val current = _session.value
        if (current.hasSubmitted) return

        val isCorrect = when (question.resolvedType) {
            QuestionType.MULTIPLE_CHOICE, QuestionType.TRUE_FALSE -> {
                current.selectedOptionIndex != null && current.selectedOptionIndex.toLong() == question.correctIndex
            }
            QuestionType.FILL_BLANK -> {
                val input = normalizeAnswer(current.fillBlankAnswer)
                val targetEn = normalizeAnswer(question.correctAnswerEn)
                val targetBn = normalizeAnswer(question.correctAnswerBn)
                input.isNotBlank() && (
                    (targetEn.isNotBlank() && input == targetEn) ||
                        (targetBn.isNotBlank() && input == targetBn)
                    )
            }
        }

        val updatedHearts = if (isCorrect) {
            current.heartsRemaining
        } else {
            (current.heartsRemaining - 1L).coerceAtLeast(0L)
        }

        _session.update {
            it.copy(
                hasSubmitted = true,
                isCurrentCorrect = isCorrect,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                heartsRemaining = updatedHearts
            )
        }

        if (!isCorrect && userRepository != null) {
            viewModelScope.launch {
                runCatching { userRepository.updateHearts(currentUserId, updatedHearts) }
                    .onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }
            }
        }
    }

    fun restoreOneHeart() {
        _session.update {
            it.copy(heartsRemaining = 1L, isOutOfHearts = false)
        }
        if (userRepository != null) {
            viewModelScope.launch {
                runCatching { userRepository.updateHearts(currentUserId, 1L) }
                    .onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }
            }
        }
    }

    fun nextOrFinish(totalQuestions: Int, userProfile: UserProfile?) {
        val current = _session.value
        if (current.isCompleted || !current.hasSubmitted) return
        if (current.currentIndex + 1 < totalQuestions) {
            _session.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOptionIndex = null,
                    fillBlankAnswer = "",
                    hasSubmitted = false,
                    isCurrentCorrect = false,
                    isOutOfHearts = current.heartsRemaining <= 0L
                )
            }
        } else {
            val bonus = if (current.correctCount == totalQuestions) 5L else 0L
            val xp = (lesson.xpReward + bonus).coerceAtLeast(10L)
            _session.update { it.copy(isCompleted = true, earnedXp = xp) }
            onOfflineQuizFinished?.invoke(lesson.id, xp, current.heartsRemaining)
            if (userProfile != null && userRepository != null) {
                viewModelScope.launch {
                    try {
                        val res = if (preloadedQuestions != null && lesson.id.startsWith("ai_mufti_")) {
                            userRepository.recordAiPracticeCompletion(
                                profile = userProfile,
                                earnedXp = xp,
                                remainingHearts = current.heartsRemaining
                            )
                        } else {
                            userRepository.recordLessonCompletion(
                                profile = userProfile,
                                lessonId = lesson.id,
                                earnedXp = xp,
                                remainingHearts = current.heartsRemaining
                            )
                        }
                        res.onSuccess { streak ->
                            _session.update { it.copy(newStreak = streak) }
                        }.onFailure { err ->
                            _session.update { it.copy(errorMessage = err.localizedMessage) }
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (err: Throwable) {
                        _session.update { it.copy(errorMessage = err.localizedMessage) }
                    }
                }
            }
        }
    }

    fun bookmarkQuestion(question: QuizQuestion) {
        if (_session.value.bookmarkedQuestionIds.contains(question.id)) return
        _session.update { it.copy(bookmarkedQuestionIds = it.bookmarkedQuestionIds + question.id) }
        viewModelScope.launch {
            try {
                val item = BookmarkItem(
                    userId = currentUserId,
                    titleEn = question.questionEn.take(120),
                    titleBn = question.questionBn.take(120),
                    arabicText = question.arabicText,
                    contentEn = question.explanationEn,
                    contentBn = question.explanationBn,
                    referenceSource = question.referenceSource,
                    sourceType = "QUIZ"
                )
                if (vaultRepository == null) {
                    onOfflineBookmark?.invoke(item)
                } else {
                    val res = vaultRepository.addBookmark(currentUserId, item)
                    if (res.isFailure) {
                        _session.update { it.copy(bookmarkedQuestionIds = it.bookmarkedQuestionIds - question.id) }
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Throwable) {
                _session.update { it.copy(bookmarkedQuestionIds = it.bookmarkedQuestionIds - question.id) }
            }
        }
    }

    fun buildAiContext(question: QuizQuestion, language: AppLanguage): AiMuftiContext =
        AiMuftiContext(
            questionText = question.localizedQuestion(language),
            arabicText = question.arabicText,
            explanation = question.localizedExplanation(language),
            referenceSource = question.referenceSource
        )

    private fun normalizeAnswer(raw: String): String =
        raw.trim()
            .lowercase()
            .replace(Regex("[.,!?;:'\"()\\-–—]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
}
