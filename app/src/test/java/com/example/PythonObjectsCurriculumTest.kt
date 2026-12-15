package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class PythonObjectsCurriculumTest {
    private fun verify(code: String, expected: String) {
        val result = BeginnerExerciseRunner.execute(code)
        assertTrue("$code: ${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    @Test fun allObjectLessonsWork() {
        val lessons = CourseData.modules.first { it.id == "objects" }.lessons
        assertEquals(12, lessons.size)
        for (lesson in lessons) {
            verify(lesson.example.code, lesson.example.expectedOutput)
            verify(lesson.guidedExercise.solution, lesson.guidedExercise.expectedOutput)
            verify(lesson.independentExercise.solution, lesson.independentExercise.expectedOutput)
        }
    }
    @Test fun emptyClassWorks() = verify("class A:\n    pass\na = A()\nprint('Ready')", "Ready")
    @Test fun constructorWorks() = verify("class A:\n    def __init__(self, n):\n        self.n = n\na = A(5)\nprint(a.n)", "5")
    @Test fun independentInstances() = verify("class A:\n    pass\na = A()\nb = A()\na.n = 1\nb.n = 2\nprint(a.n)\nprint(b.n)", "1\n2")
    @Test fun boundMethodReturnsValue() = verify("class A:\n    def double(self, n):\n        return n * 2\na = A()\nprint(a.double(3))", "6")
    @Test fun classAttributeWorks() = verify("class A:\n    n = 4\na = A()\nprint(a.n)\nprint(A.n)", "4\n4")
    @Test fun inheritedMethodWorks() = verify("class A:\n    def show(self):\n        print(1)\nclass B(A):\n    pass\nb = B()\nb.show()", "1")
    @Test fun overriddenMethodWorks() = verify("class A:\n    def show(self):\n        print(1)\nclass B(A):\n    def show(self):\n        print(2)\nb = B()\nb.show()", "2")
    @Test fun inheritedConstructorWorks() = verify("class A:\n    def __init__(self, n):\n        self.n = n\nclass B(A):\n    pass\nb = B(7)\nprint(b.n)", "7")
    @Test fun invalidConstructorArgumentsRejected() {
        assertEquals("TypeError", BeginnerExerciseRunner.execute("class A:\n    pass\na = A(1)").error?.type)
    }
    @Test fun recursiveObjectAttributesRejected() {
        assertEquals("TypeError", BeginnerExerciseRunner.execute("class A:\n    pass\na = A()\na.other = a").error?.type)
    }
    @Test fun multipleInheritanceRestricted() {
        assertFalse(BeginnerExerciseRunner.execute("class A:\n    pass\nclass B(A, A):\n    pass").isSuccess)
    }
    @Test fun importsRemainRestricted() {
        assertFalse(BeginnerExerciseRunner.execute("class A:\n    import os").isSuccess)
    }
    @Test fun classesAreExecutionLocal() {
        val interpreter = PythonInterpreter()
        assertTrue(interpreter.execute("class A:\n    pass").isSuccess)
        assertEquals("NameError", interpreter.execute("a = A()").error?.type)
    }
}
