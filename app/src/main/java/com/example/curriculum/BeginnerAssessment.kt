package com.example.curriculum

data class AssessmentQuestion(val lessonId: String, val prompt: String, val options: List<String>, val correct: Int, val explanation: String)
data class AssessmentTask(val project: BeginnerProject, val lessonId: String)
data class AssessmentScore(val theory: Int, val coding: Int) {
    val passed: Boolean get() = theory in 16..20 && coding in 4..5
}

object BeginnerAssessment {
    val questions = listOf(
        AssessmentQuestion("intro-first-program", "What does print('Hi') display?", listOf("Hi", "'Hi'", "print"), 0, "Quotes delimit the string; print displays its contents."),
        AssessmentQuestion("intro-multiple-instructions", "Two consecutive print instructions normally execute in which order?", listOf("Bottom to top", "Top to bottom", "Random"), 1, "Consecutive statements execute in written order."),
        AssessmentQuestion("intro-comments", "Which symbol starts a Python comment?", listOf("//", "#", ";"), 1, "Python uses # outside strings."),
        AssessmentQuestion("intro-syntax-errors", "Which instruction has matching quotes and parentheses?", listOf("print('Hi'", "print('Hi)", "print('Hi')"), 2, "Both delimiters must close."),
        AssessmentQuestion("fundamentals-variables", "What does x = 5 do?", listOf("Assigns 5 to x", "Prints 5", "Tests equality"), 0, "Assignment associates a name with a value."),
        AssessmentQuestion("fundamentals-variable-names", "Which is a valid variable name?", listOf("2score", "test score", "test_score"), 2, "Underscores are permitted, spaces are not."),
        AssessmentQuestion("fundamentals-strings", "What type is '25'?", listOf("Integer", "String", "Float"), 1, "Quoted digits are text."),
        AssessmentQuestion("fundamentals-numbers", "Which is a float?", listOf("4", "'4.5'", "4.5"), 2, "A decimal literal is a float."),
        AssessmentQuestion("fundamentals-arithmetic", "What is 17 % 5?", listOf("2", "3", "5"), 0, "Modulo gives the remainder here."),
        AssessmentQuestion("fundamentals-precedence", "What is 2 + 3 * 4?", listOf("20", "14", "24"), 1, "Multiplication precedes addition."),
        AssessmentQuestion("fundamentals-input", "What type does input() return?", listOf("Float", "Integer", "String"), 2, "Input returns text."),
        AssessmentQuestion("fundamentals-conversion", "What is int('8') + 2?", listOf("10", "82", "Error"), 0, "The text is converted before addition."),
        AssessmentQuestion("fundamentals-string-operations", "What does 'cat'.upper() return?", listOf("cat", "CAT", "3"), 1, "upper returns uppercase text."),
        AssessmentQuestion("conditions-booleans", "Which is a Boolean literal?", listOf("true", "'True'", "True"), 2, "Python capitalizes Boolean literals."),
        AssessmentQuestion("conditions-comparisons", "What is 18 >= 18?", listOf("True", "False", "18"), 0, "The comparison includes equality."),
        AssessmentQuestion("conditions-if", "When does an if body execute?", listOf("Always", "When its condition is truthy", "Never"), 1, "The condition controls the body."),
        AssessmentQuestion("conditions-elif", "Which branch runs when several conditions in an if-elif chain match?", listOf("All", "Last", "First matching"), 2, "Python selects the first match."),
        AssessmentQuestion("conditions-logical-operators", "What is True and False?", listOf("False", "True", "None"), 0, "Both Boolean operands must be true."),
        AssessmentQuestion("loops-range", "Which values does range(1, 4) supply?", listOf("1, 2, 3, 4", "1, 2, 3", "0, 1, 2, 3"), 1, "The stop value is excluded."),
        AssessmentQuestion("loops-control", "What does break do inside a loop?", listOf("Skips only this iteration", "Restarts the loop", "Exits the innermost loop"), 2, "Break terminates the innermost loop.")
    )
    val tasks = listOf(
        AssessmentTask(BeginnerProject("double", "Double a number", "Read one integer and print twice its value.", "n = int(input())\n", emptyList(), "n = int(input())\nprint(n * 2)", "", listOf(ProjectCase(listOf("4"), "8"), ProjectCase(listOf("-3"), "-6"), ProjectCase(listOf("0"), "0"))), "fundamentals-arithmetic"),
        AssessmentTask(BeginnerProject("greet", "Uppercase greeting", "Read a name and print HELLO followed by a space and the uppercase name.", "name = input()\n", emptyList(), "name = input()\nprint('HELLO ' + name.upper())", "", listOf(ProjectCase(listOf("Alex"), "HELLO ALEX"), ProjectCase(listOf("sam"), "HELLO SAM"))), "fundamentals-string-operations"),
        AssessmentTask(BeginnerProject("threshold", "Temperature decision", "Read an integer temperature. Print Hot if it is above 30; otherwise print Normal.", "t = int(input())\n", emptyList(), "t = int(input())\nif t > 30:\n    print('Hot')\nelse:\n    print('Normal')", "", listOf(ProjectCase(listOf("31"), "Hot"), ProjectCase(listOf("30"), "Normal"), ProjectCase(listOf("15"), "Normal"))), "conditions-else"),
        AssessmentTask(BeginnerProject("sum", "Sum from one to n", "Read an integer n between 0 and 20. Print the sum of integers from 1 through n.", "n = int(input())\ntotal = 0\n", emptyList(), "n = int(input())\ntotal = 0\nfor i in range(1, n + 1):\n    total = total + i\nprint(total)", "", listOf(ProjectCase(listOf("4"), "10"), ProjectCase(listOf("0"), "0"), ProjectCase(listOf("6"), "21"))), "loops-for"),
        AssessmentTask(BeginnerProject("skip", "Skip a number", "Read an integer from 1 to 5. Print numbers 1 through 5 except the input number, each on its own line.", "skip = int(input())\n", emptyList(), "skip = int(input())\nfor i in range(1, 6):\n    if i == skip:\n        continue\n    print(i)", "", listOf(ProjectCase(listOf("1"), "2\n3\n4\n5"), ProjectCase(listOf("3"), "1\n2\n4\n5"), ProjectCase(listOf("5"), "1\n2\n3\n4"))), "loops-control")
    )
    fun score(answers: List<Int>, codingPassed: List<Boolean>): AssessmentScore =
        AssessmentScore(questions.indices.count { answers.getOrNull(it) == questions[it].correct },
            tasks.indices.count { codingPassed.getOrNull(it) == true })
}
