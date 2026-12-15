package com.example

import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class PythonFormattingLimitsTest {

    private val interpreter = PythonInterpreter()

    private fun assertOutput(code: String, expected: String) {
        val result = interpreter.execute(code)
        assertTrue("${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    private fun assertLimited(code: String) {
        val result = interpreter.execute(code)
        assertFalse(result.isSuccess)
        assertEquals("ResourceLimitError", result.error?.type)
    }

    @Test
    fun recursiveListFormatsSafely() {
        assertOutput(
            "x = []\nx.append(x)\nprint(x)",
            "[[...]]"
        )
    }

    @Test
    fun recursiveDictionaryFormatsSafely() {
        assertOutput(
            "d = {}\nd['self'] = d\nprint(d)",
            "{'self': {...}}"
        )
    }

    @Test
    fun ordinaryNestedCollectionWorks() {
        assertOutput(
            "print([1, [2, 3]])",
            "[1, [2, 3]]"
        )
    }

    @Test
    fun excessiveFormattedValueIsRejected() {
        assertLimited(
            "x = ['a' * 1000] * 100\nprint(x)"
        )
    }

    @Test
    fun excessiveDecimalPrecisionIsRejected() {
        assertLimited("print(f'{1.25:.1000000f}')")
    }

    @Test
    fun normalDecimalPrecisionWorks() {
        assertOutput("print(f'{1.25:.2f}')", "1.25")
    }

    @Test
    fun excessiveExpressionDepthIsRejected() {
        assertLimited(
            "print(" + List(300) { "1" }.joinToString("+") + ")"
        )
    }
}
