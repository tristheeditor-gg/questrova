package com.example.curriculum

internal object AdvancedFundamentalsLessons {
    val lessons = listOf(
CourseLesson(
        id = "fundamentals-arithmetic",
        title = "Arithmetic operators",
        prerequisiteIds = listOf("fundamentals-numbers"),
        objective = "Perform calculations with numbers and variables.",
        whyItMatters = "Programs use mathematics to calculate prices, scores, quantities and measurements.",
        explanation = "An operator tells Python to perform an operation. Addition combines quantities. Subtraction finds a difference. Multiplication calculates repeated quantities. Division separates a value into portions. Floor division rounds the quotient downward, while modulo calculates the remainder according to Python's division rules.",
        syntax = "Use + for addition, - for subtraction, * for multiplication, / for division, // for floor division and % for modulo.",
        example = LessonExample(
            code = "print(10 + 5)\nprint(10 - 5)\nprint(10 * 5)\nprint(5 / 2)\nprint(5 // 2)\nprint(5 % 2)",
            lineExplanations = listOf("Line 1 adds 10 and 5.", "Line 2 subtracts 5 from 10.", "Line 3 multiplies 10 by 5.", "Line 4 calculates ordinary division.", "Line 5 calculates the floored quotient.", "Line 6 calculates the remainder."),
            executionSteps = listOf("Python evaluates each arithmetic expression.", "The calculated value is passed to print.", "The six results appear in instruction order."),
            expectedOutput = "15\n5\n50\n2.5\n2\n1",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf()
        ),
        guidedExercise = LessonExercise(
        prompt = "Calculate the total price of four items costing 25 each.",
        starterCode = "price = 25\nquantity = 4\nprint(price + quantity)",
        hints = listOf("A total purchase price uses multiplication.", "Replace the plus operator.", "Use print(price * quantity)."),
        solution = "price = 25\nquantity = 4\nprint(price * quantity)",
        solutionExplanation = "The multiplication calculates four groups of 25.",
        expectedOutput = "100",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "There are 17 candies and five children. Display the candies each child receives, then the remaining candies.",
        starterCode = "",
        hints = listOf("Use floor division to find the whole number of candies.", "Use modulo to calculate the remainder.", "Try print(17 // 5) and print(17 % 5)."),
        solution = "print(17 // 5)\nprint(17 % 5)",
        solutionExplanation = "Each child receives three candies, leaving two candies.",
        expectedOutput = "3\n2",
        stdinLines = listOf()
    ),
        commonMistakes = listOf("Use * instead of x for multiplication.", "The / and // operators have different meanings.", "Division by zero is invalid.", "Quoted numbers are strings rather than numerical values."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What is the result of 17 % 5?",
            options = listOf("3", "2", "5"),
            correctIndex = 1,
            feedback = listOf("Three is the whole quotient.", "Correct. Seventeen divided into groups of five leaves two.", "Five is the divisor.")
        ),
        summary = "Arithmetic operators calculate numerical results from values and variables.",
        realWorldApplication = "Shopping applications calculate purchase totals, discounts and quantities."
    ),
CourseLesson(
        id = "fundamentals-precedence",
        title = "Operator precedence",
        prerequisiteIds = listOf("fundamentals-arithmetic"),
        objective = "Predict calculation order and use parentheses.",
        whyItMatters = "Correct calculation order prevents unexpected numerical results.",
        explanation = "Python follows mathematical precedence. Multiplication, division, floor division and modulo take priority over addition and subtraction. Operators of equal precedence in these groups are evaluated from left to right. Parentheses let you explicitly group a calculation.",
        syntax = "Use parentheses around an expression that should be evaluated first. Compare 2 + 3 * 4 with (2 + 3) * 4.",
        example = LessonExample(
            code = "print(2 + 3 * 4)\nprint((2 + 3) * 4)",
            lineExplanations = listOf("Line 1 multiplies 3 by 4 before adding 2.", "Line 2 adds 2 and 3 before multiplying by 4."),
            executionSteps = listOf("The first expression calculates 3 * 4 as 12.", "Adding 2 produces 14.", "The second expression groups 2 + 3.", "Multiplying the grouped result by 4 produces 20."),
            expectedOutput = "14\n20",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf()
        ),
        guidedExercise = LessonExercise(
        prompt = "Add parentheses to make the result equal 20.",
        starterCode = "print(2 + 3 * 4)",
        hints = listOf("Multiplication currently happens first.", "Group the addition.", "Put parentheses around 2 + 3."),
        solution = "print((2 + 3) * 4)",
        solutionExplanation = "The grouped addition produces five before multiplication.",
        expectedOutput = "20",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "Calculate the average of scores 80, 90 and 100.",
        starterCode = "",
        hints = listOf("Add all three scores.", "Group their sum using parentheses.", "Divide the grouped sum by three."),
        solution = "print((80 + 90 + 100) // 3)",
        solutionExplanation = "The sum is 270. Dividing by three gives exactly 90 in this example. Ordinary division is preferable when an average may contain a fractional part.",
        expectedOutput = "90",
        stdinLines = listOf()
    ),
        commonMistakes = listOf("Do not assume every expression evaluates strictly from left to right.", "Use parentheses to group an entire sum before dividing.", "Use ordinary division when fractional results matter."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What is the result of 10 + 2 * 3?",
            options = listOf("36", "16", "30"),
            correctIndex = 1,
            feedback = listOf("This would require grouping 10 + 2 first.", "Correct. Multiply 2 by 3, then add 10.", "This does not follow the expression.")
        ),
        summary = "Operator precedence determines calculation order. Parentheses make grouping explicit.",
        realWorldApplication = "Financial calculations and score averages depend on correct grouping."
    ),
CourseLesson(
        id = "fundamentals-input",
        title = "Receiving user input",
        prerequisiteIds = listOf("fundamentals-precedence"),
        objective = "Receive text from a user using input().",
        whyItMatters = "Input allows programs to respond to different users and situations.",
        explanation = "Previous programs used values already written into their code. Interactive programs receive information from a user. The input function reads a line of text and returns it as a string. PyQuest supplies these lines through its Program input field before execution.",
        syntax = "Write name = input() to read the next available input line and store it in name.",
        example = LessonExample(
            code = "name = input()\nprint(\"Hello, \" + name)",
            lineExplanations = listOf("Line 1 reads the first supplied input line.", "Line 2 combines greeting text with the entered name."),
            executionSteps = listOf("The supplied input contains Alex.", "input reads Alex as a string.", "The string is assigned to name.", "The greeting is displayed."),
            expectedOutput = "Hello, Alex",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf("Alex")
        ),
        guidedExercise = LessonExercise(
        prompt = "Read the supplied name and display a welcome message.",
        starterCode = "name = input()\nprint(name)",
        hints = listOf("The variable already contains the supplied input.", "Combine Welcome, and the variable.", "Use print(\"Welcome, \" + name)."),
        solution = "name = input()\nprint(\"Welcome, \" + name)",
        solutionExplanation = "The greeting combines fixed text with the supplied name.",
        expectedOutput = "Welcome, Sam",
        stdinLines = listOf("Sam")
    ),
        independentExercise = LessonExercise(
        prompt = "Read two input lines into variables named city and country, then display both values in order.",
        starterCode = "",
        hints = listOf("Call input() twice.", "Store the first value in city.", "Print city followed by country."),
        solution = "city = input()\ncountry = input()\nprint(city)\nprint(country)",
        solutionExplanation = "Each call to input reads the next available input line.",
        expectedOutput = "Manila\nPhilippines",
        stdinLines = listOf("Manila", "Philippines")
    ),
        commonMistakes = listOf("Supply an input line for every input() call.", "input() returns text, even when the user enters digits.", "Do not quote a variable when reading its stored value.", "PyQuest uses pre-entered input lines rather than a live terminal prompt."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What data type does input() return?",
            options = listOf("Integer", "String", "Float"),
            correctIndex = 1,
            feedback = listOf("Numbers require explicit conversion when needed.", "Correct. input returns text.", "Floating-point conversion is a separate operation.")
        ),
        summary = "Use input() to receive text and store the returned value in a variable.",
        realWorldApplication = "Programs receive usernames, search queries and other information from users."
    ),
CourseLesson(
        id = "fundamentals-conversion",
        title = "Converting data types",
        prerequisiteIds = listOf("fundamentals-input"),
        objective = "Convert text into numbers and numbers into text.",
        whyItMatters = "Values often need conversion before they can be calculated or combined.",
        explanation = "The text 25 and the integer 25 are different types of values. Text can be combined with other text, while numbers can be used in arithmetic. Python provides functions that convert suitable values between types.",
        syntax = "Use int(value) for integer conversion, float(value) for floating-point conversion and str(value) for text conversion.",
        example = LessonExample(
            code = "age = int(input())\nprint(age + 1)",
            lineExplanations = listOf("Line 1 reads input and converts its text into an integer.", "Line 2 adds one to the numerical value."),
            executionSteps = listOf("input reads the supplied text 25.", "int converts the text into integer 25.", "Python adds one.", "print displays 26."),
            expectedOutput = "26",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf("25")
        ),
        guidedExercise = LessonExercise(
        prompt = "Read the supplied quantity and double it.",
        starterCode = "quantity = input()\nprint(quantity)",
        hints = listOf("The input is initially a string.", "Convert it using int().", "Multiply the converted quantity by two."),
        solution = "quantity = int(input())\nprint(quantity * 2)",
        solutionExplanation = "Integer conversion allows ordinary numerical multiplication.",
        expectedOutput = "24",
        stdinLines = listOf("12")
    ),
        independentExercise = LessonExercise(
        prompt = "Read the supplied decimal price, convert it to a float, add 2.5, and display the result.",
        starterCode = "",
        hints = listOf("Use input() to receive the price.", "Convert the text using float().", "Add 2.5 and print the result."),
        solution = "price = float(input())\nprint(price + 2.5)",
        solutionExplanation = "Floating-point conversion allows calculations involving decimal values.",
        expectedOutput = "13.0",
        stdinLines = listOf("10.5")
    ),
        commonMistakes = listOf("int('hello') cannot convert ordinary words into an integer.", "int('2.5') is not valid integer-text conversion.", "Use float() when decimal input is expected.", "Use str() before joining a number with text."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "Which expression converts the string 25 into an integer?",
            options = listOf("int(\"25\")", "str(\"25\")", "float(\"25\")"),
            correctIndex = 0,
            feedback = listOf("Correct. int converts the suitable text into an integer.", "str produces text.", "float produces a floating-point number.")
        ),
        summary = "Convert values explicitly when their types do not match the required operation.",
        realWorldApplication = "Calculator and checkout applications convert user-entered numbers before performing arithmetic."
    ),
CourseLesson(
        id = "fundamentals-string-operations",
        title = "Working with strings",
        prerequisiteIds = listOf("fundamentals-conversion"),
        objective = "Combine text, count characters and change letter case.",
        whyItMatters = "String operations help programs prepare messages and process text.",
        explanation = "Strings contain sequences of characters. You can join strings with the plus operator, count their characters with len(), and create uppercase or lowercase versions with string methods. A method performs an operation associated with a value.",
        syntax = "Use text + other_text to concatenate strings, len(text) to count characters, text.upper() for uppercase and text.lower() for lowercase.",
        example = LessonExample(
            code = "name = \"Python\"\nprint(\"Hello, \" + name)\nprint(len(name))\nprint(name.upper())\nprint(name.lower())",
            lineExplanations = listOf("Line 1 stores the original string.", "Line 2 joins greeting text and name.", "Line 3 counts the characters.", "Line 4 displays an uppercase version.", "Line 5 displays a lowercase version."),
            executionSteps = listOf("Python stores the string Python.", "Concatenation creates the greeting.", "len returns six.", "The methods return uppercase and lowercase strings."),
            expectedOutput = "Hello, Python\n6\nPYTHON\npython",
            environment = LessonEnvironment.APP_SUBSET,
            stdinLines = listOf()
        ),
        guidedExercise = LessonExercise(
        prompt = "Display the uppercase version of the supplied word and its character count.",
        starterCode = "word = \"learning\"\nprint(word)",
        hints = listOf("Use the upper method.", "Use len to count characters.", "Print word.upper() followed by len(word)."),
        solution = "word = \"learning\"\nprint(word.upper())\nprint(len(word))",
        solutionExplanation = "The uppercase method returns LEARNING, while len counts eight characters.",
        expectedOutput = "LEARNING\n8",
        stdinLines = listOf()
    ),
        independentExercise = LessonExercise(
        prompt = "Read a username, display its lowercase version, and display its character count.",
        starterCode = "",
        hints = listOf("Store the input in a variable.", "Call the lower method.", "Use len on the stored username."),
        solution = "username = input()\nprint(username.lower())\nprint(len(username))",
        solutionExplanation = "The program produces a lowercase version and counts characters in the original string.",
        expectedOutput = "alex\n4",
        stdinLines = listOf("Alex")
    ),
        commonMistakes = listOf("Remember the parentheses when calling upper() or lower().", "len is a function, not a method in this syntax.", "String methods return new values rather than changing the original string.", "Concatenation does not automatically insert spaces."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What does \"python\".upper() return?",
            options = listOf("python", "PYTHON", "6"),
            correctIndex = 1,
            feedback = listOf("This is the original lowercase string.", "Correct. upper returns an uppercase version.", "Six is the character count.")
        ),
        summary = "Use concatenation, len and string methods to work with text values.",
        realWorldApplication = "Applications format messages, normalize usernames and inspect text."
    )
    )
}
