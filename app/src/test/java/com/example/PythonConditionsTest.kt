package com.example

import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonConditionsTest {

    private fun verify(
        code: String,
        expected: String,
        input: List<String> = emptyList()
    ) {
        val result = BeginnerExerciseRunner.execute(
            code, input
        )

        assertTrue("${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    private fun rejected(code: String) {
        val result = BeginnerExerciseRunner.execute(code)

        assertFalse(result.isSuccess)
        assertEquals(
            "ExerciseRestriction",
            result.error?.type
        )
    }

    @Test
    fun booleansWork() {
        verify(
            "ready = True\nprint(ready)\nprint(False)",
            "True\nFalse"
        )
    }

    @Test
    fun comparisonsWork() {
        verify(
            "print(5 == 5)\nprint(5 != 5)\nprint(3 < 5)",
            "True\nFalse\nTrue"
        )
    }

    @Test
    fun inclusiveComparisonsWork() {
        verify(
            "print(18 >= 18)\nprint(10 <= 10)",
            "True\nTrue"
        )
    }

    @Test
    fun trueConditionRuns() {
        verify(
            "if True:\n    print('Yes')",
            "Yes"
        )
    }

    @Test
    fun falseConditionSkipsBlock() {
        verify(
            "if False:\n    print('No')\nprint('Done')",
            "Done"
        )
    }

    @Test
    fun adultBoundaryWorks() {
        verify(
            "age = int(input())\nif age >= 18:\n    print('Adult')\nelse:\n    print('Minor')",
            "Adult",
            listOf("18")
        )
    }

    @Test
    fun minorBoundaryWorks() {
        verify(
            "age = int(input())\nif age >= 18:\n    print('Adult')\nelse:\n    print('Minor')",
            "Minor",
            listOf("17")
        )
    }

    @Test
    fun elifWorks() {
        verify(
            "score = 82\nif score >= 90:\n    print('Excellent')\nelif score >= 75:\n    print('Passed')\nelse:\n    print('Failed')",
            "Passed"
        )
    }

    @Test
    fun logicalOperatorsWork() {
        verify(
            "print(True and False)\nprint(True or False)\nprint(not True)",
            "False\nTrue\nFalse"
        )
    }

    @Test
    fun logicalPrecedenceWorks() {
        verify(
            "print(True or False and False)",
            "True"
        )
    }

    @Test
    fun orphanElseIsRejected() {
        rejected("else:\n    print('No')")
    }

    @Test
    fun missingIndentationIsRejected() {
        rejected("if True:\nprint('Yes')")
    }

    @Test
    fun emptyBlockIsRejected() {
        rejected("if True:")
    }

    @Test
    fun nestedConditionsAreRestricted() {
        rejected(
            "if True:\n    if True:\n        print('Yes')"
        )
    }

    @Test
    fun unsupportedLoopIsRejected() {
        rejected(
            "while True:\n    print('Loop')"
        )
    }

    @Test
    fun conditionsModuleIsComplete() {
        val module = CourseData.modules.first {
            it.id == "conditions"
        }

        assertEquals(6, module.lessons.size)
        assertTrue(CourseData.lessons.size >= 19)
    }
}
