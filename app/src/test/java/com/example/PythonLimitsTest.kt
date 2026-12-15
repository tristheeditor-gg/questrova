package com.example

import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class PythonLimitsTest {

    private val interpreter = PythonInterpreter()

    private fun assertLimited(code: String) {
        val result = interpreter.execute(code)
        assertFalse("Expected resource limit", result.isSuccess)
        assertEquals("ResourceLimitError", result.error?.type)
    }

    @Test
    fun oversizedSourceIsRejected() {
        assertLimited("#" + "x".repeat(20001))
    }

    @Test
    fun oversizedStringIsRejected() {
        assertLimited("print('abc' * 1000000)")
    }

    @Test
    fun reversedStringMultiplicationIsRejected() {
        assertLimited("print(1000000 * 'abc')")
    }

    @Test
    fun largeRepetitionDoesNotOverflow() {
        assertLimited("print('abc' * 4294967296)")
    }

    @Test
    fun stringConcatenationIsLimited() {
        assertLimited("x = 'a' * 40000\nprint(x + x)")
    }

    @Test
    fun oversizedListIsRejected() {
        assertLimited("x = [1, 2, 3] * 5000")
    }

    @Test
    fun listConcatenationIsLimited() {
        assertLimited("x = [1] * 6000\ny = x + x")
    }

    @Test
    fun listAppendIsLimited() {
        assertLimited("x = [1] * 10000\nx.append(2)")
    }

    @Test
    fun listExtendIsLimited() {
        assertLimited("x = [1] * 9999\nx.extend([2, 3])")
    }

    @Test
    fun listInsertIsLimited() {
        assertLimited("x = [1] * 10000\nx.insert(0, 2)")
    }

    @Test
    fun consoleOutputIsLimited() {
        assertLimited("print('a' * 20000)\nprint('b' * 20000)")
    }

    @Test
    fun resourceLimitCannotBeCaughtByStudentCode() {
        assertLimited(
            "try:\n    x = 'abc' * 1000000\nexcept:\n    print('caught')"
        )
    }

    @Test
    fun ordinaryProgramsStillWork() {
        val result = interpreter.execute(
            "print('Hello')\nprint('ab' * 3)\nprint([1, 2] * 2)"
        )

        assertTrue(result.isSuccess)
        assertEquals("Hello\nababab\n[1, 2, 1, 2]", result.stdout)
    }

    @Test
    fun infiniteLoopStillStops() {
        val result = interpreter.execute("while True:\n    pass")

        assertFalse(result.isSuccess)
        assertEquals("TimeoutError", result.error?.type)
    }
}
