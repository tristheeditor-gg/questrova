package com.example.python

sealed class PyValue {
    abstract fun pyTypeName(): String
    abstract fun isTruthy(): Boolean
    abstract fun toPyString(): String
    open fun toPyRepr(): String = toPyString()
}

data class PyInt(val value: Long) : PyValue() {
    override fun pyTypeName(): String = "int"
    override fun isTruthy(): Boolean = value != 0L
    override fun toPyString(): String = value.toString()
}

data class PyFloat(val value: Double) : PyValue() {
    override fun pyTypeName(): String = "float"
    override fun isTruthy(): Boolean = value != 0.0
    override fun toPyString(): String {
        return if (value == -0.0) "-0.0" else value.toString()
    }
}

data class PyBool(val value: Boolean) : PyValue() {
    override fun pyTypeName(): String = "bool"
    override fun isTruthy(): Boolean = value
    override fun toPyString(): String = if (value) "True" else "False"
}

data class PyString(val value: String) : PyValue() {
    override fun pyTypeName(): String = "str"
    override fun isTruthy(): Boolean = value.isNotEmpty()
    override fun toPyString(): String = value
    override fun toPyRepr(): String {
        val escaped = value
            .replace("\\", "\\\\")
            .replace("'", "\\'")
            .replace("\n", "\\n")
            .replace("\t", "\\t")
        return "'$escaped'"
    }
}

data object PyNone : PyValue() {
    override fun pyTypeName(): String = "NoneType"
    override fun isTruthy(): Boolean = false
    override fun toPyString(): String = "None"
}

class PyList(val items: MutableList<PyValue> = mutableListOf()) : PyValue() {
    override fun pyTypeName(): String = "list"
    override fun isTruthy(): Boolean = items.isNotEmpty()
    override fun toPyString(): String = PythonValueFormatter.format(this)
    override fun equals(other: Any?): Boolean = other is PyList && items == other.items
    override fun hashCode(): Int = items.hashCode()
}

data class PyTuple(val items: List<PyValue>) : PyValue() {
    override fun pyTypeName(): String = "tuple"
    override fun isTruthy(): Boolean = items.isNotEmpty()
    override fun toPyString(): String = PythonValueFormatter.format(this)
}

class PyDict(val entries: LinkedHashMap<PyValue, PyValue> = linkedMapOf()) : PyValue() {
    override fun pyTypeName(): String = "dict"
    override fun isTruthy(): Boolean = entries.isNotEmpty()
    override fun toPyString(): String = PythonValueFormatter.format(this)
    override fun equals(other: Any?): Boolean = other is PyDict && entries == other.entries
    override fun hashCode(): Int = entries.hashCode()
}

class PySet(val items: LinkedHashSet<PyValue> = linkedSetOf()) : PyValue() {
    override fun pyTypeName(): String = "set"
    override fun isTruthy(): Boolean = items.isNotEmpty()
    override fun toPyString(): String = PythonValueFormatter.format(this)
    override fun equals(other: Any?): Boolean = other is PySet && items == other.items
    override fun hashCode(): Int = items.hashCode()
}

data class PyRange(
    val start: Long,
    val stop: Long,
    val step: Long
) : PyValue() {

    override fun pyTypeName(): String = "range"

    override fun isTruthy(): Boolean = when {
        step > 0 -> start < stop
        step < 0 -> start > stop
        else -> false
    }

    override fun toPyString(): String =
        if (step == 1L) "range($start, $stop)"
        else "range($start, $stop, $step)"

    fun toList(): List<Long> {
        if (step == 0L) {
            throw PythonRuntimeException(
                "ValueError",
                "range() step must not be zero",
                0
            )
        }

        val out = mutableListOf<Long>()
        var current = start

        while (
            if (step > 0) current < stop
            else current > stop
        ) {
            PythonLimits.checkSize(
                out.size.toLong() + 1,
                PythonLimits.MAX_COLLECTION,
                "Range expansion"
            )

            out.add(current)

            current = try {
                Math.addExact(current, step)
            } catch (_: ArithmeticException) {
                break
            }
        }

        return out
    }
}

class PyFunction(
    val name: String,
    val params: List<Pair<String, Expr?>>,
    val body: List<Stmt>,
    val closure: PyEnv,
) : PyValue() {
    override fun pyTypeName(): String = "function"
    override fun isTruthy(): Boolean = true
    override fun toPyString(): String = "<function $name>"
}

class PyBuiltin(
    val name: String,
    val invoke: (args: List<PyValue>, kwargs: Map<String, PyValue>, line: Int) -> PyValue,
) : PyValue() {
    override fun pyTypeName(): String = "builtin_function_or_method"
    override fun isTruthy(): Boolean = true
    override fun toPyString(): String = "<built-in function $name>"
}

class PyEnv(val parent: PyEnv? = null) {
    private val vars = linkedMapOf<String, PyValue>()

    fun get(name: String): PyValue? {
        return vars[name] ?: parent?.get(name)
    }

    fun set(name: String, value: PyValue) {
        vars[name] = value
    }

    fun allNames(): Map<String, PyValue> = vars.toMap()
}

class PythonRuntimeException(
    val errorType: String,
    val detail: String,
    val line: Int,
) : RuntimeException("$errorType (line $line): $detail")

data class PythonError(
    val type: String,
    val message: String,
    val line: Int,
) {
    fun format(): String = if (line > 0) "$type on line $line: $message" else "$type: $message"
}

data class ExecutionResult(
    val stdout: String,
    val error: PythonError? = null,
    val executionTimeMs: Long = 0L,
    val steps: Int = 0,
    val globals: Map<String, PyValue> = emptyMap(),
    val virtualFiles: Map<String, String> = emptyMap(),
) {
    val isSuccess: Boolean get() = error == null
}

fun pyEquals(a: PyValue, b: PyValue): Boolean {
    return when {
        a is PyBool && b is PyInt -> (if (a.value) 1L else 0L) == b.value
        a is PyInt && b is PyBool -> a.value == (if (b.value) 1L else 0L)
        a is PyInt && b is PyFloat -> a.value.toDouble() == b.value
        a is PyFloat && b is PyInt -> a.value == b.value.toDouble()
        a is PyBool && b is PyFloat -> (if (a.value) 1.0 else 0.0) == b.value
        a is PyFloat && b is PyBool -> a.value == (if (b.value) 1.0 else 0.0)
        else -> a == b
    }
}
