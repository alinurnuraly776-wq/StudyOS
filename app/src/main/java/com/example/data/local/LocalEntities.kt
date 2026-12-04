package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "local_accounts",
    indices = [Index(value = ["usernameLower"], unique = true)]
)
data class LocalAccountEntity(
    @PrimaryKey val userId: String,
    val username: String,
    val usernameLower: String,
    val displayName: String,
    val passwordSalt: String,
    val passwordHash: String,
    val selectedGrade: Int = 8,
    val totalPoints: Long = 0L,
    val streakDays: Long = 1L,
    val darkModeEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val lastLessonId: String? = null,
    val lastSubjectId: String? = null,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "local_lesson_progress")
data class LocalLessonProgressEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val lessonId: String,
    val subjectId: String,
    val completed: Boolean,
    val practiceScore: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "local_quiz_results")
data class LocalQuizResultEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subjectId: String,
    val subjectTitle: String,
    val topicTitle: String,
    val difficulty: String,
    val grade: Long,
    val score: Long,
    val totalQuestions: Long,
    val percentage: Long,
    val pointsEarned: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "local_notes")
data class LocalNoteEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val content: String,
    val subjectTag: String,
    val colorKey: String,
    val pinned: Boolean,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "local_homework")
data class LocalHomeworkEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val subjectTitle: String,
    val dueDateLabel: String,
    val priority: String,
    val completed: Boolean,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

@Entity(tableName = "local_calc_history")
data class LocalCalcHistoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val expression: String,
    val result: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
)
