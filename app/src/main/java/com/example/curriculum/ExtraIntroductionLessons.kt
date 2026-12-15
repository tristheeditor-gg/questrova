package com.example.curriculum

internal object ExtraIntroductionLessons {
    val lessons = listOf(
CourseLesson(
        id = "intro-comments",
        title = "Python comments",
        prerequisiteIds = listOf("intro-multiple-instructions"),
        objective = "Write comments that explain Python code.",
        whyItMatters = "Comments help people understand why instructions exist.",
        explanation = "Imagine writing a note beside a recipe. The note explains something but is not another cooking instruction. Python comments work similarly. Python ignores a comment when executing the program.",
        syntax = "Begin a comment with the # symbol. Everything after it on that line is ignored unless the symbol is inside a quoted string.",
        example = LessonExample(
            code = "# Display a greeting\nprint(\"Hello\")",
            lineExplanations = listOf("Line 1 explains the purpose of the next instruction.", "Line 2 displays Hello."),
            executionSteps = listOf("Python recognizes the comment.", "The comment is ignored.", "Python executes print and displays Hello."),
            expectedOutput = "Hello",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Add a comment explaining that the program displays a welcome message.",
        starterCode = "print(\"Welcome\")",
        hints = listOf("Use the # symbol.", "Put the comment above print.", "Begin with # Display a welcome message."),
        solution = "# Display a welcome message\nprint(\"Welcome\")",
        solutionExplanation = "The comment explains the instruction without changing its output.",
        expectedOutput = "Welcome"
    ),
        independentExercise = LessonExercise(
        prompt = "Write a comment describing your program, then display Python is fun!",
        starterCode = "",
        hints = listOf("Start with a comment.", "Write print on the next line.", "Use print(\"Python is fun!\")."),
        solution = "# Display a message about Python\nprint(\"Python is fun!\")",
        solutionExplanation = "Python skips the comment and displays the message.",
        expectedOutput = "Python is fun!"
    ),
        commonMistakes = listOf("Do not put ordinary comments inside quotes unless you want to display them.", "Use # rather than // for Python comments.", "A useful comment explains the purpose of the code."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What happens to a Python comment?",
            options = listOf("It becomes output.", "Python ignores it.", "It stops the program."),
            correctIndex = 1,
            feedback = listOf("Comments are not automatically displayed.", "Correct. Comments explain code without executing.", "Comments do not stop execution.")
        ),
        summary = "Use # to write explanatory notes in Python.",
        realWorldApplication = "Developers use comments to explain calculations, decisions and important instructions."
    ),
CourseLesson(
        id = "intro-syntax-errors",
        title = "Understanding syntax errors",
        prerequisiteIds = listOf("intro-comments"),
        objective = "Recognize and repair basic syntax errors.",
        whyItMatters = "Every programmer encounters errors. Learning to read them makes debugging easier.",
        explanation = "Imagine writing a sentence without closing quotation marks. The reader may not know where the quotation ends. Python also needs correctly structured instructions. A syntax error means Python cannot understand the written structure.",
        syntax = "A print instruction requires matching parentheses and matching quotes. The valid form is print followed by an opening parenthesis, quoted text and a closing parenthesis.",
        example = LessonExample(
            code = "print(\"Fixed!\")",
            lineExplanations = listOf("Line 1 contains matching quotes and parentheses."),
            executionSteps = listOf("Python checks the instruction.", "The structure is valid.", "Python displays Fixed!"),
            expectedOutput = "Fixed!",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Repair the missing closing parenthesis in this instruction.",
        starterCode = "print(\"Hello\"",
        hints = listOf("Look at the end of the instruction.", "The quotation marks already match.", "Add a closing parenthesis after the final quote."),
        solution = "print(\"Hello\")",
        solutionExplanation = "The closing parenthesis completes the function call.",
        expectedOutput = "Hello"
    ),
        independentExercise = LessonExercise(
        prompt = "Repair this instruction so it displays Python.",
        starterCode = "print(\"Python)",
        hints = listOf("Check the quotation marks.", "The opening quote needs a matching closing quote.", "Place a double quote before the closing parenthesis."),
        solution = "print(\"Python\")",
        solutionExplanation = "Both quotation marks and parentheses now match.",
        expectedOutput = "Python"
    ),
        commonMistakes = listOf("A missing quote prevents Python from identifying the end of a string.", "A missing parenthesis leaves the instruction incomplete.", "Read the reported line and check nearby instructions."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "Which instruction is written correctly?",
            options = listOf("print(\"Hello\")", "print(\"Hello\"", "print(\"Hello)"),
            correctIndex = 0,
            feedback = listOf("Correct. Both quotes and parentheses match.", "The closing parenthesis is missing.", "The closing quotation mark is missing.")
        ),
        summary = "Syntax describes how code must be written. Check matching symbols when repairing errors.",
        realWorldApplication = "Developers read error messages and repair small mistakes while writing software."
    )
    )
}
