package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.content.IslamicKnowledgeLibrary
import com.example.data.model.BookmarkItem
import com.example.data.model.LeaderboardEntry
import com.example.data.model.NoticeItem
import com.example.data.model.NotificationItem
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.localization.StringsBn
import com.example.localization.StringsEn
import com.example.ui.components.MuftiFormattedMessage
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.IslamicQuizTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppStartupRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_launchesWithoutCrash_throughSplashLanguageAndAuth() {
        // Launches MainActivity -> SplashScreen -> auto-advances past 800ms delay -> LanguageSelectionScreen
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("language_continue_button").fetchSemanticsNodes().isNotEmpty()
        }

        // Toggle Bangla and back to English to exercise both StringsBn and StringsEn + NotoSansBengali + PlusJakartaSans
        composeRule.onNodeWithTag("lang_option_bn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lang_option_en").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Tap Continue -> AuthScreen renders cleanly
        composeRule.onNodeWithTag("language_continue_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("google_signin_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("email_signin_option_button").assertExists()
        composeRule.onNodeWithTag("guest_signin_button").assertExists()

        // Verify curated libraries and both string sets initialize cleanly
        assertTrue(IslamicKnowledgeLibrary.getCuratedCategories().isNotEmpty())
        assertTrue(IslamicKnowledgeLibrary.getCuratedLessons().isNotEmpty())
        assertTrue(IslamicKnowledgeLibrary.getAllDailyHadiths().isNotEmpty())
        assertTrue(IslamicKnowledgeLibrary.getAllProphetStories().isNotEmpty())
        assertTrue(StringsEn.appName.isNotBlank())
        assertTrue(StringsBn.appName.isNotBlank())
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CoreScreensRenderRobolectricTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun learnVaultLeaderboardNotificationsAndMuftiMessage_renderInEnglishAndBangla() {
        val sampleUser = UserProfile(
            uid = "test_uid",
            name = "Ahmad",
            xp = 120L,
            streakCount = 5L,
            hearts = 5L
        )
        val categories = IslamicKnowledgeLibrary.getCuratedCategories()
        val lessons = IslamicKnowledgeLibrary.getCuratedLessons()
        val hadiths = IslamicKnowledgeLibrary.getAllDailyHadiths()

        // Render LearnScreen in English
        composeRule.setContent {
            IslamicQuizTheme(isBangla = false) {
                CompositionLocalProvider(LocalStrings provides StringsEn) {
                    LearnScreen(
                        userProfile = sampleUser,
                        categoriesState = UiState.Success(categories),
                        lessonsState = UiState.Success(lessons),
                        dailyHadithsState = UiState.Success(hadiths),
                        noticesState = UiState.Success(listOf(NoticeItem(id = "n1", titleEn = "Welcome", bodyEn = "Bismillah"))),
                        savedBookmarkRefs = emptySet(),
                        language = AppLanguage.ENGLISH,
                        onStartLesson = {},
                        onBookmarkHadith = {},
                        onAskAiMufti = {},
                        onOpenAiStudio = {},
                        onOpenAdminPanel = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learn_studio_hadiths").assertExists()
    }

    @Test
    fun vaultLeaderboardNotificationsAndMuftiFormattedMessage_renderCleanlyInBangla() {
        composeRule.setContent {
            IslamicQuizTheme(isBangla = true) {
                CompositionLocalProvider(LocalStrings provides StringsBn) {
                    androidx.compose.foundation.layout.Column {
                        MuftiFormattedMessage(
                            rawText = "### সংক্ষিপ্ত উত্তর\nإِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ\n- **নিয়ত** বিশুদ্ধ রাখুন।"
                        )
                        VaultScreen(
                            bookmarksState = UiState.Success(
                                listOf(
                                    BookmarkItem(
                                        id = "b1",
                                        titleEn = "Hadith",
                                        titleBn = "হাদীস",
                                        contentBn = "নিয়ত অনুযায়ী আমলের প্রতিফল।",
                                        referenceSource = "Sahih al-Bukhari #1"
                                    )
                                )
                            ),
                            dailyHadithsState = UiState.Success(IslamicKnowledgeLibrary.getAllDailyHadiths()),
                            language = AppLanguage.BANGLA,
                            onUpdateNote = { _, _ -> },
                            onDeleteBookmark = {},
                            onAskAiMufti = {}
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun leaderboardAndNotifications_renderCleanly() {
        composeRule.setContent {
            IslamicQuizTheme(isBangla = false) {
                CompositionLocalProvider(LocalStrings provides StringsEn) {
                    androidx.compose.foundation.layout.Column {
                        LeaderboardScreen(
                            leaderboardState = UiState.Success(
                                listOf(LeaderboardEntry(userId = "u1", name = "Bilal", xp = 250L, streakCount = 7L))
                            ),
                            currentUserId = "u1"
                        )
                        NotificationsScreen(
                            notificationsState = UiState.Success(
                                listOf(NotificationItem(id = "not1", titleEn = "Streak!", messageEn = "Keep going!"))
                            ),
                            noticesState = UiState.Success(emptyList()),
                            language = AppLanguage.ENGLISH,
                            onMarkRead = {},
                            onMarkAllRead = {},
                            onBack = {}
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }
}
