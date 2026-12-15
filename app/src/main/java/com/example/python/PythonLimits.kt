package com.example.python

internal class PythonResourceLimitException(
    val errorType: String,
    val detail: String,
    val line: Int = 0,
) : RuntimeException(detail)

internal object PythonLimits {

    const val MAX_PARSER_DEPTH = 64
    const val MAX_SOURCE = 20_000
    const val MAX_OUTPUT = 32_768
    const val MAX_STRING = 65_536
    const val MAX_COLLECTION = 10_000
    const val MAX_EXECUTION_MS = 3_000L

    fun checkSize(
        size: Long,
        maximum: Int,
        resource: String,
        line: Int = 0,
    ) {
        if (size > maximum.toLong()) {
            throw PythonResourceLimitException(
                "ResourceLimitError",
                "$resource exceeds PyQuest's limit of $maximum",
                line
            )
        }
    }

    fun repetitionCount(
        unitSize: Int,
        count: Long,
        maximum: Int,
        resource: String,
        line: Int,
    ): Int {
        if (unitSize == 0 || count <= 0L) return 0

        if (count > maximum.toLong() / unitSize) {
            throw PythonResourceLimitException(
                "ResourceLimitError",
                "$resource exceeds PyQuest's limit of $maximum",
                line
            )
        }

        return count.toInt()
    }
}
