package com.example.data.curriculum

import com.example.data.model.QuizDifficulty

object QuestionBank {

    val curatedQuestions: List<QuizQuestion> by lazy {
        QuestionsAlgebraGeometryMath.questions +
            QuestionsPhysicsChemBio.questions +
            QuestionsHistoryGeo.questions +
            QuestionsLanguagesCs.questions +
            QuestionsExtraTests.questions
    }

    val curatedCount: Int
        get() = curatedQuestions.size

    val algebraGeneratedTotalCount: Int
        get() = AlgebraTopic.entries.size * AlgebraQuestionEngine.MAX_QUESTIONS_PER_LESSON

    fun countForSubject(subjectId: String): Int {
        val staticCount = curatedQuestions.count { it.subjectId == subjectId }
        return if (subjectId == "algebra") staticCount + algebraGeneratedTotalCount else staticCount
    }

    fun buildTestSession(
        subjectId: String?,
        lessonId: String? = null,
        difficulty: QuizDifficulty? = null,
        grade: Int? = null,
        questionCount: Int = 10,
        includeGeneratedAlgebra: Boolean = true
    ): List<QuizQuestion> {
        val pool = mutableListOf<QuizQuestion>()

        // 1. Add curated static questions matching filters
        val matchingCurated = curatedQuestions.filter { q ->
            val matchSubject = subjectId == null || subjectId == "all" || q.subjectId == subjectId
            val matchLesson = lessonId == null || q.lessonId == lessonId
            val matchDiff = difficulty == null || q.difficulty == difficulty
            val matchGrade = grade == null || grade == 0 || kotlin.math.abs(q.grade - grade) <= 2
            matchSubject && matchLesson && matchDiff && matchGrade
        }
        pool.addAll(matchingCurated)

        // 2. If Algebra lesson or Algebra subject, include AlgebraQuestionEngine up to 200 per lesson!
        if (includeGeneratedAlgebra && (subjectId == "algebra" || lessonId?.startsWith("alg_") == true)) {
            val topics = if (lessonId != null) {
                AlgebraTopic.entries.filter { it.lessonId == lessonId }
            } else {
                AlgebraTopic.entries.toList()
            }
            for (topic in topics) {
                val gen = AlgebraQuestionEngine.generateForLesson(topic, AlgebraQuestionEngine.MAX_QUESTIONS_PER_LESSON)
                    .filter { difficulty == null || it.difficulty == difficulty }
                pool.addAll(gen)
            }
        }

        // 3. Relax grade/difficulty filter if pool is smaller than requested count
        if (pool.size < questionCount) {
            val fallbackCurated = curatedQuestions.filter { q ->
                val matchSubject = subjectId == null || subjectId == "all" || q.subjectId == subjectId
                val matchLesson = lessonId == null || q.lessonId == lessonId
                matchSubject && matchLesson
            }
            pool.addAll(fallbackCurated)
        }
        if (pool.size < questionCount && lessonId != null && subjectId != null) {
            pool.addAll(curatedQuestions.filter { it.subjectId == subjectId })
        }

        // 4. Deduplicate by prompt and shuffle randomly with zero repeats
        return pool
            .distinctBy { it.prompt }
            .shuffled()
            .take(questionCount.coerceAtLeast(1))
    }

    fun algebraQuestionsForLesson(topic: AlgebraTopic, count: Int = 200): List<QuizQuestion> {
        val curated = curatedQuestions.filter { it.lessonId == topic.lessonId }
        val generated = AlgebraQuestionEngine.generateForLesson(topic, count)
        return (curated + generated).distinctBy { it.prompt }.take(count)
    }
}
