package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AdminPermission
import com.example.data.model.DailyHadith
import com.example.data.model.Lesson
import com.example.data.model.NoticeItem
import com.example.data.model.ProphetStory
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import com.example.data.model.SUPER_ADMIN_UID
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceCard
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
import com.example.ui.viewmodel.AdminViewModel

private enum class AdminTab {
    OVERVIEW, CATEGORIES, LESSONS, QUESTIONS, HADITHS, STORIES, NOTICES, ADMINS
}

@Composable
fun AdminPanelScreen(
    currentUserProfile: UserProfile,
    adminViewModel: AdminViewModel,
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val strings = LocalStrings.current
    val isSuperAdmin = currentUserProfile.resolvedRole == UserRole.SUPER_ADMIN

    val stats by adminViewModel.stats.collectAsStateWithLifecycle()
    val users by adminViewModel.users.collectAsStateWithLifecycle()
    val categories by adminViewModel.categories.collectAsStateWithLifecycle()
    val lessons by adminViewModel.lessons.collectAsStateWithLifecycle()
    val questions by adminViewModel.questions.collectAsStateWithLifecycle()
    val hadiths by adminViewModel.dailyHadiths.collectAsStateWithLifecycle()
    val stories by adminViewModel.prophetStories.collectAsStateWithLifecycle()
    val notices by adminViewModel.notices.collectAsStateWithLifecycle()
    val firestoreCategoryIds by adminViewModel.firestoreCategoryIds.collectAsStateWithLifecycle()
    val firestoreLessonIds by adminViewModel.firestoreLessonIds.collectAsStateWithLifecycle()
    val firestoreQuestionIds by adminViewModel.firestoreQuestionIds.collectAsStateWithLifecycle()
    val firestoreHadithIds by adminViewModel.firestoreHadithIds.collectAsStateWithLifecycle()
    val firestoreStoryIds by adminViewModel.firestoreStoryIds.collectAsStateWithLifecycle()
    val statusMessage by adminViewModel.statusMessage.collectAsStateWithLifecycle()
    val successMessage by adminViewModel.successMessage.collectAsStateWithLifecycle()
    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()

    val availableTabs = remember(currentUserProfile) {
        buildList {
            add(AdminTab.OVERVIEW to strings.adminOverviewTab)
            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_CATEGORIES)) add(AdminTab.CATEGORIES to strings.adminCategoriesTab)
            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_LESSONS)) add(AdminTab.LESSONS to strings.adminLessonsTab)
            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_QUESTIONS)) add(AdminTab.QUESTIONS to strings.adminQuestionsTab)
            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_HADITHS)) add(AdminTab.HADITHS to strings.adminHadithsTab)
            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_STORIES) || currentUserProfile.hasPermission(AdminPermission.MANAGE_LESSONS)) {
                add(AdminTab.STORIES to strings.adminStoriesTab)
            }
            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_NOTICES)) add(AdminTab.NOTICES to strings.adminNoticesTab)
            if (isSuperAdmin) add(AdminTab.ADMINS to strings.adminAdminsTab)
        }
    }

    var selectedTab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var editingCategory by remember { mutableStateOf<QuizCategory?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingLesson by remember { mutableStateOf<Lesson?>(null) }
    var showLessonDialog by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<QuizQuestion?>(null) }
    var showQuestionDialog by remember { mutableStateOf(false) }
    var editingHadith by remember { mutableStateOf<DailyHadith?>(null) }
    var showHadithDialog by remember { mutableStateOf(false) }
    var editingStory by remember { mutableStateOf<ProphetStory?>(null) }
    var showStoryDialog by remember { mutableStateOf(false) }
    var editingNotice by remember { mutableStateOf<NoticeItem?>(null) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var editingAdminUser by remember { mutableStateOf<UserProfile?>(null) }
    var showAiGeneratorDialog by remember { mutableStateOf(false) }
    var userSearchQuery by remember { mutableStateOf("") }
    var contentSearchQuery by remember { mutableStateOf("") }
    var visibleItemLimit by remember { mutableStateOf(ADMIN_PAGE_SIZE) }
    var pendingDeleteLabel by remember { mutableStateOf<String?>(null) }
    var pendingDeleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val requestDelete: (String, () -> Unit) -> Unit = { label, action ->
        pendingDeleteLabel = label
        pendingDeleteAction = action
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
            }
            Text(
                text = strings.adminPanelTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GoldSoft
            ) {
                Text(
                    text = if (isSuperAdmin) strings.superAdminBadge else strings.adminBadge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Tabs
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(availableTabs) { (tab, label) ->
                FilterChip(
                    selected = selectedTab == tab,
                    onClick = {
                        selectedTab = tab
                        contentSearchQuery = ""
                        visibleItemLimit = ADMIN_PAGE_SIZE
                    },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MintTintSurface,
                        selectedLabelColor = EmeraldDark
                    )
                )
            }
        }

        successMessage?.let { msg ->
            TactileSurfaceCard(
                containerColor = MintTintSurface,
                borderColor = MintBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                onClick = { adminViewModel.clearStatus() }
            ) {
                Text(msg, style = MaterialTheme.typography.bodySmall, color = EmeraldDark)
            }
        }

        statusMessage?.let { err ->
            TactileSurfaceCard(
                containerColor = HeartSoft,
                borderColor = HeartRed.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                onClick = { adminViewModel.clearStatus() }
            ) {
                Text(err, style = MaterialTheme.typography.bodySmall, color = HeartRed)
            }
        }

        val trimmedQuery = contentSearchQuery.trim().lowercase()
        val filteredLessons = remember(lessons, trimmedQuery) {
            lessons.filter { l ->
                trimmedQuery.isBlank() || l.titleEn.lowercase().contains(trimmedQuery) || l.titleBn.lowercase().contains(trimmedQuery)
            }
        }
        val filteredQuestions = remember(questions, trimmedQuery) {
            questions.filter { item ->
                trimmedQuery.isBlank() || item.questionEn.lowercase().contains(trimmedQuery) ||
                    item.questionBn.lowercase().contains(trimmedQuery) ||
                    item.referenceSource.lowercase().contains(trimmedQuery)
            }
        }
        val filteredHadiths = remember(hadiths, trimmedQuery) {
            hadiths.filter { h ->
                trimmedQuery.isBlank() || h.textEn.lowercase().contains(trimmedQuery) ||
                    h.textBn.lowercase().contains(trimmedQuery) ||
                    h.topic.lowercase().contains(trimmedQuery) ||
                    h.referenceSource.lowercase().contains(trimmedQuery)
            }
        }
        val filteredStories = remember(stories, trimmedQuery) {
            stories.filter { s ->
                trimmedQuery.isBlank() || s.prophetNameEn.lowercase().contains(trimmedQuery) ||
                    s.prophetNameBn.lowercase().contains(trimmedQuery) ||
                    s.titleEn.lowercase().contains(trimmedQuery) ||
                    s.titleBn.lowercase().contains(trimmedQuery)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                AdminTab.OVERVIEW -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard(strings.totalUsersStat, "${stats.totalUsers}", Icons.Rounded.Group, Modifier.weight(1f))
                                AdminStatCard(strings.guestLearnersStat, "${stats.guestLearners}", Icons.Rounded.Group, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard(strings.totalCategoriesStat, "${stats.totalCategories}", Icons.Rounded.Category, Modifier.weight(1f))
                                AdminStatCard(strings.totalLessonsStat, "${stats.totalLessons}", Icons.Rounded.School, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard(strings.totalQuestionsOnlyStat, "${stats.totalQuestions}", Icons.Rounded.Quiz, Modifier.weight(1f))
                                AdminStatCard(strings.totalHadithsOnlyStat, "${stats.totalHadiths}", Icons.AutoMirrored.Rounded.MenuBook, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard(strings.totalStoriesStat, "${stats.totalStories}", Icons.Rounded.AutoStories, Modifier.weight(1f))
                                AdminStatCard(strings.activeNoticesStat, "${stats.activeNotices}", Icons.Rounded.Campaign, Modifier.weight(1f))
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        Text(strings.quickActionsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_CATEGORIES) &&
                                currentUserProfile.hasPermission(AdminPermission.MANAGE_LESSONS) &&
                                currentUserProfile.hasPermission(AdminPermission.MANAGE_QUESTIONS) &&
                                currentUserProfile.hasPermission(AdminPermission.MANAGE_HADITHS)
                            ) {
                                TactilePrimaryButton(
                                    text = if (isBusy) strings.loadingLabel else strings.publishStarterLibrary,
                                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                                    enabled = !isBusy,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "admin_publish_starter_button",
                                    onClick = {
                                        adminViewModel.publishStarterIslamicLibrary(strings.publishedStarterLibrarySuccess)
                                    }
                                )
                            }
                            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_CATEGORIES) ||
                                currentUserProfile.hasPermission(AdminPermission.MANAGE_HADITHS) ||
                                currentUserProfile.hasPermission(AdminPermission.MANAGE_STORIES)
                            ) {
                                TactilePrimaryButton(
                                    strings.aiAdminGenerateTitle,
                                    icon = Icons.Rounded.AutoAwesome,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "admin_ai_generate_button",
                                    onClick = { showAiGeneratorDialog = true }
                                )
                            }
                            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_HADITHS)) {
                                TactilePrimaryButton(
                                    strings.addDailyHadith,
                                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "admin_quick_add_hadith",
                                    onClick = { editingHadith = null; showHadithDialog = true }
                                )
                            }
                            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_STORIES) ||
                                currentUserProfile.hasPermission(AdminPermission.MANAGE_LESSONS)
                            ) {
                                TactileOutlinedButton(
                                    strings.addProphetStory,
                                    icon = Icons.Rounded.AutoStories,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "admin_quick_add_story",
                                    onClick = { editingStory = null; showStoryDialog = true }
                                )
                            }
                            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_CATEGORIES)) {
                                TactileOutlinedButton(strings.addCategory, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth(), onClick = { editingCategory = null; showCategoryDialog = true })
                            }
                            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_LESSONS)) {
                                TactileOutlinedButton(strings.addLesson, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth(), onClick = { editingLesson = null; showLessonDialog = true })
                            }
                            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_QUESTIONS)) {
                                TactileOutlinedButton(strings.addQuestion, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth(), onClick = { editingQuestion = null; showQuestionDialog = true })
                            }
                            if (currentUserProfile.hasPermission(AdminPermission.MANAGE_NOTICES)) {
                                TactileOutlinedButton(strings.createNotice, icon = Icons.Rounded.Campaign, modifier = Modifier.fillMaxWidth(), onClick = { editingNotice = null; showNoticeDialog = true })
                            }
                            if (isSuperAdmin) {
                                TactileOutlinedButton(strings.manageAdmins, icon = Icons.Rounded.AdminPanelSettings, borderColor = GoldAccent, contentColor = GoldAccent, modifier = Modifier.fillMaxWidth(), onClick = { selectedTab = AdminTab.ADMINS })
                            }
                        }
                    }
                }

                AdminTab.CATEGORIES -> {
                    item {
                        TactilePrimaryButton(strings.addCategory, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth(), onClick = { editingCategory = null; showCategoryDialog = true })
                    }
                    item {
                        AdminContentSearchBar(
                            query = contentSearchQuery,
                            onQueryChange = { contentSearchQuery = it },
                            placeholder = strings.searchContentPlaceholder
                        )
                    }
                    val q = contentSearchQuery.trim().lowercase()
                    val filteredCategories = categories.filter { c ->
                        q.isBlank() || c.titleEn.lowercase().contains(q) || c.titleBn.lowercase().contains(q)
                    }
                    itemsIndexed(filteredCategories, key = { idx, c -> "cat_${c.id.ifBlank { "c" }}_$idx" }) { _, cat ->
                        val isCloud = firestoreCategoryIds.contains(cat.id)
                        val sourceTag = if (isCloud) strings.adminCloudBadge else strings.adminBuiltinBadge
                        AdminItemRow(
                            title = cat.localizedTitle(language),
                            subtitle = "${strings.orderIndexLabel}: ${cat.orderIndex} • ${if (cat.active) strings.activeLabel else "Hidden"} • $sourceTag",
                            canDelete = isCloud,
                            onEdit = { editingCategory = cat; showCategoryDialog = true },
                            onDelete = { requestDelete(cat.localizedTitle(language)) { adminViewModel.deleteCategory(cat.id) } }
                        )
                    }
                }

                AdminTab.LESSONS -> {
                    item {
                        TactilePrimaryButton(strings.addLesson, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth(), onClick = { editingLesson = null; showLessonDialog = true })
                    }
                    item {
                        AdminContentSearchBar(
                            query = contentSearchQuery,
                            onQueryChange = {
                                contentSearchQuery = it
                                visibleItemLimit = ADMIN_PAGE_SIZE
                            },
                            placeholder = strings.searchContentPlaceholder
                        )
                    }
                    val visibleLessons = filteredLessons.take(visibleItemLimit)
                    item {
                        Text(
                            text = strings.adminShowingCount.format(visibleLessons.size, filteredLessons.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    itemsIndexed(visibleLessons, key = { idx, l -> "lesson_${l.id.ifBlank { "l" }}_$idx" }) { _, lesson ->
                        val isCloud = firestoreLessonIds.contains(lesson.id)
                        val sourceTag = if (isCloud) strings.adminCloudBadge else strings.adminBuiltinBadge
                        AdminItemRow(
                            title = lesson.localizedTitle(language),
                            subtitle = "${strings.levelLabel} ${lesson.levelNumber} • +${lesson.xpReward} XP • ${if (lesson.published) strings.publishedLabel else "Draft"} • $sourceTag",
                            canDelete = isCloud,
                            onEdit = { editingLesson = lesson; showLessonDialog = true },
                            onDelete = { requestDelete(lesson.localizedTitle(language)) { adminViewModel.deleteLesson(lesson.id) } }
                        )
                    }
                    if (visibleLessons.size < filteredLessons.size) {
                        item {
                            val remaining = (filteredLessons.size - visibleLessons.size).coerceAtMost(ADMIN_PAGE_SIZE)
                            TactileOutlinedButton(
                                text = strings.adminShowMore.format(remaining),
                                icon = Icons.Rounded.Add,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { visibleItemLimit += ADMIN_PAGE_SIZE }
                            )
                        }
                    }
                }

                AdminTab.QUESTIONS -> {
                    item {
                        TactilePrimaryButton(strings.addQuestion, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth(), onClick = { editingQuestion = null; showQuestionDialog = true })
                    }
                    item {
                        AdminContentSearchBar(
                            query = contentSearchQuery,
                            onQueryChange = {
                                contentSearchQuery = it
                                visibleItemLimit = ADMIN_PAGE_SIZE
                            },
                            placeholder = strings.searchContentPlaceholder
                        )
                    }
                    val visibleQuestions = filteredQuestions.take(visibleItemLimit)
                    item {
                        Text(
                            text = strings.adminShowingCount.format(visibleQuestions.size, filteredQuestions.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    itemsIndexed(visibleQuestions, key = { idx, item -> "q_${item.id.ifBlank { "q" }}_$idx" }) { _, q ->
                        val isCloud = firestoreQuestionIds.contains(q.id)
                        val sourceTag = if (isCloud) strings.adminCloudBadge else strings.adminBuiltinBadge
                        AdminItemRow(
                            title = q.localizedQuestion(language),
                            subtitle = "${q.type} • ${q.referenceSource.ifBlank { "No reference" }} • $sourceTag",
                            canDelete = isCloud,
                            onEdit = { editingQuestion = q; showQuestionDialog = true },
                            onDelete = { requestDelete(q.localizedQuestion(language)) { adminViewModel.deleteQuestion(q.id) } }
                        )
                    }
                    if (visibleQuestions.size < filteredQuestions.size) {
                        item {
                            val remaining = (filteredQuestions.size - visibleQuestions.size).coerceAtMost(ADMIN_PAGE_SIZE)
                            TactileOutlinedButton(
                                text = strings.adminShowMore.format(remaining),
                                icon = Icons.Rounded.Add,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { visibleItemLimit += ADMIN_PAGE_SIZE }
                            )
                        }
                    }
                }

                AdminTab.HADITHS -> {
                    item {
                        TactilePrimaryButton(strings.addDailyHadith, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth(), onClick = { editingHadith = null; showHadithDialog = true })
                    }
                    item {
                        AdminContentSearchBar(
                            query = contentSearchQuery,
                            onQueryChange = {
                                contentSearchQuery = it
                                visibleItemLimit = ADMIN_PAGE_SIZE
                            },
                            placeholder = strings.searchContentPlaceholder
                        )
                    }
                    val visibleHadiths = filteredHadiths.take(visibleItemLimit)
                    item {
                        Text(
                            text = strings.adminShowingCount.format(visibleHadiths.size, filteredHadiths.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    itemsIndexed(visibleHadiths, key = { idx, h -> "h_${h.id.ifBlank { "h" }}_$idx" }) { _, h ->
                        val isCloud = firestoreHadithIds.contains(h.id)
                        val sourceTag = if (isCloud) strings.adminCloudBadge else strings.adminBuiltinBadge
                        val topicTag = if (h.topic.isNotBlank()) " • ${h.topic}" else ""
                        AdminItemRow(
                            title = h.localizedText(language),
                            subtitle = "${h.type}$topicTag • ${h.referenceSource} • $sourceTag",
                            canDelete = isCloud,
                            onEdit = { editingHadith = h; showHadithDialog = true },
                            onDelete = { requestDelete(h.localizedText(language).take(80)) { adminViewModel.deleteDailyHadith(h.id) } }
                        )
                    }
                    if (visibleHadiths.size < filteredHadiths.size) {
                        item {
                            val remaining = (filteredHadiths.size - visibleHadiths.size).coerceAtMost(ADMIN_PAGE_SIZE)
                            TactileOutlinedButton(
                                text = strings.adminShowMore.format(remaining),
                                icon = Icons.Rounded.Add,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { visibleItemLimit += ADMIN_PAGE_SIZE }
                            )
                        }
                    }
                }

                AdminTab.STORIES -> {
                    item {
                        TactilePrimaryButton(
                            strings.addProphetStory,
                            icon = Icons.Rounded.Add,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "admin_add_story_button",
                            onClick = { editingStory = null; showStoryDialog = true }
                        )
                    }
                    item {
                        AdminContentSearchBar(
                            query = contentSearchQuery,
                            onQueryChange = {
                                contentSearchQuery = it
                                visibleItemLimit = ADMIN_PAGE_SIZE
                            },
                            placeholder = strings.searchContentPlaceholder
                        )
                    }
                    val visibleStories = filteredStories.take(visibleItemLimit)
                    item {
                        Text(
                            text = strings.adminShowingCount.format(visibleStories.size, filteredStories.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    itemsIndexed(visibleStories, key = { idx, s -> "s_${s.id.ifBlank { "s" }}_$idx" }) { _, s ->
                        val isCloud = firestoreStoryIds.contains(s.id)
                        val sourceTag = if (isCloud) strings.adminCloudBadge else strings.adminBuiltinBadge
                        val label = "${s.localizedName(language)}: ${s.localizedTitle(language)}"
                        AdminItemRow(
                            title = label,
                            subtitle = "${s.chapters.size} chapters • ${s.primaryReference.ifBlank { "Quran & Sunnah" }} • $sourceTag",
                            canDelete = isCloud,
                            onEdit = { editingStory = s; showStoryDialog = true },
                            onDelete = { requestDelete(label) { adminViewModel.deleteProphetStory(s.id) } }
                        )
                    }
                    if (visibleStories.size < filteredStories.size) {
                        item {
                            val remaining = (filteredStories.size - visibleStories.size).coerceAtMost(ADMIN_PAGE_SIZE)
                            TactileOutlinedButton(
                                text = strings.adminShowMore.format(remaining),
                                icon = Icons.Rounded.Add,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { visibleItemLimit += ADMIN_PAGE_SIZE }
                            )
                        }
                    }
                }

                AdminTab.NOTICES -> {
                    item {
                        TactilePrimaryButton(strings.createNotice, icon = Icons.Rounded.Add, modifier = Modifier.fillMaxWidth(), onClick = { editingNotice = null; showNoticeDialog = true })
                    }
                    item {
                        AdminContentSearchBar(
                            query = contentSearchQuery,
                            onQueryChange = { contentSearchQuery = it },
                            placeholder = strings.searchContentPlaceholder
                        )
                    }
                    val q = contentSearchQuery.trim().lowercase()
                    val filteredNotices = notices.filter { n ->
                        q.isBlank() || n.titleEn.lowercase().contains(q) ||
                            n.titleBn.lowercase().contains(q) ||
                            n.bodyEn.lowercase().contains(q)
                    }
                    itemsIndexed(filteredNotices, key = { idx, n -> "n_${n.id.ifBlank { "n" }}_$idx" }) { _, n ->
                        AdminItemRow(
                            title = n.localizedTitle(language),
                            subtitle = "${n.type} • ${if (n.active) strings.activeLabel else "Inactive"}",
                            onEdit = { editingNotice = n; showNoticeDialog = true },
                            onDelete = { requestDelete(n.localizedTitle(language)) { adminViewModel.deleteNotice(n.id) } }
                        )
                    }
                }

                AdminTab.ADMINS -> {
                    item {
                        OutlinedTextField(
                            value = userSearchQuery,
                            onValueChange = { userSearchQuery = it },
                            label = { Text(strings.adminUidOrEmailHint) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    val q = userSearchQuery.trim().lowercase()
                    val filteredUsers = users.filter { u ->
                        u.uid != SUPER_ADMIN_UID && (
                            q.isBlank() ||
                                u.name.lowercase().contains(q) ||
                                u.email.lowercase().contains(q) ||
                                u.uid.lowercase().contains(q)
                            )
                    }
                    if (filteredUsers.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Group,
                                title = strings.manageAdmins,
                                body = "No matching registered learners found."
                            )
                        }
                    } else {
                        itemsIndexed(filteredUsers, key = { idx, u -> "u_${u.uid.ifBlank { "u" }}_$idx" }) { _, user ->
                            TactileSurfaceCard(
                                containerColor = if (user.resolvedRole == UserRole.ADMIN) MintTintSurface else SoftSurface,
                                borderColor = if (user.resolvedRole == UserRole.ADMIN) EmeraldPrimary else SubtleBorder,
                                onClick = { editingAdminUser = user }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.name.ifBlank { "Learner" }, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(user.email.ifBlank { user.uid }, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (user.resolvedRole == UserRole.ADMIN) EmeraldPrimary else PureWhite,
                                        border = BorderStroke(1.dp, SubtleBorder)
                                    ) {
                                        Text(
                                            text = user.role,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (user.resolvedRole == UserRole.ADMIN) PureWhite else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

    if (showCategoryDialog) {
        CategoryEditorDialog(editingCategory, adminViewModel) { showCategoryDialog = false }
    }
    if (showLessonDialog) {
        LessonEditorDialog(editingLesson, categories, language, adminViewModel) { showLessonDialog = false }
    }
    if (showQuestionDialog) {
        QuestionEditorDialog(editingQuestion, lessons, language, adminViewModel) { showQuestionDialog = false }
    }
    if (showHadithDialog) {
        DailyHadithEditorDialog(editingHadith, adminViewModel) { showHadithDialog = false }
    }
    if (showStoryDialog) {
        ProphetStoryEditorDialog(editingStory, adminViewModel) { showStoryDialog = false }
    }
    if (showNoticeDialog) {
        NoticeEditorDialog(editingNotice, adminViewModel) { showNoticeDialog = false }
    }
    editingAdminUser?.let { targetUser ->
        ManageAdminPermissionsDialog(targetUser, adminViewModel) { editingAdminUser = null }
    }
    if (showAiGeneratorDialog) {
        val canQuiz = currentUserProfile.hasPermission(AdminPermission.MANAGE_CATEGORIES) &&
            currentUserProfile.hasPermission(AdminPermission.MANAGE_LESSONS) &&
            currentUserProfile.hasPermission(AdminPermission.MANAGE_QUESTIONS)
        val canHadith = currentUserProfile.hasPermission(AdminPermission.MANAGE_HADITHS)
        val canStories = currentUserProfile.hasPermission(AdminPermission.MANAGE_STORIES) ||
            currentUserProfile.hasPermission(AdminPermission.MANAGE_LESSONS)
        AiAdminContentGeneratorDialog(
            canManageQuizContent = canQuiz,
            canManageHadiths = canHadith,
            canManageStories = canStories,
            isBusy = isBusy,
            onPublishLessonQuiz = { topicEn, titleBn, iconKey, count ->
                adminViewModel.generateAndPublishLessonWithQuiz(topicEn, titleBn, iconKey, count) {
                    showAiGeneratorDialog = false
                }
            },
            onPublishHadiths = { topicEn, count ->
                adminViewModel.generateAndPublishHadiths(topicEn, count) {
                    showAiGeneratorDialog = false
                }
            },
            onPublishStory = { prophetName ->
                adminViewModel.generateAndPublishProphetStory(prophetName) {
                    showAiGeneratorDialog = false
                }
            },
            onDismiss = { showAiGeneratorDialog = false }
        )
    }

    if (pendingDeleteAction != null) {
        AlertDialog(
            onDismissRequest = {
                pendingDeleteAction = null
                pendingDeleteLabel = null
            },
            containerColor = PureWhite,
            title = { Text(strings.confirmDeleteTitle, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = buildString {
                        append(strings.confirmDeleteMessage)
                        if (!pendingDeleteLabel.isNullOrBlank()) {
                            append("\n\n")
                            append(pendingDeleteLabel)
                        }
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteAction?.invoke()
                        pendingDeleteAction = null
                        pendingDeleteLabel = null
                    }
                ) {
                    Text(strings.deleteButton, color = HeartRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDeleteAction = null
                        pendingDeleteLabel = null
                    }
                ) {
                    Text(strings.cancelButton)
                }
            }
        )
    }
}

@Composable
private fun AdminContentSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    TactileSurfaceCard(
        modifier = modifier,
        containerColor = SoftSurface,
        borderColor = SubtleBorder
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = EmeraldPrimary)
            Spacer(Modifier.width(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun AdminItemRow(
    title: String,
    subtitle: String,
    canDelete: Boolean = true,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    TactileSurfaceCard(containerColor = SoftSurface, borderColor = SubtleBorder) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 2)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = EmeraldPrimary)
            }
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = HeartRed)
                }
            }
        }
    }
}

private const val ADMIN_PAGE_SIZE = 30
