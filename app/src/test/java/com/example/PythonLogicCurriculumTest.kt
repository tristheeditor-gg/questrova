package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonLogicCurriculumTest {
    private fun verify(code: String, expected: String, input: List<String> = emptyList()) {
        val result = BeginnerExerciseRunner.execute(code, input)
        assertTrue("$code: ${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }
    @Test fun allLogicLessonsWork() {
        val lessons = CourseData.modules.first { it.id == "logic" }.lessons
        assertEquals(10, lessons.size)
        for (lesson in lessons) {
            verify(lesson.example.code, lesson.example.expectedOutput, lesson.example.stdinLines)
            for (exercise in listOf(lesson.guidedExercise, lesson.independentExercise)) {
                verify(exercise.solution, exercise.expectedOutput, exercise.stdinLines)
            }
        }
    }
    @Test fun conditionalAssignmentWorks() = verify("n = 1\nif n == 1:\n    n = 2\nprint(n)", "2")
    @Test fun falseBranchPreservesValue() = verify("n = 1\nif n == 2:\n    n = 3\nprint(n)", "1")
    @Test fun highestNegativeValue() = verify("a = [-9, -2, -5]\nbest = a[0]\nfor n in a:\n    if n > best:\n        best = n\nprint(best)", "-2")
    @Test fun emptyListCount() = verify("a = []\ncount = 0\nfor n in a:\n    if n >= 10:\n        count = count + 1\nprint(count)", "0")
    @Test fun boundaryCount() = verify("a = [9, 10, 11]\ncount = 0\nfor n in a:\n    if n >= 10:\n        count = count + 1\nprint(count)", "2")
    @Test fun importsInsideBranchesRemainRestricted() {
        assertFalse(BeginnerExerciseRunner.execute("if 1 == 1:\n    import os").isSuccess)
    }
    @Test fun recursiveCollectionMutationRemainsRestricted() {
        assertFalse(BeginnerExerciseRunner.execute("a = []\nif 1 == 1:\n    a.append(a)").isSuccess)
    }
    @Test fun loopBudgetStillApplies() {
        val result = BeginnerExerciseRunner.execute("n = 0\nwhile n == 0:\n    if n == 0:\n        n = 0")
        assertEquals("TimeoutError", result.error?.type)
    }
}
