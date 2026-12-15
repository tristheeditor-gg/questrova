package com.example

import com.example.curriculum.CourseData
import com.example.curriculum.LessonEnvironment
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonBeginnerCurriculumTest {

    @Test
    fun allPublishedExercisesWorkInEmbeddedRunner() {

        for (lesson in CourseData.lessons.filter {
            it.example.environment == LessonEnvironment.APP_SUBSET
        }) {
            val programs = listOf(
                Triple(lesson.example.code, lesson.example.expectedOutput, lesson.example.stdinLines),
                Triple(lesson.guidedExercise.solution, lesson.guidedExercise.expectedOutput, lesson.guidedExercise.stdinLines),
                Triple(lesson.independentExercise.solution, lesson.independentExercise.expectedOutput, lesson.independentExercise.stdinLines)
            )

            for ((code, expected, inputs) in programs) {
                val result = BeginnerExerciseRunner.execute(code, inputs)

                assertTrue(
                    "${lesson.id}: ${result.error}",
                    result.isSuccess
                )

                assertEquals(
                    lesson.id,
                    expected,
                    result.stdout
                )
            }
        }
    }

    @Test
    fun variablesWork() {
        val result = BeginnerExerciseRunner.execute(
            "name = 'Alex'\nprint(name)"
        )
        assertTrue(result.isSuccess)
        assertEquals("Alex", result.stdout)
    }

    @Test
    fun numbersWork() {
        val result = BeginnerExerciseRunner.execute(
            "age = 20\nheight = 1.75\nprint(age)\nprint(height)"
        )
        assertTrue(result.isSuccess)
        assertEquals("20\n1.75", result.stdout)
    }

    @Test
    fun inlineCommentsWork() {
        val result = BeginnerExerciseRunner.execute(
            "print('Hello') # greeting"
        )
        assertTrue(result.isSuccess)
        assertEquals("Hello", result.stdout)
    }

    @Test
    fun printCannotBeOverwritten() {
        val result = BeginnerExerciseRunner.execute(
            "print = 'hello'"
        )
        assertFalse(result.isSuccess)
    }

    @Test
    fun unrestrictedAssignmentsAreRejected() {
        val result = BeginnerExerciseRunner.execute(
            "x = 'a' * 1000000"
        )
        assertFalse(result.isSuccess)
    }
}
