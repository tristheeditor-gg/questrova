package com.example

import com.example.curriculum.CourseData
import com.example.curriculum.LessonEnvironment
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonDevelopmentCurriculumTest {
    private fun verify(code: String, expected: String, input: List<String> = emptyList()) {
        val result = BeginnerExerciseRunner.execute(code, input)
        assertTrue("$code: ${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    @Test fun completeCurriculumPublished() {
        assertEquals(12, CourseData.modules.size)
        assertTrue(CourseData.modules.all { it.lessons.isNotEmpty() })
        assertEquals(110, CourseData.lessons.size)
    }

    @Test fun allDevelopmentExercisesWork() {
        val lessons = CourseData.modules.first { it.id == "development" }.lessons
        assertEquals(12, lessons.size)
        for (lesson in lessons) {
            if (lesson.example.environment == LessonEnvironment.APP_SUBSET) {
                verify(lesson.example.code, lesson.example.expectedOutput, lesson.example.stdinLines)
            }
            for (exercise in listOf(lesson.guidedExercise, lesson.independentExercise)) {
                verify(exercise.solution, exercise.expectedOutput, exercise.stdinLines)
            }
        }
    }

    @Test fun sqliteExamplesAreExternal() {
        for (id in listOf("development-sqlite", "development-crud")) {
            assertEquals(LessonEnvironment.EXTERNAL_PYTHON, CourseData.lessonById(id)?.example?.environment)
        }
    }

    @Test fun budgetBoundary() {
        val code = requireNotNull(CourseData.lessonById("development-capstone")).example.code
        verify(code, "0\nWithin budget", listOf("40", "40"))
    }

    @Test fun budgetDeficit() {
        val code = requireNotNull(CourseData.lessonById("development-capstone")).example.code
        verify(code, "-30\nOver budget", listOf("50", "80"))
    }

    @Test fun reportProducesVirtualFile() {
        val lesson = requireNotNull(CourseData.lessonById("development-reports"))
        val result = BeginnerExerciseRunner.execute(lesson.example.code)
        assertTrue("${result.error}", result.isSuccess)
        assertEquals("Total: 60", result.virtualFiles["report.txt"])
    }

    @Test fun unsupportedExternalModulesRemainRestricted() {
        for (name in listOf("sqlite3", "requests", "urllib", "os", "subprocess")) {
            assertFalse(BeginnerExerciseRunner.execute("import $name").isSuccess)
        }
    }
}
