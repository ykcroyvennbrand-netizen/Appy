package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.data.content.CuratedProphetStoriesPart2
import com.example.data.content.HadithCatalogRepository
import com.example.data.content.QuizCatalogRepository
import com.example.data.content.StoryCatalogRepository
import com.example.data.content.StoryProgressPreferences
import com.example.data.content.TopicCount
import com.example.data.model.DailyHadith
import com.example.data.remote.AiMuftiService
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.localization.StringsBn
import com.example.localization.StringsEn
import com.example.ui.components.MuftiVoicePlayerBar
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.screens.AiQuizStudioView
import com.example.ui.screens.HadithBrowserView
import com.example.ui.screens.OfflineAppShell
import com.example.ui.screens.StoriesLibraryStudioView
import com.example.ui.theme.IslamicQuizTheme
import com.example.voice.MuftiPlaybackStatus
import com.example.voice.MuftiVoiceState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UpgradeUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hadithBrowserAndVoiceBar_renderSearchAndListenCleanly() {
        var searchCaptured = ""
        var listenedId = ""
        val sampleHadiths = listOf(
            DailyHadith(
                id = "h_1",
                topic = "Iman & Aqeedah",
                textEn = "Actions are judged by intentions.",
                textBn = "সকল কাজ নিয়তের উপর নির্ভরশীল।",
                narratorEn = "Umar ibn al-Khattab (RA)",
                narratorBn = "উমর ইবনুল খাত্তাব (রা.)",
                referenceSource = "Sahih al-Bukhari #1"
            )
        )

        composeRule.setContent {
            IslamicQuizTheme(isBangla = false) {
                CompositionLocalProvider(LocalStrings provides StringsEn) {
                    Column {
                        MuftiVoicePlayerBar(
                            voiceState = MuftiVoiceState(
                                status = MuftiPlaybackStatus.SPEAKING,
                                activeItemId = "hadith_h_1",
                                activeTitle = "Iman & Aqeedah",
                                currentChunkIndex = 1,
                                totalChunks = 2
                            ),
                            onPauseOrResume = {},
                            onStop = {},
                            onCycleSpeed = {},
                            onDismissMessage = {}
                        )
                        HadithBrowserView(
                            visibleHadiths = sampleHadiths,
                            totalCatalogCount = 1000,
                            totalFilteredCount = 1000,
                            hasMoreHadiths = true,
                            topicsWithCounts = listOf(TopicCount("Iman & Aqeedah", 88)),
                            activeTopic = "ALL",
                            searchQuery = "",
                            isLoadingLive = false,
                            isLiveAiAvailable = false,
                            savedIds = emptySet(),
                            voiceState = MuftiVoiceState(),
                            language = AppLanguage.ENGLISH,
                            onSelectTopic = {},
                            onSearchChange = { searchCaptured = it },
                            onClearFilters = {},
                            onLoadNextPage = {},
                            onFetchLiveHadiths = { _, _ -> },
                            onBookmark = {},
                            onListenHadith = { listenedId = it.id },
                            onAskMufti = {}
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mufti_voice_player_bar").assertExists()
        composeRule.onNodeWithTag("voice_speed_button").assertExists()
        composeRule.onNodeWithTag("hadith_match_counter").assertExists()
        composeRule.onNodeWithTag("hadith_search_input").performTextInput("intentions")
        composeRule.onNodeWithTag("hadith_listen_h_1").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals("intentions", searchCaptured)
        assertEquals("h_1", listenedId)
    }

    @Test
    fun storiesLibraryStudioView_rendersProgressAndBanglaLabelsCleanly() {
        val story = CuratedProphetStoriesPart2.all.first()
        var toggled = false

        composeRule.setContent {
            IslamicQuizTheme(isBangla = true) {
                CompositionLocalProvider(LocalStrings provides StringsBn) {
                    StoriesLibraryStudioView(
                        selectedStory = story,
                        filteredStories = CuratedProphetStoriesPart2.all,
                        selectedCategory = null,
                        searchQuery = "",
                        readStoryKeys = emptySet(),
                        readStoriesCount = 5,
                        totalStoriesCount = 50,
                        isLoading = false,
                        isStorySaved = false,
                        isGeneratingQuiz = false,
                        voiceState = MuftiVoiceState(),
                        language = AppLanguage.BANGLA,
                        onSelectCategory = {},
                        onSearchChange = {},
                        onSelectStory = {},
                        onLoadCustomStory = {},
                        onToggleStoryRead = { toggled = true },
                        onBookmarkStory = {},
                        onListenStory = {},
                        onQuizOnStory = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stories_read_progress_badge").assertExists()
        composeRule.onNodeWithTag("stories_category_chips").assertExists()
        composeRule.onNodeWithTag("story_listen_button").performScrollTo().assertExists()
        composeRule.onNodeWithTag("story_mark_read_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(true, toggled)
    }

    @Test
    fun tactilePrimaryButton_debouncePreventsRapidDoubleTap() {
        var clickCount = 0
        composeRule.setContent {
            IslamicQuizTheme(isBangla = false) {
                CompositionLocalProvider(LocalStrings provides StringsEn) {
                    TactilePrimaryButton(
                        text = "Check",
                        onClick = { clickCount++ },
                        testTag = "debounced_btn"
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("debounced_btn").performClick()
        composeRule.onNodeWithTag("debounced_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(1, clickCount)
    }

    @Test
    fun aiQuizStudioView_selects20QuestionsAndStartsQuiz() {
        var launchedTopic = ""
        var launchedCount = 0

        composeRule.setContent {
            IslamicQuizTheme(isBangla = false) {
                CompositionLocalProvider(LocalStrings provides StringsEn) {
                    AiQuizStudioView(
                        isGenerating = false,
                        language = AppLanguage.ENGLISH,
                        onGenerateQuiz = { topic, count ->
                            launchedTopic = topic
                            launchedCount = count
                        }
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_quiz_count_20").performClick()
        composeRule.onNodeWithTag("ai_start_quiz_button").performClick()
        composeRule.waitForIdle()

        assertEquals("Stories of the Prophets (Qisas al-Anbiya)", launchedTopic)
        assertEquals(20, launchedCount)
    }

    @Test
    fun offlineAppShell_rendersLearnAiMuftiAndVaultWithoutFirebase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var reconnectClicked = false
        composeRule.setContent {
            IslamicQuizTheme(isBangla = false) {
                CompositionLocalProvider(LocalStrings provides StringsEn) {
                    OfflineAppShell(
                        currentLanguage = AppLanguage.ENGLISH,
                        onChangeLanguage = {},
                        aiMuftiService = AiMuftiService(),
                        hadithCatalogRepository = HadithCatalogRepository(context),
                        storyCatalogRepository = StoryCatalogRepository(context),
                        quizCatalogRepository = QuizCatalogRepository(context),
                        storyProgressPreferences = StoryProgressPreferences(context),
                        onRetryCloudConnection = { reconnectClicked = true }
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("offline_nav_learn").assertExists()
        composeRule.onNodeWithTag("offline_nav_ai_mufti").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("offline_nav_vault").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("offline_reconnect_button").performClick()
        composeRule.waitForIdle()
        assertEquals(true, reconnectClicked)
    }
}
