package com.example.curriculum

import com.example.python.BeginnerExerciseRunner

data class ProjectCase(val input: List<String>, val expected: String, val expectedFiles: Map<String, String>? = null)
data class BeginnerProject(
    val id: String, val title: String, val requirements: String,
    val starter: String, val hints: List<String>, val solution: String,
    val explanation: String, val cases: List<ProjectCase>
)
data class ProjectCaseResult(val case: ProjectCase, val output: String, val error: String?, val passed: Boolean)

object BeginnerProjects {
    val all = listOf(
        BeginnerProject("intro", "Personal introduction generator", "Read a name and city, then print I am NAME from CITY.", "name = input()\ncity = input()\n",
            listOf("Read two lines.", "Join strings using +.", "Print the complete sentence with spaces."), "name = input()\ncity = input()\nprint('I am ' + name + ' from ' + city)", "Each input returns text; concatenation builds the sentence.",
            listOf(ProjectCase(listOf("Alex", "Manila"), "I am Alex from Manila"), ProjectCase(listOf("Sam", "Cebu"), "I am Sam from Cebu"))),
        BeginnerProject("age", "Age calculator", "Read a birth year and a reference year, then print their difference (age in years, ignoring birthday).", "birth = int(input())\nyear = int(input())\n",
            listOf("Convert both inputs to integers.", "Subtract birth from year.", "Print year - birth."), "birth = int(input())\nyear = int(input())\nprint(year - birth)", "The year difference approximates age without a birthday.",
            listOf(ProjectCase(listOf("2000", "2026"), "26"), ProjectCase(listOf("2010", "2026"), "16"))),
        BeginnerProject("shopping", "Shopping total calculator", "Read an integer unit price and quantity, then print the total.", "price = int(input())\nquantity = int(input())\n",
            listOf("Read both numbers.", "Multiply price by quantity.", "Print the product."), "price = int(input())\nquantity = int(input())\nprint(price * quantity)", "Multiplication calculates the total cost.",
            listOf(ProjectCase(listOf("25", "4"), "100"), ProjectCase(listOf("12", "3"), "36"), ProjectCase(listOf("5", "0"), "0"))),
        BeginnerProject("grade", "Grade evaluator", "Read an integer score. Print Excellent for 90 or above, Passed for 75 or above, otherwise Failed.", "score = int(input())\n",
            listOf("Check the highest threshold first.", "Use elif for 75.", "Use else for all remaining scores."), "score = int(input())\nif score >= 90:\n    print('Excellent')\nelif score >= 75:\n    print('Passed')\nelse:\n    print('Failed')", "The first matching branch determines the result.",
            listOf(ProjectCase(listOf("90"), "Excellent"), ProjectCase(listOf("75"), "Passed"), ProjectCase(listOf("74"), "Failed"))),
        BeginnerProject("parity", "Even or odd checker", "Read an integer and print Even or Odd.", "number = int(input())\n",
            listOf("Use the remainder operator %.", "Compare number % 2 with zero.", "Choose the message with if and else."), "number = int(input())\nif number % 2 == 0:\n    print('Even')\nelse:\n    print('Odd')", "Even integers have remainder zero when divided by two.",
            listOf(ProjectCase(listOf("8"), "Even"), ProjectCase(listOf("7"), "Odd"), ProjectCase(listOf("0"), "Even"))),
        BeginnerProject("table", "Multiplication table", "Read an integer and print its first five multiples, one per line.", "number = int(input())\n",
            listOf("Use range(1, 6).", "Multiply number by the loop variable.", "Print the product inside the loop."), "number = int(input())\nfor n in range(1, 6):\n    print(number * n)", "The loop repeats the calculation for each multiplier.",
            listOf(ProjectCase(listOf("3"), "3\n6\n9\n12\n15"), ProjectCase(listOf("5"), "5\n10\n15\n20\n25"))),
        BeginnerProject("countdown", "Countdown", "Read a small positive integer, print down to one, then print Go! (no real-time delay).", "count = int(input())\n",
            listOf("Repeat while count > 0.", "Print count and subtract one each time.", "Print Go! outside the loop."), "count = int(input())\nwhile count > 0:\n    print(count)\n    count = count - 1\nprint('Go!')", "The counter decreases until the loop condition is false.",
            listOf(ProjectCase(listOf("3"), "3\n2\n1\nGo!"), ProjectCase(listOf("1"), "1\nGo!"))),
        BeginnerProject("savings", "Savings calculator", "Read a monthly integer deposit and a small number of months. Accumulate deposits in a loop and print the total (no interest).", "deposit = int(input())\nmonths = int(input())\ntotal = 0\n",
            listOf("Start total at zero.", "Repeat range(months).", "Add the deposit each iteration, then print total outside."), "deposit = int(input())\nmonths = int(input())\ntotal = 0\nfor month in range(months):\n    total = total + deposit\nprint(total)", "The accumulator increases once per month.",
            listOf(ProjectCase(listOf("100", "3"), "300"), ProjectCase(listOf("50", "5"), "250"), ProjectCase(listOf("10", "0"), "0"))),
        BeginnerProject("calculator", "Simple calculator", "Read two integers followed by an operator (+, -, *). Print the result, or Invalid for any other operator.", "a = int(input())\nb = int(input())\nop = input()\n",
            listOf("Compare op with quoted operator strings.", "Use if and elif for the three operations.", "Use else to print Invalid."), "a = int(input())\nb = int(input())\nop = input()\nif op == '+':\n    print(a + b)\nelif op == '-':\n    print(a - b)\nelif op == '*':\n    print(a * b)\nelse:\n    print('Invalid')", "Each operator selects a different calculation.",
            listOf(ProjectCase(listOf("5", "2", "+"), "7"), ProjectCase(listOf("5", "2", "-"), "3"), ProjectCase(listOf("5", "2", "*"), "10"), ProjectCase(listOf("5", "2", "?"), "Invalid"))),
        BeginnerProject("guess", "Fixed-target guessing game", "The target is 7. Read one integer guess and print Too low, Too high or Correct.", "guess = int(input())\n",
            listOf("Compare guess with 7.", "Use elif for the second comparison.", "Use else when the guess equals 7."), "guess = int(input())\nif guess < 7:\n    print('Too low')\nelif guess > 7:\n    print('Too high')\nelse:\n    print('Correct')", "The comparisons give feedback for one guess. A later project can add repeated guesses.",
            listOf(ProjectCase(listOf("3"), "Too low"), ProjectCase(listOf("9"), "Too high"), ProjectCase(listOf("7"), "Correct")))
    )
    fun verify(project: BeginnerProject, code: String): List<ProjectCaseResult> =
        project.cases.map { case ->
            val result = BeginnerExerciseRunner.execute(code, case.input)
            val filesMatch = case.expectedFiles == null || result.virtualFiles == case.expectedFiles
            val fileError = if (filesMatch) null else "Virtual files differ from expected contents. Expected: " +
                case.expectedFiles + "; actual: " + result.virtualFiles
            ProjectCaseResult(case, result.stdout, result.error?.format() ?: fileError,
                result.isSuccess && result.stdout == case.expected && filesMatch)
        }
}
