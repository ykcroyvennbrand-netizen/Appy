package com.example.data.firebase

import com.example.data.model.AiChatMessage
import com.example.data.model.AiChatSession
import com.example.data.model.BookmarkItem
import com.example.data.model.NoticeItem
import com.example.data.model.NotificationItem
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VaultAndNoticeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Authentication required.")

    fun observeBookmarks(uid: String): Flow<List<BookmarkItem>> =
        db.collection("bookmarks")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.safeToObjects(BookmarkItem::class.java)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, "bookmarks")
                throw root
            }

    suspend fun addBookmark(uid: String, item: BookmarkItem): Result<String> {
        val docRef = db.collection("bookmarks").document()
        return try {
            check(requireUserId() == uid)
            val payload = mapOf(
                "userId" to uid,
                "titleEn" to item.titleEn,
                "titleBn" to item.titleBn,
                "arabicText" to item.arabicText,
                "contentEn" to item.contentEn,
                "contentBn" to item.contentBn,
                "referenceSource" to item.referenceSource,
                "note" to item.note,
                "sourceType" to item.sourceType,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateBookmarkNote(uid: String, bookmarkId: String, note: String): Result<Unit> {
        val path = "bookmarks/$bookmarkId"
        return try {
            check(requireUserId() == uid)
            require(bookmarkId.isNotBlank())
            db.collection("bookmarks").document(bookmarkId)
                .update(
                    mapOf(
                        "note" to note.trim(),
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

    suspend fun deleteBookmark(uid: String, bookmarkId: String): Result<Unit> {
        val path = "bookmarks/$bookmarkId"
        return try {
            check(requireUserId() == uid)
            db.collection("bookmarks").document(bookmarkId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeActiveNotices(): Flow<List<NoticeItem>> =
        db.collection("notices")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.safeToObjects(NoticeItem::class.java)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) handleFirestoreError(root, OperationType.LIST, "notices")
                throw root
            }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> {
        val personalFlow = db.collection("notifications")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { it.safeToObjects(NotificationItem::class.java) }
        val broadcastFlow = db.collection("notifications")
            .whereEqualTo("userId", "all")
            .snapshots()
            .map { it.safeToObjects(NotificationItem::class.java) }
        val readBroadcastFlow = db.collection("users").document(uid)
            .collection("readNotifications")
            .snapshots()
            .map { snap -> snap.documents.map { it.id }.toSet() }

        return combine(personalFlow, broadcastFlow, readBroadcastFlow) { personal, broadcast, readIds ->
            val mappedBroadcast = broadcast.map { item ->
                if (readIds.contains(item.id)) item.copy(read = true) else item
            }
            (personal + mappedBroadcast)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }.catch { error ->
            val root = unwrapFirestoreThrowable(error)
            if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, "notifications")
            throw root
        }
    }

    suspend fun markNotificationRead(uid: String, item: NotificationItem): Result<Unit> {
        return try {
            check(requireUserId() == uid)
            if (item.userId == uid) {
                db.collection("notifications").document(item.id)
                    .update("read", true)
                    .await()
            } else {
                db.collection("users").document(uid)
                    .collection("readNotifications").document(item.id)
                    .set(mapOf("readAt" to FieldValue.serverTimestamp()))
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "notifications/${item.id}")
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(uid: String, items: List<NotificationItem>): Result<Unit> {
        return try {
            check(requireUserId() == uid)
            items.filter { !it.read }.forEach { markNotificationRead(uid, it) }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeAiChatSessions(uid: String): Flow<List<AiChatSession>> =
        db.collection("aiChats")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.safeToObjects(AiChatSession::class.java)
                    .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, "aiChats")
                throw root
            }

    fun observeAiChatMessages(chatId: String, uid: String): Flow<List<AiChatMessage>> =
        db.collection("aiChats").document(chatId)
            .collection("messages")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.safeToObjects(AiChatMessage::class.java)
                    .sortedBy { it.createdAt ?: Timestamp(Long.MAX_VALUE, 0) }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.LIST, "aiChats/$chatId/messages")
                }
                throw root
            }

    suspend fun createAiChatSession(
        uid: String,
        title: String,
        language: String,
        contextSummary: String
    ): Result<String> {
        val docRef = db.collection("aiChats").document()
        return try {
            check(requireUserId() == uid)
            val payload = mapOf(
                "userId" to uid,
                "title" to title.take(100),
                "language" to language,
                "contextSummary" to contextSummary.take(400),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun appendAiChatMessage(
        uid: String,
        chatId: String,
        sender: String,
        text: String
    ): Result<Unit> {
        val msgRef = db.collection("aiChats").document(chatId).collection("messages").document()
        return try {
            check(requireUserId() == uid)
            msgRef.set(
                mapOf(
                    "userId" to uid,
                    "sender" to sender,
                    "text" to text.take(11800),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("aiChats").document(chatId)
                .update("updatedAt", FieldValue.serverTimestamp())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAiChatSession(uid: String, chatId: String): Result<Unit> {
        val path = "aiChats/$chatId"
        return try {
            check(requireUserId() == uid)
            require(chatId.isNotBlank())
            db.collection("aiChats").document(chatId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
