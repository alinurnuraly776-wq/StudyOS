package com.example

import com.example.core.CalculatorEngine
import com.example.data.curriculum.AlgebraQuestionEngine
import com.example.data.curriculum.AlgebraTopic
import com.example.data.curriculum.FlashcardsAndFormulasCatalog
import com.example.data.curriculum.QuestionBank
import com.example.data.curriculum.SubjectsCatalog
import com.example.data.curriculum.UnitCategory
import com.example.data.curriculum.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyOsCoreTest {

    @Test
    fun calculatorEngineEvaluatesComplexExpressions() {
        assertEquals("14", CalculatorEngine.evaluate("2 + 3 * 4").getOrNull())
        assertEquals("20", CalculatorEngine.evaluate("(2 + 3) * 4").getOrNull())
        assertEquals("50", CalculatorEngine.evaluate("200 * 25%").getOrNull())
        assertEquals("3.75", CalculatorEngine.evaluate("15 ÷ 4").getOrNull())
        assertTrue(CalculatorEngine.evaluate("10 / 0").isFailure)
    }

    @Test
    fun unitConverterEngineConvertsAccurately() {
        assertEquals(1500.0, UnitConverterEngine.convert(UnitCategory.LENGTH, 1.5, "km", "m"), 1e-6)
        assertEquals(212.0, UnitConverterEngine.convert(UnitCategory.TEMPERATURE, 100.0, "c", "f"), 1e-6)
        assertEquals(1024.0, UnitConverterEngine.convert(UnitCategory.DATA, 1.0, "mb", "kb"), 1e-6)
        assertEquals(36.0, UnitConverterEngine.convert(UnitCategory.SPEED, 10.0, "ms", "kmh"), 1e-6)
    }

    @Test
    fun curriculumHasAll12SubjectsAndExpandedQuestionBank() {
        assertEquals(12, SubjectsCatalog.subjects.size)
        assertTrue(
            "Expected >= 40 lessons, got ${SubjectsCatalog.lessons.size}",
            SubjectsCatalog.lessons.size >= 40
        )
        assertTrue(
            "Expected >= 720 curated questions, got ${QuestionBank.curatedCount}",
            QuestionBank.curatedCount >= 720
        )
        assertTrue(FlashcardsAndFormulasCatalog.flashcards.size >= 30)
        assertTrue(FlashcardsAndFormulasCatalog.formulas.size >= 12)

        QuestionBank.curatedQuestions.forEach { q ->
            assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
            assertTrue("Question ${q.id} valid index", q.correctIndex in 0..3)
            assertTrue("Question ${q.id} prompt not blank", q.prompt.isNotBlank())
        }

        val session = QuestionBank.buildTestSession(subjectId = "all", questionCount = 30)
        assertEquals(30, session.size)
        assertEquals(30, session.map { it.prompt }.distinct().size)
    }

    @Test
    fun algebraQuestionEngineGenerates200DistinctQuestionsPerLesson() {
        AlgebraTopic.entries.forEach { topic ->
            val generated = AlgebraQuestionEngine.generateForLesson(topic, 200)
            assertEquals("Topic $topic must generate 200 items", 200, generated.size)
            assertEquals(
                "Topic $topic prompts must be unique",
                200,
                generated.map { it.prompt }.distinct().size
            )
            generated.forEach { q ->
                assertEquals(4, q.options.size)
                assertTrue(q.correctIndex in 0..3)
                assertEquals(4, q.options.distinct().size)
            }
        }
    }
}
