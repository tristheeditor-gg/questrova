package com.example

import com.example.curriculum.CourseData
import com.example.curriculum.LessonEnvironment
import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class CourseDataTest {
    @Test
    fun `course has unique stable IDs and prerequisites precede their lessons`() {
        assertEquals(12, CourseData.modules.size)
        val ids = CourseData.modules.map { it.id } + CourseData.lessons.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.matches(Regex("[a-z][a-z0-9-]*")) })
        val seen = mutableSetOf<String>()
        CourseData.lessons.forEach { lesson ->
            assertTrue("Missing or forward prerequisite in ${lesson.id}", seen.containsAll(lesson.prerequisiteIds))
            seen.add(lesson.id)
            assertSame(lesson, CourseData.lessonById(lesson.id))
        }
        assertNull(CourseData.lessonById("missing-lesson"))
    }

    @Test
    fun `published lessons contain every mandatory teaching section and meaningful feedback`() {
        assertTrue(CourseData.lessons.isNotEmpty())
        for (lesson in CourseData.lessons) {
            val requiredText = listOf(lesson.title, lesson.objective, lesson.whyItMatters,
                lesson.explanation, lesson.syntax, lesson.example.code, lesson.example.expectedOutput,
                lesson.summary, lesson.realWorldApplication)
            assertTrue("Blank section in ${lesson.id}", requiredText.all { it.isNotBlank() })
            assertEquals(lesson.example.code.lines().size, lesson.example.lineExplanations.size)
            assertTrue(lesson.example.lineExplanations.all { it.isNotBlank() })
            assertTrue(lesson.example.executionSteps.isNotEmpty())
            assertTrue(lesson.example.executionSteps.all { it.isNotBlank() })
            assertTrue(lesson.commonMistakes.isNotEmpty())
            assertTrue(lesson.commonMistakes.all { it.isNotBlank() })
            for (exercise in listOf(lesson.guidedExercise, lesson.independentExercise)) {
                assertEquals(3, exercise.hints.size)
                assertTrue(exercise.hints.all { it.isNotBlank() })
                assertTrue(listOf(exercise.prompt, exercise.solution, exercise.solutionExplanation,
                    exercise.expectedOutput).all { it.isNotBlank() })
            }
            val check = lesson.knowledgeCheck
            assertTrue(check.question.isNotBlank())
            assertTrue(check.options.size >= 2)
            assertTrue(check.correctIndex in check.options.indices)
            assertEquals(check.options.size, check.feedback.size)
            assertTrue(check.options.all { it.isNotBlank() })
            assertTrue(check.feedback.all { it.isNotBlank() })
        }
    }

    @Test
    fun `in-app examples and both exercise solutions produce documented output`() {
        val interpreter = PythonInterpreter()
        for (lesson in CourseData.lessons.filter { it.example.environment == LessonEnvironment.APP_SUBSET }) {
            val programs = listOf(Triple(lesson.example.code, lesson.example.expectedOutput, lesson.example.stdinLines),
                Triple(lesson.guidedExercise.solution, lesson.guidedExercise.expectedOutput, lesson.guidedExercise.stdinLines),
                Triple(lesson.independentExercise.solution, lesson.independentExercise.expectedOutput, lesson.independentExercise.stdinLines))
            for ((code, expected, inputs) in programs) {
                val result = interpreter.execute(code, inputs)
                assertTrue("${lesson.id}: ${result.error}", result.isSuccess)
                assertEquals(expected, result.stdout)
            }
        }
    }
}
