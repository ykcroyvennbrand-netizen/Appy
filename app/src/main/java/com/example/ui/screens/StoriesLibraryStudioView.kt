package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.StoryCatalogRepository
import com.example.data.model.ProphetStory
import com.example.data.model.StoryCategory
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TactileActionPill
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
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
import com.example.voice.MuftiPlaybackStatus
import com.example.voice.MuftiVoiceState

@Composable
fun StoriesLibraryStudioView(
    selectedStory: ProphetStory?,
    filteredStories: List<ProphetStory>,
    selectedCategory: StoryCategory?,
    searchQuery: String,
    readStoryKeys: Set<String>,
    readStoriesCount: Int,
    totalStoriesCount: Int,
    isLoading: Boolean,
    isStorySaved: Boolean,
    isGeneratingQuiz: Boolean,
    voiceState: MuftiVoiceState,
    language: AppLanguage,
    onSelectCategory: (StoryCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectStory: (ProphetStory) -> Unit,
    onLoadCustomStory: (String) -> Unit,
    onToggleStoryRead: (ProphetStory) -> Unit,
    onBookmarkStory: (ProphetStory) -> Unit,
    onListenStory: (ProphetStory) -> Unit,
    onQuizOnStory: (ProphetStory) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var customLookup by rememberSaveable { mutableStateOf("") }

    val categories = listOf(
        null to strings.storiesCategoryAll,
        StoryCategory.PROPHETS to strings.storiesCategoryProphets,
        StoryCategory.SAHABA to strings.storiesCategorySahaba,
        StoryCategory.QURANIC_STORIES to strings.storiesCategoryQuranic,
        StoryCategory.HISTORICAL_LESSONS to strings.storiesCategoryHistory
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("stories_library_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "stories_browser_header") {
            TactileSurfaceCard(
                containerColor = SoftSurface,
                borderColor = MintBorder,
                cornerRadius = 20.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.aiProphetLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MintTintSurface,
                        border = BorderStroke(1.dp, MintBorder)
                    ) {
                        Text(
                            text = String.format(strings.storiesReadProgress, readStoriesCount, totalStoriesCount.coerceAtLeast(1)),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark,
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .testTag("stories_read_progress_badge")
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                val progressFraction = if (totalStoriesCount > 0) {
                    (readStoriesCount.toFloat() / totalStoriesCount.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val animatedProgress by animateFloatAsState(targetValue = progressFraction, label = "storiesReadBar")
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = EmeraldPrimary,
                    trackColor = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                )

                Spacer(Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("stories_category_chips")
                ) {
                    items(categories) { (category, label) ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = { Text(label, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MintTintSurface,
                                selectedLabelColor = EmeraldDark
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.storiesSearchPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = EmeraldPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.hadithClearFilters, tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stories_search_input")
                )

                Spacer(Modifier.height(10.dp))
                if (filteredStories.isEmpty()) {
                    Text(
                        text = strings.storiesEmptyFilterBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customLookup,
                        onValueChange = { customLookup = it },
                        placeholder = { Text(strings.aiProphetCustomPlaceholder) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    TactilePrimaryButton(
                        text = strings.aiReadStoryButton,
                        icon = Icons.Rounded.AutoStories,
                        isLoading = isLoading,
                        enabled = customLookup.isNotBlank(),
                        onClick = { onLoadCustomStory(customLookup.trim()) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("stories_selector_cards")
                    ) {
                        itemsIndexed(
                            items = filteredStories,
                            key = { idx, item -> "story_card_${StoryCatalogRepository.canonicalKey(item)}_$idx" }
                        ) { _, item ->
                            val isSelected = selectedStory?.prophetNameEn.equals(item.prophetNameEn, ignoreCase = true)
                            val isRead = readStoryKeys.contains(StoryCatalogRepository.canonicalKey(item))
                            StorySelectorChipCard(
                                story = item,
                                isSelected = isSelected,
                                isRead = isRead,
                                language = language,
                                onClick = { onSelectStory(item) }
                            )
                        }
                    }
                }
            }
        }

        if (isLoading) {
            item(key = "story_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = EmeraldPrimary)
                        Spacer(Modifier.height(10.dp))
                        Text(strings.aiGeneratingKnowledge, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        } else if (selectedStory == null) {
            item(key = "story_empty") {
                EmptyStateCard(
                    icon = Icons.Rounded.AutoStories,
                    title = strings.aiModeStories,
                    body = strings.aiStoriesEmptyHint
                )
            }
        } else {
            val currentKey = StoryCatalogRepository.canonicalKey(selectedStory)
            val isRead = readStoryKeys.contains(currentKey)
            val voiceItemId = "story_$currentKey"
            val isSpeakingStory = voiceState.activeItemId == voiceItemId && voiceState.status == MuftiPlaybackStatus.SPEAKING
            val isPausedStory = voiceState.activeItemId == voiceItemId && voiceState.status == MuftiPlaybackStatus.PAUSED
            val isVoiceActive = isSpeakingStory || isPausedStory

            item(key = "story_hero_header") {
                TactileSurfaceCard(
                    containerColor = MintTintSurface,
                    borderColor = MintBorder,
                    cornerRadius = 22.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val eraText = selectedStory.localizedEra(language)
                        if (eraText.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(8.dp), color = PureWhite) {
                                Text(
                                    text = eraText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (selectedStory.primaryReference.isNotBlank()) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = selectedStory.primaryReference,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = selectedStory.localizedName(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark
                    )
                    Text(
                        text = selectedStory.localizedTitle(language),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = selectedStory.localizedSummary(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TactileActionPill(
                            text = when {
                                isSpeakingStory -> strings.voicePause
                                isPausedStory -> strings.voiceResume
                                else -> strings.storiesListenButton
                            },
                            icon = when {
                                isSpeakingStory -> Icons.Rounded.Pause
                                isPausedStory -> Icons.Rounded.PlayArrow
                                else -> Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            isActive = isVoiceActive,
                            accentColor = EmeraldPrimary,
                            onClick = { onListenStory(selectedStory) },
                            modifier = Modifier.weight(1f),
                            testTag = "story_listen_button"
                        )
                        TactileActionPill(
                            text = if (isRead) strings.storiesMarkedRead else strings.storiesMarkRead,
                            icon = if (isRead) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            isActive = isRead,
                            accentColor = EmeraldPrimary,
                            onClick = { onToggleStoryRead(selectedStory) },
                            modifier = Modifier.weight(1f),
                            testTag = "story_mark_read_button"
                        )
                    }
                }
            }

            itemsIndexed(
                items = selectedStory.chapters,
                key = { idx, c -> "chapter_${currentKey}_${idx}_${c.headingEn.take(20)}" }
            ) { _, chapter ->
                TactileSurfaceCard(
                    containerColor = SoftSurface,
                    borderColor = SubtleBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = chapter.localizedHeading(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark,
                            modifier = Modifier.weight(1f)
                        )
                        if (chapter.quranRef.isNotBlank()) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = chapter.quranRef,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = chapter.localizedStory(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            val lessons = selectedStory.localizedLessons(language)
            if (lessons.isNotEmpty()) {
                item(key = "story_lessons") {
                    TactileSurfaceCard(
                        containerColor = GoldSoft,
                        borderColor = GoldBorder
                    ) {
                        Text(
                            text = strings.aiKeyLessonsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        lessons.forEach { lesson ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = lesson,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            item(key = "story_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TactilePrimaryButton(
                        text = if (isGeneratingQuiz) strings.aiGeneratingKnowledge else strings.aiQuizMeProphet,
                        icon = Icons.Rounded.Quiz,
                        isLoading = isGeneratingQuiz,
                        enabled = !isGeneratingQuiz,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "ai_quiz_me_prophet_button",
                        onClick = { onQuizOnStory(selectedStory) }
                    )
                    TactileOutlinedButton(
                        text = if (isStorySaved) strings.savedInVault else strings.aiSaveStoryVault,
                        icon = if (isStorySaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        selected = isStorySaved,
                        borderColor = EmeraldPrimary,
                        contentColor = EmeraldPrimary,
                        onClick = { onBookmarkStory(selectedStory) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "ai_save_story_vault_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun StorySelectorChipCard(
    story: ProphetStory,
    isSelected: Boolean,
    isRead: Boolean,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MintTintSurface else PureWhite,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) EmeraldPrimary else SubtleBorder
        ),
        modifier = Modifier.widthIn(min = 140.dp, max = 210.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = story.localizedName(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) EmeraldDark else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isRead) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = story.localizedTitle(language),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
