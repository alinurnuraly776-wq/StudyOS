package com.example.data.local

import com.example.data.model.CalcHistoryEntry
import com.example.data.model.HomeworkTask
import com.example.data.model.LessonProgress
import com.example.data.model.NoteColorKey
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizResultRecord
import com.example.data.model.StudyNote
import com.example.data.model.TaskPriority
import com.example.data.model.UserProfile
import com.example.data.repository.StudyDataRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import java.util.UUID

class LocalStudyRepository(
    private val dao: StudyLocalDao
) : StudyDataRepository {

    private fun toTimestamp(ms: Long): Timestamp = Timestamp(Date(ms))

    override suspend fun ensureUserProfile(userId: String, defaultDisplayName: String): Result<Unit> {
        return try {
            val existing = dao.getAccountById(userId)
            if (existing == null) {
                Result.failure(IllegalStateException("Локальный профиль не найден"))
            } else {
                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeProfile(userId: String): Flow<UserProfile?> =
        dao.observeAccount(userId).map { entity ->
            entity?.let {
                UserProfile(
                    id = it.userId,
                    userId = it.userId,
                    displayName = it.displayName,
                    selectedGrade = it.selectedGrade,
                    totalPoints = it.totalPoints,
                    streakDays = it.streakDays,
                    darkModeEnabled = it.darkModeEnabled,
                    soundEnabled = it.soundEnabled,
                    lastLessonId = it.lastLessonId,
                    lastSubjectId = it.lastSubjectId,
                    createdAt = toTimestamp(it.createdAtMs),
                    updatedAt = toTimestamp(it.updatedAtMs)
                )
            }
        }

    override fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> =
        dao.observeLessonProgress(userId).map { list ->
            list.map {
                LessonProgress(
                    id = it.id,
                    userId = it.userId,
                    lessonId = it.lessonId,
                    subjectId = it.subjectId,
                    completed = it.completed,
                    practiceScore = it.practiceScore,
                    createdAt = toTimestamp(it.createdAtMs),
                    updatedAt = toTimestamp(it.updatedAtMs)
                )
            }
        }

    override fun observeQuizResults(userId: String): Flow<List<QuizResultRecord>> =
        dao.observeQuizResults(userId).map { list ->
            list.map {
                QuizResultRecord(
                    id = it.id,
                    userId = it.userId,
                    subjectId = it.subjectId,
                    subjectTitle = it.subjectTitle,
                    topicTitle = it.topicTitle,
                    difficulty = it.difficulty,
                    grade = it.grade,
                    score = it.score,
                    totalQuestions = it.totalQuestions,
                    percentage = it.percentage,
                    pointsEarned = it.pointsEarned,
                    createdAt = toTimestamp(it.createdAtMs),
                    updatedAt = toTimestamp(it.updatedAtMs)
                )
            }
        }

    override fun observeNotes(userId: String): Flow<List<StudyNote>> =
        dao.observeNotes(userId).map { list ->
            list.map {
                StudyNote(
                    id = it.id,
                    userId = it.userId,
                    title = it.title,
                    content = it.content,
                    subjectTag = it.subjectTag,
                    colorKey = it.colorKey,
                    pinned = it.pinned,
                    createdAt = toTimestamp(it.createdAtMs),
                    updatedAt = toTimestamp(it.updatedAtMs)
                )
            }
        }

    override fun observeHomework(userId: String): Flow<List<HomeworkTask>> =
        dao.observeHomework(userId).map { list ->
            list.map {
                HomeworkTask(
                    id = it.id,
                    userId = it.userId,
                    title = it.title,
                    subjectTitle = it.subjectTitle,
                    dueDateLabel = it.dueDateLabel,
                    priority = it.priority,
                    completed = it.completed,
                    createdAt = toTimestamp(it.createdAtMs),
                    updatedAt = toTimestamp(it.updatedAtMs)
                )
            }
        }

    override fun observeCalcHistory(userId: String): Flow<List<CalcHistoryEntry>> =
        dao.observeCalcHistory(userId).map { list ->
            list.map {
                CalcHistoryEntry(
                    id = it.id,
                    userId = it.userId,
                    expression = it.expression,
                    result = it.result,
                    createdAt = toTimestamp(it.createdAtMs),
                    updatedAt = toTimestamp(it.updatedAtMs)
                )
            }
        }

    override suspend fun updateGradeAndPreferences(
        userId: String,
        selectedGrade: Int?,
        darkModeEnabled: Boolean?,
        soundEnabled: Boolean?,
        displayName: String?
    ): Result<Unit> = runCatchingLocal {
        dao.updateAccountPreferences(
            userId = userId,
            selectedGrade = selectedGrade?.coerceIn(1, 11),
            darkModeEnabled = darkModeEnabled,
            soundEnabled = soundEnabled,
            displayName = displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
            updatedAtMs = System.currentTimeMillis()
        )
    }

    override suspend fun recordLastOpenedLesson(userId: String, subjectId: String, lessonId: String): Result<Unit> =
        runCatchingLocal {
            dao.updateLastLesson(
                userId = userId,
                subjectId = subjectId.take(40),
                lessonId = lessonId.take(80),
                updatedAtMs = System.currentTimeMillis()
            )
        }

    override suspend fun markLessonCompleted(
        userId: String,
        lessonId: String,
        subjectId: String,
        practiceScore: Int
    ): Result<Unit> = runCatchingLocal {
        val safeLessonId = lessonId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
        val rowId = "${userId}_$safeLessonId"
        val now = System.currentTimeMillis()
        val clampedScore = practiceScore.coerceIn(0, 100).toLong()
        val existing = dao.getLessonProgress(rowId)
        if (existing != null) {
            dao.upsertLessonProgress(
                existing.copy(
                    completed = true,
                    practiceScore = maxOf(existing.practiceScore, clampedScore),
                    updatedAtMs = now
                )
            )
        } else {
            dao.upsertLessonProgress(
                LocalLessonProgressEntity(
                    id = rowId,
                    userId = userId,
                    lessonId = safeLessonId,
                    subjectId = subjectId.take(40),
                    completed = true,
                    practiceScore = clampedScore,
                    createdAtMs = now,
                    updatedAtMs = now
                )
            )
            dao.incrementPoints(userId, 25L, now)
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
        return try {
            val safeTotal = totalQuestions.coerceIn(1, 500)
            val safeScore = score.coerceIn(0, safeTotal)
            val pct = ((safeScore.toDouble() / safeTotal) * 100).toInt().coerceIn(0, 100)
            val points = (safeScore * difficulty.pointsMultiplier).coerceIn(0, 5000)
            val now = System.currentTimeMillis()

            dao.insertQuizResult(
                LocalQuizResultEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    subjectId = subjectId.take(40),
                    subjectTitle = subjectTitle.ifBlank { "Предмет" }.take(80),
                    topicTitle = topicTitle.ifBlank { "Тест" }.take(120),
                    difficulty = difficulty.name,
                    grade = grade.coerceIn(0, 11).toLong(),
                    score = safeScore.toLong(),
                    totalQuestions = safeTotal.toLong(),
                    percentage = pct.toLong(),
                    pointsEarned = points.toLong(),
                    createdAtMs = now,
                    updatedAtMs = now
                )
            )
            if (points > 0) {
                dao.incrementPoints(userId, points.toLong(), now)
            }
            Result.success(points)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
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
    ): Result<Unit> = runCatchingLocal {
        val cleanTitle = title.trim().take(120)
        require(cleanTitle.isNotEmpty()) { "Заголовок заметки не может быть пустым." }
        val cleanContent = content.trim().take(5000)
        val cleanTag = subjectTag.trim().ifEmpty { "Общее" }.take(40)
        val now = System.currentTimeMillis()
        val existing = noteId?.takeIf { it.isNotBlank() }?.let { dao.getNoteById(userId, it) }

        dao.upsertNote(
            LocalNoteEntity(
                id = existing?.id ?: UUID.randomUUID().toString(),
                userId = userId,
                title = cleanTitle,
                content = cleanContent,
                subjectTag = cleanTag,
                colorKey = colorKey.name,
                pinned = pinned,
                createdAtMs = existing?.createdAtMs ?: now,
                updatedAtMs = now
            )
        )
    }

    override suspend fun toggleNotePin(userId: String, noteId: String, pinned: Boolean): Result<Unit> =
        runCatchingLocal {
            dao.setNotePinned(userId, noteId, pinned, System.currentTimeMillis())
        }

    override suspend fun deleteNote(userId: String, noteId: String): Result<Unit> =
        runCatchingLocal {
            dao.deleteNote(userId, noteId)
        }

    override suspend fun addHomework(
        userId: String,
        title: String,
        subjectTitle: String,
        dueDateLabel: String,
        priority: TaskPriority
    ): Result<Unit> = runCatchingLocal {
        val cleanTitle = title.trim().take(150)
        require(cleanTitle.isNotEmpty()) { "Введите текст домашнего задания." }
        val now = System.currentTimeMillis()
        dao.insertHomework(
            LocalHomeworkEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                title = cleanTitle,
                subjectTitle = subjectTitle.trim().ifEmpty { "Учёба" }.take(60),
                dueDateLabel = dueDateLabel.trim().ifEmpty { "Сегодня" }.take(40),
                priority = priority.name,
                completed = false,
                createdAtMs = now,
                updatedAtMs = now
            )
        )
    }

    override suspend fun toggleHomeworkCompleted(userId: String, taskId: String, completed: Boolean): Result<Unit> =
        runCatchingLocal {
            dao.setHomeworkCompleted(userId, taskId, completed, System.currentTimeMillis())
        }

    override suspend fun deleteHomework(userId: String, taskId: String): Result<Unit> =
        runCatchingLocal {
            dao.deleteHomework(userId, taskId)
        }

    override suspend fun saveCalcHistory(userId: String, expression: String, result: String): Result<Unit> =
        runCatchingLocal {
            val now = System.currentTimeMillis()
            dao.insertCalcHistory(
                LocalCalcHistoryEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    expression = expression.take(200),
                    result = result.take(100),
                    createdAtMs = now,
                    updatedAtMs = now
                )
            )
        }

    override suspend fun clearCalcHistory(userId: String): Result<Unit> =
        runCatchingLocal {
            dao.clearCalcHistory(userId)
        }

    private inline fun runCatchingLocal(block: () -> Unit): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
