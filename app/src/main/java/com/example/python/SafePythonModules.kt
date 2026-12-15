package com.example.python

import kotlin.math.*
import kotlin.random.Random
import org.json.JSONObject

internal class PySafeModule(private val name: String, private val members: Map<String, PyValue>) : PyValue() {
    override fun pyTypeName() = "module"
    override fun isTruthy() = true
    override fun toPyString() = "<module $name>"
    fun member(key: String, line: Int): PyValue = members[key]
        ?: throw PythonRuntimeException("AttributeError", "Unsupported member $name.$key", line)
}

internal object SafePythonModules {
    val exports = mapOf(
        "math" to setOf("pi", "sqrt", "floor", "ceil"),
        "random" to setOf("randint"),
        "calendar" to setOf("isleap"),
        "json" to setOf("loads", "dumps"),
        "csv" to setOf("reader")
    )
    val constants = setOf("pi")

    private fun fail(type: String, message: String, line: Int): Nothing =
        throw PythonRuntimeException(type, message, line)

    private fun fn(name: String, count: Int, body: (List<PyValue>, Int) -> PyValue) =
        PyBuiltin(name) { args, kwargs, line ->
            if (args.size != count || kwargs.isNotEmpty()) fail("TypeError", "$name expects $count arguments", line)
            body(args, line)
        }
    private fun number(v: PyValue, line: Int): Double = when (v) {
        is PyInt -> v.value.toDouble()
        is PyFloat -> v.value
        else -> fail("TypeError", "Expected a number", line)
    }.also { if (!it.isFinite()) fail("ValueError", "Expected a finite number", line) }

    private fun integer(v: PyValue, line: Int): Long =
        (v as? PyInt)?.value ?: fail("TypeError", "Expected an integer", line)

    fun load(name: String, line: Int): PySafeModule {
        val members: Map<String, PyValue> = when (name) {
            "math" -> mapOf(
                "pi" to PyFloat(PI),
                "sqrt" to fn("sqrt", 1) { a, l ->
                    val n = number(a[0], l)
                    if (n < 0) fail("ValueError", "math domain error", l)
                    PyFloat(sqrt(n))
                },
                "floor" to fn("floor", 1) { a, l -> PyInt(floor(number(a[0], l)).toLong()) },
                "ceil" to fn("ceil", 1) { a, l -> PyInt(ceil(number(a[0], l)).toLong()) }
            )
            "random" -> mapOf("randint" to fn("randint", 2) { a, l ->
                val low = integer(a[0], l)
                val high = integer(a[1], l)
                if (low > high || low < -1000000 || high > 1000000)
                    fail("ValueError", "Use ordered bounds between -1000000 and 1000000", l)
                PyInt(Random.nextLong(low, high + 1))
            })
            "calendar" -> mapOf("isleap" to fn("isleap", 1) { a, l ->
                val y = integer(a[0], l)
                PyBool(y % 4L == 0L && (y % 100L != 0L || y % 400L == 0L))
            })
            "csv" -> mapOf("reader" to fn("reader", 1) { a, l ->
                val rows = a[0] as? PyList ?: fail("TypeError", "Expected a list of CSV lines", l)
                PythonLimits.checkSize(rows.items.size.toLong(), 100, "CSV rows", l)
                var total = 0L
                PyList(rows.items.map { row ->
                    val raw = (row as? PyString)?.value ?: fail("TypeError", "CSV rows must be text", l)
                    total += raw.length
                    PythonLimits.checkSize(total, 8192, "CSV text", l)
                    if ('"' in raw || '\n' in raw || '\r' in raw)
                        fail("ValueError", "This CSV subset supports unquoted single-line records only", l)
                    val fields = if (raw.isEmpty()) emptyList() else raw.split(",")
                    PythonLimits.checkSize(fields.size.toLong(), 100, "CSV columns", l)
                    PyList(fields.map { PyString(it) }.toMutableList())
                }.toMutableList())
            })
            "json" -> mapOf(
                "loads" to fn("loads", 1) { a, l ->
                    val raw = (a[0] as? PyString)?.value ?: fail("TypeError", "Expected JSON text", l)
                    PythonLimits.checkSize(raw.length.toLong(), 8192, "JSON text", l)
                    // Restrict this teaching subset to a flat object of scalar values.
                    var quoted = false
                    var escaped = false
                    var depth = 0
                    for (c in raw) {
                        if (escaped) { escaped = false; continue }
                        if (quoted && c == '\\') { escaped = true; continue }
                        if (c == '"') { quoted = !quoted; continue }
                        if (!quoted) {
                            if (c == '{' || c == '[') depth++
                            if (c == '}' || c == ']') depth--
                            if (depth > 1) fail("ValueError", "Only flat JSON objects are supported", l)
                        }
                    }
                    val obj = try { JSONObject(raw) } catch (_: Exception) {
                        fail("ValueError", "Invalid JSON object", l)
                    }
                    val result = PyDict()
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = obj.get(key)
                        result.entries[PyString(key)] = when (value) {
                            JSONObject.NULL -> PyNone
                            is String -> PyString(value)
                            is Boolean -> PyBool(value)
                            is Int -> PyInt(value.toLong())
                            is Long -> PyInt(value)
                            is Double -> PyFloat(value)
                            else -> fail("ValueError", "Only scalar JSON values are supported", l)
                        }
                    }
                    result
                },
                "dumps" to fn("dumps", 1) { a, l ->
                    val dict = a[0] as? PyDict ?: fail("TypeError", "Expected a dictionary", l)
                    val parts = mutableListOf<String>()
                    var length = 2L
                    for ((key, value) in dict.entries) {
                        val k = (key as? PyString)?.value ?: fail("TypeError", "Use string keys", l)
                        val v = when (value) {
                            is PyString -> JSONObject.quote(value.value)
                            is PyBool -> if (value.value) "true" else "false"
                            is PyInt -> value.value.toString()
                            is PyFloat -> if (value.value.isFinite()) value.value.toString() else fail("ValueError", "Non-finite number", l)
                            PyNone -> "null"
                            else -> fail("ValueError", "Only scalar JSON values are supported", l)
                        }
                        val part = JSONObject.quote(k) + ": " + v
                        length += part.length + 2
                        PythonLimits.checkSize(length, 8192, "JSON text", l)
                        parts.add(part)
                    }
                    PyString(parts.joinToString(", ", "{", "}"))
                }
            )
            else -> fail("ImportError", "Module '$name' is not available in PyQuest", line)
        }
        return PySafeModule(name, members)
    }
}
