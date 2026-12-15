package com.example.python

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

object PythonBuiltins {
    fun install(
        env: PyEnv,
        onPrint: (String) -> Unit,
        onInput: (String) -> String,
    ) {
        env.set("print", PyBuiltin("print") { args, kwargs, _ ->
            val sep = (kwargs["sep"] as? PyString)?.value ?: " "
            val end = (kwargs["end"] as? PyString)?.value ?: "\n"
            onPrint(args.joinToString(sep) { it.toPyString() } + end)
            PyNone
        })

        env.set("input", PyBuiltin("input") { args, _, _ ->
            val prompt = args.firstOrNull()?.toPyString().orEmpty()
            if (prompt.isNotEmpty()) onPrint(prompt)
            PyString(onInput(prompt))
        })

        env.set("len", PyBuiltin("len") { args, _, line ->
            val target = args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "len() takes exactly one argument", line)
            val count = when (target) {
                is PyString -> target.value.length
                is PyList -> target.items.size
                is PyTuple -> target.items.size
                is PyDict -> target.entries.size
                is PySet -> target.items.size
                is PyRange -> target.toList().size
                else -> throw PythonRuntimeException("TypeError", "object of type '${target.pyTypeName()}' has no len()", line)
            }
            PyInt(count.toLong())
        })

        env.set("range", PyBuiltin("range") { args, _, line ->
            val ints = args.map {
                when (it) {
                    is PyInt -> it.value
                    is PyBool -> if (it.value) 1L else 0L
                    else -> throw PythonRuntimeException("TypeError", "range() arguments must be integers", line)
                }
            }
            when (ints.size) {
                1 -> PyRange(0L, ints[0], 1L)
                2 -> PyRange(ints[0], ints[1], 1L)
                3 -> {
                    if (ints[2] == 0L) throw PythonRuntimeException("ValueError", "range() arg 3 must not be zero", line)
                    PyRange(ints[0], ints[1], ints[2])
                }
                else -> throw PythonRuntimeException("TypeError", "range expected 1 to 3 arguments", line)
            }
        })

        env.set("type", PyBuiltin("type") { args, _, line ->
            val target = args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "type() takes 1 argument", line)
            PyString("<class '${target.pyTypeName()}'>")
        })

        env.set("int", PyBuiltin("int") { args, _, line ->
            if (args.isEmpty()) return@PyBuiltin PyInt(0L)
            when (val v = args[0]) {
                is PyInt -> v
                is PyBool -> PyInt(if (v.value) 1L else 0L)
                is PyFloat -> PyInt(v.value.toLong())
                is PyString -> PyInt(v.value.trim().toLongOrNull() ?: throw PythonRuntimeException("ValueError", "invalid literal for int(): '${v.value}'", line))
                else -> throw PythonRuntimeException("TypeError", "int() argument must be a string or number", line)
            }
        })

        env.set("float", PyBuiltin("float") { args, _, line ->
            if (args.isEmpty()) return@PyBuiltin PyFloat(0.0)
            when (val v = args[0]) {
                is PyFloat -> v
                is PyInt -> PyFloat(v.value.toDouble())
                is PyBool -> PyFloat(if (v.value) 1.0 else 0.0)
                is PyString -> PyFloat(v.value.trim().toDoubleOrNull() ?: throw PythonRuntimeException("ValueError", "could not convert string to float: '${v.value}'", line))
                else -> throw PythonRuntimeException("TypeError", "float() argument must be a string or number", line)
            }
        })

        env.set("str", PyBuiltin("str") { args, _, _ ->
            if (args.isEmpty()) PyString("") else PyString(args[0].toPyString())
        })

        env.set("bool", PyBuiltin("bool") { args, _, _ ->
            if (args.isEmpty()) PyBool(false) else PyBool(args[0].isTruthy())
        })

        env.set("list", PyBuiltin("list") { args, _, line ->
            if (args.isEmpty()) PyList() else PyList(toIterable(args[0], line).toMutableList())
        })

        env.set("tuple", PyBuiltin("tuple") { args, _, line ->
            if (args.isEmpty()) PyTuple(emptyList()) else PyTuple(toIterable(args[0], line))
        })

        env.set("set", PyBuiltin("set") { args, _, line ->
            if (args.isEmpty()) PySet() else PySet(LinkedHashSet(toIterable(args[0], line)))
        })

        env.set("dict", PyBuiltin("dict") { _, kwargs, _ ->
            val map = linkedMapOf<PyValue, PyValue>()
            kwargs.forEach { (k, v) -> map[PyString(k)] = v }
            PyDict(map)
        })

        env.set("abs", PyBuiltin("abs") { args, _, line ->
            when (val v = args.singleOrNull()) {
                is PyInt -> PyInt(abs(v.value))
                is PyFloat -> PyFloat(abs(v.value))
                is PyBool -> PyInt(if (v.value) 1L else 0L)
                else -> throw PythonRuntimeException("TypeError", "bad operand type for abs()", line)
            }
        })

        env.set("round", PyBuiltin("round") { args, _, line ->
            val num = args.firstOrNull() ?: throw PythonRuntimeException("TypeError", "round() missing argument", line)
            val digits = (args.getOrNull(1) as? PyInt)?.value?.toInt()
            when (num) {
                is PyInt -> num
                is PyFloat -> {
                    if (digits == null) PyInt(num.value.roundToLong())
                    else {
                        val factor = 10.0.pow(digits)
                        PyFloat((num.value * factor).roundToLong() / factor)
                    }
                }
                else -> throw PythonRuntimeException("TypeError", "round() requires a number", line)
            }
        })

        env.set("pow", PyBuiltin("pow") { args, _, line ->
            if (args.size < 2) throw PythonRuntimeException("TypeError", "pow expected 2 arguments", line)
            applyPower(args[0], args[1], line)
        })

        env.set("sum", PyBuiltin("sum") { args, _, line ->
            val items = toIterable(args.firstOrNull() ?: throw PythonRuntimeException("TypeError", "sum() missing argument", line), line)
            var intSum = 0L
            var floatSum = 0.0
            var useFloat = false
            val start = args.getOrNull(1)
            if (start is PyFloat) { useFloat = true; floatSum = start.value }
            else if (start is PyInt) intSum = start.value
            for (item in items) {
                when (item) {
                    is PyInt -> if (useFloat) floatSum += item.value else intSum += item.value
                    is PyBool -> {
                        val n = if (item.value) 1L else 0L
                        if (useFloat) floatSum += n else intSum += n
                    }
                    is PyFloat -> {
                        if (!useFloat) { floatSum = intSum.toDouble(); useFloat = true }
                        floatSum += item.value
                    }
                    else -> throw PythonRuntimeException("TypeError", "unsupported operand type for sum()", line)
                }
            }
            if (useFloat) PyFloat(floatSum) else PyInt(intSum)
        })

        env.set("min", PyBuiltin("min") { args, _, line ->
            val items = if (args.size == 1) toIterable(args[0], line) else args
            if (items.isEmpty()) throw PythonRuntimeException("ValueError", "min() arg is an empty sequence", line)
            items.reduce { acc, v -> if (compareValues(v, acc, line) < 0) v else acc }
        })

        env.set("max", PyBuiltin("max") { args, _, line ->
            val items = if (args.size == 1) toIterable(args[0], line) else args
            if (items.isEmpty()) throw PythonRuntimeException("ValueError", "max() arg is an empty sequence", line)
            items.reduce { acc, v -> if (compareValues(v, acc, line) > 0) v else acc }
        })

        env.set("sorted", PyBuiltin("sorted") { args, kwargs, line ->
            val items = toIterable(args.firstOrNull() ?: throw PythonRuntimeException("TypeError", "sorted() missing argument", line), line)
            val reverse = (kwargs["reverse"] as? PyBool)?.value ?: false
            val sorted = items.sortedWith { a, b -> compareValues(a, b, line) }
            PyList((if (reverse) sorted.reversed() else sorted).toMutableList())
        })

        env.set("reversed", PyBuiltin("reversed") { args, _, line ->
            val items = toIterable(args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "reversed() takes 1 argument", line), line)
            PyList(items.reversed().toMutableList())
        })

        env.set("enumerate", PyBuiltin("enumerate") { args, kwargs, line ->
            val items = toIterable(args.firstOrNull() ?: throw PythonRuntimeException("TypeError", "enumerate() missing iterable", line), line)
            val start = (kwargs["start"] as? PyInt)?.value ?: (args.getOrNull(1) as? PyInt)?.value ?: 0L
            PyList(items.mapIndexed { idx, v -> PyTuple(listOf(PyInt(start + idx), v)) as PyValue }.toMutableList())
        })

        env.set("zip", PyBuiltin("zip") { args, _, line ->
            if (args.isEmpty()) return@PyBuiltin PyList()
            val lists = args.map { toIterable(it, line) }
            val minLen = lists.minOf { it.size }
            val zipped = (0 until minLen).map<Int, PyValue> { i -> PyTuple(lists.map { it[i] }) }.toMutableList()
            PyList(zipped)
        })

        env.set("any", PyBuiltin("any") { args, _, line ->
            val items = toIterable(args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "any() takes 1 argument", line), line)
            PyBool(items.any { it.isTruthy() })
        })

        env.set("all", PyBuiltin("all") { args, _, line ->
            val items = toIterable(args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "all() takes 1 argument", line), line)
            PyBool(items.all { it.isTruthy() })
        })

        env.set("ord", PyBuiltin("ord") { args, _, line ->
            val s = args.singleOrNull() as? PyString ?: throw PythonRuntimeException("TypeError", "ord() expected string of length 1", line)
            if (s.value.length != 1) throw PythonRuntimeException("TypeError", "ord() expected a character", line)
            PyInt(s.value[0].code.toLong())
        })

        env.set("chr", PyBuiltin("chr") { args, _, line ->
            val code = (args.singleOrNull() as? PyInt)?.value?.toInt()
                ?: throw PythonRuntimeException("TypeError", "an integer is required", line)
            PyString(Char(code).toString())
        })

        env.set("isinstance", PyBuiltin("isinstance") { args, _, line ->
            if (args.size != 2) throw PythonRuntimeException("TypeError", "isinstance expected 2 arguments", line)
            val typeStr = args[1].toPyString()
            PyBool(typeStr.contains(args[0].pyTypeName()))
        })
    }

    fun toIterable(value: PyValue, line: Int): List<PyValue> = when (value) {
        is PyList -> value.items.toList()
        is PyTuple -> value.items
        is PyString -> value.value.map { PyString(it.toString()) }
        is PyRange -> value.toList().map { PyInt(it) }
        is PyDict -> value.entries.keys.toList()
        is PySet -> value.items.toList()
        else -> throw PythonRuntimeException("TypeError", "'${value.pyTypeName()}' object is not iterable", line)
    }

    fun compareValues(a: PyValue, b: PyValue, line: Int): Int {
        return when {
            (a is PyInt || a is PyFloat || a is PyBool) && (b is PyInt || b is PyFloat || b is PyBool) -> {
                val da = toDouble(a)
                val db = toDouble(b)
                da.compareTo(db)
            }
            a is PyString && b is PyString -> a.value.compareTo(b.value)
            a is PyList && b is PyList -> {
                val min = minOf(a.items.size, b.items.size)
                for (i in 0 until min) {
                    val c = compareValues(a.items[i], b.items[i], line)
                    if (c != 0) return c
                }
                a.items.size.compareTo(b.items.size)
            }
            a is PyTuple && b is PyTuple -> {
                val min = minOf(a.items.size, b.items.size)
                for (i in 0 until min) {
                    val c = compareValues(a.items[i], b.items[i], line)
                    if (c != 0) return c
                }
                a.items.size.compareTo(b.items.size)
            }
            else -> throw PythonRuntimeException("TypeError", "'<' not supported between instances of '${a.pyTypeName()}' and '${b.pyTypeName()}'", line)
        }
    }

    fun toDouble(v: PyValue): Double = when (v) {
        is PyInt -> v.value.toDouble()
        is PyFloat -> v.value
        is PyBool -> if (v.value) 1.0 else 0.0
        else -> 0.0
    }

    fun applyPower(left: PyValue, right: PyValue, line: Int): PyValue {
        return when {
            (left is PyInt || left is PyBool) && (right is PyInt || right is PyBool) -> {
                val l = if (left is PyInt) left.value else if ((left as PyBool).value) 1L else 0L
                val r = if (right is PyInt) right.value else if ((right as PyBool).value) 1L else 0L
                if (r >= 0) PyInt(l.toDouble().pow(r.toDouble()).toLong())
                else PyFloat(l.toDouble().pow(r.toDouble()))
            }
            (left is PyInt || left is PyFloat || left is PyBool) && (right is PyInt || right is PyFloat || right is PyBool) -> {
                PyFloat(toDouble(left).pow(toDouble(right)))
            }
            else -> throw PythonRuntimeException("TypeError", "unsupported operand type(s) for **", line)
        }
    }

    fun resolveMethod(target: PyValue, name: String, line: Int): PyBuiltin {
        return when (target) {
            is PyVirtualFile -> PyBuiltin(name) { args, kwargs, callLine -> target.invokeMethod(name, args, kwargs, callLine) }
            is PyString -> resolveStringMethod(target, name, line)
            is PyList -> resolveListMethod(target, name, line)
            is PyDict -> resolveDictMethod(target, name, line)
            is PySet -> resolveSetMethod(target, name, line)
            else -> throw PythonRuntimeException("AttributeError", "'${target.pyTypeName()}' object has no attribute '$name'", line)
        }
    }

    private fun resolveStringMethod(target: PyString, name: String, line: Int): PyBuiltin = PyBuiltin(name) { args, _, callLine ->
        val s = target.value
        when (name) {
            "upper" -> PyString(s.uppercase())
            "lower" -> PyString(s.lowercase())
            "title" -> PyString(s.split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } })
            "capitalize" -> PyString(s.lowercase().replaceFirstChar { it.uppercase() })
            "strip" -> PyString(s.trim())
            "lstrip" -> PyString(s.trimStart())
            "rstrip" -> PyString(s.trimEnd())
            "split" -> {
                val sep = (args.firstOrNull() as? PyString)?.value
                val parts = if (sep == null) s.trim().split(Regex("\\s+")).filter { it.isNotEmpty() } else s.split(sep)
                PythonLimits.checkSize(
                    parts.size.toLong(),
                    PythonLimits.MAX_COLLECTION,
                    "Split result",
                    callLine
                )
                PyList(parts.map<String, PyValue> { PyString(it) }.toMutableList())
            }
            "join" -> {
                val iter = toIterable(args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "join() takes 1 argument", callLine), callLine)
                val strings = iter.map {
                    (it as? PyString)?.value
                        ?: throw PythonRuntimeException(
                            "TypeError",
                            "sequence item must be str",
                            callLine
                        )
                }

                var total = s.length.toLong() *
                    (strings.size - 1).coerceAtLeast(0)

                for (value in strings) {
                    total += value.length
                }

                PythonLimits.checkSize(
                    total,
                    PythonLimits.MAX_STRING,
                    "Joined string",
                    callLine
                )

                PyString(strings.joinToString(s))
            }
            "replace" -> {
                val old = (args.getOrNull(0) as? PyString)?.value ?: throw PythonRuntimeException("TypeError", "replace() requires strings", callLine)
                val new = (args.getOrNull(1) as? PyString)?.value ?: throw PythonRuntimeException("TypeError", "replace() requires strings", callLine)
                var matches = 0L

                if (old.isEmpty()) {
                    matches = s.length.toLong() + 1
                } else {
                    var position = 0

                    while (true) {
                        val found = s.indexOf(old, position)
                        if (found < 0) break

                        matches++
                        position = found + old.length
                    }
                }

                val resultSize = s.length.toLong() +
                    matches * (new.length.toLong() - old.length)

                PythonLimits.checkSize(
                    resultSize,
                    PythonLimits.MAX_STRING,
                    "Replacement string",
                    callLine
                )

                PyString(s.replace(old, new))
            }
            "find" -> {
                val sub = (args.firstOrNull() as? PyString)?.value ?: throw PythonRuntimeException("TypeError", "find() requires str", callLine)
                PyInt(s.indexOf(sub).toLong())
            }
            "count" -> {
                val sub = (args.firstOrNull() as? PyString)?.value ?: throw PythonRuntimeException("TypeError", "count() requires str", callLine)
                if (sub.isEmpty()) PyInt((s.length + 1).toLong())
                else {
                    var count = 0L
                    var position = 0

                    while (true) {
                        val found = s.indexOf(sub, position)
                        if (found < 0) break

                        count++
                        position = found + sub.length
                    }

                    PyInt(count)
                }
            }
            "startswith" -> {
                val prefix = (args.firstOrNull() as? PyString)?.value ?: throw PythonRuntimeException("TypeError", "startswith() requires str", callLine)
                PyBool(s.startsWith(prefix))
            }
            "endswith" -> {
                val suffix = (args.firstOrNull() as? PyString)?.value ?: throw PythonRuntimeException("TypeError", "endswith() requires str", callLine)
                PyBool(s.endsWith(suffix))
            }
            "isdigit" -> PyBool(s.isNotEmpty() && s.all { it.isDigit() })
            "isalpha" -> PyBool(s.isNotEmpty() && s.all { it.isLetter() })
            else -> throw PythonRuntimeException("AttributeError", "'str' object has no attribute '$name'", line)
        }
    }

    private fun resolveListMethod(target: PyList, name: String, line: Int): PyBuiltin = PyBuiltin(name) { args, kwargs, callLine ->
        when (name) {
            "append" -> {
                PythonLimits.checkSize(
                    target.items.size.toLong() + 1,
                    PythonLimits.MAX_COLLECTION, "List", callLine
                )
                target.items.add(args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "append() takes 1 argument", callLine))
                PyNone
            }
            "extend" -> {
                val iter = toIterable(args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "extend() takes 1 argument", callLine), callLine)
                PythonLimits.checkSize(
                    target.items.size.toLong() + iter.size,
                    PythonLimits.MAX_COLLECTION, "List", callLine
                )
                target.items.addAll(iter)
                PyNone
            }
            "insert" -> {
                val idx = (args.getOrNull(0) as? PyInt)?.value?.toInt() ?: throw PythonRuntimeException("TypeError", "insert() requires int index", callLine)
                val item = args.getOrNull(1) ?: throw PythonRuntimeException("TypeError", "insert() requires 2 arguments", callLine)
                val clamped = idx.coerceIn(0, target.items.size)
                PythonLimits.checkSize(
                    target.items.size.toLong() + 1,
                    PythonLimits.MAX_COLLECTION, "List", callLine
                )
                target.items.add(clamped, item)
                PyNone
            }
            "pop" -> {
                if (target.items.isEmpty()) throw PythonRuntimeException("IndexError", "pop from empty list", callLine)
                val rawIdx = (args.firstOrNull() as? PyInt)?.value?.toInt() ?: (target.items.size - 1)
                val idx = if (rawIdx < 0) target.items.size + rawIdx else rawIdx
                if (idx !in target.items.indices) throw PythonRuntimeException("IndexError", "pop index out of range", callLine)
                target.items.removeAt(idx)
            }
            "remove" -> {
                val v = args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "remove() takes 1 argument", callLine)
                val idx = target.items.indexOfFirst { pyEquals(it, v) }
                if (idx < 0) throw PythonRuntimeException("ValueError", "list.remove(x): x not in list", callLine)
                target.items.removeAt(idx)
                PyNone
            }
            "clear" -> { target.items.clear(); PyNone }
            "copy" -> PyList(target.items.toMutableList())
            "reverse" -> { target.items.reverse(); PyNone }
            "sort" -> {
                val reverse = (kwargs["reverse"] as? PyBool)?.value ?: false
                val sorted = target.items.sortedWith { a, b -> compareValues(a, b, callLine) }
                target.items.clear()
                target.items.addAll(if (reverse) sorted.reversed() else sorted)
                PyNone
            }
            "index" -> {
                val v = args.firstOrNull() ?: throw PythonRuntimeException("TypeError", "index() takes 1 argument", callLine)
                val idx = target.items.indexOfFirst { pyEquals(it, v) }
                if (idx < 0) throw PythonRuntimeException("ValueError", "${v.toPyRepr()} is not in list", callLine)
                PyInt(idx.toLong())
            }
            "count" -> {
                val v = args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "count() takes 1 argument", callLine)
                PyInt(target.items.count { pyEquals(it, v) }.toLong())
            }
            else -> throw PythonRuntimeException("AttributeError", "'list' object has no attribute '$name'", line)
        }
    }

    private fun resolveDictMethod(target: PyDict, name: String, line: Int): PyBuiltin = PyBuiltin(name) { args, _, callLine ->
        when (name) {
            "get" -> {
                val key = args.getOrNull(0) ?: throw PythonRuntimeException("TypeError", "get() takes at least 1 argument", callLine)
                target.entries[key] ?: args.getOrNull(1) ?: PyNone
            }
            "keys" -> PyList(target.entries.keys.toMutableList())
            "values" -> PyList(target.entries.values.toMutableList())
            "items" -> PyList(target.entries.entries.map<Map.Entry<PyValue, PyValue>, PyValue> { PyTuple(listOf(it.key, it.value)) }.toMutableList())
            "pop" -> {
                val key = args.getOrNull(0) ?: throw PythonRuntimeException("TypeError", "pop() takes at least 1 argument", callLine)
                target.entries.remove(key) ?: args.getOrNull(1) ?: throw PythonRuntimeException("KeyError", key.toPyRepr(), callLine)
            }
            "clear" -> { target.entries.clear(); PyNone }
            "update" -> {
                val other = args.singleOrNull() as? PyDict ?: throw PythonRuntimeException("TypeError", "update() expects a dict", callLine)
                val additional = other.entries.keys.count {
                    !target.entries.containsKey(it)
                }

                PythonLimits.checkSize(
                    target.entries.size.toLong() + additional,
                    PythonLimits.MAX_COLLECTION,
                    "Dictionary",
                    callLine
                )

                target.entries.putAll(other.entries)
                PyNone
            }
            else -> throw PythonRuntimeException("AttributeError", "'dict' object has no attribute '$name'", line)
        }
    }

    private fun resolveSetMethod(target: PySet, name: String, line: Int): PyBuiltin = PyBuiltin(name) { args, _, callLine ->
        when (name) {
            "add" -> {
                val item = args.singleOrNull()
                    ?: throw PythonRuntimeException(
                        "TypeError", "add() takes 1 argument", callLine
                    )

                if (item !in target.items) {
                    PythonLimits.checkSize(
                        target.items.size.toLong() + 1,
                        PythonLimits.MAX_COLLECTION,
                        "Set",
                        callLine
                    )
                }

                target.items.add(item)
                PyNone
            }
            "remove" -> {
                val v = args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "remove() takes 1 argument", callLine)
                if (!target.items.remove(v)) throw PythonRuntimeException("KeyError", v.toPyRepr(), callLine)
                PyNone
            }
            "discard" -> {
                val v = args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "discard() takes 1 argument", callLine)
                target.items.remove(v)
                PyNone
            }
            "union" -> {
                val other = toIterable(args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "union() takes 1 argument", callLine), callLine)
                val combined = LinkedHashSet<PyValue>(target.items)

                for (item in other) {
                    if (item !in combined) {
                        PythonLimits.checkSize(
                            combined.size.toLong() + 1,
                            PythonLimits.MAX_COLLECTION,
                            "Set union",
                            callLine
                        )
                        combined.add(item)
                    }
                }

                PySet(combined)
            }
            "intersection" -> {
                val other = toIterable(args.singleOrNull() ?: throw PythonRuntimeException("TypeError", "intersection() takes 1 argument", callLine), callLine)
                PySet(LinkedHashSet(target.items.filter { it in other }))
            }
            else -> throw PythonRuntimeException("AttributeError", "'set' object has no attribute '$name'", line)
        }
    }
}
