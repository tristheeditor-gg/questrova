package com.example

import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class PythonFinalPolishTest {
    @Test fun missingParenthesis() {
        val error = PythonInterpreter().execute("print(42").error
        assertEquals("SyntaxError", error?.type)
        assertTrue(error?.format()?.contains("Missing closing ')'") == true)
    }

    @Test fun missingBracket() {
        val error = PythonInterpreter().execute("values = [1, 2").error
        assertEquals("SyntaxError", error?.type)
        assertTrue(error?.format()?.contains("Missing closing ']'") == true)
    }

    @Test fun missingBrace() {
        val error = PythonInterpreter().execute("values = {'a': 1").error
        assertEquals("SyntaxError", error?.type)
        assertTrue(error?.format()?.contains("Missing closing '}'") == true)
    }

    @Test fun balancedMultilineExpression() {
        val result = PythonInterpreter().execute("values = [1,\n    2]\nprint(len(values))")
        assertTrue(result.isSuccess)
        assertEquals("2", result.stdout)
    }
}
