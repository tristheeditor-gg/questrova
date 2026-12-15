package com.example

import com.example.curriculum.AssessmentScore
import com.example.curriculum.BeginnerAssessment
import com.example.curriculum.BeginnerProjects
import com.example.curriculum.CourseData
import org.junit.Assert.*
import org.junit.Test

class PythonBeginnerAssessmentTest {
    @Test fun contentAndReviewLinksAreValid() {
        assertEquals(20, BeginnerAssessment.questions.size)
        assertEquals(5, BeginnerAssessment.tasks.size)
        assertTrue(BeginnerAssessment.questions.all {
            it.correct in it.options.indices && CourseData.lessonById(it.lessonId) != null
        })
        assertTrue(BeginnerAssessment.tasks.all {
            it.project.cases.size >= 2 && CourseData.lessonById(it.lessonId) != null
        })
    }
    @Test fun referenceProgramsPass() {
        for (task in BeginnerAssessment.tasks) {
            assertTrue(task.project.id, BeginnerProjects.verify(task.project, task.project.solution).all { it.passed })
        }
    }
    @Test fun bothThresholdsRequired() {
        assertTrue(AssessmentScore(16, 4).passed)
        assertFalse(AssessmentScore(15, 5).passed)
        assertFalse(AssessmentScore(20, 3).passed)
        assertFalse(AssessmentScore(21, 5).passed)
    }
    @Test fun perfectAttemptScoresCorrectly() {
        val score = BeginnerAssessment.score(BeginnerAssessment.questions.map { it.correct }, List(5) { true })
        assertEquals(AssessmentScore(20, 5), score)
    }
    @Test fun missingAnswersDoNotEarnPoints() {
        assertEquals(AssessmentScore(0, 0), BeginnerAssessment.score(emptyList(), emptyList()))
    }
    @Test fun wrongAnswersDoNotEarnPoints() {
        val answers = BeginnerAssessment.questions.map { (it.correct + 1) % it.options.size }
        assertEquals(AssessmentScore(0, 0), BeginnerAssessment.score(answers, List(5) { false }))
    }
}
