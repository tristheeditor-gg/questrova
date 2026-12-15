package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonLoopsTest {

    private fun verify(code: String, expected: String) {

        val result = BeginnerExerciseRunner.execute(code)

        assertTrue("${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    private fun reject(code: String) {

        val result = BeginnerExerciseRunner.execute(code)

        assertFalse(result.isSuccess)
        assertEquals("ExerciseRestriction", result.error?.type)
    }

    @Test
    fun whileLoopWorks() {
        verify(
            "n = 1\nwhile n <= 3:\n    print(n)\n    n = n + 1",
            "1\n2\n3"
        )
    }

    @Test
    fun countdownWorks() {
        verify(
            "n = 3\nwhile n > 0:\n    print(n)\n    n = n - 1",
            "3\n2\n1"
        )
    }

    @Test
    fun falseWhileConditionSkipsBody() {
        verify(
            "while False:\n    print('No')\nprint('Done')",
            "Done"
        )
    }

    @Test
    fun forLoopWorks() {
        verify(
            "for n in range(3):\n    print(n)",
            "0\n1\n2"
        )
    }

    @Test
    fun rangeStartAndStopWork() {
        verify(
            "for n in range(1, 4):\n    print(n)",
            "1\n2\n3"
        )
    }

    @Test
    fun rangeStepWorks() {
        verify(
            "for n in range(2, 7, 2):\n    print(n)",
            "2\n4\n6"
        )
    }

    @Test
    fun negativeRangeStepWorks() {
        verify(
            "for n in range(3, 0, -1):\n    print(n)",
            "3\n2\n1"
        )
    }

    @Test
    fun breakWorks() {
        verify(
            "for n in range(5):\n    if n == 2:\n        break\n    print(n)",
            "0\n1"
        )
    }

    @Test
    fun continueWorks() {
        verify(
            "for n in range(4):\n    if n == 2:\n        continue\n    print(n)",
            "0\n1\n3"
        )
    }

    @Test
    fun nestedLoopsWork() {
        verify(
            "for a in range(1, 3):\n    for b in range(1, 3):\n        print(a * b)",
            "1\n2\n2\n4"
        )
    }

    @Test
    fun breakOutsideLoopIsRejected() {
        reject("break")
    }

    @Test
    fun continueOutsideLoopIsRejected() {
        reject("continue")
    }

    @Test
    fun invalidLoopIndentationIsRejected() {
        reject("for n in range(3):\nprint(n)")
    }

    @Test
    fun excessiveNestingIsRejected() {
        reject(
            "for a in range(2):\n    for b in range(2):\n        for c in range(2):\n            print(c)"
        )
    }

    @Test
    fun nonTerminatingLoopHitsExecutionLimit() {

        val result = BeginnerExerciseRunner.execute(
            "n = 0\nwhile n == 0:\n    n = 0"
        )

        assertFalse(result.isSuccess)
        assertEquals("TimeoutError", result.error?.type)
    }

    @Test
    fun beginnerCurriculumIsComplete() {

        val loops = CourseData.modules.first {
            it.id == "loops"
        }

        assertEquals(5, loops.lessons.size)
        assertTrue(CourseData.lessons.size >= 24)
    }
}
