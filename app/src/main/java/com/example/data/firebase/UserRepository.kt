package com.example.data.firebase

import android.util.Log
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MAX_HEARTS
import com.example.data.model.SUPER_ADMIN_UID
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class UserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Authentication required.")

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid"
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.safeToObject(UserProfile::class.java)
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.GET, path)
                }
                throw root
            }
            .collect { emit(it) }
    }

    suspend fun ensureUserProfile(
        user: FirebaseUser,
        preferredLanguage: String,
        overrideName: String? = null,
        overridePhotoUrl: String? = null
    ): Result<UserProfile> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            val resolvedName = overrideName?.takeIf { it.isNotBlank() }
                ?: user.displayName?.takeIf { it.isNotBlank() }
                ?: if (user.isAnonymous) "Guest Learner" else "Learner"
            val resolvedPhoto = overridePhotoUrl?.takeIf { it.isNotBlank() }
                ?: user.photoUrl?.toString().orEmpty()
            val resolvedEmail = user.email.orEmpty()

            if (!snap.exists()) {
                val initialRole = when {
                    user.uid == SUPER_ADMIN_UID -> UserRole.SUPER_ADMIN.key
                    user.isAnonymous -> UserRole.GUEST.key
                    else -> UserRole.USER.key
                }
                val initialPermissions = if (user.uid == SUPER_ADMIN_UID) {
                    com.example.data.model.AdminPermission.ALL
                } else {
                    emptyList()
                }
                val payload = mapOf(
                    "name" to resolvedName,
                    "email" to resolvedEmail,
                    "photoURL" to resolvedPhoto,
                    "preferredLanguage" to preferredLanguage,
                    "role" to initialRole,
                    "permissions" to initialPermissions,
                    "xp" to 0L,
                    "streakCount" to 0L,
                    "hearts" to MAX_HEARTS,
                    "completedLessons" to emptyList<String>(),
                    "lastStudyDate" to "",
                    "status" to "active",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                syncLeaderboardEntry(user.uid, resolvedName, resolvedPhoto, 0L, 0L, 0L)
                val created = docRef.get().await()
                    .safeToObject(UserProfile::class.java)
                    ?: UserProfile(uid = user.uid, name = resolvedName, role = initialRole)
                Result.success(created)
            } else {
                val existing = snap.safeToObject(UserProfile::class.java)
                    ?: UserProfile(uid = user.uid)
                val updates = mutableMapOf<String, Any>()
                if (!user.isAnonymous && existing.role == UserRole.GUEST.key) {
                    updates["role"] = UserRole.USER.key
                }
                if (user.uid == SUPER_ADMIN_UID &&
                    (existing.role != UserRole.SUPER_ADMIN.key ||
                        !existing.permissions.containsAll(com.example.data.model.AdminPermission.ALL))
                ) {
                    updates["role"] = UserRole.SUPER_ADMIN.key
                    updates["permissions"] = com.example.data.model.AdminPermission.ALL
                }
                if (resolvedEmail.isNotBlank() && existing.email.isBlank()) {
                    updates["email"] = resolvedEmail
                }
                val googleDisplayName = user.displayName
                if (overrideName != null && overrideName.isNotBlank() && overrideName != existing.name) {
                    updates["name"] = overrideName
                } else if (existing.name == "Guest Learner" && !googleDisplayName.isNullOrBlank()) {
                    updates["name"] = googleDisplayName
                }
                if (overridePhotoUrl != null && overridePhotoUrl.isNotBlank()) {
                    updates["photoURL"] = overridePhotoUrl
                } else if (existing.photoURL.isBlank() && resolvedPhoto.isNotBlank()) {
                    updates["photoURL"] = resolvedPhoto
                }
                if (updates.isNotEmpty()) {
                    updates["updatedAt"] = FieldValue.serverTimestamp()
                    docRef.update(updates).await()
                }
                val finalName = (updates["name"] as? String) ?: existing.name
                val finalPhoto = (updates["photoURL"] as? String) ?: existing.photoURL
                syncLeaderboardEntry(
                    user.uid,
                    finalName,
                    finalPhoto,
                    existing.xp,
                    existing.streakCount,
                    existing.completedLessons.size.toLong()
                )
                Result.success(existing.copy(name = finalName, photoURL = finalPhoto))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(uid: String, languageCode: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            check(requireUserId() == uid) { "Cannot modify another user's language." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "preferredLanguage" to languageCode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePhoto(uid: String, photoUrl: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            check(requireUserId() == uid) { "Cannot modify another user's photo." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "photoURL" to photoUrl,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            db.collection("leaderboard").document(uid)
                .set(
                    mapOf(
                        "photoURL" to photoUrl,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserName(uid: String, newName: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            check(requireUserId() == uid) { "Cannot modify another user's profile." }
            val trimmed = newName.trim()
            require(trimmed.length in 2..60) { "Name must be 2 to 60 characters." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "name" to trimmed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            db.collection("leaderboard").document(uid)
                .set(
                    mapOf(
                        "name" to trimmed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateHearts(uid: String, hearts: Long): Result<Unit> {
        val path = "users/$uid"
        return try {
            check(requireUserId() == uid)
            val clamped = hearts.coerceIn(0L, MAX_HEARTS)
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "hearts" to clamped,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLessonCompletion(
        profile: UserProfile,
        lessonId: String,
        earnedXp: Long,
        remainingHearts: Long
    ): Result<Long> {
        val uid = profile.uid
        val path = "users/$uid"
        return try {
            check(requireUserId() == uid)
            val today = currentDateString()
            val yesterday = yesterdayDateString()
            val newStreak = when (profile.lastStudyDate) {
                today -> profile.streakCount.coerceAtLeast(1L)
                yesterday -> profile.streakCount + 1L
                else -> 1L
            }
            val newXp = profile.xp + earnedXp.coerceAtLeast(0L)
            val updatedCompleted = (profile.completedLessons + lessonId).distinct()
            val clampedHearts = remainingHearts.coerceIn(0L, MAX_HEARTS)

            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "xp" to newXp,
                        "streakCount" to newStreak,
                        "hearts" to clampedHearts,
                        "completedLessons" to updatedCompleted,
                        "lastStudyDate" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            syncLeaderboardEntry(
                uid = uid,
                name = profile.name,
                photoURL = profile.photoURL,
                xp = newXp,
                streakCount = newStreak,
                completedCount = updatedCompleted.size.toLong()
            )
            Result.success(newStreak)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordAiPracticeCompletion(
        profile: UserProfile,
        earnedXp: Long,
        remainingHearts: Long
    ): Result<Long> {
        val uid = profile.uid
        val path = "users/$uid"
        return try {
            check(requireUserId() == uid)
            val today = currentDateString()
            val yesterday = yesterdayDateString()
            val newStreak = when (profile.lastStudyDate) {
                today -> profile.streakCount.coerceAtLeast(1L)
                yesterday -> profile.streakCount + 1L
                else -> 1L
            }
            val newXp = profile.xp + earnedXp.coerceAtLeast(0L)
            val clampedHearts = remainingHearts.coerceIn(0L, MAX_HEARTS)

            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "xp" to newXp,
                        "streakCount" to newStreak,
                        "hearts" to clampedHearts,
                        "lastStudyDate" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            syncLeaderboardEntry(
                uid = uid,
                name = profile.name,
                photoURL = profile.photoURL,
                xp = newXp,
                streakCount = newStreak,
                completedCount = profile.completedLessons.size.toLong()
            )
            Result.success(newStreak)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboardEntry(
        uid: String,
        name: String,
        photoURL: String,
        xp: Long,
        streakCount: Long,
        completedCount: Long
    ) {
        try {
            db.collection("leaderboard").document(uid)
                .set(
                    mapOf(
                        "name" to name.ifBlank { "Learner" },
                        "photoURL" to photoURL,
                        "xp" to xp,
                        "streakCount" to streakCount,
                        "completedCount" to completedCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
        } catch (e: Exception) {
            Log.w("UserRepository", "Leaderboard sync note: ${e.message}")
        }
    }

    fun observeLeaderboard(limit: Long = 50): Flow<List<LeaderboardEntry>> =
        db.collection("leaderboard")
            .orderBy("xp", Query.Direction.DESCENDING)
            .limit(limit)
            .snapshots()
            .map { snapshot ->
                snapshot.safeToObjects(LeaderboardEntry::class.java)
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) {
                    handleFirestoreError(root, OperationType.LIST, "leaderboard")
                }
                throw root
            }

    private fun currentDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
}
