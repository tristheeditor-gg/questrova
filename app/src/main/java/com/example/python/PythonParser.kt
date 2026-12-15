package com.example.python

class PythonParser(private val tokens: List<Token>) {
    private var pos = 0

    private fun current(): Token = tokens.getOrElse(pos) { tokens.last() }
    private fun peek(offset: Int = 1): Token = tokens.getOrElse(pos + offset) { tokens.last() }
    private fun isAtEnd(): Boolean = current().type == TokenType.EOF

    private fun advance(): Token {
        val t = current()
        if (!isAtEnd()) pos++
        return t
    }

    private fun check(type: TokenType, lexeme: String? = null): Boolean {
        val t = current()
        return t.type == type && (lexeme == null || t.lexeme == lexeme)
    }

    private fun match(type: TokenType, lexeme: String? = null): Boolean {
        if (check(type, lexeme)) {
            advance()
            return true
        }
        return false
    }

    private fun expect(type: TokenType, lexeme: String? = null, msg: String? = null): Token {
        if (check(type, lexeme)) return advance()
        val t = current()
        throw PythonRuntimeException(
            "SyntaxError",
            msg ?: "expected ${lexeme ?: type.name.lowercase()} but found '${t.lexeme}'",
            t.line
        )
    }

    private fun skipNewlines() {
        while (match(TokenType.NEWLINE)) { /* skip */ }
    }

    fun parseProgram(): List<Stmt> {
        val statements = mutableListOf<Stmt>()
        skipNewlines()
        while (!isAtEnd()) {
            statements.add(parseStatement())
            skipNewlines()
        }
        return statements
    }

    private fun parseStatement(): Stmt =
        withDepthGuard { parseStatementInternal() }

    private fun parseStatementInternal(): Stmt {
        val line = current().line
        return when {
            check(TokenType.KEYWORD, "import") || check(TokenType.KEYWORD, "from") -> parseImport()
            check(TokenType.KEYWORD, "if") -> parseIf()
            check(TokenType.KEYWORD, "while") -> parseWhile()
            check(TokenType.KEYWORD, "for") -> parseFor()
            check(TokenType.KEYWORD, "class") -> parseClassDef()
            check(TokenType.KEYWORD, "def") -> parseFuncDef()
            check(TokenType.KEYWORD, "try") -> parseTryExcept()
            match(TokenType.KEYWORD, "return") -> {
                val value = if (!check(TokenType.NEWLINE) && !isAtEnd()) parseTupleOrExpr() else null
                consumeEndOfLine()
                Stmt.Return(value, line)
            }
            match(TokenType.KEYWORD, "break") -> {
                consumeEndOfLine()
                Stmt.Break(line)
            }
            match(TokenType.KEYWORD, "continue") -> {
                consumeEndOfLine()
                Stmt.Continue(line)
            }
            match(TokenType.KEYWORD, "pass") -> {
                consumeEndOfLine()
                Stmt.Pass(line)
            }
            else -> parseSimpleOrAssign(line)
        }
    }

    private fun parseImport(): Stmt {
        val line = current().line
        val from = match(TokenType.KEYWORD, "from")
        if (!from) expect(TokenType.KEYWORD, "import")
        val module = expect(TokenType.IDENT).lexeme
        val member = if (from) {
            expect(TokenType.KEYWORD, "import")
            expect(TokenType.IDENT).lexeme
        } else null
        val binding = if (match(TokenType.KEYWORD, "as")) expect(TokenType.IDENT).lexeme else member ?: module
        consumeEndOfLine()
        return Stmt.Import(module, member, binding, line)
    }

    private fun consumeEndOfLine() {
        if (!check(TokenType.EOF) && !check(TokenType.DEDENT)) {
            expect(TokenType.NEWLINE, msg = "expected end of line")
        }
    }

    private fun parseBlock(): List<Stmt> {
        expect(TokenType.NEWLINE, msg = "expected newline before indented block")
        skipNewlines()
        expect(TokenType.INDENT, msg = "expected an indented block")
        val body = mutableListOf<Stmt>()
        while (!check(TokenType.DEDENT) && !isAtEnd()) {
            skipNewlines()
            if (check(TokenType.DEDENT) || isAtEnd()) break
            body.add(parseStatement())
            skipNewlines()
        }
        expect(TokenType.DEDENT, msg = "expected dedent")
        return body
    }

    private fun parseIf(): Stmt {
        val line = current().line
        expect(TokenType.KEYWORD, "if")
        val branches = mutableListOf<Pair<Expr, List<Stmt>>>()
        val firstCond = parseExpression()
        expect(TokenType.COLON, msg = "expected ':' after if condition")
        branches.add(firstCond to parseBlock())
        skipNewlines()
        while (match(TokenType.KEYWORD, "elif")) {
            val cond = parseExpression()
            expect(TokenType.COLON, msg = "expected ':' after elif condition")
            branches.add(cond to parseBlock())
            skipNewlines()
        }
        val elseBody = if (match(TokenType.KEYWORD, "else")) {
            expect(TokenType.COLON, msg = "expected ':' after else")
            parseBlock()
        } else null
        return Stmt.If(branches, elseBody, line)
    }

    private fun parseWhile(): Stmt {
        val line = current().line
        expect(TokenType.KEYWORD, "while")
        val cond = parseExpression()
        expect(TokenType.COLON, msg = "expected ':' after while condition")
        val body = parseBlock()
        return Stmt.While(cond, body, line)
    }

    private fun parseFor(): Stmt {
        val line = current().line
        expect(TokenType.KEYWORD, "for")
        val targets = mutableListOf<String>()
        targets.add(expect(TokenType.IDENT, msg = "expected loop variable name").lexeme)
        while (match(TokenType.COMMA)) {
            targets.add(expect(TokenType.IDENT, msg = "expected loop variable name").lexeme)
        }
        expect(TokenType.KEYWORD, "in", msg = "expected 'in' in for loop")
        val iterable = parseTupleOrExpr()
        expect(TokenType.COLON, msg = "expected ':' after for loop header")
        val body = parseBlock()
        return Stmt.For(targets, iterable, body, line)
    }

    private fun parseClassDef(): Stmt {
        val line = advance().line
        val name = expect(TokenType.IDENT).lexeme
        val base = if (match(TokenType.LPAREN)) {
            val parent = expect(TokenType.IDENT).lexeme
            expect(TokenType.RPAREN)
            parent
        } else null
        expect(TokenType.COLON)
        return Stmt.ClassDef(name, base, parseBlock(), line)
    }

    private fun parseFuncDef(): Stmt {
        val line = current().line
        expect(TokenType.KEYWORD, "def")
        val name = expect(TokenType.IDENT, msg = "expected function name").lexeme
        expect(TokenType.LPAREN)
        val params = mutableListOf<Pair<String, Expr?>>()
        if (!check(TokenType.RPAREN)) {
            do {
                val pName = expect(TokenType.IDENT, msg = "expected parameter name").lexeme
                val defaultVal = if (match(TokenType.EQ)) parseExpression() else null
                params.add(pName to defaultVal)
            } while (match(TokenType.COMMA) && !check(TokenType.RPAREN))
        }
        expect(TokenType.RPAREN)
        expect(TokenType.COLON, msg = "expected ':' after function signature")
        val body = parseBlock()
        return Stmt.FuncDef(name, params, body, line)
    }

    private fun parseTryExcept(): Stmt {
        val line = current().line
        expect(TokenType.KEYWORD, "try")
        expect(TokenType.COLON)
        val tryBody = parseBlock()
        skipNewlines()
        expect(TokenType.KEYWORD, "except", msg = "expected 'except' after try block")
        val exceptionType = if (check(TokenType.COLON)) null else {
            val token = advance()
            if (!token.lexeme.matches(Regex("[A-Za-z_][A-Za-z0-9_]*"))) {
                throw PythonRuntimeException("SyntaxError", "expected exception name", token.line)
            }
            token.lexeme
        }
        expect(TokenType.COLON)
        val exceptBody = parseBlock()
        return Stmt.TryExcept(tryBody, exceptBody, line, exceptionType)
    }

    private fun parseSimpleOrAssign(line: Int): Stmt {
        val lhs = parseTupleOrExpr()
        val augOp = when (current().type) {
            TokenType.PLUS_EQ -> "+"
            TokenType.MINUS_EQ -> "-"
            TokenType.STAR_EQ -> "*"
            TokenType.SLASH_EQ -> "/"
            TokenType.DOUBLE_SLASH_EQ -> "//"
            TokenType.PERCENT_EQ -> "%"
            else -> null
        }
        if (augOp != null) {
            advance()
            val target = exprToAssignTarget(lhs)
            val rhs = parseExpression()
            consumeEndOfLine()
            return Stmt.AugAssign(target, augOp, rhs, line)
        }
        if (match(TokenType.EQ)) {
            val targets = when (lhs) {
                is Expr.TupleLiteral -> lhs.elements.map { exprToAssignTarget(it) }
                else -> listOf(exprToAssignTarget(lhs))
            }
            val rhs = parseTupleOrExpr()
            consumeEndOfLine()
            return Stmt.Assign(targets, rhs, line)
        }
        consumeEndOfLine()
        return Stmt.ExprStmt(lhs, line)
    }

    private fun exprToAssignTarget(expr: Expr): AssignTarget = when (expr) {
        is Expr.Variable -> AssignTarget.Variable(expr.name)
        is Expr.Index -> AssignTarget.Index(expr.target, expr.index)
        is Expr.Attribute -> AssignTarget.Attribute(expr.target, expr.name)
        else -> throw PythonRuntimeException("SyntaxError", "cannot assign to expression", expr.line)
    }

    private fun parseTupleOrExpr(): Expr {
        val first = parseExpression()
        if (!check(TokenType.COMMA)) return first
        val items = mutableListOf(first)
        while (match(TokenType.COMMA)) {
            if (check(TokenType.NEWLINE) || check(TokenType.EQ) || check(TokenType.KEYWORD, "in") || check(TokenType.RPAREN) || isAtEnd()) {
                break
            }
            items.add(parseExpression())
        }
        return Expr.TupleLiteral(items, first.line)
    }

    private var parserDepth = 0

    private inline fun <T> withDepthGuard(
        block: () -> T
    ): T {
        if (parserDepth >= PythonLimits.MAX_PARSER_DEPTH) {
            throw PythonResourceLimitException(
                "ResourceLimitError",
                "Code is nested too deeply",
                current().line
            )
        }

        parserDepth++

        try {
            return block()
        } finally {
            parserDepth--
        }
    }

    fun parseExpression(): Expr = parseTernary()

    private fun parseTernary(): Expr =
        withDepthGuard { parseTernaryInternal() }

    private fun parseTernaryInternal(): Expr {
        val expr = parseOr()
        if (match(TokenType.KEYWORD, "if")) {
            val cond = parseOr()
            expect(TokenType.KEYWORD, "else", msg = "expected 'else' in conditional expression")
            val falseExpr = parseTernary()
            return Expr.Ternary(cond, expr, falseExpr, expr.line)
        }
        return expr
    }

    private fun parseOr(): Expr {
        var left = parseAnd()
        while (match(TokenType.KEYWORD, "or")) {
            val right = parseAnd()
            left = Expr.Binary(left, "or", right, left.line)
        }
        return left
    }

    private fun parseAnd(): Expr {
        var left = parseNot()
        while (match(TokenType.KEYWORD, "and")) {
            val right = parseNot()
            left = Expr.Binary(left, "and", right, left.line)
        }
        return left
    }

    private fun parseNot(): Expr =
        withDepthGuard { parseNotInternal() }

    private fun parseNotInternal(): Expr {
        val line = current().line
        if (match(TokenType.KEYWORD, "not")) {
            return Expr.Unary("not", parseNot(), line)
        }
        return parseCompare()
    }

    private fun parseCompare(): Expr {
        val left = parseAddSub()
        val pairs = mutableListOf<Pair<String, Expr>>()
        while (true) {
            val op = when {
                match(TokenType.EQ_EQ) -> "=="
                match(TokenType.NOT_EQ) -> "!="
                match(TokenType.LT) -> "<"
                match(TokenType.LTE) -> "<="
                match(TokenType.GT) -> ">"
                match(TokenType.GTE) -> ">="
                match(TokenType.KEYWORD, "in") -> "in"
                check(TokenType.KEYWORD, "not") && peek().type == TokenType.KEYWORD && peek().lexeme == "in" -> {
                    advance(); advance(); "not in"
                }
                check(TokenType.KEYWORD, "is") -> {
                    advance()
                    if (match(TokenType.KEYWORD, "not")) "is not" else "is"
                }
                else -> null
            } ?: break
            pairs.add(op to parseAddSub())
        }
        return if (pairs.isEmpty()) left else Expr.Compare(left, pairs, left.line)
    }

    private fun parseAddSub(): Expr {
        var left = parseMulDiv()
        while (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            val op = advance().lexeme
            left = Expr.Binary(left, op, parseMulDiv(), left.line)
        }
        return left
    }

    private fun parseMulDiv(): Expr {
        var left = parseUnary()
        while (check(TokenType.STAR) || check(TokenType.SLASH) || check(TokenType.DOUBLE_SLASH) || check(TokenType.PERCENT)) {
            val op = advance().lexeme
            left = Expr.Binary(left, op, parseUnary(), left.line)
        }
        return left
    }

    private fun parseUnary(): Expr =
        withDepthGuard { parseUnaryInternal() }

    private fun parseUnaryInternal(): Expr {
        val line = current().line
        if (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            val op = advance().lexeme
            return Expr.Unary(op, parseUnary(), line)
        }
        return parsePower()
    }

    private fun parsePower(): Expr {
        val base = parsePostfix()
        if (match(TokenType.DOUBLE_STAR)) {
            return Expr.Binary(base, "**", parseUnary(), base.line)
        }
        return base
    }

    private fun parsePostfix(): Expr {
        var expr = parseAtom()
        while (true) {
            expr = when {
                match(TokenType.LPAREN) -> {
                    val args = mutableListOf<Expr>()
                    val kwargs = mutableListOf<Pair<String, Expr>>()
                    if (!check(TokenType.RPAREN)) {
                        do {
                            if (check(TokenType.IDENT) && peek().type == TokenType.EQ) {
                                val k = advance().lexeme
                                advance()
                                kwargs.add(k to parseExpression())
                            } else {
                                args.add(parseExpression())
                            }
                        } while (match(TokenType.COMMA) && !check(TokenType.RPAREN))
                    }
                    expect(TokenType.RPAREN)
                    Expr.Call(expr, args, kwargs, expr.line)
                }
                match(TokenType.LBRACKET) -> parseIndexOrSlice(expr)
                match(TokenType.DOT) -> {
                    val attr = expect(TokenType.IDENT, msg = "expected attribute name").lexeme
                    Expr.Attribute(expr, attr, expr.line)
                }
                else -> return expr
            }
        }
    }

    private fun parseIndexOrSlice(target: Expr): Expr {
        val line = target.line
        var start: Expr? = null
        var isSlice = false
        if (!check(TokenType.COLON)) {
            start = parseExpression()
        }
        if (match(TokenType.COLON)) {
            isSlice = true
            val stop = if (!check(TokenType.COLON) && !check(TokenType.RBRACKET)) parseExpression() else null
            val step = if (match(TokenType.COLON) && !check(TokenType.RBRACKET)) parseExpression() else null
            expect(TokenType.RBRACKET)
            return Expr.Slice(target, start, stop, step, line)
        }
        expect(TokenType.RBRACKET)
        if (!isSlice && start != null) {
            return Expr.Index(target, start, line)
        }
        throw PythonRuntimeException("SyntaxError", "invalid index expression", line)
    }

    private fun parseAtom(): Expr {
        val t = current()
        return when (t.type) {
            TokenType.NUMBER -> {
                advance()
                Expr.Literal(PyInt(t.lexeme.toLongOrNull() ?: throw PythonRuntimeException("ValueError", "invalid integer", t.line)), t.line)
            }
            TokenType.FLOAT -> {
                advance()
                Expr.Literal(PyFloat(t.lexeme.toDoubleOrNull() ?: throw PythonRuntimeException("ValueError", "invalid float", t.line)), t.line)
            }
            TokenType.STRING -> {
                advance()
                Expr.Literal(PyString(t.lexeme), t.line)
            }
            TokenType.FSTRING -> {
                advance()
                Expr.FString(t.lexeme, t.line)
            }
            TokenType.KEYWORD -> when (t.lexeme) {
                "True" -> { advance(); Expr.Literal(PyBool(true), t.line) }
                "False" -> { advance(); Expr.Literal(PyBool(false), t.line) }
                "None" -> { advance(); Expr.Literal(PyNone, t.line) }
                else -> throw PythonRuntimeException("SyntaxError", "unexpected keyword '${t.lexeme}'", t.line)
            }
            TokenType.IDENT -> {
                advance()
                Expr.Variable(t.lexeme, t.line)
            }
            TokenType.LPAREN -> {
                advance()
                if (match(TokenType.RPAREN)) {
                    Expr.TupleLiteral(emptyList(), t.line)
                } else {
                    val first = parseExpression()
                    if (match(TokenType.COMMA)) {
                        val items = mutableListOf(first)
                        if (!check(TokenType.RPAREN)) {
                            do {
                                items.add(parseExpression())
                            } while (match(TokenType.COMMA) && !check(TokenType.RPAREN))
                        }
                        expect(TokenType.RPAREN)
                        Expr.TupleLiteral(items, t.line)
                    } else {
                        expect(TokenType.RPAREN)
                        first
                    }
                }
            }
            TokenType.LBRACKET -> parseListOrComp(t.line)
            TokenType.LBRACE -> parseDictOrSet(t.line)
            else -> throw PythonRuntimeException("SyntaxError", "unexpected token '${t.lexeme}'", t.line)
        }
    }

    private fun parseListOrComp(line: Int): Expr {
        expect(TokenType.LBRACKET)
        if (match(TokenType.RBRACKET)) {
            return Expr.ListLiteral(emptyList(), line)
        }
        val first = parseExpression()
        if (match(TokenType.KEYWORD, "for")) {
            val targets = mutableListOf<String>()
            targets.add(expect(TokenType.IDENT, msg = "expected variable in comprehension").lexeme)
            while (match(TokenType.COMMA)) {
                targets.add(expect(TokenType.IDENT).lexeme)
            }
            expect(TokenType.KEYWORD, "in")
            val iterable = parseOr()
            val filter = if (match(TokenType.KEYWORD, "if")) parseOr() else null
            expect(TokenType.RBRACKET)
            return Expr.ListComp(first, targets, iterable, filter, line)
        }
        val elements = mutableListOf(first)
        while (match(TokenType.COMMA)) {
            if (check(TokenType.RBRACKET)) break
            elements.add(parseExpression())
        }
        expect(TokenType.RBRACKET)
        return Expr.ListLiteral(elements, line)
    }

    private fun parseDictOrSet(line: Int): Expr {
        expect(TokenType.LBRACE)
        if (match(TokenType.RBRACE)) {
            return Expr.DictLiteral(emptyList(), line)
        }
        val firstKey = parseExpression()
        if (match(TokenType.COLON)) {
            val firstVal = parseExpression()
            val entries = mutableListOf(firstKey to firstVal)
            while (match(TokenType.COMMA)) {
                if (check(TokenType.RBRACE)) break
                val k = parseExpression()
                expect(TokenType.COLON)
                val v = parseExpression()
                entries.add(k to v)
            }
            expect(TokenType.RBRACE)
            return Expr.DictLiteral(entries, line)
        }
        val elements = mutableListOf(firstKey)
        while (match(TokenType.COMMA)) {
            if (check(TokenType.RBRACE)) break
            elements.add(parseExpression())
        }
        expect(TokenType.RBRACE)
        return Expr.SetLiteral(elements, line)
    }
}
