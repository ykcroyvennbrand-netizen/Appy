package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.data.firebase.AuthManager
import com.example.data.firebase.GoogleSignInResult
import com.example.data.firebase.UserRepository
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.components.UserAvatarPlaceholder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.HeartRed
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    currentUserId: String,
    userProfile: UserProfile?,
    currentLanguage: AppLanguage,
    isUploadingPhoto: Boolean,
    isImageHostingConfigured: Boolean,
    authManager: AuthManager,
    userRepository: UserRepository,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateName: (String) -> Unit,
    onUploadPhoto: (Uri) -> Unit,
    onSetDirectPhotoUrl: (String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showEditNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(userProfile?.name) { mutableStateOf(userProfile?.name.orEmpty()) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var showPhotoPreviewDialog by remember { mutableStateOf(false) }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var directPhotoUrlDraft by remember { mutableStateOf("") }
    var photoUrlError by remember { mutableStateOf<String?>(null) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var uidCopied by remember { mutableStateOf(false) }

    var showLinkEmailDialog by remember { mutableStateOf(false) }
    var linkName by remember { mutableStateOf("") }
    var linkEmail by remember { mutableStateOf("") }
    var linkPassword by remember { mutableStateOf("") }
    var linkError by remember { mutableStateOf<String?>(null) }
    var isLinking by remember { mutableStateOf(false) }

    LaunchedEffect(uidCopied) {
        if (uidCopied) {
            delay(2000)
            uidCopied = false
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri
            showPhotoPreviewDialog = true
        }
    }

    val role = userProfile?.resolvedRole ?: UserRole.USER
    val roleLabel = when (role) {
        UserRole.GUEST -> strings.guestBadge
        UserRole.USER -> strings.registeredBadge
        UserRole.ADMIN -> strings.adminBadge
        UserRole.SUPER_ADMIN -> strings.superAdminBadge
    }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "profile_header_card") {
                TactileSurfaceCard(
                    containerColor = SoftSurface,
                    borderColor = SubtleBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val launchPhotoPicker = {
                            photoUrlError = null
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        Box(
                            contentAlignment = Alignment.BottomEnd,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = launchPhotoPicker)
                                .testTag("profile_change_photo_button")
                        ) {
                            val photo = userProfile?.photoURL.orEmpty()
                            if (photo.startsWith("https://")) {
                                AsyncImage(
                                    model = photo,
                                    contentDescription = userProfile?.name ?: strings.changePhoto,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(74.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, EmeraldPrimary, CircleShape)
                                )
                            } else {
                                UserAvatarPlaceholder(
                                    name = userProfile?.name.orEmpty(),
                                    modifier = Modifier.size(74.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = EmeraldPrimary,
                                border = BorderStroke(2.dp, PureWhite),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isUploadingPhoto) {
                                        CircularProgressIndicator(
                                            color = PureWhite,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.AddAPhoto,
                                            contentDescription = strings.changePhoto,
                                            tint = PureWhite,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = userProfile?.name?.ifBlank { "Learner" } ?: strings.loadingLabel,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                IconButton(
                                    onClick = {
                                        nameDraft = userProfile?.name.orEmpty()
                                        showEditNameDialog = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            val emailText = userProfile?.email.orEmpty()
                            if (emailText.isNotBlank()) {
                                Text(
                                    text = emailText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (userProfile?.isAdminAccess == true) GoldSoft else MintTintSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (userProfile?.isAdminAccess == true) GoldBorder else MintBorder
                                )
                            ) {
                                Text(
                                    text = roleLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (userProfile?.isAdminAccess == true) GoldAccent else EmeraldDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            val displayUid = userProfile?.uid?.ifBlank { currentUserId } ?: currentUserId
                            if (displayUid.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (uidCopied) strings.uidCopiedMessage else "${strings.firebaseUidLabel}: $displayUid",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (uidCopied) EmeraldPrimary else TextSecondary,
                                        fontWeight = if (uidCopied) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .testTag("profile_uid_text")
                                    )
                                    IconButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            clipboard?.setPrimaryClip(ClipData.newPlainText("Firebase UID", displayUid))
                                            uidCopied = true
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (uidCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                            contentDescription = strings.firebaseUidLabel,
                                            tint = if (uidCopied) EmeraldPrimary else TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileStatBox(
                            label = strings.totalXpLabel,
                            value = "${userProfile?.xp ?: 0}",
                            icon = Icons.Rounded.Star,
                            tint = EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatBox(
                            label = strings.currentStreakLabel,
                            value = "${userProfile?.streakCount ?: 0}${strings.daysUnit}",
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = GoldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatBox(
                            label = strings.lessonsCompletedLabel,
                            value = "${userProfile?.completedLessons?.size ?: 0}",
                            icon = Icons.Rounded.CheckCircle,
                            tint = EmeraldDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Guest upgrade card
            if (role == UserRole.GUEST) {
                item(key = "guest_upgrade_card") {
                    TactileSurfaceCard(
                        containerColor = GoldSoft,
                        borderColor = GoldBorder
                    ) {
                        Text(
                            text = strings.upgradeGuestTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.upgradeGuestBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        linkError?.let { err ->
                            Spacer(Modifier.height(8.dp))
                            Text(err, style = MaterialTheme.typography.bodySmall, color = HeartRed)
                        }
                        Spacer(Modifier.height(12.dp))
                        TactilePrimaryButton(
                            text = strings.linkGoogleAccount,
                            icon = Icons.Rounded.AccountCircle,
                            isLoading = isLinking,
                            enabled = !isLinking,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "link_google_button",
                            onClick = {
                                isLinking = true
                                linkError = null
                                scope.launch {
                                    try {
                                        when (val res = authManager.signInWithGoogleInteractive(context)) {
                                            is GoogleSignInResult.Success -> {
                                                runCatching {
                                                    userRepository.ensureUserProfile(res.user, currentLanguage.code)
                                                }
                                            }
                                            is GoogleSignInResult.Error -> linkError = res.message
                                            GoogleSignInResult.Cancelled -> Unit
                                        }
                                    } catch (e: kotlinx.coroutines.CancellationException) {
                                        throw e
                                    } catch (err: Throwable) {
                                        linkError = err.localizedMessage ?: "Failed to link account."
                                    } finally {
                                        isLinking = false
                                    }
                                }
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                        TactileOutlinedButton(
                            text = strings.linkEmailAccount,
                            icon = Icons.Rounded.Email,
                            enabled = !isLinking,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "link_email_button",
                            onClick = {
                                linkError = null
                                showLinkEmailDialog = true
                            }
                        )
                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            onClick = onSignOut,
                            enabled = !isLinking,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .testTag("guest_signin_existing_button")
                        ) {
                            Text(
                                text = strings.signInExistingAccount,
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Admin Panel Entry (Strictly hidden from normal users & guests)
            if (userProfile?.isAdminAccess == true) {
                item(key = "profile_admin_card") {
                    TactilePrimaryButton(
                        text = strings.openAdminPanel,
                        icon = Icons.Rounded.AdminPanelSettings,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_open_admin_button"
                    )
                }
            }

            // Language Settings
            item(key = "language_settings_card") {
                TactileSurfaceCard(
                    containerColor = SoftSurface,
                    borderColor = SubtleBorder
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.languageSettingTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val isEn = currentLanguage == AppLanguage.ENGLISH
                        TactileOutlinedButton(
                            text = strings.englishOption,
                            selected = isEn,
                            borderColor = if (isEn) EmeraldPrimary else SubtleBorder,
                            contentColor = if (isEn) EmeraldPrimary else TextPrimary,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_lang_en"
                        )
                        TactileOutlinedButton(
                            text = strings.banglaOption,
                            selected = !isEn,
                            borderColor = if (!isEn) EmeraldPrimary else SubtleBorder,
                            contentColor = if (!isEn) EmeraldPrimary else TextPrimary,
                            onClick = { onSelectLanguage(AppLanguage.BANGLA) },
                            modifier = Modifier.weight(1f),
                            testTag = "profile_lang_bn"
                        )
                    }
                }
            }

            // Sign Out
            item(key = "sign_out_card") {
                TactileOutlinedButton(
                    text = strings.signOutButton,
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    borderColor = HeartRed.copy(alpha = 0.5f),
                    contentColor = HeartRed,
                    onClick = { showSignOutConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "profile_sign_out_button"
                )
            }

            // About & Version Info
            item(key = "about_app_card") {
                TactileSurfaceCard(
                    containerColor = SoftSurface,
                    borderColor = SubtleBorder
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Info,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.aboutAppTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MintTintSurface,
                            border = BorderStroke(1.dp, MintBorder)
                        ) {
                            Text(
                                text = "${strings.versionLabel} ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.aboutAppBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = PureWhite,
            title = { Text(strings.confirmSignOutTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.confirmSignOutMessage, color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    }
                ) {
                    Text(strings.signOutButton, color = HeartRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text(strings.cancelButton)
                }
            }
        )
    }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = {
                nameError = null
                showEditNameDialog = false
            },
            containerColor = PureWhite,
            title = { Text(strings.fullNameLabel) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = {
                            nameDraft = it
                            nameError = null
                        },
                        singleLine = true,
                        isError = nameError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    nameError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = HeartRed
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nameDraft.trim().length >= 2) {
                            nameError = null
                            onUpdateName(nameDraft.trim())
                            showEditNameDialog = false
                        } else {
                            nameError = strings.validationShortName
                        }
                    }
                ) {
                    Text(strings.saveButton, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        nameError = null
                        showEditNameDialog = false
                    }
                ) {
                    Text(strings.cancelButton)
                }
            }
        )
    }

    val photoUri = pickedPhotoUri
    if (showPhotoPreviewDialog && photoUri != null) {
        AlertDialog(
            onDismissRequest = { showPhotoPreviewDialog = false },
            containerColor = PureWhite,
            title = { Text(strings.optionalPhotoLabel) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .border(2.dp, EmeraldPrimary, CircleShape)
                    )
                    Spacer(Modifier.height(12.dp))
                    if (!isImageHostingConfigured) {
                        Text(
                            text = strings.imageUploadNotConfigured,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = directPhotoUrlDraft,
                            onValueChange = {
                                directPhotoUrlDraft = it
                                photoUrlError = null
                            },
                            label = { Text(strings.pasteImageUrlHint) },
                            isError = photoUrlError != null,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        photoUrlError?.let { err ->
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = HeartRed
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isImageHostingConfigured) {
                            onUploadPhoto(photoUri)
                            showPhotoPreviewDialog = false
                        } else if (directPhotoUrlDraft.trim().startsWith("https://")) {
                            photoUrlError = null
                            onSetDirectPhotoUrl(directPhotoUrlDraft.trim())
                            showPhotoPreviewDialog = false
                        } else {
                            photoUrlError = strings.pasteImageUrlHint
                        }
                    }
                ) {
                    Text(strings.uploadPhotoButton, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPhotoPreviewDialog = false }) {
                    Text(strings.cancelButton)
                }
            }
        )
    }

    if (showLinkEmailDialog) {
        AlertDialog(
            onDismissRequest = { showLinkEmailDialog = false },
            containerColor = PureWhite,
            title = { Text(strings.linkEmailAccount) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = linkName,
                        onValueChange = {
                            linkName = it
                            linkError = null
                        },
                        label = { Text(strings.fullNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkEmail,
                        onValueChange = {
                            linkEmail = it
                            linkError = null
                        },
                        label = { Text(strings.emailLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkPassword,
                        onValueChange = {
                            linkPassword = it
                            linkError = null
                        },
                        label = { Text(strings.passwordLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    linkError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = HeartRed
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            linkName.trim().length < 2 -> {
                                linkError = strings.authErrorEmptyName
                                return@TextButton
                            }
                            !Patterns.EMAIL_ADDRESS.matcher(linkEmail.trim()).matches() -> {
                                linkError = strings.authErrorInvalidEmail
                                return@TextButton
                            }
                            linkPassword.length < 6 -> {
                                linkError = strings.authErrorShortPassword
                                return@TextButton
                            }
                        }
                        showLinkEmailDialog = false
                        isLinking = true
                        scope.launch {
                            val res = authManager.registerOrLinkWithEmail(linkName, linkEmail, linkPassword, null)
                            res.onSuccess { user ->
                                userRepository.ensureUserProfile(user, currentLanguage.code, overrideName = linkName)
                            }.onFailure { err ->
                                linkError = err.localizedMessage
                            }
                            isLinking = false
                        }
                    }
                ) {
                    Text(strings.saveButton, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLinkEmailDialog = false }) {
                    Text(strings.cancelButton)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
