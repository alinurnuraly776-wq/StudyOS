package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.CalcHistoryEntry
import com.example.data.model.HomeworkTask
import com.example.data.model.LessonProgress
import com.example.data.model.NoteColorKey
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizResultRecord
import com.example.data.model.StudyNote
import com.example.data.model.TaskPriority
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : StudyDataRepository {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Пользователь должен войти через Google.")
    }

    private fun handleStreamError(error: Throwable, operation: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    override suspend fun ensureUserProfile(userId: String, defaultDisplayName: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Mismatched UID" }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = defaultDisplayName.trim().ifEmpty { "Ученик" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "selectedGrade" to 8,
                    "totalPoints" to 0,
                    "streakDays" to 1,
                    "darkModeEnabled" to false,
                    "soundEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.GET, path, uid) }
        )
    }

    override fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/lessonProgress"
        emitAll(
            db.collection("users").document(uid).collection("lessonProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    override fun observeQuizResults(userId: String): Flow<List<QuizResultRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/quizResults"
        emitAll(
            db.collection("users").document(uid).collection("quizResults")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizResultRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    override fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<StudyNote> { it.pinned }
                                .thenByDescending { it.updatedAt?.seconds ?: 0L }
                        )
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    override fun observeHomework(userId: String): Flow<List<HomeworkTask>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/homework"
        emitAll(
            db.collection("users").document(uid).collection("homework")
                .snapshots()
                .map { snap ->
                    snap.toObjects(HomeworkTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<HomeworkTask> { it.completed }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    override fun observeCalcHistory(userId: String): Flow<List<CalcHistoryEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/calcHistory"
        emitAll(
            db.collection("users").document(uid).collection("calcHistory")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CalcHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    override suspend fun updateGradeAndPreferences(
        userId: String,
        selectedGrade: Int?,
        darkModeEnabled: Boolean?,
        soundEnabled: Boolean?,
        displayName: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (selectedGrade != null) updates["selectedGrade"] = selectedGrade.coerceIn(1, 11)
            if (darkModeEnabled != null) updates["darkModeEnabled"] = darkModeEnabled
            if (soundEnabled != null) updates["soundEnabled"] = soundEnabled
            if (displayName != null && displayName.isNotBlank()) {
                updates["displayName"] = displayName.trim().take(80)
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun recordLastOpenedLesson(userId: String, subjectId: String, lessonId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "lastSubjectId" to subjectId.take(40),
                    "lastLessonId" to lessonId.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun markLessonCompleted(
        userId: String,
        lessonId: String,
        subjectId: String,
        practiceScore: Int
    ): Result<Unit> {
        val docPath = "users/$userId/lessonProgress/$lessonId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeLessonId = lessonId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
            val docRef = db.collection("users").document(uid)
                .collection("lessonProgress").document(safeLessonId)
            val existing = docRef.get().await()
            val clampedScore = practiceScore.coerceIn(0, 100)
            if (existing.exists()) {
                val prevScore = (existing.getLong("practiceScore") ?: 0L).toInt()
                docRef.update(
                    mapOf(
                        "completed" to true,
                        "practiceScore" to maxOf(prevScore, clampedScore),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "lessonId" to safeLessonId,
                        "subjectId" to subjectId.take(40),
                        "completed" to true,
                        "practiceScore" to clampedScore,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("users").document(uid).update(
                    mapOf(
                        "totalPoints" to FieldValue.increment(25),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun saveQuizResult(
        userId: String,
        subjectId: String,
        subjectTitle: String,
        topicTitle: String,
        difficulty: QuizDifficulty,
        grade: Int,
        score: Int,
        totalQuestions: Int
    ): Result<Int> {
        val docPath = "users/$userId/quizResults"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTotal = totalQuestions.coerceIn(1, 500)
            val safeScore = score.coerceIn(0, safeTotal)
            val pct = ((safeScore.toDouble() / safeTotal) * 100).toInt().coerceIn(0, 100)
            val points = (safeScore * difficulty.pointsMultiplier).coerceIn(0, 5000)

            val docRef = db.collection("users").document(uid).collection("quizResults").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "subjectId" to subjectId.take(40),
                    "subjectTitle" to subjectTitle.ifBlank { "Предмет" }.take(80),
                    "topicTitle" to topicTitle.ifBlank { "Тест" }.take(120),
                    "difficulty" to difficulty.name,
                    "grade" to grade.coerceIn(0, 11),
                    "score" to safeScore,
                    "totalQuestions" to safeTotal,
                    "percentage" to pct,
                    "pointsEarned" to points,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (points > 0) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "totalPoints" to FieldValue.increment(points.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(points)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun saveNote(
        userId: String,
        noteId: String?,
        title: String,
        content: String,
        subjectTag: String,
        colorKey: NoteColorKey,
        pinned: Boolean
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        require(cleanTitle.isNotEmpty()) { "Заголовок заметки не может быть пустым." }
        val cleanContent = content.trim().take(5000)
        val cleanTag = subjectTag.trim().ifEmpty { "Общее" }.take(40)
        val path = "users/$userId/notes/${noteId ?: "new"}"

        return try {
            val uid = requireUserId()
            check(uid == userId)
            val notesRef = db.collection("users").document(uid).collection("notes")
            if (noteId.isNullOrBlank()) {
                notesRef.document().set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "content" to cleanContent,
                        "subjectTag" to cleanTag,
                        "colorKey" to colorKey.name,
                        "pinned" to pinned,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                notesRef.document(noteId).update(
                    mapOf(
                        "title" to cleanTitle,
                        "content" to cleanContent,
                        "subjectTag" to cleanTag,
                        "colorKey" to colorKey.name,
                        "pinned" to pinned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleNotePin(userId: String, noteId: String, pinned: Boolean): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("notes").document(noteId).update(
                mapOf(
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun addHomework(
        userId: String,
        title: String,
        subjectTitle: String,
        dueDateLabel: String,
        priority: TaskPriority
    ): Result<Unit> {
        val cleanTitle = title.trim().take(150)
        require(cleanTitle.isNotEmpty()) { "Введите текст домашнего задания." }
        val path = "users/$userId/homework"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("homework").document().set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "subjectTitle" to subjectTitle.trim().ifEmpty { "Учёба" }.take(60),
                    "dueDateLabel" to dueDateLabel.trim().ifEmpty { "Сегодня" }.take(40),
                    "priority" to priority.name,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleHomeworkCompleted(userId: String, taskId: String, completed: Boolean): Result<Unit> {
        val path = "users/$userId/homework/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("homework").document(taskId).update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteHomework(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/homework/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("homework").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun saveCalcHistory(userId: String, expression: String, result: String): Result<Unit> {
        val path = "users/$userId/calcHistory"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("calcHistory").document().set(
                mapOf(
                    "userId" to uid,
                    "expression" to expression.take(200),
                    "result" to result.take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun clearCalcHistory(userId: String): Result<Unit> {
        val path = "users/$userId/calcHistory"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docs = db.collection("users").document(uid).collection("calcHistory").get().await()
            val batch = db.batch()
            docs.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
