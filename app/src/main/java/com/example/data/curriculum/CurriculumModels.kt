package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.data.model.QuizDifficulty

enum class AlgebraTopic(val titleRu: String, val lessonId: String) {
    LINEAR_EQUATIONS("Линейные уравнения", "alg_linear"),
    QUADRATIC_EQUATIONS("Квадратные уравнения и теорема Виета", "alg_quadratic"),
    EXPRESSIONS_IDENTITIES("Выражения и формулы сокращённого умножения", "alg_expressions"),
    FRACTIONS_PROPORTIONS("Дроби и пропорции", "alg_fractions"),
    PERCENTAGES("Проценты и текстовые задачи", "alg_percent"),
    FUNCTIONS_GRAPHS("Функции и графики", "alg_functions"),
    POWERS_ROOTS("Степени и квадратные корни", "alg_powers"),
    INEQUALITIES_PROGRESSIONS("Неравенства и прогрессии", "alg_progressions")
}

data class SubjectInfo(
    val id: String,
    val title: String,
    val shortTitle: String,
    val description: String,
    val accentColor: Color,
    val grades: List<Int>,
    val categoryTag: String
)

data class LessonStep(
    val title: String,
    val expression: String,
    val explanation: String
)

data class PracticeTask(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val hint: String,
    val solutionSteps: List<String>
)

data class LessonContent(
    val id: String,
    val subjectId: String,
    val grade: Int,
    val title: String,
    val durationMinutes: Int,
    val summary: String,
    val theorySections: List<Pair<String, String>>,
    val workedExampleTitle: String,
    val workedExampleProblem: String,
    val workedExampleSteps: List<LessonStep>,
    val practiceTasks: List<PracticeTask>,
    val algebraTopic: AlgebraTopic? = null
)

data class QuizQuestion(
    val id: String,
    val subjectId: String,
    val lessonId: String? = null,
    val grade: Int = 8,
    val difficulty: QuizDifficulty = QuizDifficulty.MEDIUM,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val isGenerated: Boolean = false
)

data class DictionaryEntry(
    val id: String,
    val term: String,
    val subjectTitle: String,
    val definition: String,
    val formulaOrExample: String
)
