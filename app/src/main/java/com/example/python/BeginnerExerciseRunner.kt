package com.example.python

object BeginnerExerciseRunner {

    private const val MAX_CODE_LENGTH = 2000
    private const val MAX_LINES = 30
    private const val MAX_TOKENS = 80
    private const val MAX_DEPTH = 12
    private const val MAX_INPUT_LENGTH = 2000

    private val identifier =
        Regex("""[a-zA-Z_][a-zA-Z0-9_]{0,39}""")

    private val stringLiteral =
        Regex("""(?:"(?:[^"\\\r\n]|\\["'\\nt])*"|'(?:[^'\\\r\n]|\\["'\\nt])*')""")

    private val numberLiteral =
        Regex("""(?:0|[1-9][0-9]{0,11})(?:\.[0-9]{1,8})?""")

    private val tokenPattern = Regex(
        """(?:"(?:[^"\\\r\n]|\\["'\\nt])*"|'(?:[^'\\\r\n]|\\["'\\nt])*'|[a-zA-Z_][a-zA-Z0-9_]*|[0-9]+(?:\.[0-9]+)?|//|==|!=|>=|<=|[+\-*/%=().:<>,\[\]{}])"""
    )

    private val allowedFunctions =
        setOf("input", "int", "float", "str", "len", "sorted", "set", "open")

    private val allowedMethods =
        setOf("upper", "lower", "read", "readline")

    private val reservedNames = setOf(
        "print", "input", "int", "float", "str", "len", "range", "sorted", "set", "open", "round",
        "False", "True", "None", "and", "as", "assert",
        "async", "await", "break", "class", "continue",
        "def", "del", "elif", "else", "except", "finally",
        "for", "from", "global", "if", "import", "in",
        "is", "lambda", "nonlocal", "not", "or", "pass",
        "raise", "return", "try", "while", "with", "yield"
    )

    fun execute(
        code: String,
        stdinLines: List<String> = emptyList()
    ): ExecutionResult {

        if (code.length > MAX_CODE_LENGTH) {
            return rejected("Your code is too long.")
        }

        if (code.lines().size > MAX_LINES) {
            return rejected("Use no more than $MAX_LINES lines.")
        }

        if (
            stdinLines.size > MAX_LINES ||
            stdinLines.sumOf { it.length.toLong() } > MAX_INPUT_LENGTH
        ) {
            return rejected("Your program input is too long.")
        }

        val variables = mutableSetOf<String>()
        val lines = mutableListOf<ExerciseLine>()

        for ((index, rawLine) in code.lines().withIndex()) {

            val tokens = tokenize(rawLine)
                ?: return rejected(
                    "Unsupported or invalid syntax.",
                    index + 1
                )

            if (tokens.isEmpty()) continue

            val whitespace = rawLine.takeWhile {
                it.isWhitespace()
            }

            if (whitespace.any { it != ' ' }) {
                return rejected(
                    "Use spaces for indentation.",
                    index + 1
                )
            }

            val indent = whitespace.length

            if (indent % 4 != 0 || indent > 12) {
                return rejected(
                    "Use four spaces per block, with at most three nested levels.",
                    index + 1
                )
            }

            lines.add(
                ExerciseLine(
                    index + 1,
                    indent,
                    tokens
                )
            )
        }

        val program = BlockValidator(lines, variables)

        if (!program.validate()) {
            return rejected(
                "Check your loop, condition, indentation or instruction.",
                program.errorLine
            )
        }

        return PythonInterpreter(
            maxSteps = 1000,
            restrictCollectionMutation = true
        ).execute(code, stdinLines)
    }

    private fun tokenize(line: String): List<String>? {

        val tokens = mutableListOf<String>()
        var position = 0

        while (position < line.length) {

            val character = line[position]

            if (character.isWhitespace()) {
                position++
                continue
            }

            if (character == '#') break

            val match = tokenPattern.matchAt(line, position)
                ?: return null

            tokens.add(match.value)

            if (tokens.size > MAX_TOKENS) return null

            position += match.value.length
        }

        return tokens
    }

    private data class ExerciseLine(
        val number: Int,
        val indent: Int,
        val tokens: List<String>
    )

    private class BlockValidator(
        private val lines: List<ExerciseLine>,
        private val variables: MutableSet<String>
    ) {

        private var position = 0
        private val functions = mutableSetOf<String>()
        private var inFunction = false
        private val classes = mutableSetOf<String>()
        private val objectMembers = mutableSetOf<String>()
        private var activeVariables = variables

        var errorLine = 0
            private set

        fun validate(): Boolean {
            return block(0, 0, false) &&
                position == lines.size
        }

        private fun fail(): Boolean {
            errorLine = lines.getOrNull(position)?.number
                ?: lines.lastOrNull()?.number
                ?: 0

            return false
        }

        private fun child(
            indent: Int,
            loopDepth: Int,
            conditional: Boolean
        ): Boolean {

            if (position >= lines.size) return fail()

            if (lines[position].indent != indent) {
                return fail()
            }

            return block(indent, loopDepth, conditional)
        }

        private fun block(
            indent: Int,
            loopDepth: Int,
            conditional: Boolean
        ): Boolean {

            while (position < lines.size) {

                val line = lines[position]

                if (line.indent < indent) return true
                if (line.indent > indent) return fail()

                val keyword = line.tokens.first()

                if (keyword == "class") {
                    if (indent != 0 || inFunction) return fail()
                    val t = line.tokens
                    val name = t.getOrNull(1) ?: return fail()
                    if (!identifier.matches(name) || name.startsWith("_") || name in reservedNames ||
                        name in variables || name in functions) return fail()
                    if (t != listOf("class", name, ":") &&
                        !(t.size == 6 && t[2] == "(" && t[3] in classes && t[4] == ")" && t[5] == ":")) return fail()
                    position++
                    if (lines.getOrNull(position)?.indent != 4) return fail()
                    while (position < lines.size && lines[position].indent == 4) {
                        val member = lines[position].tokens
                        if (member == listOf("pass")) { position++; continue }
                        if (member.first() == "def") {
                            val header = Validator(member, variables, functions, objectMembers)
                            val definition = header.functionHeader() ?: return fail()
                            val (method, params) = definition
                            if ((method.startsWith("__") && method != "__init__") || member.getOrNull(3) != "self") return fail()
                            if (method != "__init__") objectMembers.add(method)
                            position++
                            inFunction = true
                            activeVariables = (variables + params).toMutableSet()
                            val ok = child(8, 0, false)
                            activeVariables = variables
                            inFunction = false
                            if (!ok) return false
                        } else {
                            if (member.size < 3 || member[1] != "=" || !identifier.matches(member[0]) ||
                                member[0] in reservedNames || member[0].startsWith("__")) return fail()
                            if (!Validator(member, mutableSetOf(), emptySet(), objectMembers).statement()) return fail()
                            objectMembers.add(member[0])
                            position++
                        }
                    }
                    classes.add(name)
                    functions.add(name)
                    variables.add(name)
                    continue
                }

                if (keyword == "import" || keyword == "from") {
                    if (indent != 0 || inFunction) return fail()
                    val t = line.tokens
                    val from = keyword == "from"
                    val base = if (from) 4 else 2
                    if (t.size != base && t.size != base + 2) return fail()
                    val module = t[1]
                    val exports = SafePythonModules.exports[module] ?: return fail()
                    if (from && (t[2] != "import" || t[3] !in exports)) return fail()
                    val binding = if (t.size == base + 2) {
                        if (t[base] != "as") return fail()
                        t[base + 1]
                    } else if (from) t[3] else module
                    if (!identifier.matches(binding) || binding in reservedNames ||
                        binding in variables || binding in functions) return fail()
                    if (from && t[3] !in SafePythonModules.constants) functions.add(binding)
                    else variables.add(binding)
                    position++
                    continue
                }

                if (keyword == "try") {
                    if (indent != 0 || inFunction || line.tokens != listOf("try", ":")) return fail()
                    position++
                    if (!child(4, 0, false)) return false
                    val handler = lines.getOrNull(position) ?: return fail()
                    if (handler.indent != 0 || handler.tokens.firstOrNull() != "except") return fail()
                    val allowed = setOf("ValueError", "TypeError", "ZeroDivisionError", "IndexError", "KeyError", "NameError", "FileNotFoundError", "Exception")
                    if (handler.tokens != listOf("except", ":") &&
                        !(handler.tokens.size == 3 && handler.tokens[1] in allowed && handler.tokens[2] == ":")) return fail()
                    position++
                    if (!child(4, 0, false)) return false
                    continue
                }

                if (keyword == "def") {
                    if (indent != 0 || inFunction) return fail()
                    val header = Validator(line.tokens, activeVariables, functions, objectMembers)
                    val definition = header.functionHeader() ?: return fail()
                    val (name, params) = definition
                    if (name in functions || name in variables) return fail()
                    position++
                    inFunction = true
                    activeVariables = (variables + params).toMutableSet()
                    val ok = child(4, 0, false)
                    activeVariables = variables
                    inFunction = false
                    if (!ok) return false
                    functions.add(name)
                    continue
                }

                if (keyword == "return") {
                    if (!inFunction || !Validator(line.tokens, activeVariables, functions, objectMembers).returnStatement()) return fail()
                    position++
                    continue
                }

                if (keyword == "elif" || keyword == "else") {
                    return fail()
                }

                if (keyword == "if") {

                    if (conditional) return fail()

                    if (!Validator(line.tokens, activeVariables, functions, objectMembers).statement()) {
                        return fail()
                    }

                    position++

                    if (!child(indent + 4, loopDepth, true)) {
                        return false
                    }

                    var elseSeen = false

                    while (position < lines.size) {

                        val next = lines[position]

                        if (next.indent != indent) break

                        val branch = next.tokens.first()

                        if (branch != "elif" && branch != "else") {
                            break
                        }

                        if (elseSeen) return fail()

                        if (!Validator(next.tokens, activeVariables, functions, objectMembers).statement()) {
                            return fail()
                        }

                        if (branch == "else") {
                            elseSeen = true
                        }

                        position++

                        if (!child(indent + 4, loopDepth, true)) {
                            return false
                        }
                    }

                    continue
                }

                if (keyword == "while" || keyword == "for") {

                    if (loopDepth >= 2 || conditional) {
                        return fail()
                    }

                    if (!Validator(line.tokens, activeVariables, functions, objectMembers).statement()) {
                        return fail()
                    }

                    position++

                    if (!child(indent + 4, loopDepth + 1, false)) {
                        return false
                    }

                    continue
                }

                if (keyword == "break" || keyword == "continue") {

                    if (loopDepth == 0 || line.tokens.size != 1) {
                        return fail()
                    }

                    position++
                    continue
                }

                // Branch bodies may update variables and scalar collection items.
                // The same restricted statement grammar and execution budget still apply.

                if (!Validator(line.tokens, activeVariables, functions, objectMembers).statement()) {
                    return fail()
                }

                position++
            }

            return true
        }
    }

    private class Validator(
        private val tokens: List<String>,
        private val variables: MutableSet<String>,
        private val functions: Set<String>,
        private val objectMembers: MutableSet<String>
    ) {

        private var position = 0

        private fun peek(): String? =
            tokens.getOrNull(position)

        private fun take(value: String): Boolean {

            if (peek() != value) return false

            position++
            return true
        }

        fun functionHeader(): Pair<String, Set<String>>? {
            if (!take("def")) return null
            val name = peek() ?: return null
            if (!identifier.matches(name) || name in reservedNames || name in functions) return null
            position++
            if (!take("(")) return null
            val params = mutableSetOf<String>()
            var defaultSeen = false
            if (!take(")")) {
                do {
                    val param = peek() ?: return null
                    if (!identifier.matches(param) || param in reservedNames || param in functions || param == name ||
                        !params.add(param) || params.size > 8) return null
                    position++
                    if (take("=")) {
                        defaultSeen = true
                        if (!scalar(0)) return null
                    } else if (defaultSeen) return null
                } while (take(","))
                if (!take(")")) return null
            }
            if (!take(":") || position != tokens.size) return null
            return name to params
        }

        fun returnStatement(): Boolean {
            if (!take("return")) return false
            return position == tokens.size || (expression(0) && position == tokens.size)
        }

        private fun callArguments(depth: Int): Boolean {
            if (!take("(")) return false
            if (take(")")) return true
            var count = 0
            do {
                if (++count > 8 || !expression(depth + 1)) return false
            } while (take(","))
            return take(")")
        }

        fun statement(): Boolean {

            if (take("while")) {

                if (peek() == "True") return false

                return expression(0) &&
                    take(":") &&
                    position == tokens.size
            }

            if (take("for")) {

                val name = peek() ?: return false

                if (!identifier.matches(name)) return false
                if (name in reservedNames || name in functions) return false

                position++

                if (!take("in")) return false
                if (peek() != "range") {
                    if (!expression(0) || !take(":") || position != tokens.size) return false
                    variables.add(name)
                    return true
                }
                if (!take("range")) return false
                if (!take("(")) return false
                if (!expression(0)) return false

                var argumentCount = 1

                while (take(",")) {
                    argumentCount++

                    if (argumentCount > 3) return false
                    if (!expression(0)) return false
                }

                if (!take(")")) return false
                if (!take(":")) return false
                if (position != tokens.size) return false

                variables.add(name)

                return true
            }

            if (take("if") || take("elif")) {
                return expression(0) &&
                    take(":") &&
                    position == tokens.size
            }

            if (take("else")) {
                return take(":") &&
                    position == tokens.size
            }

            if (take("print")) {
                return take("(") &&
                    expression(0) &&
                    take(")") &&
                    position == tokens.size
            }

            val name = peek() ?: return false

            if (!identifier.matches(name)) return false
            if (name in reservedNames) return false
            if (name in functions && tokens.getOrNull(position + 1) == "(") {
                position++
                return callArguments(0) && position == tokens.size
            }
            if (name in functions) return false

            position++

            if (take("[")) {
                if (name !in variables || !scalar(0) || !take("]") || !take("=")) return false
                return scalar(0) && position == tokens.size
            }
            if (take(".")) {
                if (name !in variables) return false
                val method = peek() ?: return false
                position++
                if (take("=")) {
                    if (method.startsWith("__") || !identifier.matches(method)) return false
                    if (!expression(0) || position != tokens.size) return false
                    objectMembers.add(method)
                    return true
                }
                if (method in objectMembers) return callArguments(0) && position == tokens.size
                if (!take("(")) return false
                when (method) {
                    "append" -> {
                        val argument = peek()
                        if (argument != null && argument in variables && argument != name) position++
                        else if (!scalar(0)) return false
                    }
                    "remove", "add" -> if (!scalar(0)) return false
                    "write" -> if (!expression(0)) return false
                    "sort", "reverse", "close" -> Unit
                    else -> return false
                }
                return take(")") && position == tokens.size
            }
            if (!take("=")) return false
            if (!expression(0)) return false
            if (position != tokens.size) return false

            variables.add(name)

            return true
        }

        private fun expression(depth: Int): Boolean {

            if (depth > MAX_DEPTH) return false

            return logicalOr(depth)
        }

        private fun logicalOr(depth: Int): Boolean {

            if (!logicalAnd(depth)) return false

            while (take("or")) {
                if (!logicalAnd(depth)) return false
            }

            return true
        }

        private fun logicalAnd(depth: Int): Boolean {

            if (!logicalNot(depth)) return false

            while (take("and")) {
                if (!logicalNot(depth)) return false
            }

            return true
        }

        private fun logicalNot(depth: Int): Boolean {

            if (depth > MAX_DEPTH) return false

            if (take("not")) {
                return logicalNot(depth + 1)
            }

            return comparison(depth)
        }

        private fun comparison(depth: Int): Boolean {

            if (!arithmetic(depth)) return false

            if (peek() in setOf(
                    "==", "!=", ">", "<", ">=", "<=", "in"
                )) {
                position++
                if (!arithmetic(depth)) return false
            }

            return true
        }

        private fun arithmetic(depth: Int): Boolean {

            if (depth > MAX_DEPTH) return false
            if (!term(depth)) return false

            while (peek() == "+" || peek() == "-") {
                position++
                if (!term(depth)) return false
            }

            return true
        }

        private fun term(depth: Int): Boolean {

            if (!factor(depth)) return false

            while (peek() in setOf("*", "/", "//", "%")) {
                position++
                if (!factor(depth)) return false
            }

            return true
        }

        private fun factor(depth: Int): Boolean {

            if (depth > MAX_DEPTH) return false

            if (take("+") || take("-")) {
                return factor(depth + 1)
            }

            if (!primary(depth)) return false

            while (true) {
                if (take("[")) {
                    if (!scalar(depth + 1)) return false
                    if (take(":") && !scalar(depth + 1)) return false
                    if (!take("]")) return false
                    continue
                }
                if (!take(".")) break

                val method = peek() ?: return false

                if (method in objectMembers) {
                    position++
                    if (peek() == "(" && !callArguments(depth)) return false
                    continue
                }
                if (method in SafePythonModules.constants) {
                    position++
                    continue
                }
                if (method in SafePythonModules.exports.values.flatten()) {
                    position++
                    if (!callArguments(depth)) return false
                    continue
                }
                if (method !in allowedMethods) return false

                position++

                if (!take("(") || !take(")")) return false
            }

            return true
        }

        // Collection literals and mutations accept scalar literals only.
        private fun scalar(depth: Int): Boolean {
            if (depth > MAX_DEPTH) return false
            val signed = take("-") || take("+")
            val value = peek() ?: return false
            if (!numberLiteral.matches(value) &&
                (signed || !(stringLiteral.matches(value) || value == "True" || value == "False"))) return false
            position++
            return true
        }

        private fun literalItems(close: String, depth: Int): Boolean {
            if (depth > MAX_DEPTH) return false
            if (take(close)) return true
            if (!scalar(depth + 1)) return false
            while (take(",")) {
                if (take(close)) return true
                if (!scalar(depth + 1)) return false
            }
            return take(close)
        }

        private fun primary(depth: Int): Boolean {

            if (depth > MAX_DEPTH) return false

            if (take("[")) return literalItems("]", depth)
            if (take("{")) {
                if (take("}")) return true
                if (!scalar(depth + 1)) return false
                val dictionary = take(":")
                if (dictionary && !scalar(depth + 1)) return false
                while (take(",")) {
                    if (take("}")) return true
                    if (!scalar(depth + 1)) return false
                    if (dictionary && (!take(":") || !scalar(depth + 1))) return false
                }
                return take("}")
            }
            if (take("(")) {
                if (take(")")) return true
                val first = position
                if (!expression(depth + 1)) return false
                if (!take(",")) return take(")")
                val afterComma = position
                position = first
                if (!scalar(depth + 1) || position != afterComma - 1) return false
                position = afterComma
                return literalItems(")", depth)
            }

            val token = peek() ?: return false

            if (
                stringLiteral.matches(token) ||
                numberLiteral.matches(token) ||
                token == "True" ||
                token == "False"
            ) {
                position++
                return true
            }

            if (token in functions && tokens.getOrNull(position + 1) == "(") {
                position++
                return callArguments(depth)
            }

            if (token == "open" || token == "round") {
                position++
                if (!take("(") || !expression(depth + 1)) return false
                if (take(",") && !expression(depth + 1)) return false
                return take(")")
            }
            if (token in allowedFunctions) {

                position++

                if (!take("(")) return false

                if (token in setOf("input", "set") && take(")")) {
                    return true
                }

                return expression(depth + 1) && take(")")
            }

            if (token in variables) {
                position++
                return true
            }

            return false
        }
    }

    private fun rejected(
        message: String,
        line: Int = 0
    ): ExecutionResult {

        return ExecutionResult(
            stdout = "",
            error = PythonError(
                "ExerciseRestriction",
                message,
                line
            )
        )
    }
}
