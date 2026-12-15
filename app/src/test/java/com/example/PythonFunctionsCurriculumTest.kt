package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonFunctionsCurriculumTest {
    private fun verify(code: String, expected: String) {
        val result = BeginnerExerciseRunner.execute(code)
        assertTrue("${result.error}: $code", result.isSuccess)
        assertEquals(expected, result.stdout)
    }
    private fun reject(code: String) {
        val result = BeginnerExerciseRunner.execute(code)
        assertFalse(result.isSuccess)
        assertEquals("ExerciseRestriction", result.error?.type)
    }
    @Test fun moduleContainsTenLessons() {
        assertEquals(10, CourseData.modules.first { it.id == "functions" }.lessons.size)
    }
    @Test fun everyFunctionLessonRunsInRestrictedEditor() {
        for (lesson in CourseData.modules.first { it.id == "functions" }.lessons) {
            verify(lesson.example.code, lesson.example.expectedOutput)
            verify(lesson.guidedExercise.solution, lesson.guidedExercise.expectedOutput)
            verify(lesson.independentExercise.solution, lesson.independentExercise.expectedOutput)
        }
    }
    @Test fun multipleArguments() = verify("def add(a, b):\n    return a + b\nprint(add(3, 4))", "7")
    @Test fun defaultArgument() = verify("def f(n=2):\n    return n * 3\nprint(f())\nprint(f(4))", "6\n12")
    @Test fun localScope() = verify("x = 2\ndef f():\n    x = 9\n    print(x)\nf()\nprint(x)", "9\n2")
    @Test fun earlierFunctionCanBeCalled() = verify("def double(n):\n    return n * 2\ndef quad(n):\n    return double(double(n))\nprint(quad(3))", "12")
    @Test fun recursionIsRestricted() = reject("def f(n):\n    return f(n)\nprint(f(1))")
    @Test fun nestedDefinitionIsRestricted() = reject("def f():\n    def g():\n        print(1)\nf()")
    @Test fun returnOutsideFunctionIsRestricted() = reject("return 1")
    @Test fun duplicateParametersAreRestricted() = reject("def f(x, x):\n    print(x)\nf(1, 2)")
    @Test fun requiredAfterDefaultIsRestricted() = reject("def f(x=1, y):\n    print(y)\nf(1, 2)")
    @Test fun functionReassignmentIsRestricted() = reject("def f():\n    print(1)\nf = 2")
    @Test fun localNameDoesNotLeak() = reject("def f():\n    x = 1\nf()\nprint(x)")
    @Test fun importsRemainRestricted() = reject("def f():\n    import os\nf()")
}
