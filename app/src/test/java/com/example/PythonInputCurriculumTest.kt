package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonInputCurriculumTest {

    @Test
    fun fundamentalsModuleIsComplete() {
        val introduction = CourseData.modules.first {
            it.id == "introduction"
        }

        val fundamentals = CourseData.modules.first {
            it.id == "fundamentals"
        }

        assertEquals(4, introduction.lessons.size)
        assertEquals(9, fundamentals.lessons.size)
        assertTrue(CourseData.lessons.size >= 13)
    }

    @Test
    fun inputLessonsHaveWorkingSampleInputs() {

        val ids = listOf(
            "fundamentals-input",
            "fundamentals-conversion"
        )

        for (id in ids) {

            val lesson = requireNotNull(
                CourseData.lessonById(id)
            )

            assertTrue(
                lesson.example.stdinLines.isNotEmpty()
            )

            val result = BeginnerExerciseRunner.execute(
                lesson.example.code,
                lesson.example.stdinLines
            )

            assertTrue("${result.error}", result.isSuccess)

            assertEquals(
                lesson.example.expectedOutput,
                result.stdout
            )
        }
    }
}
