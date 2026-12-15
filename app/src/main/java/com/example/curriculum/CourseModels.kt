package com.example.curriculum

/** Stable IDs are independent of legacy challenge topics and cloud progress IDs. */
data class CourseModule(
    val id: String,
    val title: String,
    val description: String,
    val lessons: List<CourseLesson>,
)

enum class LessonEnvironment(val description: String) {
    APP_SUBSET("This example works in PyQuest's limited Python interpreter. Full Python and its libraries are not included."),
    EXTERNAL_PYTHON("Requires a separate Python installation. This example cannot run in PyQuest's interpreter."),
}

data class LessonExample(
    val code: String,
    val lineExplanations: List<String>,
    val executionSteps: List<String>,
    val expectedOutput: String,
    val environment: LessonEnvironment,
    val stdinLines: List<String> = emptyList(),
)

data class LessonExercise(
    val prompt: String,
    val starterCode: String,
    val hints: List<String>,
    val solution: String,
    val solutionExplanation: String,
    val expectedOutput: String,
    val stdinLines: List<String> = emptyList(),
)

data class LessonKnowledgeCheck(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    /** One explanation per option, so incorrect answers receive specific feedback. */
    val feedback: List<String>,
)

data class CourseLesson(
    val id: String,
    val title: String,
    val prerequisiteIds: List<String>,
    val objective: String,
    val whyItMatters: String,
    val explanation: String,
    val syntax: String,
    val example: LessonExample,
    val guidedExercise: LessonExercise,
    val independentExercise: LessonExercise,
    val commonMistakes: List<String>,
    val knowledgeCheck: LessonKnowledgeCheck,
    val summary: String,
    val realWorldApplication: String,
)
