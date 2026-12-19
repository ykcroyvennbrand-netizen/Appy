package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiMuftiContext
import com.example.data.model.BookmarkItem
import com.example.data.model.DailyHadith
import com.example.data.model.UiState
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeartRed
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VaultScreen(
    bookmarksState: UiState<List<BookmarkItem>>,
    dailyHadithsState: UiState<List<DailyHadith>>,
    language: AppLanguage,
    onUpdateNote: (String, String) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onAskAiMufti: (AiMuftiContext) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var editingBookmark by remember { mutableStateOf<BookmarkItem?>(null) }
    var noteDraft by remember { mutableStateOf("") }
    var pendingDeleteBookmark by remember { mutableStateOf<BookmarkItem?>(null) }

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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "vault_header") {
                Column {
                    Text(
                        text = strings.vaultTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = strings.vaultSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Daily Hadith & Ayah highlights from Firestore or 1,000-Hadith catalog
            val hadiths = (dailyHadithsState as? UiState.Success)?.data.orEmpty()
            val daily = hadiths.firstOrNull() ?: com.example.data.content.IslamicKnowledgeLibrary.getDailyReflection()
            item(key = "vault_daily_strip") {
                TactileSurfaceCard(
                    containerColor = MintTintSurface,
                    borderColor = MintBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.dailyHadithTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark
                        )
                        if (daily.referenceSource.isNotBlank()) {
                            Text(
                                text = daily.referenceSource,
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = daily.localizedText(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            item(key = "vault_search_and_filter") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.vaultSearchPlaceholder) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_search_input")
                    )

                    val filters = listOf(
                        "ALL" to strings.vaultAllFilter,
                        "HADITH" to strings.dailyHadithBadge,
                        "AYAH" to strings.dailyAyahBadge,
                        "DUA" to strings.duaBadge,
                        "STORY" to strings.aiModeStories,
                        "QUIZ" to if (language == AppLanguage.BANGLA) "কুইজ" else "Quiz"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filters) { (key, label) ->
                            FilterChip(
                                selected = selectedFilter == key,
                                onClick = { selectedFilter = key },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MintTintSurface,
                                    selectedLabelColor = EmeraldDark
                                )
                            )
                        }
                    }
                }
            }

            when (bookmarksState) {
                is UiState.Loading -> {
                    item(key = "vault_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                        }
                    }
                }
                is UiState.Error -> {
                    item(key = "vault_error") {
                        EmptyStateCard(
                            icon = Icons.Rounded.Bookmark,
                            title = strings.vaultTitle,
                            body = bookmarksState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val q = searchQuery.trim().lowercase()
                    val filtered = bookmarksState.data.filter { item ->
                        val matchesType = selectedFilter == "ALL" || item.sourceType == selectedFilter
                        val matchesQuery = q.isBlank() ||
                            item.localizedTitle(language).lowercase().contains(q) ||
                            item.localizedContent(language).lowercase().contains(q) ||
                            item.referenceSource.lowercase().contains(q) ||
                            item.note.lowercase().contains(q)
                        matchesType && matchesQuery
                    }

                    if (filtered.isEmpty()) {
                        item(key = "vault_empty") {
                            EmptyStateCard(
                                icon = Icons.Rounded.Bookmark,
                                title = strings.vaultEmptyTitle,
                                body = strings.vaultEmptyBody
                            )
                        }
                    } else {
                        itemsIndexed(filtered, key = { idx, item -> "${item.id.ifBlank { "bm" }}_$idx" }) { _, item ->
                            BookmarkCard(
                                item = item,
                                language = language,
                                onEditNote = {
                                    editingBookmark = item
                                    noteDraft = item.note
                                },
                                onDelete = { pendingDeleteBookmark = item },
                                onAskAiMufti = {
                                    onAskAiMufti(
                                        AiMuftiContext(
                                            questionText = item.localizedTitle(language),
                                            arabicText = item.arabicText,
                                            explanation = item.localizedContent(language),
                                            referenceSource = item.referenceSource
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    editingBookmark?.let { target ->
        AlertDialog(
            onDismissRequest = { editingBookmark = null },
            containerColor = PureWhite,
            title = { Text(strings.editNoteTitle) },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text(strings.addNoteLabel) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateNote(target.id, noteDraft)
                        editingBookmark = null
                    }
                ) {
                    Text(strings.saveButton, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingBookmark = null }) {
                    Text(strings.cancelButton)
                }
            }
        )
    }

    pendingDeleteBookmark?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteBookmark = null },
            containerColor = PureWhite,
            title = { Text(strings.confirmDeleteTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.confirmDeleteMessage, color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteBookmark(target.id)
                        pendingDeleteBookmark = null
                    }
                ) {
                    Text(strings.deleteButton, color = HeartRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteBookmark = null }) {
                    Text(strings.cancelButton)
                }
            }
        )
    }
}

@Composable
private fun BookmarkCard(
    item: BookmarkItem,
    language: AppLanguage,
    onEditNote: () -> Unit,
    onDelete: () -> Unit,
    onAskAiMufti: () -> Unit
) {
    val strings = LocalStrings.current
    TactileSurfaceCard(
        containerColor = SoftSurface,
        borderColor = SubtleBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = EmeraldSoft
            ) {
                Text(
                    text = when (item.sourceType) {
                        "HADITH" -> strings.dailyHadithBadge
                        "AYAH" -> strings.dailyAyahBadge
                        "DUA" -> strings.duaBadge
                        "STORY" -> strings.aiModeStories
                        "QUIZ" -> if (language == AppLanguage.BANGLA) "কুইজ" else "Quiz"
                        else -> item.sourceType
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDark,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            if (item.referenceSource.isNotBlank()) {
                Text(
                    text = item.referenceSource,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = GoldAccent
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = item.localizedTitle(language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        if (item.arabicText.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.arabicText,
                fontFamily = ArabicFontFamily,
                fontSize = 20.sp,
                lineHeight = 32.sp,
                color = TextPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = item.localizedContent(language),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        if (item.note.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, MintBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldDark,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TactileOutlinedButton(
                text = strings.addNoteLabel,
                icon = Icons.Rounded.EditNote,
                onClick = onEditNote,
                modifier = Modifier.weight(1f)
            )
            TactileOutlinedButton(
                text = strings.askAiMufti,
                icon = Icons.Rounded.AutoAwesome,
                borderColor = GoldAccent,
                contentColor = GoldAccent,
                onClick = onAskAiMufti,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = strings.deleteButton,
                    tint = HeartRed
                )
            }
        }
    }
}
