package com.example.python

import java.util.Locale
import kotlin.math.floor

class PythonInterpreter(
    private val maxSteps: Int = 60_000,
    private val maxDepth: Int = 100,
    private val restrictCollectionMutation: Boolean = false,
) {
    private class ReturnSignal(val value: PyValue) : Throwable()
    private class BreakSignal : Throwable()
    private class ContinueSignal : Throwable()

    fun execute(source: String, stdinLines: List<String> = emptyList()): ExecutionResult {
        val startMs = System.currentTimeMillis()
        val startNanos = System.nanoTime()
        val output = StringBuilder()
        var stdinIndex = 0
        var steps = 0

        val virtualFiles = VirtualFiles()
        val globalEnv = PyEnv()
        PythonBuiltins.install(
            env = globalEnv,
            onPrint = { chunk ->
                PythonLimits.checkSize(
                    output.length.toLong() + chunk.length,
                    PythonLimits.MAX_OUTPUT,
                    "Console output"
                )
                output.append(chunk)
            },
            onInput = {
                if (stdinIndex < stdinLines.size) stdinLines[stdinIndex++] else ""
            }
        )

        globalEnv.set("open", PyBuiltin("open", virtualFiles::open))

        fun tick(line: Int) {
            if ((System.nanoTime() - startNanos) / 1_000_000L >
                PythonLimits.MAX_EXECUTION_MS
            ) {
                throw PythonResourceLimitException(
                    "TimeoutError",
                    "Execution exceeded PyQuest's time limit",
                    line
                )
            }
            steps++
            if (steps > maxSteps) {
                throw PythonResourceLimitException(
                    "TimeoutError",
                    "execution exceeded $maxSteps steps (possible infinite loop)",
                    line
                )
            }
        }

        fun evalFString(raw: String, env: PyEnv, line: Int, depth: Int): PyString {
            val sb = StringBuilder()
            var i = 0
            while (i < raw.length) {
                val c = raw[i]
                if (c == '{') {
                    if (i + 1 < raw.length && raw[i + 1] == '{') {
                        sb.append('{')
                        i += 2
                        continue
                    }
                    var braceDepth = 1
                    var j = i + 1
                    while (j < raw.length && braceDepth > 0) {
                        if (raw[j] == '{') braceDepth++
                        else if (raw[j] == '}') braceDepth--
                        j++
                    }
                    if (braceDepth != 0) throw PythonRuntimeException("SyntaxError", "f-string: expecting '}'", line)
                    val inside = raw.substring(i + 1, j - 1)
                    val colonIdx = findTopLevelColon(inside)
                    val exprText = if (colonIdx >= 0) inside.substring(0, colonIdx) else inside
                    val fmtSpec = if (colonIdx >= 0) inside.substring(colonIdx + 1) else null

                    val exprTokens = PythonLexer.tokenize(exprText.trim())
                    val exprAst = PythonParser(exprTokens).parseExpression()
                    val value = evalExpr(exprAst, env, depth, ::tick, ::evalFString)
                    val formatted = formatWithSpec(value, fmtSpec)
                    PythonLimits.checkSize(sb.length.toLong() + formatted.length, PythonLimits.MAX_STRING, "Formatted string", line)
                    sb.append(formatted)
                    i = j
                } else if (c == '}' && i + 1 < raw.length && raw[i + 1] == '}') {
                    sb.append('}')
                    i += 2
                } else {
                    sb.append(c)
                    i++
                }
            }
            PythonLimits.checkSize(sb.length.toLong(), PythonLimits.MAX_STRING, "Formatted string", line)
            return PyString(sb.toString())
        }

        return try {
            PythonLimits.checkSize(
                source.length.toLong(),
                PythonLimits.MAX_SOURCE,
                "Source code"
            )
            val tokens = PythonLexer.tokenize(source)
            val statements = PythonParser(tokens).parseProgram()
            for (stmt in statements) {
                execStmt(stmt, globalEnv, 0, ::tick, ::evalFString)
            }
            ExecutionResult(
                stdout = output.toString().trimEnd('\n'),
                error = null,
                executionTimeMs = System.currentTimeMillis() - startMs,
                steps = steps,
                virtualFiles = virtualFiles.snapshot(),
                globals = globalEnv.allNames()
            )
        } catch (e: ReturnSignal) {
            ExecutionResult(
                stdout = output.toString().trimEnd('\n'),
                error = PythonError("SyntaxError", "'return' outside function", 0),
                executionTimeMs = System.currentTimeMillis() - startMs,
                steps = steps,
            )
        } catch (e: BreakSignal) {
            ExecutionResult(
                stdout = output.toString().trimEnd('\n'),
                error = PythonError("SyntaxError", "'break' outside loop", 0),
                executionTimeMs = System.currentTimeMillis() - startMs,
                steps = steps,
            )
        } catch (e: ContinueSignal) {
            ExecutionResult(
                stdout = output.toString().trimEnd('\n'),
                error = PythonError("SyntaxError", "'continue' not properly in loop", 0),
                executionTimeMs = System.currentTimeMillis() - startMs,
                steps = steps,
            )
        } catch (e: PythonResourceLimitException) {
            ExecutionResult(
                stdout = output.toString().trimEnd('\n'),
                error = PythonError(e.errorType, e.detail, e.line),
                executionTimeMs = System.currentTimeMillis() - startMs,
                steps = steps,
            )
        } catch (e: PythonRuntimeException) {
            ExecutionResult(
                stdout = output.toString().trimEnd('\n'),
                error = PythonError(e.errorType, e.detail, e.line),
                executionTimeMs = System.currentTimeMillis() - startMs,
                steps = steps,
            )
        } catch (e: Exception) {
            ExecutionResult(
                stdout = output.toString().trimEnd('\n'),
                error = PythonError("RuntimeError", e.message ?: "Unknown error", 0),
                executionTimeMs = System.currentTimeMillis() - startMs,
                steps = steps,
            )
        }
    }

    private fun execStmt(
        stmt: Stmt,
        env: PyEnv,
        depth: Int,
        tick: (Int) -> Unit,
        evalFString: (String, PyEnv, Int, Int) -> PyString,
    ) {
        tick(stmt.line)
        when (stmt) {
            is Stmt.Import -> {
                val module = SafePythonModules.load(stmt.module, stmt.line)
                env.set(stmt.binding, stmt.member?.let { module.member(it, stmt.line) } ?: module)
            }
            is Stmt.ClassDef -> {
                val base = stmt.base?.let {
                    env.get(it) as? PyClass ?: throw PythonRuntimeException("TypeError", "Expected a base class", stmt.line)
                }
                val members = linkedMapOf<String, PyValue>()
                for (member in stmt.body) {
                    tick(member.line)
                    when (member) {
                        is Stmt.Pass -> Unit
                        is Stmt.FuncDef -> members[member.name] = PyFunction(member.name, member.params, member.body, env)
                        is Stmt.Assign -> {
                            val target = member.targets.singleOrNull() as? AssignTarget.Variable
                                ?: throw PythonRuntimeException("SyntaxError", "Expected class attribute", member.line)
                            val value = evalExpr(member.value, env, depth, tick, evalFString)
                            requireObjectScalar(value, member.line)
                            members[target.name] = value
                        }
                        else -> throw PythonRuntimeException("SyntaxError", "Unsupported class body", member.line)
                    }
                }
                env.set(stmt.name, PyClass(stmt.name, base, members.toMap()))
            }
            is Stmt.Pass -> Unit
            is Stmt.Break -> throw BreakSignal()
            is Stmt.Continue -> throw ContinueSignal()
            is Stmt.Return -> throw ReturnSignal(
                stmt.value?.let { evalExpr(it, env, depth, tick, evalFString) } ?: PyNone
            )
            is Stmt.ExprStmt -> evalExpr(stmt.expr, env, depth, tick, evalFString)
            is Stmt.Assign -> {
                val rhs = evalExpr(stmt.value, env, depth, tick, evalFString)
                if (stmt.targets.size == 1) {
                    assignSingle(stmt.targets[0], rhs, env, depth, tick, evalFString, stmt.line)
                } else {
                    val unpacked = PythonBuiltins.toIterable(rhs, stmt.line)
                    if (unpacked.size != stmt.targets.size) {
                        throw PythonRuntimeException(
                            "ValueError",
                            "expected ${stmt.targets.size} values to unpack, got ${unpacked.size}",
                            stmt.line
                        )
                    }
                    stmt.targets.forEachIndexed { idx, target ->
                        assignSingle(target, unpacked[idx], env, depth, tick, evalFString, stmt.line)
                    }
                }
            }
            is Stmt.AugAssign -> {
                val rhs = evalExpr(stmt.value, env, depth, tick, evalFString)
                val lhs = when (val t = stmt.target) {
                    is AssignTarget.Variable -> env.get(t.name)
                        ?: throw PythonRuntimeException("NameError", "name '${t.name}' is not defined", stmt.line)
                    is AssignTarget.Attribute -> objectMember(evalExpr(t.target, env, depth, tick, evalFString), t.name, stmt.line)
                    is AssignTarget.Index -> {
                        val container = evalExpr(t.target, env, depth, tick, evalFString)
                        val indexVal = evalExpr(t.index, env, depth, tick, evalFString)
                        getIndexed(container, indexVal, stmt.line)
                    }
                }
                val combined = evalBinary(lhs, stmt.op, rhs, stmt.line)
                assignSingle(stmt.target, combined, env, depth, tick, evalFString, stmt.line)
            }
            is Stmt.If -> {
                for ((cond, body) in stmt.branches) {
                    if (evalExpr(cond, env, depth, tick, evalFString).isTruthy()) {
                        body.forEach { execStmt(it, env, depth, tick, evalFString) }
                        return
                    }
                }
                stmt.elseBody?.forEach { execStmt(it, env, depth, tick, evalFString) }
            }
            is Stmt.While -> {
                while (evalExpr(stmt.condition, env, depth, tick, evalFString).isTruthy()) {
                    tick(stmt.line)
                    try {
                        for (s in stmt.body) execStmt(s, env, depth, tick, evalFString)
                    } catch (_: ContinueSignal) {
                        continue
                    } catch (_: BreakSignal) {
                        break
                    }
                }
            }
            is Stmt.For -> {
                val iterVal = evalExpr(stmt.iterable, env, depth, tick, evalFString)
                val items = PythonBuiltins.toIterable(iterVal, stmt.line)
                for (item in items) {
                    tick(stmt.line)
                    if (stmt.targets.size == 1) {
                        env.set(stmt.targets[0], item)
                    } else {
                        val parts = PythonBuiltins.toIterable(item, stmt.line)
                        if (parts.size != stmt.targets.size) {
                            throw PythonRuntimeException("ValueError", "cannot unpack ${parts.size} items into ${stmt.targets.size}", stmt.line)
                        }
                        stmt.targets.forEachIndexed { idx, name -> env.set(name, parts[idx]) }
                    }
                    try {
                        for (s in stmt.body) execStmt(s, env, depth, tick, evalFString)
                    } catch (_: ContinueSignal) {
                        continue
                    } catch (_: BreakSignal) {
                        break
                    }
                }
            }
            is Stmt.FuncDef -> {
                env.set(stmt.name, PyFunction(stmt.name, stmt.params, stmt.body, env))
            }
            is Stmt.TryExcept -> {
                try {
                    for (s in stmt.tryBody) execStmt(s, env, depth, tick, evalFString)
                } catch (error: PythonRuntimeException) {
                    if (stmt.exceptionType != null && stmt.exceptionType != "Exception" &&
                        stmt.exceptionType != error.errorType) throw error
                    for (s in stmt.exceptBody) execStmt(s, env, depth, tick, evalFString)
                }
            }
        }
    }

    private fun assignSingle(
        target: AssignTarget,
        value: PyValue,
        env: PyEnv,
        depth: Int,
        tick: (Int) -> Unit,
        evalFString: (String, PyEnv, Int, Int) -> PyString,
        line: Int,
    ) {
        when (target) {
            is AssignTarget.Variable -> env.set(target.name, value)
            is AssignTarget.Attribute -> {
                val instance = evalExpr(target.target, env, depth, tick, evalFString) as? PyInstance
                    ?: throw PythonRuntimeException("TypeError", "Expected object instance", line)
                requireObjectScalar(value, line)
                if (target.name !in instance.attributes) PythonLimits.checkSize(instance.attributes.size.toLong() + 1, 64, "Object attributes", line)
                instance.attributes[target.name] = value
            }
            is AssignTarget.Index -> {
                val container = evalExpr(target.target, env, depth, tick, evalFString)
                val indexVal = evalExpr(target.index, env, depth, tick, evalFString)
                when (container) {
                    is PyList -> {
                        val rawIdx = (indexVal as? PyInt)?.value?.toInt()
                            ?: throw PythonRuntimeException("TypeError", "list indices must be integers", line)
                        val idx = if (rawIdx < 0) container.items.size + rawIdx else rawIdx
                        if (idx !in container.items.indices) throw PythonRuntimeException("IndexError", "list assignment index out of range", line)
                        container.items[idx] = value
                    }
                    is PyDict -> {
                        if (!container.entries.containsKey(indexVal)) {
                            PythonLimits.checkSize(
                                container.entries.size.toLong() + 1,
                                PythonLimits.MAX_COLLECTION,
                                "Dictionary",
                                line
                            )
                        }
                        container.entries[indexVal] = value
                    }
                    else -> throw PythonRuntimeException("TypeError", "'${container.pyTypeName()}' object does not support item assignment", line)
                }
            }
        }
    }

    private val evaluationDepth = ThreadLocal<Int>()

    private fun evalExpr(
        expr: Expr,
        env: PyEnv,
        depth: Int,
        tick: (Int) -> Unit,
        evalFString: (String, PyEnv, Int, Int) -> PyString,
    ): PyValue {
        val currentDepth = evaluationDepth.get() ?: 0

        if (currentDepth >= 128) {
            throw PythonResourceLimitException(
                "ResourceLimitError",
                "Expression is nested too deeply",
                expr.line
            )
        }

        evaluationDepth.set(currentDepth + 1)

        try {
            return evalExprInternal(
                expr, env, depth, tick, evalFString
            )
        } finally {
            if (currentDepth == 0) {
                evaluationDepth.remove()
            } else {
                evaluationDepth.set(currentDepth)
            }
        }
    }

    private fun evalExprInternal(
        expr: Expr,
        env: PyEnv,
        depth: Int,
        tick: (Int) -> Unit,
        evalFString: (String, PyEnv, Int, Int) -> PyString,
    ): PyValue {
        tick(expr.line)
        return when (expr) {
            is Expr.Literal -> expr.value
            is Expr.FString -> evalFString(expr.raw, env, expr.line, depth)
            is Expr.Variable -> env.get(expr.name)
                ?: throw PythonRuntimeException("NameError", "name '${expr.name}' is not defined", expr.line)
            is Expr.ListLiteral -> PyList(expr.elements.map { evalExpr(it, env, depth, tick, evalFString) }.toMutableList())
            is Expr.TupleLiteral -> PyTuple(expr.elements.map { evalExpr(it, env, depth, tick, evalFString) })
            is Expr.SetLiteral -> PySet(LinkedHashSet(expr.elements.map { evalExpr(it, env, depth, tick, evalFString) }))
            is Expr.DictLiteral -> {
                val map = linkedMapOf<PyValue, PyValue>()
                for ((k, v) in expr.entries) {
                    map[evalExpr(k, env, depth, tick, evalFString)] = evalExpr(v, env, depth, tick, evalFString)
                }
                PyDict(map)
            }
            is Expr.ListComp -> {
                val compEnv = PyEnv(env)
                val iterable = PythonBuiltins.toIterable(evalExpr(expr.iterable, env, depth, tick, evalFString), expr.line)
                val result = mutableListOf<PyValue>()
                for (item in iterable) {
                    tick(expr.line)
                    if (expr.targets.size == 1) {
                        compEnv.set(expr.targets[0], item)
                    } else {
                        val parts = PythonBuiltins.toIterable(item, expr.line)
                        if (parts.size != expr.targets.size) throw PythonRuntimeException("ValueError", "cannot unpack in comprehension", expr.line)
                        expr.targets.forEachIndexed { i, n -> compEnv.set(n, parts[i]) }
                    }
                    val passes = expr.filter?.let { evalExpr(it, compEnv, depth, tick, evalFString).isTruthy() } ?: true
                    if (passes) {
                        PythonLimits.checkSize(
                            result.size.toLong() + 1,
                            PythonLimits.MAX_COLLECTION,
                            "List comprehension",
                            expr.line
                        )
                        result.add(evalExpr(expr.element, compEnv, depth, tick, evalFString))
                    }
                }
                PyList(result)
            }
            is Expr.Unary -> {
                val v = evalExpr(expr.operand, env, depth, tick, evalFString)
                when (expr.op) {
                    "not" -> PyBool(!v.isTruthy())
                    "-" -> when (v) {
                        is PyInt -> PyInt(-v.value)
                        is PyFloat -> PyFloat(-v.value)
                        is PyBool -> PyInt(if (v.value) -1L else 0L)
                        else -> throw PythonRuntimeException("TypeError", "bad operand type for unary -", expr.line)
                    }
                    "+" -> when (v) {
                        is PyInt, is PyFloat -> v
                        is PyBool -> PyInt(if (v.value) 1L else 0L)
                        else -> throw PythonRuntimeException("TypeError", "bad operand type for unary +", expr.line)
                    }
                    else -> v
                }
            }
            is Expr.Binary -> {
                if (expr.op == "and") {
                    val left = evalExpr(expr.left, env, depth, tick, evalFString)
                    return if (!left.isTruthy()) left else evalExpr(expr.right, env, depth, tick, evalFString)
                }
                if (expr.op == "or") {
                    val left = evalExpr(expr.left, env, depth, tick, evalFString)
                    return if (left.isTruthy()) left else evalExpr(expr.right, env, depth, tick, evalFString)
                }
                val left = evalExpr(expr.left, env, depth, tick, evalFString)
                val right = evalExpr(expr.right, env, depth, tick, evalFString)
                evalBinary(left, expr.op, right, expr.line)
            }
            is Expr.Compare -> {
                var current = evalExpr(expr.left, env, depth, tick, evalFString)
                for ((op, rhsExpr) in expr.pairs) {
                    val rhs = evalExpr(rhsExpr, env, depth, tick, evalFString)
                    val ok = evalCompare(current, op, rhs, expr.line)
                    if (!ok) return PyBool(false)
                    current = rhs
                }
                PyBool(true)
            }
            is Expr.Ternary -> {
                if (evalExpr(expr.condition, env, depth, tick, evalFString).isTruthy()) {
                    evalExpr(expr.trueExpr, env, depth, tick, evalFString)
                } else {
                    evalExpr(expr.falseExpr, env, depth, tick, evalFString)
                }
            }
            is Expr.Attribute -> {
                val target = evalExpr(expr.target, env, depth, tick, evalFString)
                if (target is PySafeModule) target.member(expr.name, expr.line)
                else if (target is PyInstance || target is PyClass) objectMember(target, expr.name, expr.line)
                else PythonBuiltins.resolveMethod(target, expr.name, expr.line)
            }
            is Expr.Index -> {
                val container = evalExpr(expr.target, env, depth, tick, evalFString)
                val indexVal = evalExpr(expr.index, env, depth, tick, evalFString)
                getIndexed(container, indexVal, expr.line)
            }
            is Expr.Slice -> {
                val container = evalExpr(expr.target, env, depth, tick, evalFString)
                val start = expr.start?.let { (evalExpr(it, env, depth, tick, evalFString) as? PyInt)?.value?.toInt() }
                val stop = expr.stop?.let { (evalExpr(it, env, depth, tick, evalFString) as? PyInt)?.value?.toInt() }
                val step = expr.step?.let { (evalExpr(it, env, depth, tick, evalFString) as? PyInt)?.value?.toInt() } ?: 1
                evalSlice(container, start, stop, step, expr.line)
            }
            is Expr.Call -> {
                val callee = evalExpr(expr.callee, env, depth, tick, evalFString)
                val args = expr.args.map { evalExpr(it, env, depth, tick, evalFString) }
                val kwargs = expr.kwargs.associate { it.first to evalExpr(it.second, env, depth, tick, evalFString) }
                when (callee) {
                    is PyBuiltin -> {
                        if (restrictCollectionMutation && callee.name == "append") {
                            val value = args.singleOrNull()
                            if (value !is PyInt && value !is PyFloat && value !is PyBool && value !is PyString && value !== PyNone) {
                                throw PythonResourceLimitException("ExerciseRestriction", "Append only scalar values in lesson exercises", expr.line)
                            }
                        }
                        callee.invoke(args, kwargs, expr.line)
                    }
                    is PyFunction -> callFunction(callee, args, kwargs, expr.line, depth, tick, evalFString)
                    is PyBoundMethod -> callFunction(callee.function, listOf(callee.receiver) + args, kwargs, expr.line, depth, tick, evalFString)
                    is PyClass -> {
                        val instance = PyInstance(callee)
                        val init = callee.lookup("__init__")
                        if (init is PyFunction) {
                            val result = callFunction(init, listOf(instance) + args, kwargs, expr.line, depth, tick, evalFString)
                            if (result !== PyNone) throw PythonRuntimeException("TypeError", "__init__ must return None", expr.line)
                        } else if (args.isNotEmpty() || kwargs.isNotEmpty() || init != null) {
                            throw PythonRuntimeException("TypeError", "Invalid constructor arguments", expr.line)
                        }
                        instance
                    }
                    else -> throw PythonRuntimeException("TypeError", "'${callee.pyTypeName()}' object is not callable", expr.line)
                }
            }
        }
    }

    private fun requireObjectScalar(value: PyValue, line: Int) {
        if (value !is PyInt && value !is PyFloat && value !is PyBool && value !is PyString && value !== PyNone)
            throw PythonRuntimeException("TypeError", "Object attributes support scalar values only", line)
    }

    private fun objectMember(target: PyValue, name: String, line: Int): PyValue {
        val value = when (target) {
            is PyInstance -> target.attributes[name] ?: target.klass.lookup(name)?.let {
                if (it is PyFunction) PyBoundMethod(target, it) else it
            }
            is PyClass -> target.lookup(name)
            else -> null
        }
        return value ?: throw PythonRuntimeException("AttributeError", "Unknown attribute '$name'", line)
    }

    private fun callFunction(callee: PyFunction, args: List<PyValue>, kwargs: Map<String, PyValue>, line: Int,
        depth: Int, tick: (Int) -> Unit, evalFString: (String, PyEnv, Int, Int) -> PyString): PyValue {
        if (depth >= maxDepth) throw PythonResourceLimitException("ResourceLimitError", "Maximum call depth exceeded", line)
        if (args.size > callee.params.size || kwargs.keys.any { key -> callee.params.none { it.first == key } } ||
            callee.params.take(args.size).any { it.first in kwargs })
            throw PythonRuntimeException("TypeError", "Invalid arguments for ${callee.name}", line)
        val fnEnv = PyEnv(callee.closure)
        callee.params.forEachIndexed { idx, (name, defaultExpr) ->
            val value = when {
                idx < args.size -> args[idx]
                name in kwargs -> kwargs.getValue(name)
                defaultExpr != null -> evalExpr(defaultExpr, callee.closure, depth + 1, tick, evalFString)
                else -> throw PythonRuntimeException("TypeError", "${callee.name}() missing required argument '$name'", line)
            }
            fnEnv.set(name, value)
        }
        return try {
            for (stmt in callee.body) execStmt(stmt, fnEnv, depth + 1, tick, evalFString)
            PyNone
        } catch (ret: ReturnSignal) { ret.value }
    }

    private fun evalBinary(left: PyValue, op: String, right: PyValue, line: Int): PyValue {
        return when (op) {
            "+" -> when {
                (left is PyInt || left is PyBool) && (right is PyInt || right is PyBool) -> PyInt(asLong(left) + asLong(right))
                isNumeric(left) && isNumeric(right) -> PyFloat(PythonBuiltins.toDouble(left) + PythonBuiltins.toDouble(right))
                left is PyString && right is PyString -> {
                    PythonLimits.checkSize(
                        left.value.length.toLong() + right.value.length,
                        PythonLimits.MAX_STRING, "String", line
                    )
                    PyString(left.value + right.value)
                }
                left is PyList && right is PyList -> {
                    PythonLimits.checkSize(
                        left.items.size.toLong() + right.items.size,
                        PythonLimits.MAX_COLLECTION, "List", line
                    )
                    PyList((left.items + right.items).toMutableList())
                }
                left is PyTuple && right is PyTuple -> {
                    PythonLimits.checkSize(
                        left.items.size.toLong() + right.items.size,
                        PythonLimits.MAX_COLLECTION, "Tuple", line
                    )
                    PyTuple(left.items + right.items)
                }
                else -> throw PythonRuntimeException("TypeError", "unsupported operand type(s) for +: '${left.pyTypeName()}' and '${right.pyTypeName()}'", line)
            }
            "-" -> when {
                (left is PyInt || left is PyBool) && (right is PyInt || right is PyBool) -> PyInt(asLong(left) - asLong(right))
                isNumeric(left) && isNumeric(right) -> PyFloat(PythonBuiltins.toDouble(left) - PythonBuiltins.toDouble(right))
                else -> throw PythonRuntimeException("TypeError", "unsupported operand type(s) for -: '${left.pyTypeName()}' and '${right.pyTypeName()}'", line)
            }
            "*" -> when {
                (left is PyInt || left is PyBool) && (right is PyInt || right is PyBool) -> PyInt(asLong(left) * asLong(right))
                isNumeric(left) && isNumeric(right) -> PyFloat(PythonBuiltins.toDouble(left) * PythonBuiltins.toDouble(right))
                left is PyString && (right is PyInt || right is PyBool) -> PyString(left.value.repeat(
                    PythonLimits.repetitionCount(
                        left.value.length, asLong(right),
                        PythonLimits.MAX_STRING, "String", line
                    )
                ))
                (left is PyInt || left is PyBool) && right is PyString -> PyString(right.value.repeat(
                    PythonLimits.repetitionCount(
                        right.value.length, asLong(left),
                        PythonLimits.MAX_STRING, "String", line
                    )
                ))
                left is PyList && (right is PyInt || right is PyBool) -> {
                    val count = PythonLimits.repetitionCount(
                        left.items.size, asLong(right),
                        PythonLimits.MAX_COLLECTION, "List", line
                    )
                    val out = mutableListOf<PyValue>()
                    repeat(count) { out.addAll(left.items) }
                    PyList(out)
                }
                else -> throw PythonRuntimeException("TypeError", "unsupported operand type(s) for *", line)
            }
            "/" -> {
                if (!isNumeric(left) || !isNumeric(right)) throw PythonRuntimeException("TypeError", "unsupported operand type(s) for /", line)
                val denom = PythonBuiltins.toDouble(right)
                if (denom == 0.0) throw PythonRuntimeException("ZeroDivisionError", "division by zero", line)
                PyFloat(PythonBuiltins.toDouble(left) / denom)
            }
            "//" -> {
                if (!isNumeric(left) || !isNumeric(right)) throw PythonRuntimeException("TypeError", "unsupported operand type(s) for //", line)
                val denom = PythonBuiltins.toDouble(right)
                if (denom == 0.0) throw PythonRuntimeException("ZeroDivisionError", "integer division or modulo by zero", line)
                val q = floor(PythonBuiltins.toDouble(left) / denom)
                if ((left is PyInt || left is PyBool) && (right is PyInt || right is PyBool)) PyInt(q.toLong()) else PyFloat(q)
            }
            "%" -> {
                if (!isNumeric(left) || !isNumeric(right)) throw PythonRuntimeException("TypeError", "unsupported operand type(s) for %", line)
                if ((left is PyInt || left is PyBool) && (right is PyInt || right is PyBool)) {
                    val l = asLong(left)
                    val r = asLong(right)
                    if (r == 0L) throw PythonRuntimeException("ZeroDivisionError", "integer modulo by zero", line)
                    PyInt(Math.floorMod(l, r))
                } else {
                    val l = PythonBuiltins.toDouble(left)
                    val r = PythonBuiltins.toDouble(right)
                    if (r == 0.0) throw PythonRuntimeException("ZeroDivisionError", "float modulo", line)
                    PyFloat(l - floor(l / r) * r)
                }
            }
            "**" -> PythonBuiltins.applyPower(left, right, line)
            else -> throw PythonRuntimeException("SyntaxError", "unknown operator '$op'", line)
        }
    }

    private fun evalCompare(left: PyValue, op: String, right: PyValue, line: Int): Boolean {
        return when (op) {
            "==" -> pyEquals(left, right)
            "!=" -> !pyEquals(left, right)
            "<" -> PythonBuiltins.compareValues(left, right, line) < 0
            "<=" -> PythonBuiltins.compareValues(left, right, line) <= 0
            ">" -> PythonBuiltins.compareValues(left, right, line) > 0
            ">=" -> PythonBuiltins.compareValues(left, right, line) >= 0
            "is" -> left === right || (left is PyNone && right is PyNone) || (left is PyBool && right is PyBool && left.value == right.value)
            "is not" -> !evalCompare(left, "is", right, line)
            "in", "not in" -> {
                val contained = when (right) {
                    is PyString -> {
                        val sub = (left as? PyString)?.value
                            ?: throw PythonRuntimeException("TypeError", "'in <string>' requires string as left operand", line)
                        right.value.contains(sub)
                    }
                    is PyDict -> right.entries.keys.any { pyEquals(it, left) }
                    else -> PythonBuiltins.toIterable(right, line).any { pyEquals(it, left) }
                }
                if (op == "in") contained else !contained
            }
            else -> false
        }
    }

    private fun getIndexed(container: PyValue, indexVal: PyValue, line: Int): PyValue {
        return when (container) {
            is PyDict -> container.entries[indexVal]
                ?: throw PythonRuntimeException("KeyError", indexVal.toPyRepr(), line)
            is PyList -> {
                val idx = resolveIndex(indexVal, container.items.size, line)
                container.items[idx]
            }
            is PyTuple -> {
                val idx = resolveIndex(indexVal, container.items.size, line)
                container.items[idx]
            }
            is PyString -> {
                val idx = resolveIndex(indexVal, container.value.length, line)
                PyString(container.value[idx].toString())
            }
            else -> throw PythonRuntimeException("TypeError", "'${container.pyTypeName()}' object is not subscriptable", line)
        }
    }

    private fun resolveIndex(indexVal: PyValue, size: Int, line: Int): Int {
        val raw = (indexVal as? PyInt)?.value?.toInt()
            ?: throw PythonRuntimeException("TypeError", "indices must be integers", line)
        val idx = if (raw < 0) size + raw else raw
        if (idx !in 0 until size) throw PythonRuntimeException("IndexError", "index out of range", line)
        return idx
    }

    private fun evalSlice(container: PyValue, start: Int?, stop: Int?, step: Int, line: Int): PyValue {
        if (step == 0) throw PythonRuntimeException("ValueError", "slice step cannot be zero", line)
        val items: List<PyValue> = when (container) {
            is PyString -> container.value.map { PyString(it.toString()) }
            is PyList -> container.items
            is PyTuple -> container.items
            else -> throw PythonRuntimeException("TypeError", "'${container.pyTypeName()}' object is not sliceable", line)
        }
        val n = items.size
        val result = mutableListOf<PyValue>()
        if (step > 0) {
            val s = normalizeBound(start ?: 0, n, 0, n)
            val e = normalizeBound(stop ?: n, n, 0, n)
            var i = s
            while (i < e) {
                result.add(items[i])
                i += step
            }
        } else {
            val s = normalizeBound(start ?: (n - 1), n, -1, n - 1)
            val e = normalizeBound(stop ?: (-n - 1), n, -1, n - 1)
            var i = s
            while (i > e) {
                if (i in items.indices) result.add(items[i])
                i += step
            }
        }
        return when (container) {
            is PyString -> PyString(result.joinToString("") { it.toPyString() })
            is PyList -> PyList(result)
            is PyTuple -> PyTuple(result)
        }
    }

    private fun normalizeBound(raw: Int, length: Int, minVal: Int, maxVal: Int): Int {
        val adjusted = if (raw < 0) length + raw else raw
        return adjusted.coerceIn(minVal, maxVal)
    }

    private fun isNumeric(v: PyValue): Boolean = v is PyInt || v is PyFloat || v is PyBool
    private fun asLong(v: PyValue): Long = when (v) {
        is PyInt -> v.value
        is PyBool -> if (v.value) 1L else 0L
        else -> 0L
    }

    private fun findTopLevelColon(text: String): Int {
        var depth = 0
        for (i in text.indices) {
            when (text[i]) {
                '(', '[', '{' -> depth++
                ')', ']', '}' -> if (depth > 0) depth--
                ':' -> if (depth == 0) return i
            }
        }
        return -1
    }

    private fun formatWithSpec(value: PyValue, spec: String?): String {
        if (spec.isNullOrBlank()) return value.toPyString()
        val match = Regex("^\\.(\\d+)f$").matchEntire(spec.trim())
        if (match != null && isNumeric(value)) {
            val decimals = match.groupValues[1].toIntOrNull()

            if (decimals == null || decimals > 100) {
                throw PythonResourceLimitException(
                    "ResourceLimitError",
                    "Decimal precision exceeds PyQuest's limit of 100"
                )
            }
            return String.format(Locale.US, "%.${decimals}f", PythonBuiltins.toDouble(value))
        }
        return value.toPyString()
    }
}
