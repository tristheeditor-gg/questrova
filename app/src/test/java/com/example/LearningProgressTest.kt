package com.example

import com.example.data.LearningActivity
import com.example.data.LessonProgress
import org.junit.Assert.*
import org.junit.Test

class LearningProgressTest {
    @Test fun newLessonIsIncomplete() {
        assertFalse(LessonProgress().completed)
    }

    @Test fun twoActivitiesAreInsufficient() {
        val progress = LessonProgress()
            .pass(LearningActivity.GUIDED)
            .pass(LearningActivity.INDEPENDENT)
        assertFalse(progress.completed)
    }

    @Test fun allThreeActivitiesCompleteLesson() {
        val progress = LearningActivity.entries.fold(LessonProgress()) { state, activity ->
            state.pass(activity)
        }
        assertTrue(progress.completed)
    }

    @Test fun repeatedPassDoesNotIncreaseCount() {
        val progress = LessonProgress().pass(LearningActivity.GUIDED).pass(LearningActivity.GUIDED)
        assertEquals(1, progress.passed.size)
        assertFalse(progress.completed)
    }
}
