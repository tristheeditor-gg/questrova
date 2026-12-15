package com.example.python

internal class PyClass(val name: String, val base: PyClass?, val members: Map<String, PyValue>) : PyValue() {
    override fun pyTypeName() = "type"
    override fun isTruthy() = true
    override fun toPyString() = "<class $name>"
    fun lookup(key: String): PyValue? {
        var current: PyClass? = this
        while (current != null) {
            current.members[key]?.let { return it }
            current = current.base
        }
        return null
    }
}

internal class PyInstance(val klass: PyClass) : PyValue() {
    val attributes = linkedMapOf<String, PyValue>()
    override fun pyTypeName() = klass.name
    override fun isTruthy() = true
    override fun toPyString() = "<${klass.name} object>"
}

internal class PyBoundMethod(val receiver: PyInstance, val function: PyFunction) : PyValue() {
    override fun pyTypeName() = "method"
    override fun isTruthy() = true
    override fun toPyString() = "<bound method ${function.name}>"
}
