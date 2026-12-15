package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonDataCollectionsTest {
    private fun verify(code: String, expected: String) {
        val result = BeginnerExerciseRunner.execute(code)
        assertTrue("${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    @Test fun moduleContainsTwelveLessons() {
        assertEquals(12, CourseData.modules.first { it.id == "collections" }.lessons.size)
    }

    @Test fun allCollectionProgramsWorkInLessonEditor() {
        for (lesson in CourseData.modules.first { it.id == "collections" }.lessons) {
            verify(lesson.example.code, lesson.example.expectedOutput)
            verify(lesson.guidedExercise.solution, lesson.guidedExercise.expectedOutput)
            verify(lesson.independentExercise.solution, lesson.independentExercise.expectedOutput)
        }
    }

    @Test fun indexingWorks() = verify("a = [1, 2, 3]\nprint(a[-1])", "3")
    @Test fun slicingWorks() = verify("a = [1, 2, 3]\nprint(a[0:2])", "[1, 2]")
    @Test fun listMutationWorks() = verify("a = [1, 2]\na[0] = 4\na.append(5)\nprint(a)", "[4, 2, 5]")
    @Test fun listIterationWorks() = verify("a = [2, 4]\nfor n in a:\n    print(n)", "2\n4")
    @Test fun sortingWorks() = verify("a = [3, 1, 2]\nprint(sorted(a))", "[1, 2, 3]")
    @Test fun tupleWorks() = verify("a = (1, 2)\nprint(a[1])", "2")
    @Test fun dictionaryWorks() = verify("a = {'x': 1}\na['y'] = 2\nprint(a['y'])", "2")
    @Test fun setWorks() = verify("a = set()\na.add(1)\na.add(1)\nprint(len(a))", "1")
    @Test fun membershipWorks() = verify("a = [1, 2]\nprint(2 in a)", "True")
    @Test fun recursiveAppendIsRestricted() {
        val result = BeginnerExerciseRunner.execute("a = []\na.append(a)")
        assertFalse(result.isSuccess)
        assertEquals("ExerciseRestriction", result.error?.type)
    }
    @Test fun recursiveIndexAssignmentIsRestricted() {
        val result = BeginnerExerciseRunner.execute("a = [1]\na[0] = a")
        assertFalse(result.isSuccess)
        assertEquals("ExerciseRestriction", result.error?.type)
    }
    @Test fun importsRemainRestricted() {
        assertFalse(BeginnerExerciseRunner.execute("import os").isSuccess)
    }
}
