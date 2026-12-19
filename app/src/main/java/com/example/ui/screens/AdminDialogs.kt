package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AdminPermission
import com.example.data.model.DailyHadith
import com.example.data.model.Lesson
import com.example.data.model.NoticeItem
import com.example.data.model.QuestionType
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HeartRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AdminViewModel

@Composable
fun CategoryEditorDialog(
    initial: QuizCategory?,
    adminViewModel: AdminViewModel,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var titleEn by remember { mutableStateOf(initial?.titleEn.orEmpty()) }
    var titleBn by remember { mutableStateOf(initial?.titleBn.orEmpty()) }
    var descEn by remember { mutableStateOf(initial?.descriptionEn.orEmpty()) }
    var descBn by remember { mutableStateOf(initial?.descriptionBn.orEmpty()) }
    var iconName by remember { mutableStateOf(initial?.iconName ?: "menu_book") }
    var iconUrl by remember { mutableStateOf(initial?.iconUrl.orEmpty()) }
    var orderIndex by remember { mutableStateOf((initial?.orderIndex ?: 0L).toString()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && adminViewModel.isImageHostingConfigured()) {
            adminViewModel.uploadCategoryIcon(context, uri) { url -> iconUrl = url }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) strings.addCategory else strings.editCategory) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(titleEn, { titleEn = it }, label = { Text(strings.titleEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleBn, { titleBn = it }, label = { Text(strings.titleBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(descEn, { descEn = it }, label = { Text(strings.descEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(descBn, { descBn = it }, label = { Text(strings.descBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(iconName, { iconName = it }, label = { Text("Icon Key (quran/hadith/seerah/prophets/fiqh/dua/akhlaq)") }, modifier = Modifier.fillMaxWidth())
                if (iconUrl.startsWith("https://")) {
                    AsyncImage(
                        model = iconUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
                if (adminViewModel.isImageHostingConfigured()) {
                    TactileOutlinedButton(
                        text = strings.uploadPhotoButton,
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(iconUrl, { iconUrl = it }, label = { Text(strings.pasteImageUrlHint) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(orderIndex, { orderIndex = it }, label = { Text(strings.orderIndexLabel) }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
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
                    if (titleEn.isBlank() && titleBn.isBlank()) {
                        validationError = strings.validationRequiredField
                        return@TextButton
                    }
                    validationError = null
                    adminViewModel.saveCategory(
                        QuizCategory(
                            id = initial?.id.orEmpty(),
                            titleEn = titleEn,
                            titleBn = titleBn,
                            descriptionEn = descEn,
                            descriptionBn = descBn,
                            iconName = iconName,
                            iconUrl = iconUrl,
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
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonEditorDialog(
    initial: Lesson?,
    categories: List<QuizCategory>,
    language: AppLanguage,
    adminViewModel: AdminViewModel,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var categoryId by remember { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id.orEmpty()) }
    var catExpanded by remember { mutableStateOf(false) }
    var titleEn by remember { mutableStateOf(initial?.titleEn.orEmpty()) }
    var titleBn by remember { mutableStateOf(initial?.titleBn.orEmpty()) }
    var descEn by remember { mutableStateOf(initial?.descriptionEn.orEmpty()) }
    var descBn by remember { mutableStateOf(initial?.descriptionBn.orEmpty()) }
    var levelNum by remember { mutableStateOf((initial?.levelNumber ?: 1L).toString()) }
    var xpReward by remember { mutableStateOf((initial?.xpReward ?: 20L).toString()) }
    var orderIndex by remember { mutableStateOf((initial?.orderIndex ?: 0L).toString()) }
    var published by remember { mutableStateOf(initial?.published ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val selectedCatName = categories.firstOrNull { it.id == categoryId }?.localizedTitle(language) ?: ""

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) strings.addLesson else strings.editLesson) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = it }) {
                    OutlinedTextField(
                        value = selectedCatName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.selectCategoryLabel) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.localizedTitle(language)) },
                                onClick = {
                                    categoryId = cat.id
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(titleEn, { titleEn = it }, label = { Text(strings.titleEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleBn, { titleBn = it }, label = { Text(strings.titleBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(descEn, { descEn = it }, label = { Text(strings.descEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(descBn, { descBn = it }, label = { Text(strings.descBnLabel) }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(levelNum, { levelNum = it }, label = { Text(strings.levelNumberLabel) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(xpReward, { xpReward = it }, label = { Text(strings.xpRewardLabel) }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(orderIndex, { orderIndex = it }, label = { Text(strings.orderIndexLabel) }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.publishedLabel)
                    Switch(checked = published, onCheckedChange = { published = it })
                }
                validationError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = HeartRed)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (categoryId.isBlank() || (titleEn.isBlank() && titleBn.isBlank())) {
                        validationError = strings.validationRequiredField
                        return@TextButton
                    }
                    validationError = null
                    adminViewModel.saveLesson(
                        Lesson(
                            id = initial?.id.orEmpty(),
                            categoryId = categoryId,
                            titleEn = titleEn,
                            titleBn = titleBn,
                            descriptionEn = descEn,
                            descriptionBn = descBn,
                            levelNumber = levelNum.toLongOrNull() ?: 1L,
                            xpReward = xpReward.toLongOrNull() ?: 20L,
                            orderIndex = orderIndex.toLongOrNull() ?: 0L,
                            published = published
                        ),
                        onDone = onDismiss
                    )
                }
            ) {
                Text(strings.saveButton, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionEditorDialog(
    initial: QuizQuestion?,
    lessons: List<Lesson>,
    language: AppLanguage,
    adminViewModel: AdminViewModel,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var lessonId by remember { mutableStateOf(initial?.lessonId ?: lessons.firstOrNull()?.id.orEmpty()) }
    var lessonExpanded by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf(initial?.resolvedType ?: QuestionType.MULTIPLE_CHOICE) }
    var questionEn by remember { mutableStateOf(initial?.questionEn.orEmpty()) }
    var questionBn by remember { mutableStateOf(initial?.questionBn.orEmpty()) }
    var arabicText by remember { mutableStateOf(initial?.arabicText.orEmpty()) }
    var optionsEnCsv by remember { mutableStateOf(initial?.optionsEn?.joinToString(", ").orEmpty()) }
    var optionsBnCsv by remember { mutableStateOf(initial?.optionsBn?.joinToString(", ").orEmpty()) }
    var correctIndex by remember { mutableStateOf((initial?.correctIndex ?: 0L).toString()) }
    var correctAnswerEn by remember { mutableStateOf(initial?.correctAnswerEn.orEmpty()) }
    var correctAnswerBn by remember { mutableStateOf(initial?.correctAnswerBn.orEmpty()) }
    var explanationEn by remember { mutableStateOf(initial?.explanationEn.orEmpty()) }
    var explanationBn by remember { mutableStateOf(initial?.explanationBn.orEmpty()) }
    var refSource by remember { mutableStateOf(initial?.referenceSource.orEmpty()) }
    var refTextEn by remember { mutableStateOf(initial?.referenceTextEn.orEmpty()) }
    var refTextBn by remember { mutableStateOf(initial?.referenceTextBn.orEmpty()) }
    var orderIndex by remember { mutableStateOf((initial?.orderIndex ?: 0L).toString()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val selectedLesson = lessons.firstOrNull { it.id == lessonId }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) strings.addQuestion else strings.editQuestion) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExposedDropdownMenuBox(expanded = lessonExpanded, onExpandedChange = { lessonExpanded = it }) {
                    OutlinedTextField(
                        value = selectedLesson?.localizedTitle(language).orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.selectLessonLabel) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = lessonExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = lessonExpanded, onDismissRequest = { lessonExpanded = false }) {
                        lessons.forEach { l ->
                            DropdownMenuItem(
                                text = { Text(l.localizedTitle(language)) },
                                onClick = {
                                    lessonId = l.id
                                    lessonExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(strings.questionTypeLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuestionType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = {
                                Text(
                                    when (t) {
                                        QuestionType.MULTIPLE_CHOICE -> "MCQ"
                                        QuestionType.TRUE_FALSE -> "T/F"
                                        QuestionType.FILL_BLANK -> "Blank"
                                    }
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(questionEn, { questionEn = it }, label = { Text(strings.questionEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(questionBn, { questionBn = it }, label = { Text(strings.questionBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(arabicText, { arabicText = it }, label = { Text(strings.arabicTextLabel) }, modifier = Modifier.fillMaxWidth())

                if (type == QuestionType.MULTIPLE_CHOICE) {
                    OutlinedTextField(optionsEnCsv, { optionsEnCsv = it }, label = { Text(strings.optionsEnLabel) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(optionsBnCsv, { optionsBnCsv = it }, label = { Text(strings.optionsBnLabel) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(correctIndex, { correctIndex = it }, label = { Text(strings.correctIndexLabel) }, modifier = Modifier.fillMaxWidth())
                } else if (type == QuestionType.TRUE_FALSE) {
                    OutlinedTextField(correctIndex, { correctIndex = it }, label = { Text("0 = True, 1 = False") }, modifier = Modifier.fillMaxWidth())
                } else {
                    OutlinedTextField(correctAnswerEn, { correctAnswerEn = it }, label = { Text(strings.correctAnswerEnLabel) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(correctAnswerBn, { correctAnswerBn = it }, label = { Text(strings.correctAnswerBnLabel) }, modifier = Modifier.fillMaxWidth())
                }

                OutlinedTextField(explanationEn, { explanationEn = it }, label = { Text(strings.explanationEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(explanationBn, { explanationBn = it }, label = { Text(strings.explanationBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(refSource, { refSource = it }, label = { Text(strings.referenceSourceLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(refTextEn, { refTextEn = it }, label = { Text(strings.referenceTextEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(refTextBn, { refTextBn = it }, label = { Text(strings.referenceTextBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(orderIndex, { orderIndex = it }, label = { Text(strings.orderIndexLabel) }, modifier = Modifier.fillMaxWidth())
                validationError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = HeartRed)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (lessonId.isBlank() || (questionEn.isBlank() && questionBn.isBlank())) {
                        validationError = strings.validationRequiredField
                        return@TextButton
                    }
                    validationError = null
                    val optEn = optionsEnCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    val optBn = optionsBnCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    adminViewModel.saveQuestion(
                        QuizQuestion(
                            id = initial?.id.orEmpty(),
                            lessonId = lessonId,
                            categoryId = selectedLesson?.categoryId.orEmpty(),
                            type = type.key,
                            questionEn = questionEn,
                            questionBn = questionBn,
                            arabicText = arabicText,
                            optionsEn = optEn,
                            optionsBn = optBn,
                            correctIndex = correctIndex.toLongOrNull() ?: 0L,
                            correctAnswerEn = correctAnswerEn,
                            correctAnswerBn = correctAnswerBn,
                            explanationEn = explanationEn,
                            explanationBn = explanationBn,
                            referenceSource = refSource,
                            referenceTextEn = refTextEn,
                            referenceTextBn = refTextBn,
                            orderIndex = orderIndex.toLongOrNull() ?: 0L
                        ),
                        onDone = onDismiss
                    )
                }
            ) {
                Text(strings.saveButton, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        }
    )
}

@Composable
fun DailyHadithEditorDialog(
    initial: DailyHadith?,
    adminViewModel: AdminViewModel,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var type by remember { mutableStateOf(initial?.type ?: "HADITH") }
    var topic by remember { mutableStateOf(initial?.topic.orEmpty()) }
    var arabicText by remember { mutableStateOf(initial?.arabicText.orEmpty()) }
    var textEn by remember { mutableStateOf(initial?.textEn.orEmpty()) }
    var textBn by remember { mutableStateOf(initial?.textBn.orEmpty()) }
    var explanationEn by remember { mutableStateOf(initial?.explanationEn.orEmpty()) }
    var explanationBn by remember { mutableStateOf(initial?.explanationBn.orEmpty()) }
    var refSource by remember { mutableStateOf(initial?.referenceSource.orEmpty()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }
    val topicPresets = listOf(
        "Iman & Faith",
        "Salah & Prayer",
        "Good Character & Akhlaq",
        "Respecting Parents & Family",
        "Charity & Zakat",
        "Dua & Dhikr",
        "Patience & Gratitude",
        "Virtues of Seeking Knowledge"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) strings.addDailyHadith else strings.editDailyHadith) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "HADITH", onClick = { type = "HADITH" }, label = { Text("Hadith") })
                    FilterChip(selected = type == "AYAH", onClick = { type = "AYAH" }, label = { Text("Ayah") })
                    FilterChip(selected = type == "DUA", onClick = { type = "DUA" }, label = { Text("Dua") })
                }
                topicPresets.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { preset ->
                            FilterChip(
                                selected = topic.equals(preset, ignoreCase = true),
                                onClick = { topic = preset },
                                label = { Text(preset, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                OutlinedTextField(topic, { topic = it }, label = { Text(strings.hadithTopicLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(arabicText, { arabicText = it }, label = { Text(strings.arabicTextLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(textEn, { textEn = it }, label = { Text(strings.questionEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(textBn, { textBn = it }, label = { Text(strings.questionBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(explanationEn, { explanationEn = it }, label = { Text(strings.explanationEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(explanationBn, { explanationBn = it }, label = { Text(strings.explanationBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(refSource, { refSource = it }, label = { Text(strings.referenceSourceLabel) }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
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
                    if (textEn.isBlank() && textBn.isBlank()) {
                        validationError = strings.validationRequiredField
                        return@TextButton
                    }
                    validationError = null
                    adminViewModel.saveDailyHadith(
                        DailyHadith(
                            id = initial?.id.orEmpty(),
                            type = type,
                            topic = topic.trim(),
                            arabicText = arabicText,
                            textEn = textEn,
                            textBn = textBn,
                            explanationEn = explanationEn,
                            explanationBn = explanationBn,
                            referenceSource = refSource,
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

@Composable
fun NoticeEditorDialog(
    initial: NoticeItem?,
    adminViewModel: AdminViewModel,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var type by remember { mutableStateOf(initial?.type ?: "NOTICE") }
    var titleEn by remember { mutableStateOf(initial?.titleEn.orEmpty()) }
    var titleBn by remember { mutableStateOf(initial?.titleBn.orEmpty()) }
    var bodyEn by remember { mutableStateOf(initial?.bodyEn.orEmpty()) }
    var bodyBn by remember { mutableStateOf(initial?.bodyBn.orEmpty()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(strings.createNotice) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NOTICE", "CHALLENGE", "ANNOUNCEMENT").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(titleEn, { titleEn = it }, label = { Text(strings.titleEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleBn, { titleBn = it }, label = { Text(strings.titleBnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bodyEn, { bodyEn = it }, label = { Text(strings.descEnLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bodyBn, { bodyBn = it }, label = { Text(strings.descBnLabel) }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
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
                    if (titleEn.isBlank() && titleBn.isBlank()) {
                        validationError = strings.validationRequiredField
                        return@TextButton
                    }
                    validationError = null
                    adminViewModel.saveNotice(
                        NoticeItem(
                            id = initial?.id.orEmpty(),
                            titleEn = titleEn,
                            titleBn = titleBn,
                            bodyEn = bodyEn,
                            bodyBn = bodyBn,
                            type = type,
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

@Composable
fun ManageAdminPermissionsDialog(
    targetUser: UserProfile,
    adminViewModel: AdminViewModel,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var grantAdmin by remember { mutableStateOf(targetUser.resolvedRole == UserRole.ADMIN) }
    var selectedPerms by remember { mutableStateOf(targetUser.permissions.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("${strings.manageAdmins}: ${targetUser.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(targetUser.email.ifBlank { targetUser.uid }, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.adminBadge, fontWeight = FontWeight.Bold)
                    Switch(checked = grantAdmin, onCheckedChange = { grantAdmin = it })
                }
                if (grantAdmin) {
                    Text(strings.permissionsLabel, style = MaterialTheme.typography.labelMedium)
                    AdminPermission.ALL.forEach { perm ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = selectedPerms.contains(perm),
                                onCheckedChange = { checked ->
                                    selectedPerms = if (checked) selectedPerms + perm else selectedPerms - perm
                                }
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(perm, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    adminViewModel.updateAdminRole(
                        targetUid = targetUser.uid,
                        grantAdmin = grantAdmin,
                        permissions = selectedPerms.toList(),
                        onDone = onDismiss
                    )
                }
            ) {
                Text(strings.promoteToAdmin, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelButton) } }
    )
}

@Composable
fun AiAdminContentGeneratorDialog(
    canManageQuizContent: Boolean,
    canManageHadiths: Boolean,
    canManageStories: Boolean,
    isBusy: Boolean,
    onPublishLessonQuiz: (topicEn: String, titleBn: String, iconKey: String, count: Int) -> Unit,
    onPublishHadiths: (topicEn: String, count: Int) -> Unit,
    onPublishStory: (prophetName: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val presets = listOf(
        Triple("Stories of the Prophets (Nabi)", "নবীদের কাহিনী", "prophets"),
        Triple("Sahih Hadith & Sunnah", "সহীহ হাদীস ও সুন্নাহ", "hadith"),
        Triple("Quran & Tafsir", "কুরআন ও তাফসীর", "quran"),
        Triple("Seerah of Prophet Muhammad ﷺ", "রাসূলুল্লাহ ﷺ-এর সীরাত", "seerah"),
        Triple("Fiqh & Daily Worship", "ফিকহ ও ইবাদত", "fiqh"),
        Triple("Companions (Sahaba)", "সাহাবায়ে কেরাম", "history"),
        Triple("Dua & Adhkar", "দোয়া ও জিকির", "dua"),
        Triple("Moral Character (Akhlaq)", "ইসলামিক আখলাক", "akhlaq")
    )

    var topicEn by remember { mutableStateOf(presets.first().first) }
    var titleBn by remember { mutableStateOf(presets.first().second) }
    var iconKey by remember { mutableStateOf(presets.first().third) }
    var countText by remember { mutableStateOf("6") }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = PureWhite,
        title = { Text(strings.aiAdminGenerateTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                presets.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { (en, bn, icon) ->
                            FilterChip(
                                selected = topicEn == en,
                                onClick = {
                                    topicEn = en
                                    titleBn = bn
                                    iconKey = icon
                                },
                                label = { Text(en, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = topicEn,
                    onValueChange = { topicEn = it },
                    label = { Text(strings.titleEnLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    label = { Text(strings.titleBnLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = countText,
                    onValueChange = { countText = it },
                    label = { Text(strings.aiQuizCountLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isBusy) {
                    Text(
                        text = strings.aiGeneratingKnowledge,
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldPrimary
                    )
                }
            }
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                if (canManageHadiths) {
                    TextButton(
                        enabled = !isBusy && topicEn.isNotBlank(),
                        onClick = {
                            onPublishHadiths(topicEn, countText.toIntOrNull() ?: 6)
                        }
                    ) {
                        Text(strings.aiAdminGenerateHadiths, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                if (canManageStories) {
                    TextButton(
                        enabled = !isBusy && topicEn.isNotBlank(),
                        onClick = {
                            onPublishStory(topicEn)
                        }
                    ) {
                        Text(strings.aiAdminGenerateStory, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                if (canManageQuizContent) {
                    TextButton(
                        enabled = !isBusy && topicEn.isNotBlank(),
                        onClick = {
                            onPublishLessonQuiz(topicEn, titleBn, iconKey, countText.toIntOrNull() ?: 6)
                        }
                    ) {
                        Text(strings.aiAdminGenerateLessonQuiz, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isBusy, onClick = onDismiss) {
                Text(strings.cancelButton)
            }
        }
    )
}

