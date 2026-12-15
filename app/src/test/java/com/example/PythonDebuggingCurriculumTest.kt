package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonDebuggingCurriculumTest {
    private fun verify(code: String, expected: String, input: List<String> = emptyList()) {
        val result = BeginnerExerciseRunner.execute(code, input)
        assertTrue("${result.error}: $code", result.isSuccess)
        assertEquals(expected, result.stdout)
    }
    @Test fun moduleContainsTenLessons() {
        assertEquals(10, CourseData.modules.first { it.id == "debugging" }.lessons.size)
    }
    @Test fun allDebuggingLessonsRunInRestrictedEditor() {
        for (lesson in CourseData.modules.first { it.id == "debugging" }.lessons) {
            verify(lesson.example.code, lesson.example.expectedOutput, lesson.example.stdinLines)
            verify(lesson.guidedExercise.solution, lesson.guidedExercise.expectedOutput, lesson.guidedExercise.stdinLines)
            verify(lesson.independentExercise.solution, lesson.independentExercise.expectedOutput, lesson.independentExercise.stdinLines)
        }
    }
    @Test fun matchingHandlerRuns() = verify("try:\n    print(1 / 0)\nexcept ZeroDivisionError:\n    print('Handled')", "Handled")
    @Test fun nonMatchingHandlerDoesNotRun() {
        val result = BeginnerExerciseRunner.execute("try:\n    print(1 / 0)\nexcept ValueError:\n    print('Wrong')")
        assertFalse(result.isSuccess)
        assertEquals("ZeroDivisionError", result.error?.type)
    }
    @Test fun successfulTrySkipsHandler() = verify("try:\n    print(3)\nexcept ValueError:\n    print('Wrong')", "3")
    @Test fun invalidInputIsHandled() = verify("try:\n    print(int(input()))\nexcept ValueError:\n    print('Invalid')", "Invalid", listOf("abc"))
    @Test fun validInputIsConverted() = verify("try:\n    print(int(input()))\nexcept ValueError:\n    print('Invalid')", "42", listOf("42"))
    @Test fun generalHandlerWorks() = verify("try:\n    print(1 / 0)\nexcept Exception:\n    print('Handled')", "Handled")
    @Test fun bareHandlerWorks() = verify("try:\n    print(1 / 0)\nexcept:\n    print('Handled')", "Handled")
    @Test fun orphanHandlerIsRejected() {
        assertFalse(BeginnerExerciseRunner.execute("except ValueError:\n    print(1)").isSuccess)
    }
    @Test fun unknownHandlerIsRestricted() {
        val result = BeginnerExerciseRunner.execute("try:\n    print(1)\nexcept UnknownError:\n    print(2)")
        assertEquals("ExerciseRestriction", result.error?.type)
    }
    @Test fun timeoutCannotBeCaught() {
        val result = BeginnerExerciseRunner.execute("try:\n    n = 0\n    while n == 0:\n        n = 0\nexcept Exception:\n    print('Caught')")
        assertFalse(result.isSuccess)
        assertEquals("TimeoutError", result.error?.type)
        assertFalse(result.stdout.contains("Caught"))
    }
    @Test fun resourceLimitCannotBeCaught() {
        val result = BeginnerExerciseRunner.execute("try:\n    print('x' * 100000)\nexcept:\n    print('Caught')")
        assertFalse(result.isSuccess)
        assertEquals("ResourceLimitError", result.error?.type)
        assertFalse(result.stdout.contains("Caught"))
    }
}
