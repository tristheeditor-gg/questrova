package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonVirtualFilesTest {
    @Test fun allFileLessonsWork() {
        val lessons = CourseData.modules.first { it.id == "files" }.lessons
        assertEquals(10, lessons.size)
        for (lesson in lessons) {
            val example = BeginnerExerciseRunner.execute(lesson.example.code, lesson.example.stdinLines)
            assertTrue(lesson.id + ": " + example.error, example.isSuccess)
            assertEquals(lesson.example.expectedOutput, example.stdout)
            for (exercise in listOf(lesson.guidedExercise, lesson.independentExercise)) {
                val result = BeginnerExerciseRunner.execute(exercise.solution, exercise.stdinLines)
                assertTrue(lesson.id + ": " + result.error, result.isSuccess)
                assertEquals(exercise.expectedOutput, result.stdout)
            }
        }
    }
    @Test fun fileSnapshotContainsWrittenText() {
        val result = BeginnerExerciseRunner.execute("f = open('a.txt', 'w')\nf.write('Hello')\nf.close()")
        assertTrue(result.isSuccess)
        assertEquals("Hello", result.virtualFiles["a.txt"])
    }
    @Test fun newRunStartsEmpty() {
        BeginnerExerciseRunner.execute("f = open('a.txt', 'w')\nf.write('Hello')")
        assertEquals("FileNotFoundError", BeginnerExerciseRunner.execute("f = open('a.txt', 'r')").error?.type)
    }
    @Test fun realPathsRejected() {
        for (path in listOf("../notes.txt", "/sdcard/notes.txt", "folder/notes.txt")) {
            assertEquals("ValueError", BeginnerExerciseRunner.execute("f = open('$path', 'w')").error?.type)
        }
    }
    @Test fun closedHandleRejectsWrite() {
        assertEquals("ValueError", BeginnerExerciseRunner.execute("f = open('a.txt', 'w')\nf.close()\nf.write('x')").error?.type)
    }
    @Test fun readOnlyHandleRejectsWrite() {
        assertEquals("ValueError", BeginnerExerciseRunner.execute("f = open('a.txt', 'w')\nf.close()\nf = open('a.txt', 'r')\nf.write('x')").error?.type)
    }
    @Test fun oversizedFileRejected() {
        assertEquals("ResourceLimitError", BeginnerExerciseRunner.execute("f = open('a.txt', 'w')\nf.write('x' * 9000)").error?.type)
    }
    @Test fun fileCountBounded() {
        val code = (1..17).joinToString("\n") { "f = open('file" + it + ".txt', 'w')" }
        assertEquals("ResourceLimitError", BeginnerExerciseRunner.execute(code).error?.type)
    }
    @Test fun invalidModeRejected() {
        assertEquals("ValueError", BeginnerExerciseRunner.execute("f = open('a.txt', 'rb')").error?.type)
    }
    @Test fun importsStillRestricted() {
        assertFalse(BeginnerExerciseRunner.execute("import os").isSuccess)
    }
}
