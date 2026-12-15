package com.example.curriculum

internal object ConditionsLessons {
    val lessons = listOf(
CourseLesson(
        id = "conditions-booleans",
        title = "Understanding Boolean values",
        prerequisiteIds = listOf("fundamentals-string-operations"),
        objective = "Understand and use True and False.",
        whyItMatters = "Programs need to represent whether conditions are satisfied.",
        explanation = "Imagine a light switch that is either on or off. A Boolean value represents one of two logical states: True or False. Python uses these values to represent answers to yes-or-no questions.",
        syntax = "Write True and False without quotation marks. Capitalize their first letters.",
        example = LessonExample(
            code = "is_online = True\nis_busy = False\nprint(is_online)\nprint(is_busy)",
            lineExplanations = listOf("Line 1 stores True.", "Line 2 stores False.", "Line 3 displays the first Boolean.", "Line 4 displays the second Boolean."),
            executionSteps = listOf("Python creates two Boolean values.", "Each value is assigned to a variable.", "The values are displayed in order."),
            expectedOutput = "True\nFalse",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf()
        ),
        guidedExercise = LessonExercise(
        prompt = "Change the value to True to represent an active account.",
        starterCode = "is_active = False\nprint(is_active)",
        hints = listOf("Find the assigned Boolean value.", "Replace False with True.", "Keep True unquoted."),
        solution = "is_active = True\nprint(is_active)",
        solutionExplanation = "The variable now represents an active account.",
        expectedOutput = "True",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "Create a variable called is_finished with the value False and display it.",
        starterCode = "",
        hints = listOf("Create the requested variable.", "Assign False without quotes.", "Display it using print."),
        solution = "is_finished = False\nprint(is_finished)",
        solutionExplanation = "False represents an unfinished task.",
        expectedOutput = "False",
        stdinLines = listOf()
    ),
        commonMistakes = listOf("Use True rather than true.", "Use False rather than false.", "Quoted Boolean words are strings."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "Which is a Boolean value?",
            options = listOf("\"True\"", "true", "True"),
            correctIndex = 2,
            feedback = listOf("This is a string.", "Python uses capitalized Boolean constants.", "Correct. True is a Boolean value.")
        ),
        summary = "Boolean values represent logical states using True and False.",
        realWorldApplication = "Applications track online status, permissions and completed tasks using Boolean values."
    ),
CourseLesson(
        id = "conditions-comparisons",
        title = "Comparison operators",
        prerequisiteIds = listOf("conditions-booleans"),
        objective = "Compare values and predict Boolean results.",
        whyItMatters = "Comparisons help programs determine whether requirements are satisfied.",
        explanation = "Imagine checking whether your exam score reaches a passing grade. Python compares two values and produces a Boolean result. Comparisons do not change the original values.",
        syntax = "Use == for equality, != for inequality, > and < for strict comparisons, and >= and <= for inclusive comparisons.",
        example = LessonExample(
            code = "score = 85\nprint(score >= 75)\nprint(score == 100)\nprint(score != 0)",
            lineExplanations = listOf("Line 1 stores the score.", "Line 2 checks the passing requirement.", "Line 3 checks whether the score equals 100.", "Line 4 checks whether the score differs from zero."),
            executionSteps = listOf("Python stores 85.", "85 is greater than or equal to 75.", "85 does not equal 100.", "85 is not equal to zero."),
            expectedOutput = "True\nFalse\nTrue",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf()
        ),
        guidedExercise = LessonExercise(
        prompt = "Check whether age is at least 18.",
        starterCode = "age = 18\nprint(age > 18)",
        hints = listOf("The requirement includes age 18.", "Use an inclusive comparison.", "Replace > with >=."),
        solution = "age = 18\nprint(age >= 18)",
        solutionExplanation = "The inclusive comparison accepts exactly 18.",
        expectedOutput = "True",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "Check whether 40 equals 50, then check whether 40 is less than 50.",
        starterCode = "",
        hints = listOf("Equality uses two equals signs.", "Less than uses the < operator.", "Print both comparisons."),
        solution = "print(40 == 50)\nprint(40 < 50)",
        solutionExplanation = "The equality is false, while the less-than comparison is true.",
        expectedOutput = "False\nTrue",
        stdinLines = listOf()
    ),
        commonMistakes = listOf("Assignment uses =, but equality uses ==.", "Do not confuse > with >=.", "Comparisons between incompatible types may raise errors."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What is the result of 18 >= 18?",
            options = listOf("False", "True", "18"),
            correctIndex = 1,
            feedback = listOf("The inclusive operator accepts equal values.", "Correct. Both values are equal.", "A comparison produces a Boolean.")
        ),
        summary = "Comparison operators evaluate relationships between values.",
        realWorldApplication = "Programs compare scores, inventory quantities, ages and account balances."
    ),
CourseLesson(
        id = "conditions-if",
        title = "Making decisions with if",
        prerequisiteIds = listOf("conditions-comparisons"),
        objective = "Execute an instruction only when a condition is true.",
        whyItMatters = "Conditional instructions make programs responsive.",
        explanation = "Imagine opening an umbrella only when it rains. An if statement works similarly. Python evaluates a condition and executes its indented block when that condition is truthy. Otherwise, Python skips the block.",
        syntax = "Write if followed by a condition and a colon. Indent the following instruction using four spaces.",
        example = LessonExample(
            code = "score = 85\nif score >= 75:\n    print(\"Passed\")\nprint(\"Finished\")",
            lineExplanations = listOf("Line 1 stores the score.", "Line 2 checks the passing condition.", "Line 3 belongs to the conditional block.", "Line 4 runs after the condition."),
            executionSteps = listOf("Python evaluates 85 >= 75.", "The condition is True.", "The indented instruction displays Passed.", "The final instruction displays Finished."),
            expectedOutput = "Passed\nFinished",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf()
        ),
        guidedExercise = LessonExercise(
        prompt = "Change the score so the program displays Passed.",
        starterCode = "score = 60\nif score >= 75:\n    print(\"Passed\")",
        hints = listOf("The condition requires at least 75.", "Change the stored score.", "Try assigning 80."),
        solution = "score = 80\nif score >= 75:\n    print(\"Passed\")",
        solutionExplanation = "The score satisfies the condition, so Python executes the block.",
        expectedOutput = "Passed",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "Create a variable called temperature containing 35. Display Hot when it exceeds 30.",
        starterCode = "",
        hints = listOf("Assign the temperature.", "Use if temperature > 30:", "Indent the print instruction by four spaces."),
        solution = "temperature = 35\nif temperature > 30:\n    print(\"Hot\")",
        solutionExplanation = "Thirty-five exceeds thirty, so the conditional message is displayed.",
        expectedOutput = "Hot",
        stdinLines = listOf()
    ),
        commonMistakes = listOf("Remember the colon after the condition.", "Indent instructions belonging to the block.", "An unindented instruction runs outside the conditional block."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "When does an if block execute?",
            options = listOf("When its condition is true.", "Whenever the program starts.", "Only when its condition is false."),
            correctIndex = 0,
            feedback = listOf("Correct. A true condition enables the block.", "The condition must first be evaluated.", "A false condition skips the if block.")
        ),
        summary = "Use if to conditionally execute an indented block.",
        realWorldApplication = "Applications use conditions to display notifications, warnings and status messages."
    ),
CourseLesson(
        id = "conditions-else",
        title = "Alternative decisions with else",
        prerequisiteIds = listOf("conditions-if"),
        objective = "Choose between two alternative outcomes.",
        whyItMatters = "Many decisions require an action for both possible results.",
        explanation = "Imagine checking whether a store is open. If it is open, you may enter. Otherwise, you must wait. Python uses else to provide an alternative when the preceding condition is false.",
        syntax = "Write else followed by a colon at the same indentation level as its if. Indent the alternative instruction by four spaces.",
        example = LessonExample(
            code = "age = int(input())\nif age >= 18:\n    print(\"Adult\")\nelse:\n    print(\"Minor\")",
            lineExplanations = listOf("Line 1 reads and converts the supplied age.", "Line 2 checks the age requirement.", "Line 3 runs when the condition is true.", "Line 4 introduces the alternative.", "Line 5 runs when the condition is false."),
            executionSteps = listOf("Python reads the supplied age 17.", "The condition 17 >= 18 evaluates to False.", "The if block is skipped.", "The else block displays Minor."),
            expectedOutput = "Minor",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf("17")
        ),
        guidedExercise = LessonExercise(
        prompt = "Complete the alternative branch so a score of 60 displays Failed.",
        starterCode = "score = 60\nif score >= 75:\n    print(\"Passed\")\nelse:\n    print(\"Try again\")",
        hints = listOf("The score does not reach 75.", "The else branch executes.", "Change Try again to Failed."),
        solution = "score = 60\nif score >= 75:\n    print(\"Passed\")\nelse:\n    print(\"Failed\")",
        solutionExplanation = "The false condition causes the alternative message to appear.",
        expectedOutput = "Failed",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "Read a number. Display Even when its remainder after division by two is zero, otherwise display Odd.",
        starterCode = "",
        hints = listOf("Convert input using int().", "Check number % 2 == 0.", "Use else for the odd-number outcome."),
        solution = "number = int(input())\nif number % 2 == 0:\n    print(\"Even\")\nelse:\n    print(\"Odd\")",
        solutionExplanation = "Seven leaves a remainder of one, so the else block displays Odd.",
        expectedOutput = "Odd",
        stdinLines = listOf("7")
    ),
        commonMistakes = listOf("Do not write a condition after else.", "Align else with its corresponding if.", "Only one branch of an if-else statement executes."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "When does the else block execute?",
            options = listOf("Before if.", "When the if condition is false.", "Every time."),
            correctIndex = 1,
            feedback = listOf("Python evaluates the if condition first.", "Correct. Else provides the alternative.", "Else executes only when the preceding condition fails.")
        ),
        summary = "Use if and else to choose between two alternative blocks.",
        realWorldApplication = "Programs use alternatives for pass or fail results and other two-outcome decisions."
    ),
CourseLesson(
        id = "conditions-elif",
        title = "Multiple decisions with elif",
        prerequisiteIds = listOf("conditions-else"),
        objective = "Choose between multiple alternative branches.",
        whyItMatters = "Real-world programs often have more than two possible outcomes.",
        explanation = "Imagine assigning grades based on exam scores. A high score may receive Excellent, a passing score may receive Passed, and other scores may receive Failed. Python evaluates if and elif conditions in order and executes the first matching branch.",
        syntax = "Write elif followed by another condition and a colon. Align elif with if. An optional else provides the final alternative.",
        example = LessonExample(
            code = "score = 82\nif score >= 90:\n    print(\"Excellent\")\nelif score >= 75:\n    print(\"Passed\")\nelse:\n    print(\"Failed\")",
            lineExplanations = listOf("Line 1 stores the exam score.", "Line 2 checks the highest grade.", "Line 3 displays Excellent if selected.", "Line 4 checks the passing grade.", "Line 5 displays Passed if selected.", "Line 6 introduces the final alternative.", "Line 7 displays Failed if selected."),
            executionSteps = listOf("The score does not reach 90.", "The score reaches 75.", "Python selects the elif branch.", "The remaining alternative is skipped."),
            expectedOutput = "Passed",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf()
        ),
        guidedExercise = LessonExercise(
        prompt = "Change the score so the program displays Excellent.",
        starterCode = "score = 82\nif score >= 90:\n    print(\"Excellent\")\nelif score >= 75:\n    print(\"Passed\")\nelse:\n    print(\"Failed\")",
        hints = listOf("The first condition requires at least 90.", "Change the assigned score.", "Try score = 95."),
        solution = "score = 95\nif score >= 90:\n    print(\"Excellent\")\nelif score >= 75:\n    print(\"Passed\")\nelse:\n    print(\"Failed\")",
        solutionExplanation = "The first branch matches, so no other branch executes.",
        expectedOutput = "Excellent",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "Read a number and display Positive, Negative or Zero according to its value.",
        starterCode = "",
        hints = listOf("Check number > 0 first.", "Use elif number < 0 next.", "Use else for zero."),
        solution = "number = int(input())\nif number > 0:\n    print(\"Positive\")\nelif number < 0:\n    print(\"Negative\")\nelse:\n    print(\"Zero\")",
        solutionExplanation = "The input is negative, so Python selects the second branch.",
        expectedOutput = "Negative",
        stdinLines = listOf("-5")
    ),
        commonMistakes = listOf("Write elif rather than elseif.", "Place more specific conditions before broader ones.", "Else must be the final alternative."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "How many branches execute in one if-elif-else chain?",
            options = listOf("All matching branches", "The first matching branch or else", "Always three"),
            correctIndex = 1,
            feedback = listOf("Python stops checking once a branch matches.", "Correct. Only the selected branch executes.", "The number of written branches does not determine how many execute.")
        ),
        summary = "Use elif to evaluate alternative conditions in order.",
        realWorldApplication = "Programs categorize grades, service levels and product availability."
    ),
CourseLesson(
        id = "conditions-logical-operators",
        title = "Logical operators",
        prerequisiteIds = listOf("conditions-elif"),
        objective = "Combine and reverse conditions using and, or and not.",
        whyItMatters = "Programs often need to evaluate several requirements together.",
        explanation = "Imagine entering a restricted room. You may need both permission and identification. The and operator combines requirements that must both be satisfied. The or operator accepts either requirement. The not operator reverses a value's truth state.",
        syntax = "Use and between conditions that must both be true, or between alternatives, and not before a condition to reverse its truth value.",
        example = LessonExample(
            code = "age = 25\nhas_id = True\nprint(age >= 18 and has_id)\nprint(age < 18 or has_id)\nprint(not has_id)",
            lineExplanations = listOf("Line 1 stores the age.", "Line 2 stores the identification status.", "Line 3 combines two requirements.", "Line 4 accepts either condition.", "Line 5 reverses the identification status."),
            executionSteps = listOf("Both requirements in the and expression are true.", "At least one requirement in the or expression is true.", "The not operator reverses True to False."),
            expectedOutput = "True\nTrue\nFalse",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf()
        ),
        guidedExercise = LessonExercise(
        prompt = "Change the identification status so access is granted.",
        starterCode = "age = 25\nhas_id = False\nif age >= 18 and has_id:\n    print(\"Access granted\")\nelse:\n    print(\"Access denied\")",
        hints = listOf("Both requirements must be satisfied.", "The age requirement already passes.", "Assign True to has_id."),
        solution = "age = 25\nhas_id = True\nif age >= 18 and has_id:\n    print(\"Access granted\")\nelse:\n    print(\"Access denied\")",
        solutionExplanation = "Both conditions are true, so access is granted.",
        expectedOutput = "Access granted",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "Read a number and display In range if it is between 1 and 10 inclusive, otherwise display Out of range.",
        starterCode = "",
        hints = listOf("Convert the supplied input into an integer.", "Combine number >= 1 and number <= 10.", "Use if and else to display the result."),
        solution = "number = int(input())\nif number >= 1 and number <= 10:\n    print(\"In range\")\nelse:\n    print(\"Out of range\")",
        solutionExplanation = "Eight satisfies both inclusive comparisons.",
        expectedOutput = "In range",
        stdinLines = listOf("8")
    ),
        commonMistakes = listOf("Use and rather than &&.", "Use or rather than ||.", "Use not to reverse truth values.", "Not binds more tightly than and, and and binds more tightly than or. Use parentheses for clarity."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What is the result of True and False?",
            options = listOf("True", "False", "None"),
            correctIndex = 1,
            feedback = listOf("Both operands would need to be true.", "Correct. One operand is false.", "This expression returns False.")
        ),
        summary = "Logical operators combine and reverse conditions. With Boolean operands, and requires both, or requires at least one, and not reverses the truth value.",
        realWorldApplication = "Applications combine validation rules, eligibility requirements and search filters."
    )
    )
}
