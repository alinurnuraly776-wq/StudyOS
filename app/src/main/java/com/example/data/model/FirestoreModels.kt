package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class NoteColorKey {
    SKY, VIOLET, AMBER, EMERALD, CORAL, INDIGO;

    companion object {
        fun fromRaw(raw: String?): NoteColorKey =
            entries.firstOrNull { it.name == raw } ?: SKY
    }
}

enum class TaskPriority(val labelRu: String) {
    LOW("Низкий"),
    MEDIUM("Средний"),
    HIGH("Высокий");

    companion object {
        fun fromRaw(raw: String?): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class QuizDifficulty(val labelRu: String, val pointsMultiplier: Int) {
    EASY("Базовый", 10),
    MEDIUM("Средний", 15),
    HARD("Олимпиадный", 25);

    companion object {
        fun fromRaw(raw: String?): QuizDifficulty =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Ученик",
    val selectedGrade: Int = 8,
    val totalPoints: Long = 0L,
    val streakDays: Long = 1L,
    val darkModeEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val lastLessonId: String? = null,
    val lastSubjectId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val subjectId: String = "",
    val completed: Boolean = false,
    val practiceScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val subjectTitle: String = "",
    val topicTitle: String = "",
    val difficulty: String = QuizDifficulty.MEDIUM.name,
    val grade: Long = 0L,
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val percentage: Long = 0L,
    val pointsEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val subjectTag: String = "Общее",
    val colorKey: String = NoteColorKey.SKY.name,
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HomeworkTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subjectTitle: String = "Алгебра",
    val dueDateLabel: String = "Сегодня",
    val priority: String = TaskPriority.MEDIUM.name,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CalcHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val expression: String = "",
    val result: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
