package com.example.data.firebase

import com.example.data.model.DailyHadith
import com.example.data.model.Lesson
import com.example.data.model.ProphetStory
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class LearningRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    fun observeCategories(includeInactive: Boolean = false): Flow<List<QuizCategory>> {
        val query = if (includeInactive) {
            db.collection("categories")
        } else {
            db.collection("categories").whereEqualTo("active", true)
        }
        return query.snapshots()
            .map { snap ->
                snap.safeToObjects(QuizCategory::class.java)
                    .sortedBy { it.orderIndex }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) handleFirestoreError(root, OperationType.LIST, "categories")
                throw root
            }
    }

    fun observeLessons(includeUnpublished: Boolean = false): Flow<List<Lesson>> {
        val query = if (includeUnpublished) {
            db.collection("lessons")
        } else {
            db.collection("lessons").whereEqualTo("published", true)
        }
        return query.snapshots()
            .map { snap ->
                snap.safeToObjects(Lesson::class.java)
                    .sortedWith(compareBy<Lesson> { it.levelNumber }.thenBy { it.orderIndex })
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) handleFirestoreError(root, OperationType.LIST, "lessons")
                throw root
            }
    }

    fun observeQuestionsByLesson(lessonId: String): Flow<List<QuizQuestion>> =
        db.collection("questions")
            .whereEqualTo("lessonId", lessonId)
            .snapshots()
            .map { snap ->
                snap.safeToObjects(QuizQuestion::class.java)
                    .sortedBy { it.orderIndex }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) handleFirestoreError(root, OperationType.LIST, "questions")
                throw root
            }

    fun observeAllQuestions(): Flow<List<QuizQuestion>> =
        db.collection("questions")
            .snapshots()
            .map { snap ->
                snap.safeToObjects(QuizQuestion::class.java)
                    .sortedBy { it.orderIndex }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) handleFirestoreError(root, OperationType.LIST, "questions")
                throw root
            }

    fun observeDailyHadiths(includeInactive: Boolean = false): Flow<List<DailyHadith>> {
        val query = if (includeInactive) {
            db.collection("dailyHadiths")
        } else {
            db.collection("dailyHadiths").whereEqualTo("active", true)
        }
        return query.snapshots()
            .map { snap ->
                snap.safeToObjects(DailyHadith::class.java)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) handleFirestoreError(root, OperationType.LIST, "dailyHadiths")
                throw root
            }
    }

    fun observeProphetStories(includeInactive: Boolean = false): Flow<List<ProphetStory>> {
        val query = if (includeInactive) {
            db.collection("prophetStories")
        } else {
            db.collection("prophetStories").whereEqualTo("active", true)
        }
        return query.snapshots()
            .map { snap ->
                snap.safeToObjects(ProphetStory::class.java)
                    .sortedBy { it.orderIndex }
            }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error)
                if (auth.currentUser != null) handleFirestoreError(root, OperationType.LIST, "prophetStories")
                throw root
            }
    }
}
