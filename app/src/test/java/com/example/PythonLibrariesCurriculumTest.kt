package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class PythonLibrariesCurriculumTest {
    private fun verify(code: String, expected: String) {
        val result = BeginnerExerciseRunner.execute(code)
        assertTrue("$code: ${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }
    @Test fun allLibraryLessonsWork() {
        val lessons = CourseData.modules.first { it.id == "libraries" }.lessons
        assertEquals(10, lessons.size)
        for (lesson in lessons) {
            verify(lesson.example.code, lesson.example.expectedOutput)
            verify(lesson.guidedExercise.solution, lesson.guidedExercise.expectedOutput)
            verify(lesson.independentExercise.solution, lesson.independentExercise.expectedOutput)
        }
    }
    @Test fun moduleAlias() = verify("import math as m\nprint(m.sqrt(9))", "3.0")
    @Test fun importedFunctionAlias() = verify("from math import sqrt as root\nprint(root(16))", "4.0")
    @Test fun importedConstant() = verify("from math import pi\nprint(round(pi, 2))", "3.14")
    @Test fun randomBounds() {
        val result = BeginnerExerciseRunner.execute("import random\nprint(random.randint(1, 6))")
        assertTrue(result.isSuccess)
        assertTrue(result.stdout.toInt() in 1..6)
    }
    @Test fun leapYearRules() = verify("import calendar\nprint(calendar.isleap(1900))\nprint(calendar.isleap(2000))", "False\nTrue")
    @Test fun jsonRoundTrip() = verify("import json\nx = {'name': 'Alex'}\ny = json.loads(json.dumps(x))\nprint(y['name'])", "Alex")
    @Test fun csvRows() = verify("import csv\nx = csv.reader(['a,b', 'c,d'])\nprint(x[1][1])", "d")
    @Test fun unsupportedModulesBlocked() {
        for (module in listOf("os", "sys", "socket", "subprocess")) {
            assertFalse(BeginnerExerciseRunner.execute("import $module").isSuccess)
            assertEquals("ImportError", PythonInterpreter().execute("import $module").error?.type)
        }
    }
    @Test fun unknownMemberRejected() {
        assertFalse(BeginnerExerciseRunner.execute("from math import unknown").isSuccess)
    }
    @Test fun nestedJsonRejected() {
        val result = BeginnerExerciseRunner.execute("import json\nprint(json.loads('{\"x\":[1,2]}'))")
        assertEquals("ValueError", result.error?.type)
    }
    @Test fun importsAreExecutionLocal() {
        val interpreter = PythonInterpreter()
        assertTrue(interpreter.execute("import math").isSuccess)
        assertEquals("NameError", interpreter.execute("print(math.pi)").error?.type)
    }
}
