package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.content.IslamicKnowledgeLibrary
import com.example.data.model.AiMuftiContext
import com.example.data.model.DailyHadith
import com.example.data.model.Lesson
import com.example.data.model.NoticeItem
import com.example.data.model.QuizCategory
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.components.categoryVectorIcon
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

import com.example.ui.viewmodel.AiMuftiMode

@Composable
fun LearnScreen(
    userProfile: UserProfile?,
    categoriesState: UiState<List<QuizCategory>>,
    lessonsState: UiState<List<Lesson>>,
    dailyHadithsState: UiState<List<DailyHadith>>,
    noticesState: UiState<List<NoticeItem>>,
    savedBookmarkRefs: Set<String>,
    language: AppLanguage,
    onStartLesson: (Lesson) -> Unit,
    onBookmarkHadith: (DailyHadith) -> Unit,
    onAskAiMufti: (AiMuftiContext) -> Unit,
    onOpenAiStudio: (AiMuftiMode) -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val completedSet = userProfile?.completedLessons?.toSet().orEmpty()
    val isAdmin = userProfile?.isAdminAccess == true

    val firestoreCategories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val firestoreLessons = (lessonsState as? UiState.Success)?.data.orEmpty()
    val curatedCategories = IslamicKnowledgeLibrary.getCuratedCategories()
    val curatedLessons = IslamicKnowledgeLibrary.getCuratedLessons()

    val mergedCategories = remember(firestoreCategories, curatedCategories) {
        (firestoreCategories + curatedCategories)
            .distinctBy { it.titleEn.trim().lowercase().ifBlank { it.id } }
    }
    val lessonsByCategory = remember(firestoreLessons, curatedLessons, mergedCategories, curatedCategories) {
        val canonicalCatIdByTitle = mergedCategories.associateBy(
            keySelector = { it.titleEn.trim().lowercase() },
            valueTransform = { it.id }
        )
        val curatedTitleByCatId = curatedCategories.associate { it.id to it.titleEn.trim().lowercase() }
        val remappedCurated = curatedLessons.map { lesson ->
            val titleKey = curatedTitleByCatId[lesson.categoryId].orEmpty()
            val targetCatId = canonicalCatIdByTitle[titleKey] ?: lesson.categoryId
            if (targetCatId == lesson.categoryId) lesson else lesson.copy(categoryId = targetCatId)
        }
        (firestoreLessons + remappedCurated)
            .distinctBy { "${it.categoryId}|${it.titleEn.trim().lowercase()}" }
            .sortedWith(compareBy<Lesson> { it.levelNumber }.thenBy { it.orderIndex })
            .groupBy { it.categoryId }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Admin Shortcut Banner (strictly hidden for normal users & guests)
            if (isAdmin) {
                item(key = "admin_banner") {
                    TactileSurfaceCard(
                        containerColor = MintTintSurface,
                        borderColor = EmeraldPrimary,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier.testTag("learn_open_admin_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = PureWhite
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = strings.adminPanelTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDark
                                    )
                                    Text(
                                        text = strings.openAdminPanel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                        }
                    }
                }
            }

            // Active Notices & Challenges
            val notices = (noticesState as? UiState.Success)?.data.orEmpty()
            if (notices.isNotEmpty()) {
                item(key = "notices_section") {
                    NoticeBannerCarousel(notices = notices, language = language)
                }
            }

            // Daily Hadith / Ayah Card
            item(key = "daily_hadith_section") {
                when (dailyHadithsState) {
                    is UiState.Loading -> {
                        TactileSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = EmeraldPrimary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(strings.loadingLabel, color = TextSecondary)
                            }
                        }
                    }
                    is UiState.Error -> {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            title = strings.dailyHadithTitle,
                            body = dailyHadithsState.message
                        )
                    }
                    is UiState.Success -> {
                        val hadith = dailyHadithsState.data.firstOrNull()
                            ?: IslamicKnowledgeLibrary.getDailyReflection()
                        DailyReflectionCard(
                            hadith = hadith,
                            language = language,
                            isSaved = savedBookmarkRefs.contains(hadith.referenceSource) &&
                                hadith.referenceSource.isNotBlank(),
                            onBookmark = { onBookmarkHadith(hadith) },
                            onAskAiMufti = {
                                onAskAiMufti(
                                    AiMuftiContext(
                                        questionText = hadith.localizedText(language),
                                        arabicText = hadith.arabicText,
                                        explanation = hadith.localizedExplanation(language),
                                        referenceSource = hadith.referenceSource
                                    )
                                )
                            }
                        )
                    }
                }
            }

            // AI Mufti Studio Quick Access (Hadiths, Nabi Stories, AI Quiz)
            item(key = "ai_mufti_studio_strip") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.aiStudioTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AiStudioQuickCard(
                            title = strings.aiModeHadiths,
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            tint = EmeraldPrimary,
                            bg = MintTintSurface,
                            border = MintBorder,
                            onClick = { onOpenAiStudio(AiMuftiMode.HADITHS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("learn_studio_hadiths")
                        )
                        AiStudioQuickCard(
                            title = strings.aiModeStories,
                            icon = Icons.Rounded.AutoStories,
                            tint = GoldAccent,
                            bg = GoldSoft,
                            border = GoldBorder,
                            onClick = { onOpenAiStudio(AiMuftiMode.STORIES) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("learn_studio_stories")
                        )
                        AiStudioQuickCard(
                            title = strings.aiModeQuiz,
                            icon = Icons.Rounded.Quiz,
                            tint = EmeraldDark,
                            bg = SoftSurface,
                            border = SubtleBorder,
                            onClick = { onOpenAiStudio(AiMuftiMode.QUIZ) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("learn_studio_quiz")
                        )
                    }
                }
            }

            // Learning Path Section Header
            item(key = "path_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.learningPathTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (userProfile != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MintTintSurface,
                            border = BorderStroke(1.dp, MintBorder)
                        ) {
                            Text(
                                text = "${userProfile.completedLessons.size} ${strings.completedBadge}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Categories & Progressive Path
            when (categoriesState) {
                is UiState.Loading -> {
                    item(key = "cat_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                        }
                    }
                }
                is UiState.Error -> {
                    item(key = "cat_error") {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            title = strings.learningPathTitle,
                            body = categoriesState.message
                        )
                    }
                }
                is UiState.Success -> {
                    itemsIndexed(mergedCategories, key = { idx, c -> "${c.id.ifBlank { "cat" }}_$idx" }) { catIndex, category ->
                        val categoryLessons = lessonsByCategory[category.id].orEmpty()
                        CategoryPathSection(
                            category = category,
                            lessons = categoryLessons,
                            completedLessonIds = completedSet,
                            initiallyExpanded = catIndex == 0,
                            language = language,
                            onStartLesson = onStartLesson
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun NoticeBannerCarousel(
    notices: List<NoticeItem>,
    language: AppLanguage
) {
    val strings = LocalStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        notices.take(3).forEach { notice ->
            val isChallenge = notice.type == "CHALLENGE"
            TactileSurfaceCard(
                containerColor = if (isChallenge) GoldSoft else MintTintSurface,
                borderColor = if (isChallenge) GoldBorder else MintBorder,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isChallenge) GoldAccent else EmeraldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isChallenge) Icons.Rounded.Star else Icons.Rounded.Campaign,
                            contentDescription = strings.activeNoticesTitle,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notice.localizedTitle(language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = notice.localizedBody(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyReflectionCard(
    hadith: DailyHadith,
    language: AppLanguage,
    isSaved: Boolean,
    onBookmark: () -> Unit,
    onAskAiMufti: () -> Unit
) {
    val strings = LocalStrings.current
    var expanded by remember { mutableStateOf(false) }

    TactileSurfaceCard(
        containerColor = SoftSurface,
        borderColor = MintBorder,
        elevation = 4.dp,
        cornerRadius = 22.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldSoft
            ) {
                Text(
                    text = when (hadith.type) {
                        "AYAH" -> strings.dailyAyahBadge
                        "DUA" -> strings.duaBadge
                        else -> strings.dailyHadithBadge
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            if (hadith.referenceSource.isNotBlank()) {
                Text(
                    text = hadith.referenceSource,
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (hadith.arabicText.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = hadith.arabicText,
                fontFamily = ArabicFontFamily,
                fontSize = 22.sp,
                lineHeight = 36.sp,
                color = TextPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = hadith.localizedText(language),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )

        val explanation = hadith.localizedExplanation(language)
        if (explanation.isNotBlank()) {
            TextButton(
                onClick = { expanded = !expanded },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = if (expanded) strings.explanationLabel else "${strings.explanationLabel}...",
                    color = EmeraldPrimary
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        } else {
            Spacer(Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TactileOutlinedButton(
                text = if (isSaved) strings.savedInVault else strings.saveToVault,
                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                borderColor = if (isSaved) EmeraldPrimary else SubtleBorder,
                contentColor = if (isSaved) EmeraldPrimary else TextPrimary,
                onClick = onBookmark,
                modifier = Modifier.weight(1f),
                testTag = "daily_hadith_bookmark_button"
            )
            TactilePrimaryButton(
                text = strings.askAiMufti,
                icon = Icons.Rounded.AutoAwesome,
                onClick = onAskAiMufti,
                modifier = Modifier.weight(1f),
                testTag = "daily_hadith_ask_mufti_button"
            )
        }
    }
}

@Composable
private fun CategoryPathSection(
    category: QuizCategory,
    lessons: List<Lesson>,
    completedLessonIds: Set<String>,
    initiallyExpanded: Boolean = false,
    language: AppLanguage,
    onStartLesson: (Lesson) -> Unit
) {
    val strings = LocalStrings.current
    val completedInCategory = lessons.count { completedLessonIds.contains(it.id) }
    var showAllLevels by remember(category.id) { mutableStateOf(initiallyExpanded) }
    val visibleLessons = if (showAllLevels || lessons.size <= 3) lessons else lessons.take(3)

    TactileSurfaceCard(
        containerColor = SoftSurface,
        borderColor = SubtleBorder,
        cornerRadius = 22.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MintTintSurface)
                    .border(1.dp, MintBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (category.iconUrl.startsWith("https://")) {
                    AsyncImage(
                        model = category.iconUrl,
                        contentDescription = category.localizedTitle(language),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = categoryVectorIcon(category.iconName),
                        contentDescription = category.localizedTitle(language),
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.localizedTitle(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                val desc = category.localizedDescription(language)
                if (desc.isNotBlank()) {
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2
                    )
                }
            }
            if (lessons.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text(
                        text = "$completedInCategory/${lessons.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (lessons.isEmpty()) {
            Text(
                text = strings.noLessonsInCategory,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                visibleLessons.forEachIndexed { index, lesson ->
                    val isDone = completedLessonIds.contains(lesson.id)
                    // Subtle Duolingo-like alternating horizontal zigzag offset
                    val zigzagOffset = when (index % 4) {
                        1 -> 14.dp
                        3 -> (-14).dp
                        else -> 0.dp
                    }
                    LessonPathNodeCard(
                        lesson = lesson,
                        isCompleted = isDone,
                        language = language,
                        onClick = { onStartLesson(lesson) },
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .offset(x = zigzagOffset)
                    )
                }
                if (lessons.size > 3) {
                    val toggleLabel = if (showAllLevels) {
                        if (language == AppLanguage.BANGLA) "কম ধাপ দেখুন" else "Show Fewer Levels"
                    } else {
                        if (language == AppLanguage.BANGLA) "সব ${lessons.size}টি ধাপ দেখুন" else "Show All ${lessons.size} Levels"
                    }
                    TactileOutlinedButton(
                        text = toggleLabel,
                        onClick = { showAllLevels = !showAllLevels },
                        borderColor = MintBorder,
                        contentColor = EmeraldDark,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonPathNodeCard(
    lesson: Lesson,
    isCompleted: Boolean,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val debouncedClick = com.example.ui.components.rememberDebouncedClick(onClick = onClick)
    TactileSurfaceCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("lesson_node_${lesson.id}"),
        containerColor = PureWhite,
        borderColor = if (isCompleted) EmeraldPrimary else SubtleBorder,
        elevation = 3.dp,
        cornerRadius = 18.dp,
        onClick = debouncedClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) EmeraldPrimary else MintTintSurface)
                        .border(2.dp, if (isCompleted) EmeraldDark else EmeraldPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = strings.completedBadge,
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = "${lesson.levelNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.localizedTitle(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${strings.levelLabel} ${lesson.levelNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "+${lesson.xpReward} ${strings.xpLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isCompleted) MintTintSurface else EmeraldPrimary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isCompleted) EmeraldPrimary else PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isCompleted) strings.reviewLesson else strings.startLesson,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) EmeraldPrimary else PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun AiStudioQuickCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    bg: androidx.compose.ui.graphics.Color,
    border: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TactileSurfaceCard(
        modifier = modifier,
        containerColor = bg,
        borderColor = border,
        cornerRadius = 18.dp,
        elevation = 3.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(PureWhite)
                    .border(1.dp, border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
