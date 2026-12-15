package com.example.python

/** No filesystem APIs: each execution owns a fresh workspace. */
internal class VirtualFiles {
    private val files = linkedMapOf<String, String>()
    fun snapshot(): Map<String, String> = files.toMap()

    fun open(args: List<PyValue>, kwargs: Map<String, PyValue>, line: Int): PyValue {
        if (args.size !in 1..2 || kwargs.isNotEmpty()) fail("TypeError", "open expects a filename and optional mode", line)
        val name = (args[0] as? PyString)?.value ?: fail("TypeError", "filename must be text", line)
        val mode = if (args.size == 1) "r" else (args[1] as? PyString)?.value
            ?: fail("TypeError", "mode must be text", line)
        if (!name.matches(Regex("[A-Za-z0-9][A-Za-z0-9_.-]{0,63}")) || ".." in name)
            fail("ValueError", "Use a simple virtual filename without paths", line)
        if (mode !in setOf("r", "w", "a")) fail("ValueError", "Use r, w or a mode", line)
        if (mode == "r" && name !in files) fail("FileNotFoundError", name, line)
        if (name !in files) {
            PythonLimits.checkSize(files.size.toLong() + 1, 16, "Virtual file count", line)
            files[name] = ""
        }
        if (mode == "w") files[name] = ""
        var cursor = if (mode == "a") files.getValue(name).length else 0
        var closed = false
        return PyVirtualFile(name) { method, values, keywords, callLine ->
            if (keywords.isNotEmpty()) fail("TypeError", "Keyword arguments are not supported", callLine)
            if (method == "close") {
                if (values.isNotEmpty()) fail("TypeError", "close takes no arguments", callLine)
                closed = true
                PyNone
            } else {
                if (closed) fail("ValueError", "File is closed", callLine)
                when (method) {
                    "read", "readline" -> {
                        if (mode != "r" || values.isNotEmpty()) fail("ValueError", "Open in r mode and use no arguments", callLine)
                        val content = files.getValue(name)
                        val start = cursor.coerceAtMost(content.length)
                        val end = if (method == "read") content.length else {
                            val newline = content.indexOf('\n', start)
                            if (newline < 0) content.length else newline + 1
                        }
                        cursor = end
                        PyString(content.substring(start, end))
                    }
                    "write" -> {
                        if (mode == "r") fail("ValueError", "File is not writable", callLine)
                        val value = (values.singleOrNull() as? PyString)?.value
                            ?: fail("TypeError", "write expects one string", callLine)
                        val old = files.getValue(name)
                        val at = if (mode == "a") old.length else cursor.coerceAtMost(old.length)
                        val end = at.toLong() + value.length
                        PythonLimits.checkSize(maxOf(end, old.length.toLong()), 8192, "Virtual file size", callLine)
                        files[name] = old.substring(0, at) + value + old.substring(minOf(end.toInt(), old.length))
                        cursor = end.toInt()
                        PyInt(value.length.toLong())
                    }
                    else -> fail("AttributeError", "Unsupported file method", callLine)
                }
            }
        }
    }
    private fun fail(type: String, detail: String, line: Int): Nothing =
        throw PythonRuntimeException(type, detail, line)
}

internal class PyVirtualFile(private val name: String,
    val invokeMethod: (String, List<PyValue>, Map<String, PyValue>, Int) -> PyValue
) : PyValue() {
    override fun pyTypeName() = "virtual_file"
    override fun isTruthy() = true
    override fun toPyString() = "<virtual file $name>"
}
