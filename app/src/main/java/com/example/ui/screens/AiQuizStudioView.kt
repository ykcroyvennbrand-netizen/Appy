package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AiQuizStudioView(
    isGenerating: Boolean,
    language: AppLanguage,
    onGenerateQuiz: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val topics = if (language == AppLanguage.BANGLA) {
        listOf(
            "নবীদের কাহিনী (কাসাসুল আম্বিয়া)" to "Stories of the Prophets (Qisas al-Anbiya)",
            "সহীহ হাদীস ও সুন্নাহ" to "Sahih Hadith & Sunnah",
            "কুরআন ও তাফসীর" to "Noble Quran & Tafsir",
            "রাসূলুল্লাহ ﷺ-এর সীরাত" to "Seerah of Prophet Muhammad (SAW)",
            "নামাজ, রোজা, জাকাত ও হজ" to "Fiqh & Pillars of Islam",
            "সাহাবাদের জীবনী" to "Companions of the Prophet (Sahaba)",
            "দোয়া ও জিকির" to "Daily Dua & Adhkar",
            "ইসলামিক আখলাক" to "Islamic Moral Character (Akhlaq)"
        )
    } else {
        listOf(
            "Stories of the Prophets" to "Stories of the Prophets (Qisas al-Anbiya)",
            "Sahih Hadith & Sunnah" to "Sahih Hadith & Sunnah",
            "Quran & Tafsir" to "Noble Quran & Tafsir",
            "Seerah of Prophet Muhammad ﷺ" to "Seerah of Prophet Muhammad (SAW)",
            "Salah & Daily Worship" to "Fiqh & Pillars of Islam",
            "Companions (Sahaba)" to "Companions of the Prophet (Sahaba)",
            "Dua & Adhkar" to "Daily Dua & Adhkar",
            "Character (Akhlaq)" to "Islamic Moral Character (Akhlaq)"
        )
    }

    var selectedTopic by rememberSaveable { mutableStateOf(topics.first().second) }
    var customTopic by rememberSaveable { mutableStateOf("") }
    var questionCount by rememberSaveable { mutableIntStateOf(10) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "ai_quiz_card") {
            TactileSurfaceCard(
                containerColor = SoftSurface,
                borderColor = MintBorder,
                cornerRadius = 22.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, tint = PureWhite)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = strings.aiModeQuiz,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = strings.aiMuftiSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.aiQuizTopicLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(topics) { (label, query) ->
                        FilterChip(
                            selected = selectedTopic == query && customTopic.isBlank(),
                            onClick = {
                                selectedTopic = query
                                customTopic = ""
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MintTintSurface,
                                selectedLabelColor = EmeraldDark
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = customTopic,
                    onValueChange = { customTopic = it },
                    placeholder = { Text(strings.aiCustomTopicPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_quiz_topic_input")
                )

                Spacer(Modifier.height(14.dp))
                Text(
                    text = strings.aiQuizCountLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 20).forEach { count ->
                        FilterChip(
                            selected = questionCount == count,
                            onClick = { questionCount = count },
                            label = { Text("$count") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldSoft,
                                selectedLabelColor = GoldAccent
                            ),
                            modifier = Modifier.testTag("ai_quiz_count_$count")
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                TactilePrimaryButton(
                    text = if (isGenerating) strings.aiGeneratingKnowledge else strings.aiStartQuizButton,
                    icon = Icons.Rounded.PlayArrow,
                    isLoading = isGenerating,
                    enabled = !isGenerating,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ai_start_quiz_button",
                    onClick = {
                        val finalTopic = customTopic.trim().ifBlank { selectedTopic }
                        onGenerateQuiz(finalTopic, questionCount)
                    }
                )
            }
        }
    }
}
