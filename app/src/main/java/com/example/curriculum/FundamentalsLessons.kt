package com.example.curriculum

internal object FundamentalsLessons {
    val lessons = listOf(
CourseLesson(
        id = "fundamentals-variables",
        title = "Your first variable",
        prerequisiteIds = listOf("intro-syntax-errors"),
        objective = "Store a value in a variable and display it.",
        whyItMatters = "Variables let programs remember and reuse information.",
        explanation = "Imagine placing a name label on a storage box. You can refer to the contents using the label. A Python variable is a name that refers to a value.",
        syntax = "Write a variable name, an equals sign and a value. The equals sign assigns the value to the name. Use the name without quotes when displaying its stored value.",
        example = LessonExample(
            code = "name = \"Alex\"\nprint(name)",
            lineExplanations = listOf("Line 1 assigns the string Alex to name.", "Line 2 displays the value associated with name."),
            executionSteps = listOf("Python reads the assignment.", "The name now refers to Alex.", "print reads the stored value.", "Alex is displayed."),
            expectedOutput = "Alex",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Change the stored name to Sam.",
        starterCode = "name = \"Alex\"\nprint(name)",
        hints = listOf("Change the assigned value.", "Keep the variable name unchanged.", "Use name = \"Sam\"."),
        solution = "name = \"Sam\"\nprint(name)",
        solutionExplanation = "The variable refers to Sam, so print displays Sam.",
        expectedOutput = "Sam"
    ),
        independentExercise = LessonExercise(
        prompt = "Create a variable called city containing Manila, then display it.",
        starterCode = "",
        hints = listOf("Create a variable named city.", "Assign the quoted text Manila.", "Use print(city) on the next line."),
        solution = "city = \"Manila\"\nprint(city)",
        solutionExplanation = "The city variable stores a string that can be reused.",
        expectedOutput = "Manila"
    ),
        commonMistakes = listOf("print(\"name\") displays the literal word name.", "print(name) displays the stored value.", "Assign a variable before attempting to read it."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "What does the equals sign do in name = \"Alex\"?",
            options = listOf("Displays Alex.", "Assigns a value.", "Deletes the variable."),
            correctIndex = 1,
            feedback = listOf("Assignment does not display output.", "Correct. The name becomes associated with the value.", "The equals sign does not delete variables.")
        ),
        summary = "A variable is a name referring to a value. Assignment uses =.",
        realWorldApplication = "Applications store usernames, prices and settings using variables."
    ),
CourseLesson(
        id = "fundamentals-variable-names",
        title = "Naming variables",
        prerequisiteIds = listOf("fundamentals-variables"),
        objective = "Choose valid and meaningful variable names.",
        whyItMatters = "Clear names make programs easier to understand and maintain.",
        explanation = "Imagine organizing drawers using labels. A label such as school_supplies is clearer than a random letter. Variable names should describe their values.",
        syntax = "Begin a simple variable name with a letter or underscore. Numbers may follow. Spaces are not allowed. Use underscores between words. Python names are case-sensitive.",
        example = LessonExample(
            code = "first_name = \"Alex\"\nprint(first_name)",
            lineExplanations = listOf("Line 1 uses an underscore to separate words.", "Line 2 reads the variable using its exact name."),
            executionSteps = listOf("Python recognizes the valid identifier.", "Alex is assigned.", "print displays the stored value."),
            expectedOutput = "Alex",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Repair the variable name by replacing the space with an underscore.",
        starterCode = "favorite color = \"Blue\"\nprint(favorite_color)",
        hints = listOf("Variable names cannot contain spaces.", "Use an underscore between the words.", "Write favorite_color = \"Blue\"."),
        solution = "favorite_color = \"Blue\"\nprint(favorite_color)",
        solutionExplanation = "Both instructions use the same valid variable name.",
        expectedOutput = "Blue"
    ),
        independentExercise = LessonExercise(
        prompt = "Create a variable called player_name containing Jamie and display it.",
        starterCode = "",
        hints = listOf("Use lowercase letters.", "Separate the two words with an underscore.", "Display the value using print(player_name)."),
        solution = "player_name = \"Jamie\"\nprint(player_name)",
        solutionExplanation = "The descriptive name identifies the value clearly.",
        expectedOutput = "Jamie"
    ),
        commonMistakes = listOf("Do not begin a variable name with a number.", "Do not include spaces in names.", "Avoid Python keywords and built-in names such as print.", "name and Name are different identifiers."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "Which is a valid descriptive variable name?",
            options = listOf("first name", "2name", "first_name"),
            correctIndex = 2,
            feedback = listOf("Spaces are not permitted.", "Names cannot start with a number.", "Correct. Letters and underscores are valid.")
        ),
        summary = "Use meaningful names, underscores and consistent capitalization.",
        realWorldApplication = "Clear names help teams understand and maintain large programs."
    ),
CourseLesson(
        id = "fundamentals-strings",
        title = "Understanding strings",
        prerequisiteIds = listOf("fundamentals-variable-names"),
        objective = "Recognize text values and store them as strings.",
        whyItMatters = "Programs use strings for names, messages, addresses and other text.",
        explanation = "Imagine a label containing written words. The label can contain letters, spaces, numbers and punctuation. Python calls a text value a string.",
        syntax = "Strings use matching single or double quotation marks. A quoted number is text, not a numerical value. Quotes describe the boundaries of a string and are not normally displayed.",
        example = LessonExample(
            code = "message = \"Welcome to Python\"\nprint(message)",
            lineExplanations = listOf("Line 1 stores a string in message.", "Line 2 displays the stored text."),
            executionSteps = listOf("Python recognizes the quoted text.", "The string is assigned to message.", "print displays its characters."),
            expectedOutput = "Welcome to Python",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Change the string so the program displays Learning is fun.",
        starterCode = "message = \"Welcome to Python\"\nprint(message)",
        hints = listOf("Modify the quoted text.", "Keep the quotation marks.", "Use message = \"Learning is fun\"."),
        solution = "message = \"Learning is fun\"\nprint(message)",
        solutionExplanation = "The variable now contains the requested string.",
        expectedOutput = "Learning is fun"
    ),
        independentExercise = LessonExercise(
        prompt = "Store 123 Main Street in a variable called address and display it.",
        starterCode = "",
        hints = listOf("An address contains text.", "Put the entire address inside quotes.", "Use print(address)."),
        solution = "address = \"123 Main Street\"\nprint(address)",
        solutionExplanation = "Although the address contains digits, the complete value is text.",
        expectedOutput = "123 Main Street"
    ),
        commonMistakes = listOf("Use matching quotation marks.", "A string can contain spaces.", "Quoted digits represent text.", "Do not confuse variable names with quoted strings."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "Which represents a string?",
            options = listOf("\"123\"", "123", "12.5"),
            correctIndex = 0,
            feedback = listOf("Correct. Quotation marks create a string.", "This is an integer.", "This is a floating-point number.")
        ),
        summary = "Strings represent text and use matching quotation marks.",
        realWorldApplication = "Messages, product names and search queries are commonly represented as strings."
    ),
CourseLesson(
        id = "fundamentals-numbers",
        title = "Integers and floating-point numbers",
        prerequisiteIds = listOf("fundamentals-strings"),
        objective = "Recognize whole numbers and decimal numbers.",
        whyItMatters = "Numerical values allow programs to work with quantities and measurements.",
        explanation = "Imagine counting five apples versus measuring 2.5 liters of water. Counting uses whole numbers. Measurements often require fractional values.",
        syntax = "An integer represents a whole number, such as 25. A float represents a floating-point number, such as 19.99. Write ordinary numerical values without quotation marks.",
        example = LessonExample(
            code = "quantity = 5\nprice = 19.99\nprint(quantity)\nprint(price)",
            lineExplanations = listOf("Line 1 assigns an integer.", "Line 2 assigns a floating-point number.", "Line 3 displays the quantity.", "Line 4 displays the price."),
            executionSteps = listOf("Python stores the integer.", "Python stores the float.", "The two print instructions display their values in order."),
            expectedOutput = "5\n19.99",
            environment = LessonEnvironment.APP_SUBSET
        ),
        guidedExercise = LessonExercise(
        prompt = "Change quantity to 10 and price to 25.5.",
        starterCode = "quantity = 5\nprice = 19.99\nprint(quantity)\nprint(price)",
        hints = listOf("Change the assigned numbers.", "Keep the values unquoted.", "Use quantity = 10 and price = 25.5."),
        solution = "quantity = 10\nprice = 25.5\nprint(quantity)\nprint(price)",
        solutionExplanation = "The quantity is an integer and the price is a float.",
        expectedOutput = "10\n25.5"
    ),
        independentExercise = LessonExercise(
        prompt = "Store 20 in age and 1.75 in height, then display both in that order.",
        starterCode = "",
        hints = listOf("Create two variables.", "Write the numerical values without quotes.", "Use print(age) followed by print(height)."),
        solution = "age = 20\nheight = 1.75\nprint(age)\nprint(height)",
        solutionExplanation = "The program stores a whole number and a decimal number.",
        expectedOutput = "20\n1.75"
    ),
        commonMistakes = listOf("Putting numbers inside quotes creates strings.", "Use a decimal point rather than a comma.", "Floats may approximate decimal values rather than represent them exactly."),
        knowledgeCheck = LessonKnowledgeCheck(
            question = "Which value is a float?",
            options = listOf("20", "3.14", "\"3.14\""),
            correctIndex = 1,
            feedback = listOf("20 is an integer.", "Correct. 3.14 is a floating-point number.", "Quotation marks make this a string.")
        ),
        summary = "Integers represent whole numbers. Floats represent floating-point numerical values.",
        realWorldApplication = "Programs use numbers for quantities, measurements, scores and calculations."
    )
    )
}
