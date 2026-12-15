package com.example

import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonBeginnerExerciseTest {

    @Test
    fun singlePrintWorks() {
        val result = BeginnerExerciseRunner.execute(
            "print(\"Hello, world!\")"
        )

        assertTrue(result.isSuccess)
        assertEquals("Hello, world!", result.stdout)
    }

    @Test
    fun multiplePrintsWork() {
        val result = BeginnerExerciseRunner.execute(
            "print('Ready')\nprint('Set')\nprint('Go')"
        )

        assertTrue(result.isSuccess)
        assertEquals("Ready\nSet\nGo", result.stdout)
    }

    @Test
    fun singleQuotedStringsWork() {
        val result = BeginnerExerciseRunner.execute(
            "print('Python')"
        )

        assertTrue(result.isSuccess)
        assertEquals("Python", result.stdout)
    }

    @Test
    fun commentsAreSupported() {
        val result = BeginnerExerciseRunner.execute(
            "# My program\nprint('Hello')"
        )

        assertTrue(result.isSuccess)
        assertEquals("Hello", result.stdout)
    }

    @Test
    fun unsupportedLoopsAreRejected() {
        val result = BeginnerExerciseRunner.execute(
            "while True:\n    pass"
        )

        assertFalse(result.isSuccess)
        assertEquals(
            "ExerciseRestriction",
            result.error?.type
        )
    }

    @Test
    fun malformedInstructionIsRejected() {
        val result = BeginnerExerciseRunner.execute(
            "print('Hello'"
        )

        assertFalse(result.isSuccess)
    }

    @Test
    fun oversizedCodeIsRejected() {
        val result = BeginnerExerciseRunner.execute(
            "#".repeat(2001)
        )

        assertFalse(result.isSuccess)
    }

    @Test
    fun unrestrictedExpressionsAreRejected() {
        val result = BeginnerExerciseRunner.execute(
            "print('a' * 1000000)"
        )

        assertFalse(result.isSuccess)
    }
}
