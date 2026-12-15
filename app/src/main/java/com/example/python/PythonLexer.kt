package com.example.python

enum class TokenType {
    NUMBER,
    FLOAT,
    STRING,
    FSTRING,
    IDENT,
    KEYWORD,
    PLUS,
    MINUS,
    STAR,
    SLASH,
    DOUBLE_SLASH,
    PERCENT,
    DOUBLE_STAR,
    EQ,
    PLUS_EQ,
    MINUS_EQ,
    STAR_EQ,
    SLASH_EQ,
    DOUBLE_SLASH_EQ,
    PERCENT_EQ,
    EQ_EQ,
    NOT_EQ,
    LT,
    LTE,
    GT,
    GTE,
    LPAREN,
    RPAREN,
    LBRACKET,
    RBRACKET,
    LBRACE,
    RBRACE,
    COMMA,
    COLON,
    DOT,
    NEWLINE,
    INDENT,
    DEDENT,
    EOF,
}

data class Token(
    val type: TokenType,
    val lexeme: String,
    val line: Int,
)

object PythonLexer {
    private val keywords = setOf(
        "False", "None", "True", "and", "as", "break", "continue", "def",
        "elif", "else", "except", "for", "if", "in", "is", "not", "or",
        "pass", "return", "try", "while", "import", "from", "class"
    )

    fun tokenize(source: String): List<Token> {
        val tokens = mutableListOf<Token>()
        val indentStack = ArrayDeque<Int>().apply { addLast(0) }
        val lines = source.replace("\r\n", "\n").replace("\r", "\n").split("\n")

        var parenDepth = 0
        var lineIndex = 0
        var inTripleQuote: String? = null
        val tripleBuffer = StringBuilder()
        var tripleStartLine = 1
        var tripleIsFString = false

        while (lineIndex < lines.size) {
            val lineNum = lineIndex + 1
            val rawLine = lines[lineIndex]

            if (inTripleQuote != null) {
                val closeIdx = rawLine.indexOf(inTripleQuote)
                if (closeIdx >= 0) {
                    tripleBuffer.append("\n").append(rawLine.substring(0, closeIdx))
                    tokens.add(
                        Token(
                            if (tripleIsFString) TokenType.FSTRING else TokenType.STRING,
                            tripleBuffer.toString(),
                            tripleStartLine
                        )
                    )
                    inTripleQuote = null
                    tripleBuffer.clear()
                    val rest = rawLine.substring(closeIdx + 3)
                    parenDepth = tokenizeLineContent(rest, 0, lineNum, tokens, parenDepth) { quote, content, isF ->
                        inTripleQuote = quote
                        tripleIsFString = isF
                        tripleStartLine = lineNum
                        tripleBuffer.append(content)
                    }
                    if (inTripleQuote == null && parenDepth == 0) {
                        tokens.add(Token(TokenType.NEWLINE, "\\n", lineNum))
                    }
                } else {
                    tripleBuffer.append("\n").append(rawLine)
                }
                lineIndex++
                continue
            }

            // Measure indentation at start of line if not inside brackets
            var idx = 0
            var indent = 0
            while (idx < rawLine.length && (rawLine[idx] == ' ' || rawLine[idx] == '\t')) {
                indent += if (rawLine[idx] == '\t') 4 else 1
                idx++
            }

            val isBlankOrComment = idx >= rawLine.length || rawLine[idx] == '#'
            if (isBlankOrComment) {
                lineIndex++
                continue
            }

            if (parenDepth == 0) {
                val currentIndent = indentStack.last()
                if (indent > currentIndent) {
                    indentStack.addLast(indent)
                    tokens.add(Token(TokenType.INDENT, "", lineNum))
                } else if (indent < currentIndent) {
                    while (indentStack.last() > indent) {
                        indentStack.removeLast()
                        tokens.add(Token(TokenType.DEDENT, "", lineNum))
                    }
                    if (indentStack.last() != indent) {
                        throw PythonRuntimeException("IndentationError", "unindent does not match any outer indentation level", lineNum)
                    }
                }
            }

            parenDepth = tokenizeLineContent(rawLine, idx, lineNum, tokens, parenDepth) { quote, content, isF ->
                inTripleQuote = quote
                tripleIsFString = isF
                tripleStartLine = lineNum
                tripleBuffer.append(content)
            }

            if (inTripleQuote == null && parenDepth == 0) {
                tokens.add(Token(TokenType.NEWLINE, "\\n", lineNum))
            }
            lineIndex++
        }

        if (inTripleQuote != null) {
            throw PythonRuntimeException("SyntaxError", "unterminated triple-quoted string literal", tripleStartLine)
        }
        if (parenDepth > 0) {
            val expected = ArrayDeque<Pair<String, Int>>()
            for (token in tokens) {
                when (token.type) {
                    TokenType.LPAREN -> expected.addLast(")" to token.line)
                    TokenType.LBRACKET -> expected.addLast("]" to token.line)
                    TokenType.LBRACE -> expected.addLast("}" to token.line)
                    TokenType.RPAREN, TokenType.RBRACKET, TokenType.RBRACE -> {
                        if (expected.lastOrNull()?.first == token.lexeme) expected.removeLast()
                    }
                    else -> Unit
                }
            }
            val missing = expected.lastOrNull()
            throw PythonRuntimeException(
                "SyntaxError",
                if (missing != null) "Missing closing '${missing.first}'. Check the expression opened on line ${missing.second}." else "Unclosed bracket or parenthesis",
                missing?.second ?: lines.size
            )
        }

        if (tokens.isNotEmpty() && tokens.last().type != TokenType.NEWLINE) {
            tokens.add(Token(TokenType.NEWLINE, "\\n", lines.size))
        }
        while (indentStack.size > 1) {
            indentStack.removeLast()
            tokens.add(Token(TokenType.DEDENT, "", lines.size))
        }
        tokens.add(Token(TokenType.EOF, "", lines.size))
        return tokens
    }

    private fun tokenizeLineContent(
        line: String,
        startIdx: Int,
        lineNum: Int,
        tokens: MutableList<Token>,
        initialParenDepth: Int,
        onStartTripleQuote: (quote: String, partialContent: String, isFString: Boolean) -> Unit,
    ): Int {
        var i = startIdx
        var parenDepth = initialParenDepth

        while (i < line.length) {
            val c = line[i]
            if (c == ' ' || c == '\t') {
                i++
                continue
            }
            if (c == '#') {
                break
            }

            // f-string check
            if ((c == 'f' || c == 'F') && i + 1 < line.length && (line[i + 1] == '"' || line[i + 1] == '\'')) {
                val q = line[i + 1]
                if (i + 3 < line.length && line[i + 2] == q && line[i + 3] == q) {
                    val triple = "$q$q$q"
                    val close = line.indexOf(triple, i + 4)
                    if (close >= 0) {
                        tokens.add(Token(TokenType.FSTRING, line.substring(i + 4, close), lineNum))
                        i = close + 3
                        continue
                    } else {
                        onStartTripleQuote(triple, line.substring(i + 4), true)
                        return parenDepth
                    }
                }
                val (parsed, nextIdx) = readQuotedString(line, i + 2, q, lineNum, preserveEscapes = false)
                tokens.add(Token(TokenType.FSTRING, parsed, lineNum))
                i = nextIdx
                continue
            }

            // String literal
            if (c == '"' || c == '\'') {
                if (i + 2 < line.length && line[i + 1] == c && line[i + 2] == c) {
                    val triple = "$c$c$c"
                    val close = line.indexOf(triple, i + 3)
                    if (close >= 0) {
                        tokens.add(Token(TokenType.STRING, line.substring(i + 3, close), lineNum))
                        i = close + 3
                        continue
                    } else {
                        onStartTripleQuote(triple, line.substring(i + 3), false)
                        return parenDepth
                    }
                }
                val (parsed, nextIdx) = readQuotedString(line, i + 1, c, lineNum, preserveEscapes = false)
                tokens.add(Token(TokenType.STRING, parsed, lineNum))
                i = nextIdx
                continue
            }

            // Number literal
            if (c.isDigit() || (c == '.' && i + 1 < line.length && line[i + 1].isDigit())) {
                val start = i
                var hasDot = false
                if (c == '.') {
                    hasDot = true
                    i++
                }
                while (i < line.length && (line[i].isDigit() || line[i] == '_')) i++
                if (!hasDot && i < line.length && line[i] == '.' && i + 1 < line.length && line[i + 1].isDigit()) {
                    hasDot = true
                    i++
                    while (i < line.length && (line[i].isDigit() || line[i] == '_')) i++
                }
                val raw = line.substring(start, i).replace("_", "")
                tokens.add(Token(if (hasDot) TokenType.FLOAT else TokenType.NUMBER, raw, lineNum))
                continue
            }

            // Identifier / keyword
            if (c.isLetter() || c == '_') {
                val start = i
                i++
                while (i < line.length && (line[i].isLetterOrDigit() || line[i] == '_')) i++
                val word = line.substring(start, i)
                val type = if (word in keywords) TokenType.KEYWORD else TokenType.IDENT
                tokens.add(Token(type, word, lineNum))
                continue
            }

            // Multi-char operators
            val two = if (i + 1 < line.length) line.substring(i, i + 2) else ""
            val three = if (i + 2 < line.length) line.substring(i, i + 3) else ""
            when {
                three == "//=" -> { tokens.add(Token(TokenType.DOUBLE_SLASH_EQ, "//=", lineNum)); i += 3 }
                two == "//" -> { tokens.add(Token(TokenType.DOUBLE_SLASH, "//", lineNum)); i += 2 }
                two == "**" -> { tokens.add(Token(TokenType.DOUBLE_STAR, "**", lineNum)); i += 2 }
                two == "==" -> { tokens.add(Token(TokenType.EQ_EQ, "==", lineNum)); i += 2 }
                two == "!=" -> { tokens.add(Token(TokenType.NOT_EQ, "!=", lineNum)); i += 2 }
                two == "<=" -> { tokens.add(Token(TokenType.LTE, "<=", lineNum)); i += 2 }
                two == ">=" -> { tokens.add(Token(TokenType.GTE, ">=", lineNum)); i += 2 }
                two == "+=" -> { tokens.add(Token(TokenType.PLUS_EQ, "+=", lineNum)); i += 2 }
                two == "-=" -> { tokens.add(Token(TokenType.MINUS_EQ, "-=", lineNum)); i += 2 }
                two == "*=" -> { tokens.add(Token(TokenType.STAR_EQ, "*=", lineNum)); i += 2 }
                two == "/=" -> { tokens.add(Token(TokenType.SLASH_EQ, "/=", lineNum)); i += 2 }
                two == "%=" -> { tokens.add(Token(TokenType.PERCENT_EQ, "%=", lineNum)); i += 2 }
                else -> {
                    val token = when (c) {
                        '+' -> Token(TokenType.PLUS, "+", lineNum)
                        '-' -> Token(TokenType.MINUS, "-", lineNum)
                        '*' -> Token(TokenType.STAR, "*", lineNum)
                        '/' -> Token(TokenType.SLASH, "/", lineNum)
                        '%' -> Token(TokenType.PERCENT, "%", lineNum)
                        '=' -> Token(TokenType.EQ, "=", lineNum)
                        '<' -> Token(TokenType.LT, "<", lineNum)
                        '>' -> Token(TokenType.GT, ">", lineNum)
                        '(' -> { parenDepth++; Token(TokenType.LPAREN, "(", lineNum) }
                        ')' -> { if (parenDepth > 0) parenDepth--; Token(TokenType.RPAREN, ")", lineNum) }
                        '[' -> { parenDepth++; Token(TokenType.LBRACKET, "[", lineNum) }
                        ']' -> { if (parenDepth > 0) parenDepth--; Token(TokenType.RBRACKET, "]", lineNum) }
                        '{' -> { parenDepth++; Token(TokenType.LBRACE, "{", lineNum) }
                        '}' -> { if (parenDepth > 0) parenDepth--; Token(TokenType.RBRACE, "}", lineNum) }
                        ',' -> Token(TokenType.COMMA, ",", lineNum)
                        ':' -> Token(TokenType.COLON, ":", lineNum)
                        '.' -> Token(TokenType.DOT, ".", lineNum)
                        else -> throw PythonRuntimeException("SyntaxError", "unexpected character '$c'", lineNum)
                    }
                    tokens.add(token)
                    i++
                }
            }
        }
        return parenDepth
    }

    private fun readQuotedString(
        line: String,
        startAfterOpen: Int,
        quote: Char,
        lineNum: Int,
        preserveEscapes: Boolean,
    ): Pair<String, Int> {
        val sb = StringBuilder()
        var i = startAfterOpen
        while (i < line.length) {
            val ch = line[i]
            if (ch == '\\' && i + 1 < line.length) {
                val next = line[i + 1]
                if (preserveEscapes) {
                    sb.append(ch).append(next)
                } else {
                    when (next) {
                        'n' -> sb.append('\n')
                        't' -> sb.append('\t')
                        'r' -> sb.append('\r')
                        '\\' -> sb.append('\\')
                        '\'' -> sb.append('\'')
                        '"' -> sb.append('"')
                        else -> { sb.append('\\'); sb.append(next) }
                    }
                }
                i += 2
                continue
            }
            if (ch == quote) {
                return sb.toString() to (i + 1)
            }
            sb.append(ch)
            i++
        }
        throw PythonRuntimeException("SyntaxError", "unterminated string literal", lineNum)
    }
}
