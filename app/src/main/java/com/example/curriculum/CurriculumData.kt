package com.example.curriculum

object CurriculumData {

    val topics: List<PythonTopic> = PythonTopic.entries

    val challenges: List<CodingChallenge> = listOf(
        // 1. VARIABLES & TYPES
        CodingChallenge(
            id = "var_swap",
            topic = PythonTopic.VARIABLES,
            title = "Tuple Swap",
            difficulty = Difficulty.BEGINNER,
            prompt = "Swap the values of variables `a` and `b` so that `a` becomes 20 and `b` becomes 10, then print them on one line.",
            starterCode = "a = 10\nb = 20\n# Swap a and b below\n\nprint(a, b)\n",
            hint = "In Python, you can swap two variables in a single line using tuple unpacking: a, b = b, a",
            sampleSolution = "a = 10\nb = 20\na, b = b, a\nprint(a, b)\n",
            testCases = listOf(
                ChallengeTestCase("Output prints swapped values", "", "20 10"),
                ChallengeTestCase("Variables a and b hold swapped values", "print(a == 20 and b == 10)", "20 10\nTrue"),
            ),
        ),
        CodingChallenge(
            id = "fstring_badge",
            topic = PythonTopic.VARIABLES,
            title = "F-String Formatter",
            difficulty = Difficulty.BEGINNER,
            prompt = "Given `name = \"Ada\"` and `score = 95`, print the exact message:\n`Ada scored 95/100!`",
            starterCode = "name = \"Ada\"\nscore = 95\n# Print using an f-string\n",
            hint = "Use f\"{name} scored {score}/100!\" inside print().",
            sampleSolution = "name = \"Ada\"\nscore = 95\nprint(f\"{name} scored {score}/100!\")\n",
            testCases = listOf(
                ChallengeTestCase("Exact formatted output", "", "Ada scored 95/100!"),
            ),
        ),
        CodingChallenge(
            id = "celsius_to_f",
            topic = PythonTopic.VARIABLES,
            title = "Temperature Converter",
            difficulty = Difficulty.EASY,
            prompt = "Write a function `to_fahrenheit(c)` that converts Celsius to Fahrenheit using `c * 9 / 5 + 32` and returns the result.",
            starterCode = "def to_fahrenheit(c):\n    # Return Fahrenheit value\n    pass\n",
            hint = "Use `return c * 9 / 5 + 32` inside the function.",
            sampleSolution = "def to_fahrenheit(c):\n    return c * 9 / 5 + 32\n",
            testCases = listOf(
                ChallengeTestCase("0°C -> 32.0°F", "print(to_fahrenheit(0))", "32.0"),
                ChallengeTestCase("100°C -> 212.0°F", "print(to_fahrenheit(100))", "212.0"),
                ChallengeTestCase("-40°C -> -40.0°F", "print(to_fahrenheit(-40))", "-40.0"),
            ),
        ),

        // 2. CONTROL FLOW
        CodingChallenge(
            id = "even_or_odd",
            topic = PythonTopic.CONTROL_FLOW,
            title = "Parity Checker",
            difficulty = Difficulty.BEGINNER,
            prompt = "Write a function `parity(n)` that returns `\"Even\"` if `n` is divisible by 2, and `\"Odd\"` otherwise.",
            starterCode = "def parity(n):\n    # Check n % 2\n    pass\n",
            hint = "An integer is even when `n % 2 == 0`.",
            sampleSolution = "def parity(n):\n    if n % 2 == 0:\n        return \"Even\"\n    return \"Odd\"\n",
            testCases = listOf(
                ChallengeTestCase("parity(4) -> Even", "print(parity(4))", "Even"),
                ChallengeTestCase("parity(7) -> Odd", "print(parity(7))", "Odd"),
                ChallengeTestCase("parity(0) -> Even", "print(parity(0))", "Even"),
            ),
        ),
        CodingChallenge(
            id = "grade_mapper",
            topic = PythonTopic.CONTROL_FLOW,
            title = "Grade Classifier",
            difficulty = Difficulty.EASY,
            prompt = "Write `grade(score)` returning `\"A\"` for 90+, `\"B\"` for 80–89, `\"C\"` for 70–79, and `\"Retry\"` below 70.",
            starterCode = "def grade(score):\n    # Use if / elif / else\n    pass\n",
            hint = "Check from highest threshold (score >= 90) down to lowest.",
            sampleSolution = "def grade(score):\n    if score >= 90:\n        return \"A\"\n    elif score >= 80:\n        return \"B\"\n    elif score >= 70:\n        return \"C\"\n    else:\n        return \"Retry\"\n",
            testCases = listOf(
                ChallengeTestCase("score 95 -> A", "print(grade(95))", "A"),
                ChallengeTestCase("score 82 -> B", "print(grade(82))", "B"),
                ChallengeTestCase("score 70 -> C", "print(grade(70))", "C"),
                ChallengeTestCase("score 64 -> Retry", "print(grade(64))", "Retry"),
            ),
        ),

        // 3. LOOPS & ITERATION
        CodingChallenge(
            id = "sum_to_n",
            topic = PythonTopic.LOOPS,
            title = "Triangular Sum",
            difficulty = Difficulty.BEGINNER,
            prompt = "Write `sum_up_to(n)` using a loop to return the sum of all integers from `1` to `n` inclusive.",
            starterCode = "def sum_up_to(n):\n    total = 0\n    # Loop from 1 to n\n    return total\n",
            hint = "Remember `range(1, n + 1)` includes `n`!",
            sampleSolution = "def sum_up_to(n):\n    total = 0\n    for i in range(1, n + 1):\n        total += i\n    return total\n",
            testCases = listOf(
                ChallengeTestCase("sum_up_to(5) -> 15", "print(sum_up_to(5))", "15"),
                ChallengeTestCase("sum_up_to(10) -> 55", "print(sum_up_to(10))", "55"),
                ChallengeTestCase("sum_up_to(1) -> 1", "print(sum_up_to(1))", "1"),
            ),
        ),
        CodingChallenge(
            id = "fizzbuzz_line",
            topic = PythonTopic.LOOPS,
            title = "Mini FizzBuzz",
            difficulty = Difficulty.EASY,
            prompt = "Print numbers from `1` to `15`, replacing multiples of 3 with `Fizz`, multiples of 5 with `Buzz`, and multiples of both with `FizzBuzz`.",
            starterCode = "for n in range(1, 16):\n    # Your conditions here\n    pass\n",
            hint = "Check `n % 15 == 0` (or `n % 3 == 0 and n % 5 == 0`) first!",
            sampleSolution = "for n in range(1, 16):\n    if n % 15 == 0:\n        print(\"FizzBuzz\")\n    elif n % 3 == 0:\n        print(\"Fizz\")\n    elif n % 5 == 0:\n        print(\"Buzz\")\n    else:\n        print(n)\n",
            testCases = listOf(
                ChallengeTestCase(
                    "1..15 FizzBuzz sequence",
                    "",
                    "1\n2\nFizz\n4\nBuzz\nFizz\n7\n8\nFizz\nBuzz\n11\nFizz\n13\n14\nFizzBuzz"
                ),
            ),
        ),
        CodingChallenge(
            id = "count_vowels",
            topic = PythonTopic.LOOPS,
            title = "Vowel Counter",
            difficulty = Difficulty.EASY,
            prompt = "Write `count_vowels(text)` that counts how many vowels (`a, e, i, o, u`, case-insensitive) appear in `text`.",
            starterCode = "def count_vowels(text):\n    # Loop through text.lower()\n    pass\n",
            hint = "Loop `for ch in text.lower():` and check `if ch in \"aeiou\":`.",
            sampleSolution = "def count_vowels(text):\n    count = 0\n    for ch in text.lower():\n        if ch in \"aeiou\":\n            count += 1\n    return count\n",
            testCases = listOf(
                ChallengeTestCase("count_vowels('Python') -> 1", "print(count_vowels('Python'))", "1"),
                ChallengeTestCase("count_vowels('Education') -> 5", "print(count_vowels('Education'))", "5"),
                ChallengeTestCase("count_vowels('rhythm') -> 0", "print(count_vowels('rhythm'))", "0"),
            ),
        ),

        // 4. LISTS & TUPLES
        CodingChallenge(
            id = "filter_positives",
            topic = PythonTopic.LISTS,
            title = "Positive Filter",
            difficulty = Difficulty.EASY,
            prompt = "Write `only_positives(nums)` that returns a new list containing only numbers greater than `0` in their original order.",
            starterCode = "def only_positives(nums):\n    # Try a list comprehension!\n    pass\n",
            hint = "`return [x for x in nums if x > 0]`",
            sampleSolution = "def only_positives(nums):\n    return [x for x in nums if x > 0]\n",
            testCases = listOf(
                ChallengeTestCase("Mixed negatives & positives", "print(only_positives([-3, 0, 4, -1, 9]))", "[4, 9]"),
                ChallengeTestCase("All negative -> []", "print(only_positives([-5, -2]))", "[]"),
            ),
        ),
        CodingChallenge(
            id = "second_largest",
            topic = PythonTopic.LISTS,
            title = "Second Largest",
            difficulty = Difficulty.INTERMEDIATE,
            prompt = "Write `second_largest(nums)` returning the second largest unique value in `nums` (assume at least 2 unique numbers exist).",
            starterCode = "def second_largest(nums):\n    # Hint: set() removes duplicates, sorted() orders them\n    pass\n",
            hint = "Convert to `sorted(set(nums))` and return element at index `-2`.",
            sampleSolution = "def second_largest(nums):\n    unique = sorted(set(nums))\n    return unique[-2]\n",
            testCases = listOf(
                ChallengeTestCase("[10, 20, 4, 20] -> 10", "print(second_largest([10, 20, 4, 20]))", "10"),
                ChallengeTestCase("[-5, -1, -9] -> -5", "print(second_largest([-5, -1, -9]))", "-5"),
            ),
        ),

        // 5. DICTIONARIES & SETS
        CodingChallenge(
            id = "char_frequency",
            topic = PythonTopic.DICTS_SETS,
            title = "Frequency Map",
            difficulty = Difficulty.EASY,
            prompt = "Write `char_freq(word)` returning a dictionary mapping each character in `word` to its frequency count.",
            starterCode = "def char_freq(word):\n    counts = {}\n    # Populate counts using counts.get(ch, 0)\n    return counts\n",
            hint = "Use `counts[ch] = counts.get(ch, 0) + 1` inside a loop.",
            sampleSolution = "def char_freq(word):\n    counts = {}\n    for ch in word:\n        counts[ch] = counts.get(ch, 0) + 1\n    return counts\n",
            testCases = listOf(
                ChallengeTestCase("char_freq('aab') counts", "d = char_freq('aab')\nprint(d.get('a'), d.get('b'))", "2 1"),
                ChallengeTestCase("char_freq('banana') counts", "d = char_freq('banana')\nprint(d.get('a'), d.get('n'), d.get('b'))", "3 2 1"),
            ),
        ),
        CodingChallenge(
            id = "common_elements",
            topic = PythonTopic.DICTS_SETS,
            title = "Common Unique Items",
            difficulty = Difficulty.INTERMEDIATE,
            prompt = "Write `common_items(a, b)` returning a sorted list of unique elements present in BOTH lists `a` and `b`.",
            starterCode = "def common_items(a, b):\n    # Use sets and sorted()\n    pass\n",
            hint = "`return sorted(set(a).intersection(set(b)))`",
            sampleSolution = "def common_items(a, b):\n    return sorted(set(a).intersection(set(b)))\n",
            testCases = listOf(
                ChallengeTestCase("Shared integers sorted", "print(common_items([3, 1, 2, 2], [2, 3, 4]))", "[2, 3]"),
                ChallengeTestCase("No overlap -> []", "print(common_items([1, 2], [5, 6]))", "[]"),
            ),
        ),

        // 6. FUNCTIONS & LOGIC
        CodingChallenge(
            id = "palindrome_check",
            topic = PythonTopic.FUNCTIONS,
            title = "Palindrome Detector",
            difficulty = Difficulty.EASY,
            prompt = "Write `is_palindrome(s)` that returns `True` if `s` reads the same forwards and backwards (ignoring case), else `False`.",
            starterCode = "def is_palindrome(s):\n    # Normalize with .lower() and slice [::-1]\n    pass\n",
            hint = "Compare `clean = s.lower()` with `clean[::-1]`.",
            sampleSolution = "def is_palindrome(s):\n    clean = s.lower()\n    return clean == clean[::-1]\n",
            testCases = listOf(
                ChallengeTestCase("'Racecar' -> True", "print(is_palindrome('Racecar'))", "True"),
                ChallengeTestCase("'Python' -> False", "print(is_palindrome('Python'))", "False"),
                ChallengeTestCase("'level' -> True", "print(is_palindrome('level'))", "True"),
            ),
        ),
        CodingChallenge(
            id = "fibonacci_nth",
            topic = PythonTopic.FUNCTIONS,
            title = "Fibonacci Number",
            difficulty = Difficulty.INTERMEDIATE,
            prompt = "Write `fib(n)` returning the n-th Fibonacci number (`fib(0) == 0`, `fib(1) == 1`, `fib(6) == 8`).",
            starterCode = "def fib(n):\n    # Iterative or recursive solution\n    pass\n",
            hint = "Track `a, b = 0, 1` and repeat `n` times: `a, b = b, a + b`, then return `a`.",
            sampleSolution = "def fib(n):\n    a, b = 0, 1\n    for _ in range(n):\n        a, b = b, a + b\n    return a\n",
            testCases = listOf(
                ChallengeTestCase("fib(0) -> 0", "print(fib(0))", "0"),
                ChallengeTestCase("fib(1) -> 1", "print(fib(1))", "1"),
                ChallengeTestCase("fib(6) -> 8", "print(fib(6))", "8"),
                ChallengeTestCase("fib(10) -> 55", "print(fib(10))", "55"),
            ),
        ),
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        // VARIABLES & TYPES (5)
        QuizQuestion(
            id = "q_var_1",
            topic = PythonTopic.VARIABLES,
            prompt = "What does the `//` operator do in Python?",
            codeSnippet = "print(7 // 2)",
            options = listOf("Prints 3.5", "Prints 3 (floor division)", "Prints 1 (remainder)", "Raises a SyntaxError"),
            correctIndex = 1,
            explanation = "`//` performs integer/floor division, discarding the fractional remainder so `7 // 2` evaluates to `3`."
        ),
        QuizQuestion(
            id = "q_var_2",
            topic = PythonTopic.VARIABLES,
            prompt = "What is the output of this code?",
            codeSnippet = "x = \"3\"\ny = 2\nprint(x * y)",
            options = listOf("6", "32", "33", "TypeError"),
            correctIndex = 2,
            explanation = "Multiplying a string by an integer repeats the string! `\"3\" * 2` produces `\"33\"`."
        ),
        QuizQuestion(
            id = "q_var_3",
            topic = PythonTopic.VARIABLES,
            prompt = "Which value evaluates to `False` when passed to `bool(...)`?",
            options = listOf("bool(\"False\")", "bool([0])", "bool(\"\")", "bool(-1)"),
            correctIndex = 2,
            explanation = "Empty sequences like `\"\"`, `[]`, and `{}` are falsy. Non-empty strings like `\"False\"` and `[0]` are truthy!"
        ),
        QuizQuestion(
            id = "q_var_4",
            topic = PythonTopic.VARIABLES,
            prompt = "What is the type of `result` after this expression?",
            codeSnippet = "result = 10 / 2",
            options = listOf("int", "float", "str", "bool"),
            correctIndex = 1,
            explanation = "In Python 3, single-slash `/` division always returns a `float` (`5.0`), even when divisible evenly."
        ),
        QuizQuestion(
            id = "q_var_5",
            topic = PythonTopic.VARIABLES,
            prompt = "What does this f-string print?",
            codeSnippet = "pi = 3.14159\nprint(f\"{pi:.2f}\")",
            options = listOf("3.14", "3.14159", "3.1", "pi:.2f"),
            correctIndex = 0,
            explanation = "The format specifier `:.2f` rounds and formats the floating-point number to 2 decimal places (`3.14`)."
        ),

        // CONTROL FLOW (5)
        QuizQuestion(
            id = "q_cf_1",
            topic = PythonTopic.CONTROL_FLOW,
            prompt = "What does this chained comparison evaluate to?",
            codeSnippet = "x = 5\nprint(1 < x < 10)",
            options = listOf("True", "False", "SyntaxError", "10"),
            correctIndex = 0,
            explanation = "Python supports chained comparisons natively: `1 < x < 10` means `1 < x and x < 10`, which is `True`."
        ),
        QuizQuestion(
            id = "q_cf_2",
            topic = PythonTopic.CONTROL_FLOW,
            prompt = "Which keyword handles alternative branches in an `if` chain?",
            options = listOf("else if", "elseif", "elif", "when"),
            correctIndex = 2,
            explanation = "Python uses `elif` (short for else-if) for additional conditional branches."
        ),
        QuizQuestion(
            id = "q_cf_3",
            topic = PythonTopic.CONTROL_FLOW,
            prompt = "What is printed by this snippet?",
            codeSnippet = "a = 0\nprint(\"Yes\" if a else \"No\")",
            options = listOf("Yes", "No", "0", "None"),
            correctIndex = 1,
            explanation = "`0` is falsy in Python, so the inline ternary expression selects `\"No\"`."
        ),
        QuizQuestion(
            id = "q_cf_4",
            topic = PythonTopic.CONTROL_FLOW,
            prompt = "What is the result of `True and False or True`?",
            options = listOf("True", "False", "None", "SyntaxError"),
            correctIndex = 0,
            explanation = "`and` has higher precedence than `or`, so `(True and False) or True` becomes `False or True`, which is `True`."
        ),
        QuizQuestion(
            id = "q_cf_5",
            topic = PythonTopic.CONTROL_FLOW,
            prompt = "When should you use `is None` instead of `== None`?",
            options = listOf(
                "Only inside loops",
                "Always, because `is` checks object identity with the singleton None",
                "Never, `is` only works on integers",
                "Only for strings"
            ),
            correctIndex = 1,
            explanation = "`None` is a singleton object in Python, so PEP 8 recommends `x is None` or `x is not None`."
        ),

        // LOOPS & ITERATION (5)
        QuizQuestion(
            id = "q_loop_1",
            topic = PythonTopic.LOOPS,
            prompt = "Which numbers does `range(2, 8, 2)` generate?",
            options = listOf("2, 4, 6, 8", "2, 4, 6", "2, 3, 4, 5, 6, 7", "0, 2, 4, 6"),
            correctIndex = 1,
            explanation = "`range(start, stop, step)` stops BEFORE `stop`, so it yields `2, 4, 6`."
        ),
        QuizQuestion(
            id = "q_loop_2",
            topic = PythonTopic.LOOPS,
            prompt = "What is printed by this loop?",
            codeSnippet = "for i in range(5):\n    if i == 3:\n        break\n    print(i, end=\" \")",
            options = listOf("0 1 2 3", "0 1 2", "1 2 3", "0 1 2 4"),
            correctIndex = 1,
            explanation = "When `i` reaches `3`, `break` exits the loop immediately before `print(i)` runs."
        ),
        QuizQuestion(
            id = "q_loop_3",
            topic = PythonTopic.LOOPS,
            prompt = "What does the `continue` statement do inside a loop?",
            options = listOf(
                "Terminates the entire program",
                "Exits the loop completely",
                "Skips the rest of the current iteration and jumps to the next",
                "Restarts the loop from index 0"
            ),
            correctIndex = 2,
            explanation = "`continue` skips remaining statements in the current iteration and advances to the next loop item."
        ),
        QuizQuestion(
            id = "q_loop_4",
            topic = PythonTopic.LOOPS,
            prompt = "What does `enumerate([\"a\", \"b\"])` yield on each iteration?",
            options = listOf(
                "Only the index `0, 1`",
                "Tuples `(index, value)` like `(0, 'a')`",
                "A dictionary mapping keys to values",
                "Reversed items"
            ),
            correctIndex = 1,
            explanation = "`enumerate()` pairs each item with its 0-based index as `(index, item)` tuples."
        ),
        QuizQuestion(
            id = "q_loop_5",
            topic = PythonTopic.LOOPS,
            prompt = "How many times does this `while` loop execute?",
            codeSnippet = "n = 3\nwhile n > 0:\n    n -= 1",
            options = listOf("2 times", "3 times", "4 times", "Infinite loop"),
            correctIndex = 1,
            explanation = "`n` takes values `3 -> 2 -> 1 -> 0`, executing the loop body 3 times."
        ),

        // LISTS & TUPLES (5)
        QuizQuestion(
            id = "q_list_1",
            topic = PythonTopic.LISTS,
            prompt = "What does `nums[-1]` return for `nums = [10, 20, 30, 40]`?",
            options = listOf("10", "40", "-1", "IndexError"),
            correctIndex = 1,
            explanation = "Negative indices count from the end of a sequence, so `-1` is the last element (`40`)."
        ),
        QuizQuestion(
            id = "q_list_2",
            topic = PythonTopic.LISTS,
            prompt = "What is the output of this slice?",
            codeSnippet = "letters = [\"a\", \"b\", \"c\", \"d\", \"e\"]\nprint(letters[1:4])",
            options = listOf("['a', 'b', 'c', 'd']", "['b', 'c', 'd']", "['b', 'c', 'd', 'e']", "['c', 'd']"),
            correctIndex = 1,
            explanation = "Slices include `start` (index 1: `'b'`) and exclude `stop` (index 4: `'e'`), returning `['b', 'c', 'd']`."
        ),
        QuizQuestion(
            id = "q_list_3",
            topic = PythonTopic.LISTS,
            prompt = "How do tuples differ from lists in Python?",
            options = listOf(
                "Tuples are immutable once created",
                "Tuples cannot hold strings",
                "Tuples have no length",
                "Tuples are always sorted"
            ),
            correctIndex = 0,
            explanation = "Lists (`[...]`) are mutable (`.append()`, item assignment), whereas tuples (`(...)`) are immutable."
        ),
        QuizQuestion(
            id = "q_list_4",
            topic = PythonTopic.LISTS,
            prompt = "What does this list comprehension produce?",
            codeSnippet = "print([x ** 2 for x in range(4)])",
            options = listOf("[1, 4, 9, 16]", "[0, 1, 4, 9]", "[0, 2, 4, 6]", "[0, 1, 2, 3]"),
            correctIndex = 1,
            explanation = "`range(4)` produces `0, 1, 2, 3`, and squaring each gives `[0, 1, 4, 9]`."
        ),
        QuizQuestion(
            id = "q_list_5",
            topic = PythonTopic.LISTS,
            prompt = "What does `list.pop()` return when called with no arguments?",
            options = listOf("The first item without removing it", "The last item after removing it", "None", "The length of the list"),
            correctIndex = 1,
            explanation = "`pop()` removes and returns the last element of the list by default."
        ),

        // DICTS & SETS (5)
        QuizQuestion(
            id = "q_dict_1",
            topic = PythonTopic.DICTS_SETS,
            prompt = "Why is `d.get(\"age\", 0)` safer than `d[\"age\"]`?",
            options = listOf(
                "It sorts the dictionary keys",
                "It returns `0` instead of raising a `KeyError` if `\"age\"` is missing",
                "It converts the value to an integer",
                "It deletes the key after reading"
            ),
            correctIndex = 1,
            explanation = "`dict.get(key, default)` returns the fallback value when the key isn't found, preventing `KeyError`."
        ),
        QuizQuestion(
            id = "q_dict_2",
            topic = PythonTopic.DICTS_SETS,
            prompt = "What will `len({1, 2, 2, 3, 3, 3})` evaluate to?",
            options = listOf("6", "3", "1", "TypeError"),
            correctIndex = 1,
            explanation = "Sets automatically deduplicate values, leaving `{1, 2, 3}` with length `3`."
        ),
        QuizQuestion(
            id = "q_dict_3",
            topic = PythonTopic.DICTS_SETS,
            prompt = "How do you create an EMPTY set in Python?",
            options = listOf("{}", "set()", "[]", "empty_set"),
            correctIndex = 1,
            explanation = "`{}` creates an empty dictionary (`dict`), so you must use `set()` to create an empty set."
        ),
        QuizQuestion(
            id = "q_dict_4",
            topic = PythonTopic.DICTS_SETS,
            prompt = "Which method returns key-value `(key, value)` pairs for iterating over a dictionary?",
            options = listOf(".pairs()", ".entries()", ".items()", ".keys()"),
            correctIndex = 2,
            explanation = "`for k, v in my_dict.items():` iterates over every `(key, value)` pair in the dictionary."
        ),
        QuizQuestion(
            id = "q_dict_5",
            topic = PythonTopic.DICTS_SETS,
            prompt = "What does `{1, 2, 3}.intersection({2, 3, 4})` return?",
            options = listOf("{1, 4}", "{2, 3}", "{1, 2, 3, 4}", "[2, 3]"),
            correctIndex = 1,
            explanation = "Set intersection keeps only elements that exist in both sets: `{2, 3}`."
        ),

        // FUNCTIONS & LOGIC (5)
        QuizQuestion(
            id = "q_fn_1",
            topic = PythonTopic.FUNCTIONS,
            prompt = "What does a Python function return if it has no `return` statement?",
            options = listOf("0", "False", "None", "Empty string"),
            correctIndex = 2,
            explanation = "Functions without an explicit `return` value implicitly return `None`."
        ),
        QuizQuestion(
            id = "q_fn_2",
            topic = PythonTopic.FUNCTIONS,
            prompt = "What does this code print?",
            codeSnippet = "def greet(name=\"World\"):\n    return f\"Hi {name}\"\nprint(greet())",
            options = listOf("Hi World", "Hi name", "TypeError", "None"),
            correctIndex = 0,
            explanation = "Default parameter `name=\"World\"` is used whenever no argument is passed to `greet()`."
        ),
        QuizQuestion(
            id = "q_fn_3",
            topic = PythonTopic.FUNCTIONS,
            prompt = "What is printed by this recursive function?",
            codeSnippet = "def fact(n):\n    if n <= 1:\n        return 1\n    return n * fact(n - 1)\nprint(fact(4))",
            options = listOf("10", "16", "24", "12"),
            correctIndex = 2,
            explanation = "`4 * 3 * 2 * 1 = 24`."
        ),
        QuizQuestion(
            id = "q_fn_4",
            topic = PythonTopic.FUNCTIONS,
            prompt = "Which keyword is used to define a function in Python?",
            options = listOf("func", "function", "def", "fn"),
            correctIndex = 2,
            explanation = "Python defines functions with the `def` keyword followed by the function name and parentheses."
        ),
        QuizQuestion(
            id = "q_fn_5",
            topic = PythonTopic.FUNCTIONS,
            prompt = "What happens if a variable `x` is assigned only inside a function?",
            options = listOf(
                "It is local to that function's scope",
                "It automatically becomes global",
                "It overwrites built-in functions",
                "It causes a SyntaxError"
            ),
            correctIndex = 0,
            explanation = "Variables assigned inside a `def` block are local to that function call unless declared `global`."
        ),
    )

    val playgroundTemplates: List<PlaygroundTemplate> = listOf(
        PlaygroundTemplate(
            id = "tpl_hello",
            title = "Hello Python",
            description = "Variables, f-strings, and loops",
            code = "name = \"Developer\"\nlanguages = [\"Python\", \"Kotlin\", \"SQL\"]\n\nprint(f\"Welcome, {name}!\")\nfor idx, lang in enumerate(languages, start=1):\n    print(f\"{idx}. Learning {lang}\")\n"
        ),
        PlaygroundTemplate(
            id = "tpl_fib",
            title = "Fibonacci Sequence",
            description = "Recursive + iterative Fibonacci",
            code = "def fibonacci(count):\n    seq = []\n    a, b = 0, 1\n    for _ in range(count):\n        seq.append(a)\n        a, b = b, a + b\n    return seq\n\nprint(\"First 10 Fibonacci numbers:\")\nprint(fibonacci(10))\n"
        ),
        PlaygroundTemplate(
            id = "tpl_primes",
            title = "Prime Finder",
            description = "Functions & list comprehensions",
            code = "def is_prime(n):\n    if n < 2:\n        return False\n    for d in range(2, int(n ** 0.5) + 1):\n        if n % d == 0:\n            return False\n    return True\n\nprimes = [n for n in range(2, 50) if is_prime(n)]\nprint(f\"Found {len(primes)} primes under 50:\")\nprint(primes)\n"
        ),
        PlaygroundTemplate(
            id = "tpl_wordcount",
            title = "Word Counter",
            description = "Dictionaries & string splitting",
            code = "sentence = \"python makes coding fun and python makes learning fast\"\nwords = sentence.split()\n\nfreq = {}\nfor w in words:\n    freq[w] = freq.get(w, 0) + 1\n\nfor word, count in freq.items():\n    print(f\"{word}: {count}\")\n"
        ),
        PlaygroundTemplate(
            id = "tpl_input",
            title = "Interactive Input",
            description = "Try input() using Stdin lines",
            code = "user = input(\"Name: \")\nage = int(input(\"Age: \"))\nprint(f\"Hello {user}! Next year you'll be {age + 1}.\")\n",
            defaultStdin = "Ada\n25"
        ),
    )

    fun challengesForTopic(topic: PythonTopic): List<CodingChallenge> =
        challenges.filter { it.topic == topic }

    fun questionsForTopic(topic: PythonTopic): List<QuizQuestion> =
        quizQuestions.filter { it.topic == topic }

    fun challengeById(id: String): CodingChallenge? =
        challenges.firstOrNull { it.id == id }
}
