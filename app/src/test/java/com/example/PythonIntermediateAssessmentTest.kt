package com.example

import com.example.curriculum.BeginnerAssessment
import com.example.curriculum.BeginnerProjects
import com.example.curriculum.CourseData
import com.example.curriculum.IntermediateAssessment
import com.example.curriculum.IntermediateAssessmentScore
import org.junit.Assert.*
import org.junit.Test

class PythonIntermediateAssessmentTest {
    @Test fun correctCatalogSizes() {
        assertEquals(30, IntermediateAssessment.questions.size)
        assertEquals(10, IntermediateAssessment.tasks.size)
        assertEquals(20, BeginnerAssessment.questions.size)
        assertEquals(5, BeginnerAssessment.tasks.size)
    }
    @Test fun validReviewLinksAndOptions() {
        for (q in IntermediateAssessment.questions) {
            assertNotNull(q.lessonId, CourseData.lessonById(q.lessonId))
            assertTrue(q.correct in q.options.indices)
            assertEquals(q.options.size, q.options.toSet().size)
            assertTrue(q.explanation.isNotBlank())
        }
        for (task in IntermediateAssessment.tasks) {
            assertNotNull(task.lessonId, CourseData.lessonById(task.lessonId))
            assertTrue(task.project.cases.size >= 3)
        }
    }
    @Test fun allReferenceSolutionsPass() {
        for (task in IntermediateAssessment.tasks) {
            for (result in BeginnerProjects.verify(task.project, task.project.solution)) {
                assertTrue("${task.project.id}: ${result.error}; expected ${result.case.expected}; actual ${result.output}", result.passed)
            }
        }
    }
    @Test fun exactPassingBoundary() {
        assertTrue(IntermediateAssessmentScore(24, 8).passed)
        assertFalse(IntermediateAssessmentScore(23, 10).passed)
        assertFalse(IntermediateAssessmentScore(30, 7).passed)
        assertFalse(IntermediateAssessmentScore(31, 10).passed)
    }
    @Test fun perfectScore() {
        val score = IntermediateAssessment.score(IntermediateAssessment.questions.map { it.correct }, List(10) { true })
        assertEquals(IntermediateAssessmentScore(30, 10), score)
        assertTrue(score.passed)
    }
    @Test fun missingAnswersAreNotAwardedPoints() {
        assertEquals(IntermediateAssessmentScore(0, 0), IntermediateAssessment.score(emptyList(), emptyList()))
    }
    @Test fun beginnerThresholdUnchanged() {
        assertTrue(com.example.curriculum.AssessmentScore(16, 4).passed)
        assertFalse(com.example.curriculum.AssessmentScore(15, 5).passed)
    }

    @Test fun scalarVariableAppendWorks() {
        val result = com.example.python.BeginnerExerciseRunner.execute("a = int(input())\nvalues = []\nvalues.append(a)\nprint(values[0])", listOf("7"))
        assertTrue("${result.error}", result.isSuccess)
        assertEquals("7", result.stdout)
    }
    @Test fun collectionAliasAppendRemainsRestricted() {
        val result = com.example.python.BeginnerExerciseRunner.execute("a = []\nb = a\na.append(b)")
        assertFalse(result.isSuccess)
        assertEquals("ExerciseRestriction", result.error?.type)
    }
}
