package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.content.HadithCatalogRepository
import com.example.data.content.IslamicKnowledgeLibrary
import com.example.data.content.QuizCatalogRepository
import com.example.data.content.StoryCatalogRepository
import com.example.data.content.StoryProgressPreferences
import com.example.data.firebase.AdminRepository
import com.example.data.firebase.AuthManager
import com.example.data.firebase.LearningRepository
import com.example.data.firebase.UserRepository
import com.example.data.firebase.VaultAndNoticeRepository
import com.example.data.model.AdminPermission
import com.example.data.model.Lesson
import com.example.data.model.MAX_HEARTS
import com.example.data.model.QuizQuestion
import com.example.data.model.SUPER_ADMIN_UID
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.AiMuftiService
import com.example.data.remote.ImageUploadService
import com.example.localization.AppLanguage
import com.example.localization.LanguagePreferences
import com.example.localization.LocalStrings
import com.example.localization.StringsBn
import com.example.localization.StringsEn
import com.example.ui.components.IslamicQuizTopBar
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiMuftiScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfflineAppShell
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.IslamicQuizTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AiMuftiViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.QuizViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    LEARN(Icons.Rounded.School, Icons.Outlined.School, "nav_learn"),
    AI_MUFTI(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_mufti"),
    VAULT(Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "nav_vault"),
    LEADERBOARD(Icons.Rounded.Leaderboard, Icons.Outlined.Leaderboard, "nav_leaderboard"),
    PROFILE(Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile")
}

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data class Quiz(
        val lesson: Lesson,
        val preloadedQuestions: List<QuizQuestion>? = null,
        val fallbackQuestions: List<QuizQuestion> = emptyList()
    ) : OverlayRoute
    data object Notifications : OverlayRoute
    data object AdminPanel : OverlayRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            if (FirebaseApp.getApps(applicationContext).isEmpty()) {
                FirebaseApp.initializeApp(applicationContext)
            }
        }.onFailure { err ->
            Log.e("MainActivity", "FirebaseApp initialization failed", err)
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(PureWhite.toArgb(), PureWhite.toArgb()),
            navigationBarStyle = SystemBarStyle.light(PureWhite.toArgb(), PureWhite.toArgb())
        )

        setContent {
            IslamicQuizRootApp()
        }
    }
}

@SuppressLint("DiscouragedApi")
private fun readStringResource(context: Context, key: String): String? {
    val resId = context.resources.getIdentifier(key, "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId).trim() }.getOrNull()?.takeIf { it.isNotBlank() }
}

private fun initializeFirebaseSafely(
    context: Context
): Pair<Pair<FirebaseAuth, FirebaseFirestore>?, String?> {
    return try {
        val appCtx = context.applicationContext ?: context
        var app = FirebaseApp.getApps(appCtx).firstOrNull()
            ?: FirebaseApp.initializeApp(appCtx)
            ?: FirebaseApp.initializeApp(context)

        if (app == null) {
            val appId = readStringResource(appCtx, "google_app_id")
            val apiKey = readStringResource(appCtx, "google_api_key")
            val projectId = readStringResource(appCtx, "project_id")
            if (!appId.isNullOrBlank() && !apiKey.isNullOrBlank()) {
                val optionsBuilder = FirebaseOptions.Builder()
                    .setApplicationId(appId)
                    .setApiKey(apiKey)
                if (!projectId.isNullOrBlank()) optionsBuilder.setProjectId(projectId)
                readStringResource(appCtx, "gcm_defaultSenderId")?.let { optionsBuilder.setGcmSenderId(it) }
                readStringResource(appCtx, "google_storage_bucket")?.let { optionsBuilder.setStorageBucket(it) }
                readStringResource(appCtx, "firebase_database_url")?.let { optionsBuilder.setDatabaseUrl(it) }
                app = FirebaseApp.initializeApp(appCtx, optionsBuilder.build())
            }
        }

        val resolvedAuth = if (app != null) FirebaseAuth.getInstance(app) else Firebase.auth
        val resolvedDb = if (app != null) FirebaseFirestore.getInstance(app) else Firebase.firestore
        Pair(resolvedAuth, resolvedDb) to null
    } catch (t: Throwable) {
        Log.e("MainActivity", "Failed to acquire Firebase services", t)
        null to (t.localizedMessage ?: t::class.java.simpleName)
    }
}

@Composable
private fun IslamicQuizRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val appInstance = context.applicationContext as? IslamicQuizApplication
    val hadithCatalogRepository = remember(context) {
        appInstance?.hadithCatalogRepository ?: HadithCatalogRepository(context.applicationContext)
    }
    val storyCatalogRepository = remember(context) {
        appInstance?.storyCatalogRepository ?: StoryCatalogRepository(context.applicationContext)
    }
    val quizCatalogRepository = remember(context) {
        appInstance?.quizCatalogRepository ?: QuizCatalogRepository(context.applicationContext)
    }
    val storyProgressPreferences = remember(context) { StoryProgressPreferences(context.applicationContext) }
    val aiMuftiService = remember { AiMuftiService() }

    LaunchedEffect(hadithCatalogRepository, storyCatalogRepository, quizCatalogRepository) {
        IslamicKnowledgeLibrary.attachCatalogs(
            hadithRepo = hadithCatalogRepository,
            storyRepo = storyCatalogRepository,
            quizRepo = quizCatalogRepository
        )
        runCatching { hadithCatalogRepository.getCatalog() }
        runCatching { storyCatalogRepository.getCatalog() }
        runCatching { quizCatalogRepository.getCatalog() }
    }

    val languagePrefs = remember { LanguagePreferences(context.applicationContext) }
    val storedLanguage by languagePrefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
    val storedLanguageSelected by languagePrefs.isLanguageSelectedFlow.collectAsStateWithLifecycle(initialValue = false)
    var localLanguageOverride by remember { mutableStateOf<AppLanguage?>(null) }
    var localLanguageConfirmed by remember { mutableStateOf(false) }
    val currentLanguage = localLanguageOverride ?: storedLanguage
    val isLanguageSelected = storedLanguageSelected || localLanguageConfirmed

    var retryNonce by remember { mutableIntStateOf(0) }
    var offlineModeEnabled by remember { mutableStateOf(false) }

    val (firebaseServices, firebaseErrorMessage) = remember(context, retryNonce) {
        initializeFirebaseSafely(context)
    }

    val strings = if (currentLanguage == AppLanguage.BANGLA) StringsBn else StringsEn

    if (firebaseServices == null) {
        IslamicQuizTheme(isBangla = currentLanguage == AppLanguage.BANGLA) {
            CompositionLocalProvider(LocalStrings provides strings) {
                when {
                    offlineModeEnabled && !isLanguageSelected -> {
                        LanguageSelectionScreen(
                            currentLanguage = currentLanguage,
                            onSelectLanguage = { lang ->
                                localLanguageOverride = lang
                                scope.launch { languagePrefs.previewLanguage(lang) }
                            },
                            onContinue = { lang ->
                                localLanguageOverride = lang
                                localLanguageConfirmed = true
                                scope.launch { languagePrefs.setLanguage(lang) }
                            }
                        )
                    }
                    offlineModeEnabled -> {
                        OfflineAppShell(
                            currentLanguage = currentLanguage,
                            onChangeLanguage = { lang ->
                                localLanguageOverride = lang
                                scope.launch { runCatching { languagePrefs.setLanguage(lang) } }
                            },
                            aiMuftiService = aiMuftiService,
                            hadithCatalogRepository = hadithCatalogRepository,
                            storyCatalogRepository = storyCatalogRepository,
                            quizCatalogRepository = quizCatalogRepository,
                            storyProgressPreferences = storyProgressPreferences,
                            onRetryCloudConnection = {
                                offlineModeEnabled = false
                                retryNonce++
                            }
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(PureWhite)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TactileSurfaceCard(
                                containerColor = SoftSurface,
                                borderColor = MintBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 480.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = strings.appName,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDark
                                    )
                                    Text(
                                        text = if (currentLanguage == AppLanguage.BANGLA) {
                                            "ক্লাউড সেবায় সংযোগ পাওয়া যায়নি। আপনি পুনরায় চেষ্টা করতে পারেন অথবা অফলাইনেই ১,০০০ হাদীস, ১,০০০ কুইজ ও ৫০টি কাহিনী পড়তে পারেন।"
                                        } else {
                                            "Cloud services could not be initialized on this device right now. You can retry connecting or continue offline with all 1,000 Hadiths, 1,000 Quizzes, and 50 Stories."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    if (!firebaseErrorMessage.isNullOrBlank()) {
                                        Text(
                                            text = firebaseErrorMessage,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimary.copy(alpha = 0.7f),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    TactilePrimaryButton(
                                        text = if (currentLanguage == AppLanguage.BANGLA) {
                                            "অফলাইন মোডে চালু করুন"
                                        } else {
                                            "Continue in Offline Mode"
                                        },
                                        icon = Icons.Rounded.CloudOff,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "continue_offline_button",
                                        onClick = { offlineModeEnabled = true }
                                    )
                                    TactileOutlinedButton(
                                        text = if (currentLanguage == AppLanguage.BANGLA) {
                                            "পুনরায় চেষ্টা করুন"
                                        } else {
                                            "Retry Cloud Sync"
                                        },
                                        icon = Icons.Rounded.Refresh,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "retry_firebase_button",
                                        onClick = { retryNonce++ }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val (firebaseAuth, db) = firebaseServices

    val authManager = remember(firebaseAuth) { AuthManager(firebaseAuth) }
    val userRepository = remember(db, firebaseAuth) { UserRepository(db, firebaseAuth) }
    val learningRepository = remember(db, firebaseAuth) { LearningRepository(db, firebaseAuth) }
    val vaultRepository = remember(db, firebaseAuth) { VaultAndNoticeRepository(db, firebaseAuth) }
    val adminRepository = remember(db, firebaseAuth) { AdminRepository(db, firebaseAuth) }
    val imageUploadService = remember { ImageUploadService() }

    val currentUser by authManager.observeAuthState().collectAsStateWithLifecycle(
        initialValue = runCatching { firebaseAuth.currentUser }.getOrNull()
    )

    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(800)
        val hasCurrentUser = runCatching { firebaseAuth.currentUser != null }.getOrDefault(false)
        if (!hasCurrentUser && isLanguageSelected) {
            withTimeoutOrNull(1_500L) {
                runCatching { authManager.attemptSilentGoogleSignIn(context) }
            }
        }
        showSplash = false
    }

    val signedInUser = currentUser

    IslamicQuizTheme(isBangla = currentLanguage == AppLanguage.BANGLA) {
        CompositionLocalProvider(LocalStrings provides strings) {
            when {
                showSplash -> {
                    SplashScreen()
                }
                !isLanguageSelected -> {
                    LanguageSelectionScreen(
                        currentLanguage = currentLanguage,
                        onSelectLanguage = { lang ->
                            localLanguageOverride = lang
                            scope.launch { languagePrefs.previewLanguage(lang) }
                        },
                        onContinue = { lang ->
                            localLanguageOverride = lang
                            localLanguageConfirmed = true
                            scope.launch { languagePrefs.setLanguage(lang) }
                        }
                    )
                }
                signedInUser == null -> {
                    AuthScreen(
                        authManager = authManager,
                        userRepository = userRepository,
                        imageUploadService = imageUploadService,
                        currentLanguage = currentLanguage,
                        onToggleLanguage = {
                            val next = if (currentLanguage == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
                            localLanguageOverride = next
                            scope.launch { languagePrefs.setLanguage(next) }
                        },
                        onAuthSuccess = {}
                    )
                }
                else -> {
                    val uid = signedInUser.uid
                    key(uid) {
                        var profileSyncError by remember(uid) { mutableStateOf<String?>(null) }
                        LaunchedEffect(uid) {
                            userRepository.ensureUserProfile(signedInUser, currentLanguage.code)
                                .onFailure { err ->
                                    profileSyncError = err.localizedMessage
                                }
                        }
                        AuthenticatedAppShell(
                            currentUserId = uid,
                            profileSyncError = profileSyncError,
                            onDismissProfileSyncError = { profileSyncError = null },
                            currentLanguage = currentLanguage,
                            onChangeLanguage = { lang ->
                                localLanguageOverride = lang
                                scope.launch {
                                    runCatching { languagePrefs.setLanguage(lang) }
                                    runCatching { userRepository.updatePreferredLanguage(uid, lang.code) }
                                }
                            },
                            authManager = authManager,
                            userRepository = userRepository,
                            learningRepository = learningRepository,
                            vaultRepository = vaultRepository,
                            adminRepository = adminRepository,
                            aiMuftiService = aiMuftiService,
                            imageUploadService = imageUploadService,
                            hadithCatalogRepository = hadithCatalogRepository,
                            storyCatalogRepository = storyCatalogRepository,
                            quizCatalogRepository = quizCatalogRepository,
                            storyProgressPreferences = storyProgressPreferences
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    profileSyncError: String?,
    onDismissProfileSyncError: () -> Unit,
    currentLanguage: AppLanguage,
    onChangeLanguage: (AppLanguage) -> Unit,
    authManager: AuthManager,
    userRepository: UserRepository,
    learningRepository: LearningRepository,
    vaultRepository: VaultAndNoticeRepository,
    adminRepository: AdminRepository,
    aiMuftiService: AiMuftiService,
    imageUploadService: ImageUploadService,
    hadithCatalogRepository: HadithCatalogRepository,
    storyCatalogRepository: StoryCatalogRepository,
    quizCatalogRepository: QuizCatalogRepository,
    storyProgressPreferences: StoryProgressPreferences
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current

    val mainViewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    currentUserId = currentUserId,
                    userRepository = userRepository,
                    learningRepository = learningRepository,
                    vaultRepository = vaultRepository,
                    imageUploadService = imageUploadService
                )
            }
        }
    )

    val aiMuftiViewModel: AiMuftiViewModel = viewModel(
        key = "ai_$currentUserId",
        factory = viewModelFactory {
            initializer {
                AiMuftiViewModel(
                    currentUserId = currentUserId,
                    learningRepository = learningRepository,
                    vaultRepository = vaultRepository,
                    aiMuftiService = aiMuftiService,
                    hadithCatalogRepository = hadithCatalogRepository,
                    storyCatalogRepository = storyCatalogRepository,
                    quizCatalogRepository = quizCatalogRepository,
                    storyProgressPreferences = storyProgressPreferences
                )
            }
        }
    )

    val profileState by mainViewModel.userProfileState.collectAsStateWithLifecycle()
    val categoriesState by mainViewModel.categoriesState.collectAsStateWithLifecycle()
    val lessonsState by mainViewModel.lessonsState.collectAsStateWithLifecycle()
    val dailyHadithsState by mainViewModel.dailyHadithsState.collectAsStateWithLifecycle()
    val bookmarksState by mainViewModel.bookmarksState.collectAsStateWithLifecycle()
    val noticesState by mainViewModel.noticesState.collectAsStateWithLifecycle()
    val notificationsState by mainViewModel.notificationsState.collectAsStateWithLifecycle()
    val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
    val isUploadingPhoto by mainViewModel.isUploadingPhoto.collectAsStateWithLifecycle()
    val actionMessage by mainViewModel.actionMessage.collectAsStateWithLifecycle()

    val rawProfile = (profileState as? UiState.Success)?.data
    val firebaseUser = runCatching { Firebase.auth.currentUser }.getOrNull()
    val userProfile = rawProfile ?: if (currentUserId == SUPER_ADMIN_UID) {
        UserProfile(
            uid = SUPER_ADMIN_UID,
            name = firebaseUser?.displayName?.takeIf { it.isNotBlank() } ?: "Owner & Super Admin",
            email = firebaseUser?.email.orEmpty(),
            photoURL = firebaseUser?.photoUrl?.toString().orEmpty(),
            preferredLanguage = currentLanguage.code,
            role = UserRole.SUPER_ADMIN.key,
            permissions = AdminPermission.ALL
        )
    } else {
        null
    }
    val unreadNotifications = (notificationsState as? UiState.Success)?.data?.count { !it.read } ?: 0
    val savedBookmarkRefs = remember(bookmarksState) {
        (bookmarksState as? UiState.Success)?.data?.map { it.referenceSource }?.toSet().orEmpty()
    }

    var activeTab by remember { mutableStateOf(MainTab.LEARN) }
    var overlayRoute by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearActionMessage()
        }
    }

    LaunchedEffect(profileSyncError) {
        if (!profileSyncError.isNullOrBlank()) {
            snackbarHostState.showSnackbar(profileSyncError)
            onDismissProfileSyncError()
        }
    }

    val toggleLanguage = {
        val next = if (currentLanguage == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
        onChangeLanguage(next)
    }

    when (val overlay = overlayRoute) {
        is OverlayRoute.Quiz -> {
            val quizViewModel: QuizViewModel = viewModel(
                key = "quiz_${currentUserId}_${overlay.lesson.id}",
                factory = viewModelFactory {
                    initializer {
                        QuizViewModel(
                            currentUserId = currentUserId,
                            lesson = overlay.lesson,
                            initialHearts = userProfile?.hearts ?: MAX_HEARTS,
                            learningRepository = learningRepository,
                            userRepository = userRepository,
                            vaultRepository = vaultRepository,
                            preloadedQuestions = overlay.preloadedQuestions,
                            fallbackQuestions = overlay.fallbackQuestions
                        )
                    }
                }
            )
            QuizScreen(
                lesson = overlay.lesson,
                userProfile = userProfile,
                quizViewModel = quizViewModel,
                language = currentLanguage,
                onExit = { overlayRoute = OverlayRoute.None },
                onAskAiMufti = { ctx ->
                    aiMuftiViewModel.attachContext(ctx)
                    overlayRoute = OverlayRoute.None
                    activeTab = MainTab.AI_MUFTI
                }
            )
        }

        OverlayRoute.Notifications -> {
            NotificationsScreen(
                notificationsState = notificationsState,
                noticesState = noticesState,
                language = currentLanguage,
                onMarkRead = { mainViewModel.markNotificationRead(it) },
                onMarkAllRead = { mainViewModel.markAllNotificationsRead() },
                onBack = { overlayRoute = OverlayRoute.None }
            )
        }

        OverlayRoute.AdminPanel -> {
            if (userProfile != null && userProfile.isAdminAccess) {
                val adminViewModel: AdminViewModel = viewModel(
                    key = "admin_$currentUserId",
                    factory = viewModelFactory {
                        initializer {
                            AdminViewModel(
                                adminRepository = adminRepository,
                                learningRepository = learningRepository,
                                imageUploadService = imageUploadService,
                                aiMuftiService = aiMuftiService,
                                hadithCatalogRepository = hadithCatalogRepository,
                                storyCatalogRepository = storyCatalogRepository,
                                quizCatalogRepository = quizCatalogRepository
                            )
                        }
                    }
                )
                AdminPanelScreen(
                    currentUserProfile = userProfile,
                    adminViewModel = adminViewModel,
                    language = currentLanguage,
                    onBack = { overlayRoute = OverlayRoute.None }
                )
            } else {
                LaunchedEffect(Unit) {
                    overlayRoute = OverlayRoute.None
                }
            }
        }

        OverlayRoute.None -> {
            BackHandler(enabled = activeTab != MainTab.LEARN) {
                activeTab = MainTab.LEARN
            }
            val tabTitle = { tab: MainTab ->
                when (tab) {
                    MainTab.LEARN -> strings.navLearn
                    MainTab.AI_MUFTI -> strings.navAiMufti
                    MainTab.VAULT -> strings.navVault
                    MainTab.LEADERBOARD -> strings.navLeaderboard
                    MainTab.PROFILE -> strings.navProfile
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize().background(PureWhite)) {
                val useRail = maxWidth >= 700.dp

                Scaffold(
                    containerColor = PureWhite,
                    contentWindowInsets = WindowInsets.navigationBars,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        IslamicQuizTopBar(
                            streakCount = userProfile?.streakCount ?: 0L,
                            xp = userProfile?.xp ?: 0L,
                            hearts = if (activeTab == MainTab.LEARN) (userProfile?.hearts ?: MAX_HEARTS) else null,
                            unreadNotifications = unreadNotifications,
                            currentLanguage = currentLanguage,
                            onToggleLanguage = toggleLanguage,
                            onOpenNotifications = { overlayRoute = OverlayRoute.Notifications }
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = PureWhite,
                                tonalElevation = 4.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                MainTab.entries.forEach { tab ->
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
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = PureWhite,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabTitle(tab)
                                            )
                                        },
                                        label = { Text(tabTitle(tab), maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = EmeraldPrimary,
                                            selectedTextColor = EmeraldDark,
                                            indicatorColor = MintTintSurface,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .background(SubtleBorder)
                            )
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            when (activeTab) {
                                MainTab.LEARN -> {
                                    LearnScreen(
                                        userProfile = userProfile,
                                        categoriesState = categoriesState,
                                        lessonsState = lessonsState,
                                        dailyHadithsState = dailyHadithsState,
                                        noticesState = noticesState,
                                        savedBookmarkRefs = savedBookmarkRefs,
                                        language = currentLanguage,
                                        onStartLesson = { lesson ->
                                            val directQuestions = IslamicKnowledgeLibrary.getQuestionsForLesson(lesson.id)
                                            val fallbackQuestions = if (directQuestions.isNotEmpty()) {
                                                directQuestions
                                            } else {
                                                quizCatalogRepository.getQuestionsForTopic(lesson.titleEn, 12)
                                            }
                                            overlayRoute = OverlayRoute.Quiz(
                                                lesson = lesson,
                                                preloadedQuestions = null,
                                                fallbackQuestions = fallbackQuestions
                                            )
                                        },
                                        onBookmarkHadith = { hadith -> mainViewModel.bookmarkDailyHadith(hadith) },
                                        onAskAiMufti = { ctx ->
                                            aiMuftiViewModel.attachContext(ctx)
                                            activeTab = MainTab.AI_MUFTI
                                        },
                                        onOpenAiStudio = { mode ->
                                            aiMuftiViewModel.setMode(mode)
                                            activeTab = MainTab.AI_MUFTI
                                        },
                                        onOpenAdminPanel = { overlayRoute = OverlayRoute.AdminPanel }
                                    )
                                }

                                MainTab.AI_MUFTI -> {
                                    AiMuftiScreen(
                                        viewModel = aiMuftiViewModel,
                                        language = currentLanguage,
                                        onLaunchAiQuiz = { lesson, questions ->
                                            overlayRoute = OverlayRoute.Quiz(
                                                lesson = lesson,
                                                preloadedQuestions = questions
                                            )
                                        }
                                    )
                                }

                                MainTab.VAULT -> {
                                    VaultScreen(
                                        bookmarksState = bookmarksState,
                                        dailyHadithsState = dailyHadithsState,
                                        language = currentLanguage,
                                        onUpdateNote = { id, note -> mainViewModel.updateBookmarkNote(id, note) },
                                        onDeleteBookmark = { id -> mainViewModel.deleteBookmark(id) },
                                        onAskAiMufti = { ctx ->
                                            aiMuftiViewModel.attachContext(ctx)
                                            activeTab = MainTab.AI_MUFTI
                                        }
                                    )
                                }

                                MainTab.LEADERBOARD -> {
                                    LeaderboardScreen(
                                        leaderboardState = leaderboardState,
                                        currentUserId = currentUserId
                                    )
                                }

                                MainTab.PROFILE -> {
                                    ProfileScreen(
                                        currentUserId = currentUserId,
                                        userProfile = userProfile,
                                        currentLanguage = currentLanguage,
                                        isUploadingPhoto = isUploadingPhoto,
                                        isImageHostingConfigured = mainViewModel.isImageHostingConfigured(),
                                        authManager = authManager,
                                        userRepository = userRepository,
                                        onSelectLanguage = onChangeLanguage,
                                        onUpdateName = { mainViewModel.updateUserName(it) },
                                        onUploadPhoto = { uri -> mainViewModel.uploadAndSetProfilePhoto(context, uri) },
                                        onSetDirectPhotoUrl = { url -> mainViewModel.setDirectProfilePhotoUrl(url) },
                                        onOpenAdminPanel = { overlayRoute = OverlayRoute.AdminPanel },
                                        onSignOut = {
                                            scope.launch { authManager.signOut(context) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
