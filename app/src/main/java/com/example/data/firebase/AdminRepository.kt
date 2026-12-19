package com.example.data.firebase

import com.example.data.model.DailyHadith
import com.example.data.model.Lesson
import com.example.data.model.NoticeItem
import com.example.data.model.ProphetStory
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import com.example.data.model.SUPER_ADMIN_UID
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireAdminUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Admin authentication required.")

    private fun sanitizeDocId(rawId: String): String =
        rawId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)

    fun observeAllUsers(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.safeToObjects(UserProfile::class.java)
                    .sortedByDescending { it.xp }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) handleFirestoreError(root, OperationType.LIST, "users")
                throw root
            }

    fun observeAllNotices(): Flow<List<NoticeItem>> =
        db.collection("notices")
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

    suspend fun saveCategory(category: QuizCategory): Result<String> {
        val isNew = category.id.isBlank()
        val docRef = if (isNew) db.collection("categories").document() else db.collection("categories").document(sanitizeDocId(category.id))
        return try {
            requireAdminUid()
            val payload = categoryPayload(category)
            docRef.set(payload, SetOptions.merge()).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireAdminUid()
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLesson(lesson: Lesson): Result<String> {
        val isNew = lesson.id.isBlank()
        val docRef = if (isNew) db.collection("lessons").document() else db.collection("lessons").document(sanitizeDocId(lesson.id))
        return try {
            requireAdminUid()
            val payload = lessonPayload(lesson)
            docRef.set(payload, SetOptions.merge()).await()
            if (isNew && lesson.published) {
                postBroadcastNotification(
                    titleEn = "New Lesson: ${lesson.titleEn.trim()}",
                    titleBn = "নতুন পাঠ: ${lesson.titleBn.ifBlank { lesson.titleEn }.trim()}",
                    messageEn = "Level ${lesson.levelNumber} is now ready in your learning path!",
                    messageBn = "ধাপ ${lesson.levelNumber} এখন আপনার শেখার পথে যুক্ত হয়েছে!",
                    type = "NEW_LESSON"
                )
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteLesson(lessonId: String): Result<Unit> {
        val path = "lessons/$lessonId"
        return try {
            requireAdminUid()
            db.collection("lessons").document(lessonId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuestion(question: QuizQuestion): Result<Unit> {
        val isNew = question.id.isBlank()
        val docRef = if (isNew) db.collection("questions").document() else db.collection("questions").document(sanitizeDocId(question.id))
        return try {
            requireAdminUid()
            docRef.set(questionPayload(question), SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(questionId: String): Result<Unit> {
        val path = "questions/$questionId"
        return try {
            requireAdminUid()
            db.collection("questions").document(questionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDailyHadith(hadith: DailyHadith): Result<Unit> {
        val isNew = hadith.id.isBlank()
        val docRef = if (isNew) db.collection("dailyHadiths").document() else db.collection("dailyHadiths").document(sanitizeDocId(hadith.id))
        return try {
            requireAdminUid()
            docRef.set(hadithPayload(hadith), SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDailyHadith(hadithId: String): Result<Unit> {
        val path = "dailyHadiths/$hadithId"
        return try {
            requireAdminUid()
            db.collection("dailyHadiths").document(hadithId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveProphetStory(story: ProphetStory): Result<String> {
        val isNew = story.id.isBlank()
        val docRef = if (isNew) db.collection("prophetStories").document() else db.collection("prophetStories").document(sanitizeDocId(story.id))
        return try {
            requireAdminUid()
            val safeNameEn = story.prophetNameEn.ifBlank { story.prophetNameBn }.trim()
            val safeTitleEn = story.titleEn.ifBlank { story.titleBn.ifBlank { safeNameEn } }.trim()
            docRef.set(storyPayload(story), SetOptions.merge()).await()
            if (isNew && story.active) {
                postBroadcastNotification(
                    titleEn = "New Story: $safeNameEn",
                    titleBn = "নতুন কাহিনী: ${story.prophetNameBn.ifBlank { safeNameEn }.trim()}",
                    messageEn = safeTitleEn,
                    messageBn = story.titleBn.ifBlank { safeTitleEn }.trim(),
                    type = "ANNOUNCEMENT"
                )
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProphetStory(storyId: String): Result<Unit> {
        val path = "prophetStories/$storyId"
        return try {
            requireAdminUid()
            db.collection("prophetStories").document(storyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---------- Chunked WriteBatch Publishing for Full 1,000 + 1,000 + 50 Library ----------

    suspend fun publishCategoriesBatch(items: List<QuizCategory>): Result<Int> =
        commitChunks("categories", items.map { it.id to categoryPayload(it) })

    suspend fun publishLessonsBatch(items: List<Lesson>): Result<Int> =
        commitChunks("lessons", items.map { it.id to lessonPayload(it) })

    suspend fun publishQuestionsBatch(items: List<QuizQuestion>): Result<Int> =
        commitChunks("questions", items.map { it.id to questionPayload(it) })

    suspend fun publishHadithsBatch(items: List<DailyHadith>): Result<Int> =
        commitChunks("dailyHadiths", items.map { it.id to hadithPayload(it) })

    suspend fun publishStoriesBatch(items: List<ProphetStory>): Result<Int> =
        commitChunks("prophetStories", items.map { it.id to storyPayload(it) })

    private suspend fun commitChunks(
        collectionName: String,
        entries: List<Pair<String, Map<String, Any>>>
    ): Result<Int> {
        if (entries.isEmpty()) return Result.success(0)
        return try {
            requireAdminUid()
            var committed = 0
            entries.chunked(BATCH_CHUNK_SIZE).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (rawId, payload) ->
                    val safeId = sanitizeDocId(rawId)
                    val docRef = if (safeId.isNotBlank()) {
                        db.collection(collectionName).document(safeId)
                    } else {
                        db.collection(collectionName).document()
                    }
                    batch.set(docRef, payload, SetOptions.merge())
                }
                batch.commit().await()
                committed += chunk.size
            }
            Result.success(committed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, collectionName)
            Result.failure(e)
        }
    }

    private fun categoryPayload(category: QuizCategory): MutableMap<String, Any> = mutableMapOf(
        "titleEn" to category.titleEn.trim().take(160),
        "titleBn" to category.titleBn.trim().take(160),
        "descriptionEn" to category.descriptionEn.trim(),
        "descriptionBn" to category.descriptionBn.trim(),
        "iconName" to category.iconName.ifBlank { "menu_book" },
        "iconUrl" to category.iconUrl.trim(),
        "orderIndex" to category.orderIndex,
        "active" to category.active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun lessonPayload(lesson: Lesson): MutableMap<String, Any> = mutableMapOf(
        "categoryId" to lesson.categoryId,
        "titleEn" to lesson.titleEn.trim().take(200),
        "titleBn" to lesson.titleBn.trim(),
        "descriptionEn" to lesson.descriptionEn.trim(),
        "descriptionBn" to lesson.descriptionBn.trim(),
        "levelNumber" to lesson.levelNumber,
        "xpReward" to lesson.xpReward,
        "orderIndex" to lesson.orderIndex,
        "published" to lesson.published,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun questionPayload(question: QuizQuestion): MutableMap<String, Any> = mutableMapOf(
        "lessonId" to question.lessonId.ifBlank { "cur_les_hadith" },
        "categoryId" to question.categoryId,
        "type" to question.type.ifBlank { "MULTIPLE_CHOICE" },
        "questionEn" to question.questionEn.trim().take(1000),
        "questionBn" to question.questionBn.trim(),
        "arabicText" to question.arabicText.trim(),
        "optionsEn" to question.optionsEn,
        "optionsBn" to question.optionsBn,
        "correctIndex" to question.correctIndex,
        "correctAnswerEn" to question.correctAnswerEn.trim(),
        "correctAnswerBn" to question.correctAnswerBn.trim(),
        "explanationEn" to question.explanationEn.trim(),
        "explanationBn" to question.explanationBn.trim(),
        "referenceSource" to question.referenceSource.trim(),
        "referenceTextEn" to question.referenceTextEn.trim(),
        "referenceTextBn" to question.referenceTextBn.trim(),
        "orderIndex" to question.orderIndex,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun hadithPayload(hadith: DailyHadith): MutableMap<String, Any> = mutableMapOf(
        "type" to hadith.type.ifBlank { "HADITH" },
        "topic" to hadith.topic.trim().take(120),
        "arabicText" to hadith.arabicText.trim(),
        "textEn" to hadith.textEn.trim(),
        "textBn" to hadith.textBn.trim(),
        "explanationEn" to hadith.explanationEn.trim(),
        "explanationBn" to hadith.explanationBn.trim(),
        "narratorEn" to hadith.narratorEn.trim(),
        "narratorBn" to hadith.narratorBn.trim(),
        "collection" to hadith.collection.trim(),
        "referenceSource" to hadith.referenceSource.trim(),
        "active" to hadith.active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun storyPayload(story: ProphetStory): MutableMap<String, Any> {
        val safeNameEn = story.prophetNameEn.ifBlank { story.prophetNameBn }.trim().take(160)
        val safeTitleEn = story.titleEn.ifBlank { story.titleBn.ifBlank { safeNameEn } }.trim().take(200)
        val chaptersPayload = story.chapters.take(30).map { ch ->
            mapOf(
                "headingEn" to ch.headingEn.trim(),
                "headingBn" to ch.headingBn.trim(),
                "storyEn" to ch.storyEn.trim(),
                "storyBn" to ch.storyBn.trim(),
                "quranRef" to ch.quranRef.trim()
            )
        }
        return mutableMapOf(
            "category" to story.category.ifBlank { "PROPHETS" },
            "prophetNameEn" to safeNameEn,
            "prophetNameBn" to story.prophetNameBn.trim(),
            "titleEn" to safeTitleEn,
            "titleBn" to story.titleBn.trim(),
            "eraOrContextEn" to story.eraOrContextEn.trim(),
            "eraOrContextBn" to story.eraOrContextBn.trim(),
            "summaryEn" to story.summaryEn.trim(),
            "summaryBn" to story.summaryBn.trim(),
            "primaryReference" to story.primaryReference.trim(),
            "chapters" to chaptersPayload,
            "keyLessonsEn" to story.keyLessonsEn.map { it.trim() }.filter { it.isNotBlank() },
            "keyLessonsBn" to story.keyLessonsBn.map { it.trim() }.filter { it.isNotBlank() },
            "orderIndex" to story.orderIndex,
            "active" to story.active,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    suspend fun saveNotice(notice: NoticeItem): Result<Unit> {
        val isNew = notice.id.isBlank()
        val docRef = if (isNew) db.collection("notices").document() else db.collection("notices").document(sanitizeDocId(notice.id))
        return try {
            val adminUid = requireAdminUid()
            val payload = mutableMapOf<String, Any>(
                "titleEn" to notice.titleEn.trim(),
                "titleBn" to notice.titleBn.trim(),
                "bodyEn" to notice.bodyEn.trim(),
                "bodyBn" to notice.bodyBn.trim(),
                "type" to notice.type,
                "targetCategoryId" to notice.targetCategoryId,
                "active" to notice.active,
                "createdBy" to (notice.createdBy.ifBlank { adminUid }),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
                if (notice.active) {
                    val notifType = if (notice.type == "CHALLENGE") "CHALLENGE" else "ANNOUNCEMENT"
                    postBroadcastNotification(
                        titleEn = notice.titleEn.trim(),
                        titleBn = notice.titleBn.ifBlank { notice.titleEn }.trim(),
                        messageEn = notice.bodyEn.trim(),
                        messageBn = notice.bodyBn.ifBlank { notice.bodyEn }.trim(),
                        type = notifType
                    )
                }
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> {
        val path = "notices/$noticeId"
        return try {
            requireAdminUid()
            db.collection("notices").document(noticeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAdminRole(
        targetUid: String,
        grantAdmin: Boolean,
        permissions: List<String>
    ): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            val callerUid = requireAdminUid()
            check(callerUid == SUPER_ADMIN_UID) { "Only the Super Admin can manage Admin roles." }
            require(targetUid != SUPER_ADMIN_UID) { "Super Admin role cannot be modified." }
            val newRole = if (grantAdmin) UserRole.ADMIN.key else UserRole.USER.key
            val newPerms = if (grantAdmin) permissions.distinct() else emptyList()
            db.collection("users").document(targetUid)
                .update(
                    mapOf(
                        "role" to newRole,
                        "permissions" to newPerms,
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

    private suspend fun postBroadcastNotification(
        titleEn: String,
        titleBn: String,
        messageEn: String,
        messageBn: String,
        type: String
    ) {
        val docRef = db.collection("notifications").document()
        docRef.set(
            mapOf(
                "userId" to "all",
                "titleEn" to titleEn,
                "titleBn" to titleBn,
                "messageEn" to messageEn,
                "messageBn" to messageBn,
                "type" to type,
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    companion object {
        private const val BATCH_CHUNK_SIZE = 350
    }
}
