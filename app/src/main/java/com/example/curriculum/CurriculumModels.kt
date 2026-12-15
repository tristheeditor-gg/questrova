package com.example.curriculum

import com.example.python.ExecutionResult
import com.example.python.PythonInterpreter

enum class PythonTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeCode: String,
) {
    VARIABLES("variables", "Variables & Types", "Numbers, strings, booleans & f-strings", "x = 42"),
    CONTROL_FLOW("control_flow", "Control Flow", "if / elif / else & boolean logic", "if x > 0:"),
    LOOPS("loops", "Loops & Iteration", "for, while, range() & break/continue", "for i in range(5):"),
    LISTS("lists", "Lists & Tuples", "Indexing, slicing & comprehensions", "[x * 2 for x in a]"),
    DICTS_SETS("dicts_sets", "Dicts & Sets", "Key-value lookups & unique collections", "{\"py\": 3}"),
    FUNCTIONS("functions", "Functions & Logic", "def, parameters, return & recursion", "def solve(n):"),
}

enum class Difficulty(val label: String, val xpReward: Int) {
    BEGINNER("Beginner", 30),
    EASY("Easy", 50),
    INTERMEDIATE("Intermediate", 75),
}

data class ChallengeTestCase(
    val label: String,
    val appendCode: String,
    val expectedOutput: String,
)

data class CodingChallenge(
    val id: String,
    val topic: PythonTopic,
    val title: String,
    val difficulty: Difficulty,
    val prompt: String,
    val starterCode: String,
    val hint: String,
    val sampleSolution: String,
    val testCases: List<ChallengeTestCase>,
)

data class TestCaseOutcome(
    val label: String,
    val expected: String,
    val actual: String,
    val passed: Boolean,
    val errorMessage: String? = null,
)

data class ChallengeVerificationResult(
    val executionResult: ExecutionResult,
    val outcomes: List<TestCaseOutcome>,
    val allPassed: Boolean,
)

data class QuizQuestion(
    val id: String,
    val topic: PythonTopic,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class PlaygroundTemplate(
    val id: String,
    val title: String,
    val description: String,
    val code: String,
    val defaultStdin: String = "",
)

object ChallengeVerifier {
    private val interpreter = PythonInterpreter()

    fun runCodeOnly(code: String): ExecutionResult {
        return interpreter.execute(code)
    }

    fun verify(challenge: CodingChallenge, userCode: String): ChallengeVerificationResult {
        val baseRun = interpreter.execute(userCode)
        if (!baseRun.isSuccess) {
            val failedOutcomes = challenge.testCases.map { tc ->
                TestCaseOutcome(
                    label = tc.label,
                    expected = tc.expectedOutput,
                    actual = "",
                    passed = false,
                    errorMessage = baseRun.error?.format(),
                )
            }
            return ChallengeVerificationResult(
                executionResult = baseRun,
                outcomes = failedOutcomes,
                allPassed = false,
            )
        }

        val outcomes = challenge.testCases.map { tc ->
            val fullSource = if (tc.appendCode.isBlank()) userCode else "$userCode\n${tc.appendCode}"
            val run = interpreter.execute(fullSource)
            if (!run.isSuccess) {
                TestCaseOutcome(
                    label = tc.label,
                    expected = tc.expectedOutput,
                    actual = run.stdout,
                    passed = false,
                    errorMessage = run.error?.format(),
                )
            } else {
                val actualNorm = run.stdout.trim()
                val expectedNorm = tc.expectedOutput.trim()
                TestCaseOutcome(
                    label = tc.label,
                    expected = expectedNorm,
                    actual = actualNorm,
                    passed = actualNorm == expectedNorm,
                )
            }
        }

        return ChallengeVerificationResult(
            executionResult = baseRun,
            outcomes = outcomes,
            allPassed = outcomes.all { it.passed },
        )
    }
}
