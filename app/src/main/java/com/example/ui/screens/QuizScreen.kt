package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AiMuftiContext
import com.example.data.model.Lesson
import com.example.data.model.MAX_HEARTS
import com.example.data.model.QuestionType
import com.example.data.model.QuizQuestion
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.HeartRed
import com.example.ui.theme.HeartSoft
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.QuizViewModel

@Composable
fun QuizScreen(
    lesson: Lesson,
    userProfile: UserProfile?,
    quizViewModel: QuizViewModel,
    language: AppLanguage,
    onExit: () -> Unit,
    onAskAiMufti: (AiMuftiContext) -> Unit
) {
    val strings = LocalStrings.current
    val questionsState by quizViewModel.questionsState.collectAsStateWithLifecycle()
    val session by quizViewModel.session.collectAsStateWithLifecycle()
    var showExitConfirm by remember { mutableStateOf(false) }

    val handleExitRequest = {
        val hasProgress = !session.isCompleted && (session.currentIndex > 0 || session.hasSubmitted)
        if (hasProgress) {
            showExitConfirm = true
        } else {
            onExit()
        }
    }

    BackHandler { handleExitRequest() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Lesson Progress Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = handleExitRequest,
                modifier = Modifier.testTag("quiz_exit_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = strings.exitQuiz, tint = TextPrimary)
            }

            val total = (questionsState as? UiState.Success)?.data?.size ?: 1
            val targetProgress = if (session.isCompleted) 1f else {
                ((session.currentIndex + if (session.hasSubmitted) 1 else 0).toFloat() / total.coerceAtLeast(1).toFloat())
            }
            val animatedProgress by animateFloatAsState(targetValue = targetProgress, label = "quizProgress")

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = EmeraldPrimary,
                trackColor = SoftSurface,
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
            )

            Spacer(Modifier.width(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Rounded.Favorite,
                    contentDescription = strings.heartsLabel,
                    tint = HeartRed,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "${session.heartsRemaining}/$MAX_HEARTS",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }

        when (val state = questionsState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            }
            is UiState.Error -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        title = lesson.localizedTitle(language),
                        body = state.message,
                        actionLabel = strings.backToLearn,
                        onAction = onExit
                    )
                }
            }
            is UiState.Success -> {
                val questions = state.data
                if (questions.isEmpty()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            title = lesson.localizedTitle(language),
                            body = strings.noQuestionsInLesson,
                            actionLabel = strings.backToLearn,
                            onAction = onExit
                        )
                    }
                } else if (session.isCompleted) {
                    LessonCompletionView(
                        totalQuestions = questions.size,
                        correctCount = session.correctCount,
                        earnedXp = session.earnedXp,
                        streakCount = session.newStreak.coerceAtLeast(userProfile?.streakCount ?: 1L),
                        onBackToLearn = onExit
                    )
                } else if (session.isOutOfHearts) {
                    OutOfHeartsView(
                        onRestoreHeart = { quizViewModel.restoreOneHeart() },
                        onExit = onExit
                    )
                } else {
                    val currentQuestion = questions[session.currentIndex.coerceIn(0, questions.lastIndex)]
                    QuizQuestionBody(
                        question = currentQuestion,
                        index = session.currentIndex,
                        total = questions.size,
                        selectedIndex = session.selectedOptionIndex,
                        fillBlankAnswer = session.fillBlankAnswer,
                        hasSubmitted = session.hasSubmitted,
                        isCurrentCorrect = session.isCurrentCorrect,
                        isBookmarked = session.bookmarkedQuestionIds.contains(currentQuestion.id),
                        language = language,
                        onSelectOption = { quizViewModel.selectOption(it) },
                        onFillBlankChange = { quizViewModel.updateFillBlankAnswer(it) },
                        onCheck = { quizViewModel.submitAnswer(currentQuestion, language) },
                        onNext = { quizViewModel.nextOrFinish(questions.size, userProfile) },
                        onBookmark = { quizViewModel.bookmarkQuestion(currentQuestion) },
                        onAskAiMufti = {
                            onAskAiMufti(quizViewModel.buildAiContext(currentQuestion, language))
                        }
                    )
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = PureWhite,
            title = { Text(strings.confirmExitQuizTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.confirmExitQuizMessage, color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExit()
                    }
                ) {
                    Text(strings.exitQuiz, color = HeartRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text(strings.stayButton, color = EmeraldDark, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun QuizQuestionBody(
    question: QuizQuestion,
    index: Int,
    total: Int,
    selectedIndex: Int?,
    fillBlankAnswer: String,
    hasSubmitted: Boolean,
    isCurrentCorrect: Boolean,
    isBookmarked: Boolean,
    language: AppLanguage,
    onSelectOption: (Int) -> Unit,
    onFillBlankChange: (String) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    onBookmark: () -> Unit,
    onAskAiMufti: () -> Unit
) {
    val strings = LocalStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = String.format(strings.questionProgress, index + 1, total),
            style = MaterialTheme.typography.labelLarge,
            color = EmeraldDark,
            fontWeight = FontWeight.SemiBold
        )

        TactileSurfaceCard(
            containerColor = SoftSurface,
            borderColor = SubtleBorder,
            cornerRadius = 22.dp
        ) {
            if (question.arabicText.isNotBlank()) {
                Text(
                    text = question.arabicText,
                    fontFamily = ArabicFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 36.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }
            Text(
                text = question.localizedQuestion(language),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        when (question.resolvedType) {
            QuestionType.MULTIPLE_CHOICE -> {
                val options = question.localizedOptions(language)
                options.forEachIndexed { idx, optionText ->
                    val isSelected = selectedIndex == idx
                    val isCorrectOption = idx.toLong() == question.correctIndex
                    val cardBg = when {
                        hasSubmitted && isCorrectOption -> MintTintSurface
                        hasSubmitted && isSelected && !isCorrectOption -> HeartSoft
                        isSelected -> MintTintSurface
                        else -> PureWhite
                    }
                    val cardBorder = when {
                        hasSubmitted && isCorrectOption -> EmeraldPrimary
                        hasSubmitted && isSelected && !isCorrectOption -> HeartRed
                        isSelected -> EmeraldPrimary
                        else -> SubtleBorder
                    }
                    val bevelLip = when {
                        hasSubmitted && isCorrectOption -> EmeraldDark
                        hasSubmitted && isSelected && !isCorrectOption -> HeartRed
                        isSelected -> EmeraldPrimary
                        else -> SubtleBorder
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(top = 2.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(bevelLip.copy(alpha = 0.55f))
                        )
                        TactileSurfaceCard(
                            containerColor = cardBg,
                            borderColor = cardBorder,
                            cornerRadius = 18.dp,
                            elevation = if (isSelected) 4.dp else 1.dp,
                            onClick = if (!hasSubmitted) ({ onSelectOption(idx) }) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) EmeraldPrimary else SoftSurface)
                                        .border(1.5.dp, if (isSelected) EmeraldPrimary else SubtleBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ('A' + idx).toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PureWhite else TextPrimary
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            QuestionType.TRUE_FALSE -> {
                val tfOptions = listOf(strings.trueLabel, strings.falseLabel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    tfOptions.forEachIndexed { idx, label ->
                        val isSelected = selectedIndex == idx
                        val isCorrectOption = idx.toLong() == question.correctIndex
                        val cardBg = when {
                            hasSubmitted && isCorrectOption -> MintTintSurface
                            hasSubmitted && isSelected && !isCorrectOption -> HeartSoft
                            isSelected -> MintTintSurface
                            else -> PureWhite
                        }
                        val cardBorder = when {
                            hasSubmitted && isCorrectOption -> EmeraldPrimary
                            hasSubmitted && isSelected && !isCorrectOption -> HeartRed
                            isSelected -> EmeraldPrimary
                            else -> SubtleBorder
                        }
                        TactileSurfaceCard(
                            containerColor = cardBg,
                            borderColor = cardBorder,
                            cornerRadius = 18.dp,
                            elevation = if (isSelected) 4.dp else 2.dp,
                            onClick = if (!hasSubmitted) ({ onSelectOption(idx) }) else null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quiz_tf_$idx")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) EmeraldDark else TextPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            QuestionType.FILL_BLANK -> {
                OutlinedTextField(
                    value = fillBlankAnswer,
                    onValueChange = onFillBlankChange,
                    enabled = !hasSubmitted,
                    label = { Text(strings.typeYourAnswer) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_fill_blank_input")
                )
                if (hasSubmitted && !isCurrentCorrect) {
                    val answerLabel = if (language == AppLanguage.BANGLA) {
                        strings.correctAnswerBnLabel
                    } else {
                        strings.correctAnswerEnLabel
                    }
                    Text(
                        text = "$answerLabel: ${question.localizedCorrectAnswer(language)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldDark
                    )
                }
            }
        }

        if (!hasSubmitted) {
            val canSubmit = when (question.resolvedType) {
                QuestionType.MULTIPLE_CHOICE, QuestionType.TRUE_FALSE -> selectedIndex != null
                QuestionType.FILL_BLANK -> fillBlankAnswer.isNotBlank()
            }
            Spacer(Modifier.height(6.dp))
            TactilePrimaryButton(
                text = strings.checkAnswer,
                enabled = canSubmit,
                onClick = onCheck,
                modifier = Modifier.fillMaxWidth(),
                testTag = "quiz_check_button"
            )
        }

        // Instant Knowledge Card after EVERY answer (right or wrong)
        AnimatedVisibility(
            visible = hasSubmitted,
            enter = fadeIn() + expandVertically()
        ) {
            InstantKnowledgeCard(
                question = question,
                isCorrect = isCurrentCorrect,
                isBookmarked = isBookmarked,
                isLast = index + 1 >= total,
                language = language,
                onBookmark = onBookmark,
                onAskAiMufti = onAskAiMufti,
                onNext = onNext
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun InstantKnowledgeCard(
    question: QuizQuestion,
    isCorrect: Boolean,
    isBookmarked: Boolean,
    isLast: Boolean,
    language: AppLanguage,
    onBookmark: () -> Unit,
    onAskAiMufti: () -> Unit,
    onNext: () -> Unit
) {
    val strings = LocalStrings.current
    TactileSurfaceCard(
        containerColor = if (isCorrect) MintTintSurface else HeartSoft.copy(alpha = 0.65f),
        borderColor = if (isCorrect) EmeraldPrimary else HeartRed.copy(alpha = 0.6f),
        elevation = 5.dp,
        cornerRadius = 22.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("instant_knowledge_card")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                contentDescription = null,
                tint = if (isCorrect) EmeraldPrimary else HeartRed,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (isCorrect) strings.correctTitle else strings.incorrectTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) EmeraldDark else HeartRed
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = strings.explanationLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = question.localizedExplanation(language),
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )

        if (question.referenceSource.isNotBlank() || question.localizedReferenceText(language).isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${strings.referenceLabel}: ${question.referenceSource}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    val refQuote = question.localizedReferenceText(language)
                    if (refQuote.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = refQuote,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TactileOutlinedButton(
                text = if (isBookmarked) strings.bookmarkedKnowledge else strings.bookmarkKnowledge,
                icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                borderColor = EmeraldPrimary,
                contentColor = EmeraldPrimary,
                onClick = onBookmark,
                modifier = Modifier.weight(1f),
                testTag = "knowledge_card_bookmark_button"
            )
            TactileOutlinedButton(
                text = strings.askAiMufti,
                icon = Icons.Rounded.AutoAwesome,
                borderColor = GoldAccent,
                contentColor = GoldAccent,
                onClick = onAskAiMufti,
                modifier = Modifier.weight(1f),
                testTag = "knowledge_card_ask_mufti_button"
            )
        }

        Spacer(Modifier.height(12.dp))
        TactilePrimaryButton(
            text = if (isLast) strings.finishLesson else strings.nextQuestion,
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
            testTag = "knowledge_card_next_button"
        )
    }
}

@Composable
private fun OutOfHeartsView(
    onRestoreHeart: () -> Unit,
    onExit: () -> Unit
) {
    val strings = LocalStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        TactileSurfaceCard(
            modifier = Modifier.widthIn(max = 460.dp),
            containerColor = SoftSurface,
            borderColor = HeartRed.copy(alpha = 0.4f),
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(HeartSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = HeartRed,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.outOfHeartsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.outOfHeartsBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                TactilePrimaryButton(
                    text = strings.refillHeartPractice,
                    onClick = onRestoreHeart,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "restore_heart_button"
                )
                Spacer(Modifier.height(10.dp))
                TactileOutlinedButton(
                    text = strings.exitQuiz,
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "out_of_hearts_exit_button"
                )
            }
        }
    }
}

@Composable
private fun LessonCompletionView(
    totalQuestions: Int,
    correctCount: Int,
    earnedXp: Long,
    streakCount: Long,
    onBackToLearn: () -> Unit
) {
    val strings = LocalStrings.current
    val accuracyPct = if (totalQuestions > 0) (correctCount * 100) / totalQuestions else 100

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        TactileSurfaceCard(
            modifier = Modifier.widthIn(max = 480.dp),
            containerColor = MintTintSurface,
            borderColor = MintBorder,
            elevation = 6.dp,
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.lessonCompleteTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.lessonCompleteSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompletionStatTile(
                        label = strings.xpEarnedLabel,
                        value = "+$earnedXp",
                        icon = Icons.Rounded.Star,
                        tint = GoldAccent,
                        bg = GoldSoft,
                        modifier = Modifier.weight(1f)
                    )
                    CompletionStatTile(
                        label = strings.accuracyLabel,
                        value = "$accuracyPct%",
                        icon = Icons.Rounded.CheckCircle,
                        tint = EmeraldPrimary,
                        bg = PureWhite,
                        modifier = Modifier.weight(1f)
                    )
                    CompletionStatTile(
                        label = strings.streakUpdatedLabel,
                        value = "$streakCount${strings.daysUnit}",
                        icon = Icons.Rounded.LocalFireDepartment,
                        tint = GoldAccent,
                        bg = GoldSoft,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(24.dp))
                TactilePrimaryButton(
                    text = strings.backToLearn,
                    onClick = onBackToLearn,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "lesson_complete_done_button"
                )
            }
        }
    }
}

@Composable
private fun CompletionStatTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    bg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
