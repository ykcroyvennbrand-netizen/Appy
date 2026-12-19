package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ProphetStory
import com.example.data.model.ProphetStoryChapter
import com.example.localization.LocalStrings
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HeartRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.viewmodel.AdminViewModel

private class EditableChapterState(
    initialHeadingEn: String = "",
    initialHeadingBn: String = "",
    initialStoryEn: String = "",
    initialStoryBn: String = "",
    initialQuranRef: String = ""
) {
    var headingEn by mutableStateOf(initialHeadingEn)
    var headingBn by mutableStateOf(initialHeadingBn)
    var storyEn by mutableStateOf(initialStoryEn)
    var storyBn by mutableStateOf(initialStoryBn)
    var quranRef by mutableStateOf(initialQuranRef)
}

@Composable
fun ProphetStoryEditorDialog(
    initial: ProphetStory?,
    adminViewModel: AdminViewModel,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var prophetNameEn by remember { mutableStateOf(initial?.prophetNameEn.orEmpty()) }
    var prophetNameBn by remember { mutableStateOf(initial?.prophetNameBn.orEmpty()) }
    var titleEn by remember { mutableStateOf(initial?.titleEn.orEmpty()) }
    var titleBn by remember { mutableStateOf(initial?.titleBn.orEmpty()) }
    var summaryEn by remember { mutableStateOf(initial?.summaryEn.orEmpty()) }
    var summaryBn by remember { mutableStateOf(initial?.summaryBn.orEmpty()) }
    var primaryRef by remember { mutableStateOf(initial?.primaryReference.orEmpty()) }
    var lessonsEnText by remember { mutableStateOf(initial?.keyLessonsEn?.joinToString("\n").orEmpty()) }
    var lessonsBnText by remember { mutableStateOf(initial?.keyLessonsBn?.joinToString("\n").orEmpty()) }
    var orderIndex by remember { mutableStateOf((initial?.orderIndex ?: 0L).toString()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val chapterStates = remember {
        mutableStateListOf<EditableChapterState>().apply {
            val seed = initial?.chapters.orEmpty()
            if (seed.isEmpty()) {
                add(EditableChapterState())
            } else {
                seed.forEach { ch ->
                    add(
                        EditableChapterState(
                            initialHeadingEn = ch.headingEn,
                            initialHeadingBn = ch.headingBn,
                            initialStoryEn = ch.storyEn,
                            initialStoryBn = ch.storyBn,
                            initialQuranRef = ch.quranRef
                        )
                    )
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) strings.addProphetStory else strings.editProphetStory) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(prophetNameEn, { prophetNameEn = it }, label = { Text(strings.prophetNameEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(prophetNameBn, { prophetNameBn = it }, label = { Text(strings.prophetNameBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleEn, { titleEn = it }, label = { Text(strings.titleEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleBn, { titleBn = it }, label = { Text(strings.titleBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(summaryEn, { summaryEn = it }, label = { Text(strings.summaryEnLabel) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(summaryBn, { summaryBn = it }, label = { Text(strings.summaryBnLabel) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(primaryRef, { primaryRef = it }, label = { Text(strings.referenceSourceLabel) }, modifier = Modifier.fillMaxWidth())

                Spacer(Modifier.height(4.dp))
                chapterStates.forEachIndexed { idx, ch ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftSurface,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Chapter ${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDark
                                )
                                if (chapterStates.size > 1) {
                                    IconButton(onClick = { chapterStates.removeAt(idx) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteButton, tint = HeartRed)
                                    }
                                }
                            }
                            OutlinedTextField(ch.headingEn, { ch.headingEn = it }, label = { Text(strings.chapterHeadingEnLabel) }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(ch.headingBn, { ch.headingBn = it }, label = { Text(strings.chapterHeadingBnLabel) }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(ch.storyEn, { ch.storyEn = it }, label = { Text(strings.chapterStoryEnLabel) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(ch.storyBn, { ch.storyBn = it }, label = { Text(strings.chapterStoryBnLabel) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(ch.quranRef, { ch.quranRef = it }, label = { Text(strings.referenceSourceLabel) }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                TactileOutlinedButton(
                    text = strings.addChapterButton,
                    icon = Icons.Rounded.Add,
                    onClick = { chapterStates.add(EditableChapterState()) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(lessonsEnText, { lessonsEnText = it }, label = { Text(strings.keyLessonsEnLabel) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(lessonsBnText, { lessonsBnText = it }, label = { Text(strings.keyLessonsBnLabel) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(orderIndex, { orderIndex = it }, label = { Text(strings.orderIndexLabel) }, modifier = Modifier.fillMaxWidth())

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.activeLabel)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                validationError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = HeartRed)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (prophetNameEn.isBlank() && prophetNameBn.isBlank()) {
                        validationError = strings.validationRequiredField
                        return@TextButton
                    }
                    validationError = null
                    val builtChapters = chapterStates.mapNotNull { ch ->
                        if (ch.headingEn.isBlank() && ch.headingBn.isBlank() && ch.storyEn.isBlank() && ch.storyBn.isBlank()) {
                            null
                        } else {
                            ProphetStoryChapter(
                                headingEn = ch.headingEn.trim(),
                                headingBn = ch.headingBn.trim(),
                                storyEn = ch.storyEn.trim(),
                                storyBn = ch.storyBn.trim(),
                                quranRef = ch.quranRef.trim()
                            )
                        }
                    }
                    val lessonsEn = lessonsEnText.lines().map { it.trim() }.filter { it.isNotBlank() }
                    val lessonsBn = lessonsBnText.lines().map { it.trim() }.filter { it.isNotBlank() }
                    adminViewModel.saveProphetStory(
                        ProphetStory(
                            id = initial?.id.orEmpty(),
                            prophetNameEn = prophetNameEn.trim(),
                            prophetNameBn = prophetNameBn.trim(),
                            titleEn = titleEn.trim(),
                            titleBn = titleBn.trim(),
                            summaryEn = summaryEn.trim(),
                            summaryBn = summaryBn.trim(),
                            chapters = builtChapters,
                            keyLessonsEn = lessonsEn,
                            keyLessonsBn = lessonsBn,
                            primaryReference = primaryRef.trim(),
                            orderIndex = orderIndex.toLongOrNull() ?: 0L,
                            active = active
                        ),
                        onDone = onDismiss
                    )
                }
            ) {
                Text(strings.saveButton, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelButton) } }
    )
}
