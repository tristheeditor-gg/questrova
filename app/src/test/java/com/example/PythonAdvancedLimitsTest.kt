package com.example

import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class PythonAdvancedLimitsTest {

    private val interpreter = PythonInterpreter()

    private fun assertLimited(code: String) {
        val result = interpreter.execute(code)
        assertFalse(result.isSuccess)
        assertEquals("ResourceLimitError", result.error?.type)
    }

    private fun assertOutput(code: String, expected: String) {
        val result = interpreter.execute(code)
        assertTrue("${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    @Test
    fun oversizedRangeIsRejected() {
        assertLimited("x = list(range(20000))")
    }

    @Test
    fun oversizedDescendingRangeIsRejected() {
        assertLimited("x = list(range(20000, 0, -1))")
    }

    @Test
    fun normalRangeWorks() {
        assertOutput(
            "print(list(range(5)))",
            "[0, 1, 2, 3, 4]"
        )
    }

    @Test
    fun descendingRangeWorks() {
        assertOutput(
            "print(list(range(5, 0, -1)))",
            "[5, 4, 3, 2, 1]"
        )
    }

    @Test
    fun rangeOverflowStopsCorrectly() {
        assertOutput(
            "print(list(range(9223372036854775800, 9223372036854775807, 10)))",
            "[9223372036854775800]"
        )
    }

    @Test
    fun oversizedJoinIsRejected() {
        assertLimited("x = ('a' * 100).join(['b'] * 1000)")
    }

    @Test
    fun normalJoinWorks() {
        assertOutput(
            "print(','.join(['a', 'b', 'c']))",
            "a,b,c"
        )
    }

    @Test
    fun oversizedReplacementIsRejected() {
        assertLimited("x = ('a' * 1000).replace('a', 'b' * 100)")
    }

    @Test
    fun emptyPatternReplacementIsLimited() {
        assertLimited("x = ('a' * 1000).replace('', 'b' * 100)")
    }

    @Test
    fun normalReplacementWorks() {
        assertOutput(
            "print('hello world'.replace('world', 'Python'))",
            "hello Python"
        )
    }

    @Test
    fun countDoesNotOverlapMatches() {
        assertOutput("print('aaaa'.count('aa'))", "2")
    }

    @Test
    fun oversizedSplitIsRejected() {
        assertLimited("x = ('a,' * 12000).split(',')")
    }
}
