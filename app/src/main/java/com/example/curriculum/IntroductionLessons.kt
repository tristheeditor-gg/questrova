package com.example.curriculum

internal object IntroductionLessons {

    val lessons = listOf(
        CourseLesson(
            id = "intro-multiple-instructions",
            title = "Multiple instructions and execution order",
            prerequisiteIds = listOf("intro-first-program"),

            objective = "Write multiple Python instructions and understand the order in which they execute.",

            whyItMatters = "Most programs perform several actions. Understanding their order helps you predict results and organize your code.",

            explanation = "Imagine following a morning routine. You wake up, eat breakfast, and then study. Each action happens in a particular order. Python normally executes consecutive instructions from top to bottom. Changing their order can change the result.",

            syntax = "Write each print instruction on its own line. Each instruction needs matching parentheses and quotes around its text. Start each instruction at the beginning of the line.",

            example = LessonExample(
                code = "print(\"Wake up\")\nprint(\"Eat breakfast\")\nprint(\"Start studying\")",

                lineExplanations = listOf(
                    "Line 1 displays Wake up.",
                    "Line 2 displays Eat breakfast.",
                    "Line 3 displays Start studying."
                ),

                executionSteps = listOf(
                    "Python begins with the first instruction.",
                    "The first print displays Wake up.",
                    "The second print displays Eat breakfast.",
                    "The third print displays Start studying.",
                    "The program ends because no instructions remain."
                ),

                expectedOutput = "Wake up\nEat breakfast\nStart studying",
                environment = LessonEnvironment.APP_SUBSET
            ),

            guidedExercise = LessonExercise(
                prompt = "Change the order so Start studying appears before Eat breakfast.",
                starterCode = "print(\"Wake up\")\nprint(\"Eat breakfast\")\nprint(\"Start studying\")",

                hints = listOf(
                    "Python executes these instructions from top to bottom.",
                    "Keep Wake up first and swap the remaining instructions.",
                    "Write print(\"Start studying\") on the second line."
                ),

                solution = "print(\"Wake up\")\nprint(\"Start studying\")\nprint(\"Eat breakfast\")",

                solutionExplanation = "Changing the position of the instructions changes the order of the displayed messages.",

                expectedOutput = "Wake up\nStart studying\nEat breakfast"
            ),

            independentExercise = LessonExercise(
                prompt = "Write three instructions displaying Ready, Set, and Go on separate lines in that order.",
                starterCode = "",

                hints = listOf(
                    "Use one print instruction for each message.",
                    "Place Ready first, Set second, and Go third.",
                    "Start with print(\"Ready\")."
                ),

                solution = "print(\"Ready\")\nprint(\"Set\")\nprint(\"Go\")",

                solutionExplanation = "Each print displays one message. The messages appear in the same order as the instructions.",

                expectedOutput = "Ready\nSet\nGo"
            ),

            commonMistakes = listOf(
                "Incorrect instruction order: rearrange the lines.",
                "Missing quotation marks: surround each message with matching quotes.",
                "Missing parentheses: complete each print instruction.",
                "Unexpected indentation: begin these instructions at the start of each line."
            ),

            knowledgeCheck = LessonKnowledgeCheck(
                question = "In what order does Python execute these consecutive print instructions?",

                options = listOf(
                    "From top to bottom",
                    "From bottom to top",
                    "In random order"
                ),

                correctIndex = 0,

                feedback = listOf(
                    "Correct. Python executes these consecutive instructions from top to bottom.",
                    "Incorrect. The last instruction does not execute first.",
                    "Incorrect. Consecutive instructions follow their written order."
                )
            ),

            summary = "Python executes consecutive instructions in order. Each print normally produces a new output line. Rearranging instructions can change the result.",

            realWorldApplication = "A checkout program may display a welcome message, calculate a purchase total, and display a receipt. Performing actions in the correct order is essential."
        )
    )
}
