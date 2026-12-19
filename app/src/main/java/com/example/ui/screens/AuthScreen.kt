package com.example.ui.screens

import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.firebase.AuthManager
import com.example.data.firebase.GoogleSignInResult
import com.example.data.firebase.UserRepository
import com.example.data.remote.ImageUploadService
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactilePrimaryButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HeartRed
import com.example.ui.theme.HeartSoft
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private enum class AuthSubMode {
    OPTIONS,
    EMAIL_LOGIN,
    EMAIL_REGISTER
}

@Composable
fun AuthScreen(
    authManager: AuthManager,
    userRepository: UserRepository,
    imageUploadService: ImageUploadService,
    currentLanguage: AppLanguage,
    onToggleLanguage: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(AuthSubMode.OPTIONS) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var directPhotoUrl by remember { mutableStateOf("") }

    BackHandler(enabled = mode != AuthSubMode.OPTIONS && !isLoading) {
        errorMessage = null
        infoMessage = null
        mode = AuthSubMode.OPTIONS
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(12.dp),
                    color = SoftSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.testTag("auth_language_toggle")
                ) {
                    Text(
                        text = if (currentLanguage == AppLanguage.ENGLISH) "বাংলা" else "English",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = strings.appName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .border(2.dp, MintBorder, RoundedCornerShape(26.dp))
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.welcomeTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.welcomeSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))

                infoMessage?.let { msg ->
                    TactileSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MintTintSurface,
                        borderColor = MintBorder
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldDark
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }

                errorMessage?.let { err ->
                    TactileSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = HeartSoft,
                        borderColor = HeartRed.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = HeartRed
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }

                when (mode) {
                    AuthSubMode.OPTIONS -> {
                        TactileSurfaceCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SoftSurface,
                            borderColor = SubtleBorder
                        ) {
                            TactilePrimaryButton(
                                text = if (isLoading) strings.signingIn else strings.continueWithGoogle,
                                icon = Icons.Rounded.AccountCircle,
                                isLoading = isLoading,
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "google_signin_button",
                                onClick = {
                                    isLoading = true
                                    errorMessage = null
                                    infoMessage = null
                                    scope.launch {
                                        try {
                                            when (val res = authManager.signInWithGoogleInteractive(context)) {
                                                is GoogleSignInResult.Success -> {
                                                    runCatching {
                                                        userRepository.ensureUserProfile(res.user, currentLanguage.code)
                                                    }
                                                    onAuthSuccess()
                                                }
                                                GoogleSignInResult.Cancelled -> Unit
                                                is GoogleSignInResult.Error -> {
                                                    errorMessage = res.message
                                                }
                                            }
                                        } catch (e: kotlinx.coroutines.CancellationException) {
                                            throw e
                                        } catch (err: Throwable) {
                                            errorMessage = err.localizedMessage ?: "Sign-in failed."
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                }
                            )

                            Spacer(Modifier.height(12.dp))
                            TactileOutlinedButton(
                                text = strings.signInWithEmail,
                                icon = Icons.Rounded.Email,
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "email_signin_option_button",
                                onClick = {
                                    errorMessage = null
                                    infoMessage = null
                                    mode = AuthSubMode.EMAIL_LOGIN
                                }
                            )

                            Spacer(Modifier.height(12.dp))
                            TactileOutlinedButton(
                                text = strings.registerWithEmail,
                                icon = Icons.Rounded.Person,
                                enabled = !isLoading,
                                borderColor = EmeraldPrimary,
                                contentColor = EmeraldPrimary,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "email_register_option_button",
                                onClick = {
                                    errorMessage = null
                                    infoMessage = null
                                    mode = AuthSubMode.EMAIL_REGISTER
                                }
                            )

                            Spacer(Modifier.height(18.dp))
                            HorizontalDivider(color = SubtleBorder)
                            Spacer(Modifier.height(16.dp))

                            TactileOutlinedButton(
                                text = strings.signInLaterGuest,
                                icon = Icons.Rounded.PersonOutline,
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "guest_signin_button",
                                onClick = {
                                    isLoading = true
                                    errorMessage = null
                                    infoMessage = null
                                    scope.launch {
                                        try {
                                            val res = authManager.signInAsGuest()
                                            res.onSuccess { user ->
                                                runCatching {
                                                    userRepository.ensureUserProfile(user, currentLanguage.code)
                                                }
                                                onAuthSuccess()
                                            }.onFailure { err ->
                                                errorMessage = err.localizedMessage ?: "Guest mode failed."
                                            }
                                        } catch (e: kotlinx.coroutines.CancellationException) {
                                            throw e
                                        } catch (err: Throwable) {
                                            errorMessage = err.localizedMessage ?: "Guest mode failed."
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = strings.guestModeNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    AuthSubMode.EMAIL_LOGIN -> {
                        TactileSurfaceCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SoftSurface,
                            borderColor = SubtleBorder
                        ) {
                            TextButton(
                                onClick = {
                                    errorMessage = null
                                    infoMessage = null
                                    mode = AuthSubMode.OPTIONS
                                },
                                modifier = Modifier.testTag("back_to_auth_options")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.backToOptions)
                            }
                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text(strings.emailLabel) },
                                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_email_input")
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(strings.passwordLabel) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input")
                            )
                            Box(modifier = Modifier.fillMaxWidth()) {
                                TextButton(
                                    onClick = {
                                        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                                            errorMessage = strings.authErrorInvalidEmail
                                            infoMessage = null
                                            return@TextButton
                                        }
                                        isLoading = true
                                        errorMessage = null
                                        infoMessage = null
                                        scope.launch {
                                            authManager.sendPasswordReset(email)
                                                .onSuccess {
                                                    isLoading = false
                                                    infoMessage = strings.resetEmailSent
                                                }
                                                .onFailure { err ->
                                                    isLoading = false
                                                    errorMessage = err.localizedMessage ?: "Password reset failed."
                                                }
                                        }
                                    },
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .testTag("forgot_password_button")
                                ) {
                                    Text(strings.forgotPassword)
                                }
                            }
                            Spacer(Modifier.height(8.dp))

                            TactilePrimaryButton(
                                text = if (isLoading) strings.signingIn else strings.signInButton,
                                isLoading = isLoading,
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "login_submit_button",
                                onClick = {
                                    if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                                        errorMessage = strings.authErrorInvalidEmail
                                        infoMessage = null
                                        return@TactilePrimaryButton
                                    }
                                    if (password.length < 6) {
                                        errorMessage = strings.authErrorShortPassword
                                        infoMessage = null
                                        return@TactilePrimaryButton
                                    }
                                    isLoading = true
                                    errorMessage = null
                                    infoMessage = null
                                    scope.launch {
                                        try {
                                            val res = authManager.signInWithEmail(email, password)
                                            res.onSuccess { user ->
                                                runCatching {
                                                    userRepository.ensureUserProfile(user, currentLanguage.code)
                                                }
                                                onAuthSuccess()
                                            }.onFailure { err ->
                                                errorMessage = err.localizedMessage ?: "Login failed"
                                            }
                                        } catch (e: kotlinx.coroutines.CancellationException) {
                                            throw e
                                        } catch (err: Throwable) {
                                            errorMessage = err.localizedMessage ?: "Login failed"
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    errorMessage = null
                                    infoMessage = null
                                    mode = AuthSubMode.EMAIL_REGISTER
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(strings.needAccount)
                            }
                        }
                    }

                    AuthSubMode.EMAIL_REGISTER -> {
                        TactileSurfaceCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SoftSurface,
                            borderColor = SubtleBorder
                        ) {
                            TextButton(
                                onClick = {
                                    errorMessage = null
                                    infoMessage = null
                                    mode = AuthSubMode.OPTIONS
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.backToOptions)
                            }
                            Spacer(Modifier.height(8.dp))

                            // Optional Profile Photo Picker
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(78.dp)
                                        .clip(CircleShape)
                                        .background(MintTintSurface)
                                        .border(1.5.dp, EmeraldPrimary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selectedPhotoUri != null) {
                                        AsyncImage(
                                            model = selectedPhotoUri,
                                            contentDescription = strings.optionalPhotoLabel,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.AddAPhoto,
                                            contentDescription = strings.optionalPhotoLabel,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                ) {
                                    Text(if (selectedPhotoUri == null) strings.pickPhoto else strings.changePhoto)
                                }
                                if (selectedPhotoUri != null && !imageUploadService.isUploadConfigured()) {
                                    OutlinedTextField(
                                        value = directPhotoUrl,
                                        onValueChange = { directPhotoUrl = it },
                                        label = { Text(strings.pasteImageUrlHint) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                            }

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text(strings.fullNameLabel) },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_name_input")
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text(strings.emailLabel) },
                                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_email_input")
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(strings.passwordLabel) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_password_input")
                            )
                            Spacer(Modifier.height(18.dp))

                            TactilePrimaryButton(
                                text = if (isLoading) strings.signingIn else strings.createAccountButton,
                                isLoading = isLoading,
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "register_submit_button",
                                onClick = {
                                    if (fullName.trim().length < 2) {
                                        errorMessage = strings.authErrorEmptyName
                                        return@TactilePrimaryButton
                                    }
                                    if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                                        errorMessage = strings.authErrorInvalidEmail
                                        return@TactilePrimaryButton
                                    }
                                    if (password.length < 6) {
                                        errorMessage = strings.authErrorShortPassword
                                        return@TactilePrimaryButton
                                    }
                                    isLoading = true
                                    errorMessage = null
                                    infoMessage = null
                                    scope.launch {
                                        try {
                                            var uploadedUrl: String? = directPhotoUrl.trim().takeIf { it.startsWith("https://") }
                                            val pickedUri = selectedPhotoUri
                                            if (pickedUri != null && imageUploadService.isUploadConfigured()) {
                                                uploadedUrl = runCatching {
                                                    imageUploadService.uploadImage(context, pickedUri).getOrNull()
                                                }.getOrNull()
                                            }
                                            val res = authManager.registerOrLinkWithEmail(
                                                name = fullName,
                                                email = email,
                                                password = password,
                                                photoUrl = uploadedUrl
                                            )
                                            res.onSuccess { user ->
                                                runCatching {
                                                    userRepository.ensureUserProfile(
                                                        user = user,
                                                        preferredLanguage = currentLanguage.code,
                                                        overrideName = fullName.trim(),
                                                        overridePhotoUrl = uploadedUrl
                                                    )
                                                }
                                                onAuthSuccess()
                                            }.onFailure { err ->
                                                errorMessage = err.localizedMessage ?: "Registration failed"
                                            }
                                        } catch (e: kotlinx.coroutines.CancellationException) {
                                            throw e
                                        } catch (err: Throwable) {
                                            errorMessage = err.localizedMessage ?: "Registration failed"
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    errorMessage = null
                                    infoMessage = null
                                    mode = AuthSubMode.EMAIL_LOGIN
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(strings.alreadyHaveAccount)
                            }
                        }
                    }
                }

                if (isLoading) {
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(color = EmeraldPrimary, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}
