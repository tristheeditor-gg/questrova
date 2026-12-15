package com.example

import com.example.curriculum.ChallengeVerifier
import com.example.curriculum.CurriculumData
import com.example.python.PythonInterpreter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PythonCurriculumTest {

    private val interpreter = PythonInterpreter()

    @Test
    fun `all 14 challenge sample solutions pass all test cases`() {
        for (challenge in CurriculumData.challenges) {
            val result = ChallengeVerifier.verify(challenge, challenge.sampleSolution)
            assertTrue(
                "Challenge ${challenge.id} failed: ${result.outcomes.filter { !it.passed }}",
                result.allPassed
            )
        }
    }

    @Test
    fun `all playground templates execute without error`() {
        for (tpl in CurriculumData.playgroundTemplates) {
            val stdin = if (tpl.defaultStdin.isEmpty()) emptyList() else tpl.defaultStdin.split("\n")
            val result = interpreter.execute(tpl.code, stdin)
            assertTrue("Template ${tpl.id} failed: ${result.error}", result.isSuccess)
            assertTrue("Template ${tpl.id} produced blank output", result.stdout.isNotBlank())
        }
    }

    @Test
    fun `interpreter handles f-strings, comprehensions, slicing, and infinite loop protection`() {
        val res = interpreter.execute(
            """
            nums = [1, 2, 3, 4, 5]
            evens = [x * 10 for x in nums if x % 2 == 0]
            print(evens[::-1])
            pi = 3.14159
            print(f"pi={pi:.2f}")
            """.trimIndent()
        )
        assertTrue(res.isSuccess)
        assertEquals("[40, 20]\npi=3.14", res.stdout)

        val loopRes = interpreter.execute("while True:\n    pass")
        assertFalse(loopRes.isSuccess)
        assertNotNull(loopRes.error)
        assertEquals("TimeoutError", loopRes.error?.type)
    }
}
