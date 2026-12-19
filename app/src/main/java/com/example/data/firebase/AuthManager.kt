package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import android.annotation.SuppressLint
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "AuthManager"

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

sealed interface GoogleSignInResult {
    data class Success(val user: FirebaseUser) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data class Error(val message: String) : GoogleSignInResult
}

class AuthManager(private val auth: FirebaseAuth = Firebase.auth) {

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun observeAuthState(): Flow<FirebaseUser?> = auth.authStateFlow()

    @SuppressLint("DiscouragedApi")
    private fun resolveWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId == 0) return null
        return runCatching { context.getString(resId).trim() }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    suspend fun signInWithGoogleInteractive(context: Context): GoogleSignInResult {
        val clientId = resolveWebClientId(context)
            ?: return GoogleSignInResult.Error(
                "Google Sign-In is not configured in google-services.json yet. Enable Google Sign-In in Firebase Console or sign in with Email/Guest."
            )
        val credentialManager = CredentialManager.create(context)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
        return try {
            val activityContext = context as? Activity ?: context
            val response = credentialManager.getCredential(activityContext, request)
            val cred = response.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val firebaseCred = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = linkOrSignIn(firebaseCred)
                GoogleSignInResult.Success(
                    authResult ?: return GoogleSignInResult.Error("Sign-in succeeded without user.")
                )
            } else {
                GoogleSignInResult.Error("Unexpected credential type.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            GoogleSignInResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google account available on device: ${e.message}", e)
            GoogleSignInResult.Error("No Google account found on this device. Add a Google account or sign in with email.")
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.e(TAG, "Google Sign-In failed", t)
            GoogleSignInResult.Error(t.localizedMessage ?: "Google Sign-In failed.")
        }
    }

    suspend fun attemptSilentGoogleSignIn(context: Context): FirebaseUser? {
        if (auth.currentUser != null) return auth.currentUser
        val clientId = resolveWebClientId(context) ?: return null
        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
            val activityContext = context as? Activity ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val res = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                res.user
            } else {
                null
            }
        } catch (_: NoCredentialException) {
            null
        } catch (_: GetCredentialCancellationException) {
            null
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w(TAG, "Silent Google Sign-In skipped: ${t.message}")
            null
        }
    }

    private suspend fun linkOrSignIn(credential: AuthCredential): FirebaseUser? {
        val existing = auth.currentUser
        return if (existing != null && existing.isAnonymous) {
            try {
                existing.linkWithCredential(credential).await().user
            } catch (e: FirebaseAuthUserCollisionException) {
                // Account already exists for this Google account -> sign into existing account
                auth.signInWithCredential(credential).await().user
            }
        } else {
            auth.signInWithCredential(credential).await().user
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> = try {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Authentication returned no user.")
        Result.success(user)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Email sign-in failed", e)
        val raw = e.localizedMessage.orEmpty()
        val mapped = if (
            raw.contains("administrators only", ignoreCase = true) ||
            raw.contains("OPERATION_NOT_ALLOWED", ignoreCase = true)
        ) {
            IllegalStateException(
                "Email/Password sign-in is disabled in Firebase Console. Enable Email/Password under Authentication > Sign-in method."
            )
        } else {
            e
        }
        Result.failure(mapped)
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = try {
        auth.sendPasswordResetEmail(email.trim()).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Password reset failed", e)
        Result.failure(e)
    }

    suspend fun registerOrLinkWithEmail(
        name: String,
        email: String,
        password: String,
        photoUrl: String?
    ): Result<FirebaseUser> = try {
        val existing = auth.currentUser
        val user = if (existing != null && existing.isAnonymous) {
            val cred = EmailAuthProvider.getCredential(email.trim(), password)
            existing.linkWithCredential(cred).await().user
                ?: error("Failed to link account.")
        } else {
            auth.createUserWithEmailAndPassword(email.trim(), password).await().user
                ?: error("Failed to create account.")
        }
        val profileUpdates = userProfileChangeRequest {
            displayName = name.trim()
            if (!photoUrl.isNullOrBlank()) {
                photoUri = photoUrl.trim().toUri()
            }
        }
        user.updateProfile(profileUpdates).await()
        Result.success(user)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Email registration/linking failed", e)
        val raw = e.localizedMessage.orEmpty()
        val mapped = if (
            raw.contains("administrators only", ignoreCase = true) ||
            raw.contains("OPERATION_NOT_ALLOWED", ignoreCase = true)
        ) {
            IllegalStateException(
                "Email/Password registration is disabled in Firebase Console. Enable Email/Password under Authentication > Sign-in method."
            )
        } else {
            e
        }
        Result.failure(mapped)
    }

    suspend fun signInAsGuest(): Result<FirebaseUser> = try {
        val res = auth.signInAnonymously().await()
        val user = res.user ?: error("Anonymous sign-in returned no user.")
        Result.success(user)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Guest sign-in failed", e)
        val raw = e.localizedMessage.orEmpty()
        val friendly = if (
            raw.contains("administrators only", ignoreCase = true) ||
            raw.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
            raw.contains("ADMIN_ONLY_OPERATION", ignoreCase = true)
        ) {
            IllegalStateException(
                "Guest Mode is for everyone, but Anonymous Sign-In is currently turned off in your Firebase Console. " +
                    "Enable Anonymous under Firebase Console > Authentication > Sign-in method."
            )
        } else {
            e
        }
        Result.failure(friendly)
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            try {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to clear credential state: ${t.message}")
            } finally {
                auth.signOut()
            }
        }
    }
}
