package com.example

import com.example.python.PythonInterpreter
import org.junit.Assert.*
import org.junit.Test

class PythonReleaseReliabilityTest {
    @Test fun oversizedFormattedStringFails() {
        val result = PythonInterpreter().execute("s = 'x' * 40000\nx = f'{s}{s}'")
        assertEquals("ResourceLimitError", result.error?.type)
    }

    @Test fun ordinaryFormattedStringWorks() {
        val result = PythonInterpreter().execute("name = 'Ada'\nprint(f'Hello {name}')")
        assertTrue(result.isSuccess)
        assertEquals("Hello Ada", result.stdout)
    }

    @Test fun repeatedExecutionDoesNotShareGlobalsOrFiles() {
        val interpreter = PythonInterpreter()
        val first = interpreter.execute("secret = 42\nf = open('test.txt', 'w')\nf.write('hello')\nf.close()")
        assertTrue(first.isSuccess)
        assertEquals("hello", first.virtualFiles["test.txt"])
        val second = interpreter.execute("print(secret)")
        assertEquals("NameError", second.error?.type)
        val third = interpreter.execute("print('fresh')")
        assertTrue(third.isSuccess)
        assertTrue(third.virtualFiles.isEmpty())
    }
}
