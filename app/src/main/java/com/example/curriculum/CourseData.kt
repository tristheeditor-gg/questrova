package com.example.curriculum

/** Offline course content. Empty modules are explicitly planned, never completed content. */
object CourseData {
    private val firstProgram = CourseLesson(
        id = "intro-first-program",
        title = "Your first instruction",
        prerequisiteIds = emptyList(),
        objective = "Explain what a program is and display a message using Python.",
        whyItMatters = "Displaying a result lets you see what your program did. Later, you can display a calculation, a reminder or a report.",
        explanation = "A program is a set of instructions for a computer. Think of a recipe: each step says what to do. A computer follows the instructions you write; it does not guess your intentions. Programming means writing those instructions. Python is a programming language: a way to express them. The text you write is called source code. An interpreter is software that reads and carries out source code. PyQuest includes an interpreter for a limited part of Python. Here, one instruction will display one message. The displayed result is called output.",
        syntax = "print is the name of a built-in function: a ready-made action Python provides. Calling a function means asking it to do its job. print displays text. The opening ( and closing ) parentheses mark the information given to the action. The double quotation marks surround text; Python calls a text value a string. Write a matching quote at each end. The quotes tell Python where the string begins and ends; they are not part of the displayed message. Capitalization matters: write lowercase print. You do not type the line number shown beside the code.",
        example = LessonExample(
            code = "print(\"Hello, world!\")",
            lineExplanations = listOf("Line 1 calls print with the string Hello, world! inside its parentheses. There is only one instruction. The comma and exclamation mark are ordinary text inside the quotes."),
            executionSteps = listOf(
                "The interpreter reads the source code and checks its structure.",
                "It recognizes print as the action to perform and the quoted string as the information to display.",
                "It calls print, which displays Hello, world! and ends the output line.",
                "There are no more instructions, so this program ends.",
            ),
            expectedOutput = "Hello, world!",
            environment = LessonEnvironment.APP_SUBSET,
        ),
        guidedExercise = LessonExercise(
            prompt = "Display Hello, Alex! Change only the text between the quotes in the example. Open the playground, edit the message, then press Run. Compare your output with the requested message.",
            starterCode = "print(\"Hello, world!\")",
            hints = listOf(
                "print displays the string inside its parentheses. Quotes surround the text.",
                "Keep print, both parentheses and the matching quotes. Replace world with Alex.",
                "Start with print(\"Hello, ...!\") and replace ... with the name.",
            ),
            solution = "print(\"Hello, Alex!\")",
            solutionExplanation = "The action stays print. Only the string changes, so the output becomes Hello, Alex! The quote marks and parentheses stay in the source code.",
            expectedOutput = "Hello, Alex!",
        ),
        independentExercise = LessonExercise(
            prompt = "Without copying the example, write one instruction that displays I am learning Python. Include the period in the message. Run your code in the playground and compare the output.",
            starterCode = "",
            hints = listOf(
                "To display a message, call the built-in print action with a string.",
                "Write print, an opening parenthesis, a quoted message and a closing parenthesis.",
                "Begin with print(\"I am learning and finish the message, matching quote and parenthesis.",
            ),
            solution = "print(\"I am learning Python.\")",
            solutionExplanation = "The complete message is inside matching quotes. print displays the string. This is one possible solution; single quotes around the same text also work.",
            expectedOutput = "I am learning Python.",
        ),
        commonMistakes = listOf(
            "Print instead of print: Python treats these as different names. Use lowercase print.",
            "Missing or mismatched quotes: Python cannot find where the text ends. Surround the whole message with matching straight quotes, not curly quotes from a document editor.",
            "Missing closing parenthesis: add ) after the closing quote so Python knows the call is complete.",
            "Typing the displayed line number into the editor: line numbers are labels, not source code. Start with print.",
            "A different message appears: compare the characters inside your quotes, including spaces, punctuation and capitalization, then edit and run again.",
        ),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What does the example display?",
            options = listOf("Hello, world!", "\"Hello, world!\"", "print(Hello, world!)"),
            correctIndex = 0,
            feedback = listOf(
                "Correct. print displays the characters inside the quotes. The quotes and parentheses describe the instruction; they are not part of this message.",
                "The quote marks tell Python where the string begins and ends. They are not included in the message. Try again.",
                "print is the action that displays the message. Its name and parentheses are source code, not part of the message. Try again.",
            ),
        ),
        summary = "A program contains instructions. Python is a language for writing them, source code is their written text, and an interpreter carries them out. print displays a value. A string is text enclosed by matching quotes. Parentheses hold the information passed to print.",
        realWorldApplication = "An appointment reminder can display a message such as Time for your appointment. The same print action can show results while you learn and check larger programs.",
    )

    val modules: List<CourseModule> = listOf(
        CourseModule("introduction", "Introduction to programming", "Start with instructions, Python and your first program.", listOf(firstProgram) + IntroductionLessons.lessons + ExtraIntroductionLessons.lessons),
        CourseModule("fundamentals", "Python fundamentals", "Values, variables, input and calculations.", FundamentalsLessons.lessons + AdvancedFundamentalsLessons.lessons),
        CourseModule("conditions", "Conditions and decision-making", "Compare values and choose what happens next.", ConditionsLessons.lessons),
        CourseModule("loops", "Loops", "Repeat instructions and understand each iteration.", LoopsLessons.lessons),
        CourseModule("collections", "Data collections", "Organize values in lists, tuples, dictionaries and sets.", CollectionsLessons.lessons),
        CourseModule("functions", "Functions", "Break work into reusable steps.", FunctionsLessons.lessons),
        CourseModule("debugging", "Errors and debugging", "Understand errors and repair programs.", DebuggingLessons.lessons),
        CourseModule("files", "Files and data", "Read, write and preserve information.", FilesLessons.lessons),
        CourseModule("libraries", "Modules and libraries", "Reuse code and understand Python environments.", LibrariesLessons.lessons),
        CourseModule("objects", "Object-oriented programming", "Model things with classes and objects.", ObjectsLessons.lessons),
        CourseModule("logic", "Programming logic", "Plan, solve, test and improve programs.", LogicLessons.lessons),
        CourseModule("development", "Practical Python development", "Automation, APIs, SQLite, Git and independent work.", DevelopmentLessons.lessons),
    )

    val lessons: List<CourseLesson> = modules.flatMap { it.lessons }

    fun lessonById(id: String): CourseLesson? = lessons.firstOrNull { it.id == id }
}
