package com.example.data.repository

import com.example.data.model.CalcHistoryEntry
import com.example.data.model.HomeworkTask
import com.example.data.model.LessonProgress
import com.example.data.model.NoteColorKey
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizResultRecord
import com.example.data.model.StudyNote
import com.example.data.model.TaskPriority
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface StudyDataRepository {
    suspend fun ensureUserProfile(userId: String, defaultDisplayName: String): Result<Unit>
    fun observeProfile(userId: String): Flow<UserProfile?>
    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>>
    fun observeQuizResults(userId: String): Flow<List<QuizResultRecord>>
    fun observeNotes(userId: String): Flow<List<StudyNote>>
    fun observeHomework(userId: String): Flow<List<HomeworkTask>>
    fun observeCalcHistory(userId: String): Flow<List<CalcHistoryEntry>>

    suspend fun updateGradeAndPreferences(
        userId: String,
        selectedGrade: Int? = null,
        darkModeEnabled: Boolean? = null,
        soundEnabled: Boolean? = null,
        displayName: String? = null
    ): Result<Unit>

    suspend fun recordLastOpenedLesson(userId: String, subjectId: String, lessonId: String): Result<Unit>

    suspend fun markLessonCompleted(
        userId: String,
        lessonId: String,
        subjectId: String,
        practiceScore: Int
    ): Result<Unit>

    suspend fun saveQuizResult(
        userId: String,
        subjectId: String,
        subjectTitle: String,
        topicTitle: String,
        difficulty: QuizDifficulty,
        grade: Int,
        score: Int,
        totalQuestions: Int
    ): Result<Int>

    suspend fun saveNote(
        userId: String,
        noteId: String?,
        title: String,
        content: String,
        subjectTag: String,
        colorKey: NoteColorKey,
        pinned: Boolean
    ): Result<Unit>

    suspend fun toggleNotePin(userId: String, noteId: String, pinned: Boolean): Result<Unit>
    suspend fun deleteNote(userId: String, noteId: String): Result<Unit>

    suspend fun addHomework(
        userId: String,
        title: String,
        subjectTitle: String,
        dueDateLabel: String,
        priority: TaskPriority
    ): Result<Unit>

    suspend fun toggleHomeworkCompleted(userId: String, taskId: String, completed: Boolean): Result<Unit>
    suspend fun deleteHomework(userId: String, taskId: String): Result<Unit>

    suspend fun saveCalcHistory(userId: String, expression: String, result: String): Result<Unit>
    suspend fun clearCalcHistory(userId: String): Result<Unit>
}
