package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.content.HadithCatalogRepository
import com.example.data.content.IslamicKnowledgeLibrary
import com.example.data.content.QuizCatalogRepository
import com.example.data.content.StoryCatalogRepository
import com.example.data.content.StoryProgressPreferences
import com.example.data.model.BookmarkItem
import com.example.data.model.Lesson
import com.example.data.model.MAX_HEARTS
import com.example.data.model.QuizQuestion
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.AiMuftiService
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.IslamicQuizTopBar
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AiMuftiMode
import com.example.ui.viewmodel.AiMuftiViewModel
import com.example.ui.viewmodel.QuizViewModel
import kotlinx.coroutines.launch
import java.util.UUID

private enum class OfflineTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    LEARN(Icons.Rounded.School, Icons.Outlined.School, "offline_nav_learn"),
    AI_MUFTI(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "offline_nav_ai_mufti"),
    VAULT(Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "offline_nav_vault")
}

private data class OfflineQuizRoute(
    val lesson: Lesson,
    val preloadedQuestions: List<QuizQuestion>? = null,
    val fallbackQuestions: List<QuizQuestion> = emptyList()
)

@Composable
fun OfflineAppShell(
    currentLanguage: AppLanguage,
    onChangeLanguage: (AppLanguage) -> Unit,
    aiMuftiService: AiMuftiService,
    hadithCatalogRepository: HadithCatalogRepository,
    storyCatalogRepository: StoryCatalogRepository,
    quizCatalogRepository: QuizCatalogRepository,
    storyProgressPreferences: StoryProgressPreferences,
    onRetryCloudConnection: () -> Unit
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(OfflineTab.LEARN) }
    var quizRoute by remember { mutableStateOf<OfflineQuizRoute?>(null) }

    var offlineProfile by remember {
        mutableStateOf(
            UserProfile(
                uid = "offline_learner",
                name = if (currentLanguage == AppLanguage.BANGLA) "অফলাইন শিক্ষার্থী" else "Offline Learner",
                preferredLanguage = currentLanguage.code,
                role = UserRole.GUEST.key,
                hearts = MAX_HEARTS
            )
        )
    }
    var offlineBookmarks by remember { mutableStateOf<List<BookmarkItem>>(emptyList()) }
    var hadithsList by remember { mutableStateOf(hadithCatalogRepository.getCachedOrFallback()) }

    LaunchedEffect(hadithCatalogRepository, storyCatalogRepository, quizCatalogRepository) {
        hadithsList = runCatching { hadithCatalogRepository.getCatalog() }.getOrDefault(hadithsList)
        runCatching { storyCatalogRepository.getCatalog() }
        runCatching { quizCatalogRepository.getCatalog() }
    }

    val addOfflineBookmark: (BookmarkItem) -> Unit = { item ->
        val entry = item.copy(id = item.id.ifBlank { "off_bm_${UUID.randomUUID()}" })
        val exists = offlineBookmarks.any {
            it.referenceSource == entry.referenceSource && it.titleEn == entry.titleEn
        }
        if (!exists) {
            offlineBookmarks = listOf(entry) + offlineBookmarks
            scope.launch { snackbarHostState.showSnackbar(strings.savedInVault) }
        }
    }

    val aiMuftiViewModel: AiMuftiViewModel = viewModel(
        key = "offline_ai_mufti",
        factory = viewModelFactory {
            initializer {
                AiMuftiViewModel(
                    currentUserId = "offline_learner",
                    learningRepository = null,
                    vaultRepository = null,
                    aiMuftiService = aiMuftiService,
                    hadithCatalogRepository = hadithCatalogRepository,
                    storyCatalogRepository = storyCatalogRepository,
                    quizCatalogRepository = quizCatalogRepository,
                    storyProgressPreferences = storyProgressPreferences,
                    onOfflineBookmark = addOfflineBookmark
                )
            }
        }
    )

    val activeQuiz = quizRoute
    if (activeQuiz != null) {
        val quizViewModel: QuizViewModel = viewModel(
            key = "offline_quiz_${activeQuiz.lesson.id}",
            factory = viewModelFactory {
                initializer {
                    QuizViewModel(
                        currentUserId = "offline_learner",
                        lesson = activeQuiz.lesson,
                        initialHearts = offlineProfile.hearts,
                        learningRepository = null,
                        userRepository = null,
                        vaultRepository = null,
                        preloadedQuestions = activeQuiz.preloadedQuestions,
                        fallbackQuestions = activeQuiz.fallbackQuestions,
                        onOfflineQuizFinished = { lessonId, earnedXp, heartsRemaining ->
                            val nextCompleted = if (lessonId.startsWith("ai_mufti_")) {
                                offlineProfile.completedLessons
                            } else {
                                (offlineProfile.completedLessons + lessonId).distinct()
                            }
                            offlineProfile = offlineProfile.copy(
                                xp = offlineProfile.xp + earnedXp,
                                streakCount = (offlineProfile.streakCount + 1L).coerceAtLeast(1L),
                                hearts = heartsRemaining.coerceAtLeast(1L),
                                completedLessons = nextCompleted
                            )
                        },
                        onOfflineBookmark = addOfflineBookmark
                    )
                }
            }
        )
        QuizScreen(
            lesson = activeQuiz.lesson,
            userProfile = offlineProfile,
            quizViewModel = quizViewModel,
            language = currentLanguage,
            onExit = { quizRoute = null },
            onAskAiMufti = { ctx ->
                aiMuftiViewModel.attachContext(ctx)
                quizRoute = null
                activeTab = OfflineTab.AI_MUFTI
            }
        )
        return
    }

    BackHandler(enabled = activeTab != OfflineTab.LEARN) {
        activeTab = OfflineTab.LEARN
    }

    val savedBookmarkRefs = remember(offlineBookmarks) {
        offlineBookmarks.map { it.referenceSource }.toSet()
    }
    val categoriesState = remember { UiState.Success(IslamicKnowledgeLibrary.getCuratedCategories()) }
    val lessonsState = remember { UiState.Success(IslamicKnowledgeLibrary.getCuratedLessons()) }
    val dailyHadithsState = remember(hadithsList) { UiState.Success(hadithsList) }
    val bookmarksState = remember(offlineBookmarks) { UiState.Success(offlineBookmarks) }

    val tabTitle = { tab: OfflineTab ->
        when (tab) {
            OfflineTab.LEARN -> strings.navLearn
            OfflineTab.AI_MUFTI -> strings.navAiMufti
            OfflineTab.VAULT -> strings.navVault
        }
    }

    Scaffold(
        containerColor = PureWhite,
        contentWindowInsets = WindowInsets.navigationBars,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                IslamicQuizTopBar(
                    streakCount = offlineProfile.streakCount,
                    xp = offlineProfile.xp,
                    hearts = if (activeTab == OfflineTab.LEARN) offlineProfile.hearts else null,
                    unreadNotifications = 0,
                    currentLanguage = currentLanguage,
                    onToggleLanguage = {
                        onChangeLanguage(
                            if (currentLanguage == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
                        )
                    },
                    onOpenNotifications = {}
                )
                Surface(
                    color = GoldSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = GoldAccent
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (currentLanguage == AppLanguage.BANGLA) {
                                    "অফলাইন মোড • সকল ১,০০০ হাদীস, কুইজ ও ৫০টি কাহিনী সচল"
                                } else {
                                    "Offline Mode • 1,000 Hadiths, Quizzes & 50 Stories active"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = onRetryCloudConnection,
                            modifier = Modifier.testTag("offline_reconnect_button")
                        ) {
                            Text(
                                text = if (currentLanguage == AppLanguage.BANGLA) "ক্লাউড সংযোগ" else "Reconnect",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDark
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = PureWhite,
                tonalElevation = 4.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                OfflineTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tabTitle(tab)
                            )
                        },
                        label = {
                            Text(
                                text = tabTitle(tab),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldPrimary,
                            selectedTextColor = EmeraldDark,
                            indicatorColor = MintTintSurface,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                OfflineTab.LEARN -> {
                    LearnScreen(
                        userProfile = offlineProfile,
                        categoriesState = categoriesState,
                        lessonsState = lessonsState,
                        dailyHadithsState = dailyHadithsState,
                        noticesState = UiState.Success(emptyList()),
                        savedBookmarkRefs = savedBookmarkRefs,
                        language = currentLanguage,
                        onStartLesson = { lesson ->
                            val directQuestions = IslamicKnowledgeLibrary.getQuestionsForLesson(lesson.id)
                            val fallbackQuestions = if (directQuestions.isNotEmpty()) {
                                directQuestions
                            } else {
                                quizCatalogRepository.getQuestionsForTopic(lesson.titleEn, 12)
                            }
                            quizRoute = OfflineQuizRoute(
                                lesson = lesson,
                                preloadedQuestions = fallbackQuestions,
                                fallbackQuestions = fallbackQuestions
                            )
                        },
                        onBookmarkHadith = { hadith ->
                            addOfflineBookmark(
                                BookmarkItem(
                                    userId = "offline_learner",
                                    titleEn = if (hadith.topic.isNotBlank()) "Daily Reflection • ${hadith.topic}" else "Daily Reflection",
                                    titleBn = if (hadith.topic.isNotBlank()) "দৈনিক শিক্ষা • ${hadith.topic}" else "দৈনিক শিক্ষা",
                                    arabicText = hadith.arabicText,
                                    contentEn = hadith.textEn,
                                    contentBn = hadith.textBn,
                                    referenceSource = hadith.referenceSource,
                                    sourceType = hadith.type
                                )
                            )
                        },
                        onAskAiMufti = { ctx ->
                            aiMuftiViewModel.attachContext(ctx)
                            activeTab = OfflineTab.AI_MUFTI
                        },
                        onOpenAiStudio = { mode ->
                            aiMuftiViewModel.setMode(mode)
                            activeTab = OfflineTab.AI_MUFTI
                        },
                        onOpenAdminPanel = {}
                    )
                }

                OfflineTab.AI_MUFTI -> {
                    AiMuftiScreen(
                        viewModel = aiMuftiViewModel,
                        language = currentLanguage,
                        onLaunchAiQuiz = { lesson, questions ->
                            quizRoute = OfflineQuizRoute(
                                lesson = lesson,
                                preloadedQuestions = questions
                            )
                        }
                    )
                }

                OfflineTab.VAULT -> {
                    VaultScreen(
                        bookmarksState = bookmarksState,
                        dailyHadithsState = dailyHadithsState,
                        language = currentLanguage,
                        onUpdateNote = { id, note ->
                            offlineBookmarks = offlineBookmarks.map {
                                if (it.id == id) it.copy(note = note) else it
                            }
                        },
                        onDeleteBookmark = { id ->
                            offlineBookmarks = offlineBookmarks.filterNot { it.id == id }
                        },
                        onAskAiMufti = { ctx ->
                            aiMuftiViewModel.attachContext(ctx)
                            activeTab = OfflineTab.AI_MUFTI
                        }
                    )
                }
            }
        }
    }
}
