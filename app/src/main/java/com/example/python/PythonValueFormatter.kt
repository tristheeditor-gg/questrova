package com.example.python

import java.util.IdentityHashMap

internal object PythonValueFormatter {

    private const val MAX_DEPTH = 32

    fun format(value: PyValue): String {
        val output = StringBuilder()
        val active = IdentityHashMap<PyValue, Boolean>()

        fun append(text: String) {
            PythonLimits.checkSize(
                output.length.toLong() + text.length,
                PythonLimits.MAX_STRING,
                "Formatted value"
            )
            output.append(text)
        }

        fun render(
            current: PyValue,
            depth: Int,
            repr: Boolean
        ) {
            if (depth > MAX_DEPTH) {
                throw PythonResourceLimitException(
                    "ResourceLimitError",
                    "Collection is nested too deeply"
                )
            }

            val recursive = current is PyList ||
                current is PyTuple ||
                current is PyDict ||
                current is PySet

            if (!recursive) {
                append(
                    if (repr) current.toPyRepr()
                    else current.toPyString()
                )
                return
            }

            if (active.containsKey(current)) {
                append(
                    when (current) {
                        is PyList -> "[...]"
                        is PyTuple -> "(...)"
                        else -> "{...}"
                    }
                )
                return
            }

            active[current] = true

            try {
                when (current) {
                    is PyList -> {
                        append("[")
                        current.items.forEachIndexed { index, item ->
                            if (index > 0) append(", ")
                            render(item, depth + 1, true)
                        }
                        append("]")
                    }

                    is PyTuple -> {
                        append("(")
                        current.items.forEachIndexed { index, item ->
                            if (index > 0) append(", ")
                            render(item, depth + 1, true)
                        }
                        if (current.items.size == 1) append(",")
                        append(")")
                    }

                    is PyDict -> {
                        append("{")
                        current.entries.entries.forEachIndexed { index, entry ->
                            if (index > 0) append(", ")
                            render(entry.key, depth + 1, true)
                            append(": ")
                            render(entry.value, depth + 1, true)
                        }
                        append("}")
                    }

                    is PySet -> {
                        if (current.items.isEmpty()) {
                            append("set()")
                        } else {
                            append("{")
                            current.items.forEachIndexed { index, item ->
                                if (index > 0) append(", ")
                                render(item, depth + 1, true)
                            }
                            append("}")
                        }
                    }

                    else -> append(current.toPyRepr())
                }
            } finally {
                active.remove(current)
            }
        }

        render(value, 0, false)

        return output.toString()
    }
}
