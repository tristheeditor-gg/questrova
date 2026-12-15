package com.example

import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class PythonCollectionLimitsTest {

    private val interpreter = PythonInterpreter(
        maxSteps = 200_000
    )

    private fun assertLimited(code: String) {
        val result = interpreter.execute(code)

        assertFalse(result.isSuccess)
        assertEquals(
            result.error?.message,
            "ResourceLimitError",
            result.error?.type
        )
    }

    private fun assertOutput(
        code: String,
        expected: String
    ) {
        val result = interpreter.execute(code)

        assertTrue("${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    @Test
    fun excessiveParenthesesAreRejected() {
        assertLimited(
            "print(" + "(".repeat(200) +
            "1" + ")".repeat(200) + ")"
        )
    }

    @Test
    fun excessiveUnaryNestingIsRejected() {
        assertLimited(
            "print(" + "-".repeat(200) + "1)"
        )
    }

    @Test
    fun ordinaryNestedExpressionsWork() {
        assertOutput(
            "print((2 + 3) * (4 + 1))",
            "25"
        )
    }

    @Test
    fun oversizedSetIsRejected() {
        assertLimited(
            "s = set(range(10000))\ns.add(10000)"
        )
    }

    @Test
    fun duplicateSetItemDoesNotIncreaseSize() {
        assertOutput(
            "s = set(range(10000))\ns.add(1)\nprint(len(s))",
            "10000"
        )
    }

    @Test
    fun oversizedSetUnionIsRejected() {
        assertLimited(
            "s = set(range(10000))\nx = s.union([10000])"
        )
    }

    @Test
    fun dictionaryAssignmentStillWorks() {
        assertOutput(
            "d = {'name': 'Alex'}\nd['name'] = 'Sam'\nprint(d['name'])",
            "Sam"
        )
    }

    @Test
    fun normalDictionaryUpdateWorks() {
        assertOutput(
            "d = {'a': 1}\nd.update({'b': 2})\nprint(len(d))",
            "2"
        )
    }
}
