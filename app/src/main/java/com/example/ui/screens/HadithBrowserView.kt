package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.TopicCount
import com.example.data.model.AiMuftiContext
import com.example.data.model.DailyHadith
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TactileActionPill
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldAccent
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
fun HadithBrowserView(
    visibleHadiths: List<DailyHadith>,
    totalCatalogCount: Int,
    totalFilteredCount: Int,
    hasMoreHadiths: Boolean,
    topicsWithCounts: List<TopicCount>,
    activeTopic: String,
    searchQuery: String,
    isLoadingLive: Boolean,
    isLiveAiAvailable: Boolean,
    savedIds: Set<String>,
    voiceState: MuftiVoiceState,
    language: AppLanguage,
    onSelectTopic: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    onLoadNextPage: () -> Unit,
    onFetchLiveHadiths: (String, Boolean) -> Unit,
    onBookmark: (DailyHadith) -> Unit,
    onListenHadith: (DailyHadith) -> Unit,
    onAskMufti: (AiMuftiContext) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val listState = rememberLazyListState()

    val shouldAutoLoadMore by remember(hasMoreHadiths, visibleHadiths.size) {
        derivedStateOf {
            if (!hasMoreHadiths || visibleHadiths.isEmpty()) return@derivedStateOf false
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            totalItems > 0 && lastVisible >= totalItems - 4
        }
    }

    LaunchedEffect(shouldAutoLoadMore) {
        if (shouldAutoLoadMore) {
            onLoadNextPage()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("hadith_browser_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "hadith_search_header") {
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
                        text = strings.aiHadithTopicLabel,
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
                            text = String.format(strings.hadithCountBadge, totalCatalogCount),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.hadithSearchPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                        .testTag("hadith_search_input")
                )

                Spacer(Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("hadith_topic_chips")
                ) {
                    item(key = "topic_all") {
                        FilterChip(
                            selected = activeTopic.equals("ALL", ignoreCase = true),
                            onClick = { onSelectTopic("ALL") },
                            label = {
                                Text(
                                    text = "${strings.allHadithsTopicLabel} ($totalCatalogCount)",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MintTintSurface,
                                selectedLabelColor = EmeraldDark
                            )
                        )
                    }
                    items(topicsWithCounts, key = { it.topic }) { item ->
                        FilterChip(
                            selected = activeTopic.equals(item.topic, ignoreCase = true),
                            onClick = { onSelectTopic(item.topic) },
                            label = { Text("${item.topic} (${item.count})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MintTintSurface,
                                selectedLabelColor = EmeraldDark
                            )
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format(strings.hadithShowingCount, visibleHadiths.size, totalFilteredCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        modifier = Modifier.testTag("hadith_match_counter")
                    )
                    if (isLiveAiAvailable && !isLoadingLive) {
                        TactileActionPill(
                            text = strings.hadithFetchLiveAi,
                            icon = Icons.Rounded.AutoAwesome,
                            accentColor = GoldAccent,
                            activeContainerColor = GoldSoft,
                            onClick = { onFetchLiveHadiths(activeTopic.ifBlank { "ALL" }, true) },
                            testTag = "hadith_fetch_live_button"
                        )
                    }
                }
            }
        }

        if (isLoadingLive && visibleHadiths.isEmpty()) {
            item(key = "hadith_loading") {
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
        } else if (visibleHadiths.isEmpty()) {
            item(key = "hadith_empty_filter") {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = strings.hadithNoResultsTitle,
                    body = strings.hadithNoResultsBody,
                    actionLabel = strings.hadithClearFilters,
                    onAction = onClearFilters
                )
            }
        } else {
            itemsIndexed(
                items = visibleHadiths,
                key = { idx, h -> "${h.id.ifBlank { "h" }}_$idx" }
            ) { _, hadith ->
                HadithCatalogCard(
                    hadith = hadith,
                    isSaved = savedIds.contains(hadith.id),
                    voiceState = voiceState,
                    language = language,
                    onBookmark = { onBookmark(hadith) },
                    onListen = { onListenHadith(hadith) },
                    onAskMufti = {
                        onAskMufti(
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

            if (hasMoreHadiths) {
                item(key = "hadith_load_more_page") {
                    val remaining = (totalFilteredCount - visibleHadiths.size).coerceAtLeast(0)
                    val nextBatch = remaining.coerceAtMost(25)
                    TactileOutlinedButton(
                        text = String.format(strings.hadithShowMore, nextBatch),
                        icon = Icons.Rounded.Refresh,
                        borderColor = EmeraldPrimary,
                        contentColor = EmeraldDark,
                        onClick = onLoadNextPage,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "hadith_show_more_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun HadithCatalogCard(
    hadith: DailyHadith,
    isSaved: Boolean,
    voiceState: MuftiVoiceState,
    language: AppLanguage,
    onBookmark: () -> Unit,
    onListen: () -> Unit,
    onAskMufti: () -> Unit
) {
    val strings = LocalStrings.current
    val voiceItemId = "hadith_${hadith.id}"
    val isThisPlaying = voiceState.activeItemId == voiceItemId && voiceState.status == MuftiPlaybackStatus.SPEAKING
    val isThisPaused = voiceState.activeItemId == voiceItemId && voiceState.status == MuftiPlaybackStatus.PAUSED
    val isThisActive = isThisPlaying || isThisPaused

    TactileSurfaceCard(
        containerColor = SoftSurface,
        borderColor = if (isThisActive) EmeraldPrimary else MintBorder,
        cornerRadius = 20.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = EmeraldSoft) {
                    Text(
                        text = hadith.topic.ifBlank {
                            when (hadith.type) {
                                "AYAH" -> strings.dailyAyahBadge
                                "DUA" -> strings.duaBadge
                                else -> strings.dailyHadithBadge
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (hadith.referenceSource.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = hadith.referenceSource,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val narrator = hadith.localizedNarrator(language)
        if (narrator.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${strings.hadithNarratorLabel}: $narrator",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = EmeraldDark
            )
        }

        if (hadith.arabicText.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = hadith.arabicText,
                fontFamily = ArabicFontFamily,
                fontSize = 20.sp,
                lineHeight = 33.sp,
                color = TextPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = hadith.localizedText(language),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )

        val explanation = hadith.localizedExplanation(language)
        if (explanation.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TactileActionPill(
                text = when {
                    isThisPlaying -> strings.voicePause
                    isThisPaused -> strings.voiceResume
                    else -> strings.voiceListen
                },
                icon = when {
                    isThisPlaying -> Icons.Rounded.Pause
                    isThisPaused -> Icons.Rounded.PlayArrow
                    else -> Icons.AutoMirrored.Rounded.VolumeUp
                },
                isActive = isThisActive,
                accentColor = EmeraldPrimary,
                onClick = onListen,
                modifier = Modifier.weight(1f),
                testTag = "hadith_listen_${hadith.id}"
            )
            TactileActionPill(
                text = if (isSaved) strings.savedInVault else strings.saveToVault,
                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                isActive = isSaved,
                accentColor = EmeraldPrimary,
                onClick = onBookmark,
                modifier = Modifier.weight(1f)
            )
            TactileActionPill(
                text = strings.askAiMufti,
                icon = Icons.Rounded.AutoAwesome,
                isActive = true,
                accentColor = GoldAccent,
                activeContainerColor = GoldSoft,
                onClick = onAskMufti,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
