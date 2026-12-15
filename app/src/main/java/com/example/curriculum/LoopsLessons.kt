package com.example.curriculum

internal object LoopsLessons {
    val lessons = listOf(
CourseLesson(
        id = "loops-while",
        title = "Repeating instructions with while",
        prerequisiteIds = listOf("conditions-logical-operators"),
        objective = "Repeat instructions while a condition remains true.",
        whyItMatters = "Loops automate repeated work without rewriting instructions.",
        explanation = "Imagine climbing stairs until you reach the fifth floor. You repeat the same action while another step is needed. A while loop checks a condition before each repetition. Each repetition is called an iteration. When the condition becomes false, execution continues after the loop.",
        syntax = "Write while followed by a condition and a colon. Indent its body by four spaces. Update the controlling variable so the condition can eventually become false.",
        example = LessonExample(
            code = "count = 1\nwhile count <= 3:\n    print(count)\n    count = count + 1",
            lineExplanations = listOf("Line 1 initializes count to one.", "Line 2 checks whether count is at most three.", "Line 3 displays the current count.", "Line 4 increases count by one."),
            executionSteps = listOf("Count begins at one.", "The condition is true, so Python displays one.", "Count increases to two, then three.", "When count reaches four, the condition is false.", "The loop ends."),
            expectedOutput = "1\n2\n3",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Modify the loop to display numbers one through five.",
        starterCode = "count = 1\nwhile count <= 3:\n    print(count)\n    count = count + 1",
        hints = listOf("The condition controls the final number.", "Change the upper limit.", "Use while count <= 5:"),
        solution = "count = 1\nwhile count <= 5:\n    print(count)\n    count = count + 1",
        solutionExplanation = "The loop executes once for each number from one through five.",
        expectedOutput = "1\n2\n3\n4\n5"
    ),
        independentExercise = LessonExercise(
        prompt = "Create a countdown displaying 3, 2, 1 and then Go!",
        starterCode = "",
        hints = listOf("Start count at three.", "Repeat while count is greater than zero, subtracting one each time.", "Place print('Go!') outside the loop."),
        solution = "count = 3\nwhile count > 0:\n    print(count)\n    count = count - 1\nprint(\"Go!\")",
        solutionExplanation = "Count decreases until it reaches zero. The final message executes after the loop.",
        expectedOutput = "3\n2\n1\nGo!"
    ),
        commonMistakes = listOf("Remember to update the controlling variable.", "Indent every instruction belonging to the loop.", "Use a condition that can eventually become false.", "PyQuest limits execution to protect the application."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "When does a while loop stop normally?",
            options = listOf("When its condition becomes false.", "After one iteration.", "Only when the app closes."),
            correctIndex = 0,
            feedback = listOf("Correct. The condition controls repetition.", "A loop may execute many times or not at all.", "A properly written loop can finish normally.")
        ),
        summary = "While loops repeat their bodies while a condition is truthy.",
        realWorldApplication = "Programs repeat calculations, monitor changing values and process repeated tasks."
    ),
CourseLesson(
        id = "loops-for",
        title = "Repeating instructions with for",
        prerequisiteIds = listOf("loops-while"),
        objective = "Use a for loop to process successive values.",
        whyItMatters = "For loops make repeated actions easier to organize.",
        explanation = "Imagine handing one worksheet to each student in a classroom. You perform the same action for every student. Python's for loop obtains successive values from an iterable. In these beginner exercises, range supplies numerical values.",
        syntax = "Write for number in range(3): followed by an indented instruction. Range starts at zero by default.",
        example = LessonExample(
            code = "for number in range(3):\n    print(number)",
            lineExplanations = listOf("Line 1 obtains successive numbers from range.", "Line 2 displays the current number."),
            executionSteps = listOf("Range supplies zero.", "Python displays zero.", "The next iterations display one and two.", "The loop ends when no values remain."),
            expectedOutput = "0\n1\n2",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Change the loop so it displays zero through four.",
        starterCode = "for number in range(3):\n    print(number)",
        hints = listOf("Range controls the supplied numbers.", "The stop value is excluded.", "Use range(5)."),
        solution = "for number in range(5):\n    print(number)",
        solutionExplanation = "Range supplies five values beginning at zero.",
        expectedOutput = "0\n1\n2\n3\n4"
    ),
        independentExercise = LessonExercise(
        prompt = "Use a for loop to display Python three times.",
        starterCode = "",
        hints = listOf("Use range(3) for three iterations.", "Use a loop variable such as number.", "Indent print('Python') inside the loop."),
        solution = "for number in range(3):\n    print(\"Python\")",
        solutionExplanation = "The same message is displayed during all three iterations.",
        expectedOutput = "Python\nPython\nPython"
    ),
        commonMistakes = listOf("Range excludes its stop value.", "Remember the in keyword.", "Do not forget the colon or indentation."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "How many times does for number in range(4) execute its body?",
            options = listOf("Three times", "Four times", "Five times"),
            correctIndex = 1,
            feedback = listOf("Range includes zero as its first value.", "Correct. The values are zero, one, two and three.", "The stop value is excluded.")
        ),
        summary = "A for loop processes successive values from an iterable.",
        realWorldApplication = "Applications repeat operations for records, files, products and other items."
    ),
CourseLesson(
        id = "loops-range",
        title = "Generating numbers with range",
        prerequisiteIds = listOf("loops-for"),
        objective = "Generate numerical sequences using start, stop and step.",
        whyItMatters = "Controlled numerical sequences help automate counting and calculations.",
        explanation = "Range describes a sequence of integers. You can choose where it begins, where it stops and how far it advances between values. The stop value is excluded.",
        syntax = "Use range(stop), range(start, stop) or range(start, stop, step). The default start is zero and the default step is one.",
        example = LessonExample(
            code = "for number in range(2, 11, 2):\n    print(number)",
            lineExplanations = listOf("Line 1 describes values starting at two, stopping before eleven and advancing by two.", "Line 2 displays each value."),
            executionSteps = listOf("The first supplied number is two.", "Each subsequent value increases by two.", "The values four, six, eight and ten follow.", "The next candidate exceeds the stop boundary."),
            expectedOutput = "2\n4\n6\n8\n10",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Display the odd numbers one, three, five, seven and nine.",
        starterCode = "for number in range(2, 11, 2):\n    print(number)",
        hints = listOf("Odd numbers can begin at one.", "Keep the step equal to two.", "Use range(1, 10, 2)."),
        solution = "for number in range(1, 10, 2):\n    print(number)",
        solutionExplanation = "Starting at one and advancing by two produces odd numbers.",
        expectedOutput = "1\n3\n5\n7\n9"
    ),
        independentExercise = LessonExercise(
        prompt = "Use range to count backward from five to one.",
        starterCode = "",
        hints = listOf("Start at five.", "Use a stop value of zero.", "Use a negative step: range(5, 0, -1)."),
        solution = "for number in range(5, 0, -1):\n    print(number)",
        solutionExplanation = "The negative step decreases the current number.",
        expectedOutput = "5\n4\n3\n2\n1"
    ),
        commonMistakes = listOf("The stop value is not included.", "The step cannot be zero.", "Use a negative step when counting downward.", "Keep generated sequences reasonably small in PyQuest."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "Which range generates 2, 4, 6?",
            options = listOf("range(2, 6, 2)", "range(2, 7, 2)", "range(2, 7)"),
            correctIndex = 1,
            feedback = listOf("This excludes six.", "Correct. The step is two and the stop excludes seven.", "This uses a default step of one.")
        ),
        summary = "Range controls a numerical sequence using start, stop and step.",
        realWorldApplication = "Developers generate counters, intervals and numerical test cases."
    ),
CourseLesson(
        id = "loops-control",
        title = "Controlling loops with break and continue",
        prerequisiteIds = listOf("loops-range"),
        objective = "Stop a loop early or skip an iteration.",
        whyItMatters = "Sometimes repeated work should stop or skip particular values.",
        explanation = "Imagine searching through a collection of items. Once the desired item is found, you can stop searching. Alternatively, you might skip damaged items and keep searching. Break exits the innermost loop. Continue skips the remainder of the current iteration.",
        syntax = "Place break or continue inside a loop, usually under an if condition.",
        example = LessonExample(
            code = "for number in range(1, 6):\n    if number == 3:\n        continue\n    print(number)",
            lineExplanations = listOf("Line 1 supplies numbers one through five.", "Line 2 checks whether the current number is three.", "Line 3 skips the rest of that iteration.", "Line 4 displays numbers that were not skipped."),
            executionSteps = listOf("One and two are displayed.", "When number is three, continue skips print.", "The loop proceeds to four.", "Four and five are displayed."),
            expectedOutput = "1\n2\n4\n5",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Stop the loop before displaying three using break.",
        starterCode = "for number in range(1, 6):\n    if number == 3:\n        continue\n    print(number)",
        hints = listOf("Continue skips only one iteration.", "Break exits the loop.", "Replace continue with break."),
        solution = "for number in range(1, 6):\n    if number == 3:\n        break\n    print(number)",
        solutionExplanation = "When the value reaches three, break ends the loop completely.",
        expectedOutput = "1\n2"
    ),
        independentExercise = LessonExercise(
        prompt = "Display numbers one through five but skip the number two.",
        starterCode = "",
        hints = listOf("Use range(1, 6).", "Check whether number equals two.", "Use continue inside that condition."),
        solution = "for number in range(1, 6):\n    if number == 2:\n        continue\n    print(number)",
        solutionExplanation = "The iteration containing two is skipped, but the loop continues.",
        expectedOutput = "1\n3\n4\n5"
    ),
        commonMistakes = listOf("Break ends the loop, while continue skips one iteration.", "Both instructions must appear inside a loop.", "In while loops, update the controlling variable before a continue that would skip the update."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "Which instruction exits the innermost loop immediately?",
            options = listOf("continue", "print", "break"),
            correctIndex = 2,
            feedback = listOf("Continue skips the remainder of the current iteration.", "Print displays a value.", "Correct. Break exits the innermost loop.")
        ),
        summary = "Break exits a loop. Continue advances to its next iteration.",
        realWorldApplication = "Search and validation programs use these instructions to avoid unnecessary work."
    ),
CourseLesson(
        id = "loops-nested",
        title = "Understanding nested loops",
        prerequisiteIds = listOf("loops-control"),
        objective = "Understand how one loop can execute inside another.",
        whyItMatters = "Nested loops help process rows, columns and combinations of values.",
        explanation = "Imagine examining every seat in every row of a classroom. For each row, you examine its seats. The inner loop runs its complete sequence for every iteration of the outer loop.",
        syntax = "Indent an inner for loop inside an outer for loop. Indent the inner body by another four spaces.",
        example = LessonExample(
            code = "for row in range(1, 3):\n    for column in range(1, 4):\n        print(row * column)",
            lineExplanations = listOf("Line 1 supplies two row values.", "Line 2 supplies three column values for each row.", "Line 3 multiplies the current row and column."),
            executionSteps = listOf("Row begins at one.", "The inner loop displays one, two and three.", "Row advances to two.", "The inner loop restarts and displays two, four and six.", "Both loops finish."),
            expectedOutput = "1\n2\n3\n2\n4\n6",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Change the inner loop so it processes only columns one and two.",
        starterCode = "for row in range(1, 3):\n    for column in range(1, 4):\n        print(row * column)",
        hints = listOf("The inner range controls the columns.", "Remember that the stop is excluded.", "Use range(1, 3) for the columns."),
        solution = "for row in range(1, 3):\n    for column in range(1, 3):\n        print(row * column)",
        solutionExplanation = "Two rows and two columns produce four calculations.",
        expectedOutput = "1\n2\n2\n4"
    ),
        independentExercise = LessonExercise(
        prompt = "Use nested loops to display six stars, one per line, using two outer iterations and three inner iterations.",
        starterCode = "",
        hints = listOf("Use range(2) for the outer loop.", "Use range(3) for the inner loop.", "Indent print('*') inside both loops."),
        solution = "for row in range(2):\n    for column in range(3):\n        print(\"*\")",
        solutionExplanation = "Each of the two outer iterations runs three inner iterations.",
        expectedOutput = "*\n*\n*\n*\n*\n*"
    ),
        commonMistakes = listOf("Indent the inner loop correctly.", "The inner loop restarts for each outer iteration.", "Nested loops can greatly increase total execution work."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "How many times does the inner body run with two outer iterations and three inner iterations?",
            options = listOf("Five", "Six", "Three"),
            correctIndex = 1,
            feedback = listOf("The iteration counts are multiplied, not added.", "Correct. Two multiplied by three is six.", "The inner loop repeats for each outer iteration.")
        ),
        summary = "Nested loops repeat an inner sequence for each outer iteration.",
        realWorldApplication = "Programs process grids, tables, combinations and game environments using nested loops."
    )
    )
}
