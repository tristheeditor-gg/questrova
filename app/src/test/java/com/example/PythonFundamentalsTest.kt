package com.example

import com.example.python.BeginnerExerciseRunner
import org.junit.Assert.*
import org.junit.Test

class PythonFundamentalsTest {

    private fun verify(
        code: String,
        expected: String,
        input: List<String> = emptyList()
    ) {
        val result = BeginnerExerciseRunner.execute(
            code,
            input
        )

        assertTrue("${result.error}", result.isSuccess)
        assertEquals(expected, result.stdout)
    }

    @Test
    fun additionWorks() {
        verify("print(5 + 3)", "8")
    }

    @Test
    fun variablesCanBeCalculated() {
        verify(
            "price = 25\nquantity = 4\nprint(price * quantity)",
            "100"
        )
    }

    @Test
    fun precedenceWorks() {
        verify("print(2 + 3 * 4)", "14")
    }

    @Test
    fun parenthesesWork() {
        verify("print((2 + 3) * 4)", "20")
    }

    @Test
    fun inputWorks() {
        verify(
            "name = input()\nprint(name)",
            "Tris",
            listOf("Tris")
        )
    }

    @Test
    fun multipleInputsWork() {
        verify(
            "a = input()\nb = input()\nprint(a)\nprint(b)",
            "Hello\nPython",
            listOf("Hello", "Python")
        )
    }

    @Test
    fun integerConversionWorks() {
        verify("print(int('25') + 5)", "30")
    }

    @Test
    fun floatConversionWorks() {
        verify("print(float('2.5'))", "2.5")
    }

    @Test
    fun stringOperationsWork() {
        verify(
            "name = 'python'\nprint(name.upper())\nprint(name.lower())\nprint(len(name))",
            "PYTHON\npython\n6"
        )
    }

    @Test
    fun unsupportedFunctionsAreRejected() {
        val result = BeginnerExerciseRunner.execute(
            "print(eval('1+1'))"
        )

        assertFalse(result.isSuccess)
        assertEquals("ExerciseRestriction", result.error?.type)
    }

    @Test
    fun excessiveNestingIsRejected() {
        val code = "print(" +
            "(".repeat(20) +
            "1" +
            ")".repeat(20) +
            ")"

        val result = BeginnerExerciseRunner.execute(code)

        assertFalse(result.isSuccess)
    }

    @Test
    fun excessiveInputIsRejected() {
        val result = BeginnerExerciseRunner.execute(
            "name = input()\nprint(name)",
            listOf("a".repeat(2001))
        )

        assertFalse(result.isSuccess)
    }
}
