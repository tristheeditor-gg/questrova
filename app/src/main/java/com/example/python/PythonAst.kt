package com.example.python

sealed class Stmt(val line: Int) {
    class ClassDef(val name: String, val base: String?, val body: List<Stmt>, line: Int) : Stmt(line)
    class Import(val module: String, val member: String?, val binding: String, line: Int) : Stmt(line)
    class ExprStmt(val expr: Expr, line: Int) : Stmt(line)
    class Assign(val targets: List<AssignTarget>, val value: Expr, line: Int) : Stmt(line)
    class AugAssign(val target: AssignTarget, val op: String, val value: Expr, line: Int) : Stmt(line)
    class If(
        val branches: List<Pair<Expr, List<Stmt>>>,
        val elseBody: List<Stmt>?,
        line: Int,
    ) : Stmt(line)
    class While(val condition: Expr, val body: List<Stmt>, line: Int) : Stmt(line)
    class For(val targets: List<String>, val iterable: Expr, val body: List<Stmt>, line: Int) : Stmt(line)
    class FuncDef(
        val name: String,
        val params: List<Pair<String, Expr?>>,
        val body: List<Stmt>,
        line: Int,
    ) : Stmt(line)
    class Return(val value: Expr?, line: Int) : Stmt(line)
    class Break(line: Int) : Stmt(line)
    class Continue(line: Int) : Stmt(line)
    class Pass(line: Int) : Stmt(line)
    class TryExcept(val tryBody: List<Stmt>, val exceptBody: List<Stmt>, line: Int, val exceptionType: String? = null) : Stmt(line)
}

sealed class AssignTarget {
    data class Variable(val name: String) : AssignTarget()
    data class Attribute(val target: Expr, val name: String) : AssignTarget()
    data class Index(val target: Expr, val index: Expr) : AssignTarget()
}

sealed class Expr(val line: Int) {
    class Literal(val value: PyValue, line: Int) : Expr(line)
    class FString(val raw: String, line: Int) : Expr(line)
    class Variable(val name: String, line: Int) : Expr(line)
    class ListLiteral(val elements: List<Expr>, line: Int) : Expr(line)
    class TupleLiteral(val elements: List<Expr>, line: Int) : Expr(line)
    class DictLiteral(val entries: List<Pair<Expr, Expr>>, line: Int) : Expr(line)
    class SetLiteral(val elements: List<Expr>, line: Int) : Expr(line)
    class ListComp(
        val element: Expr,
        val targets: List<String>,
        val iterable: Expr,
        val filter: Expr?,
        line: Int,
    ) : Expr(line)
    class Unary(val op: String, val operand: Expr, line: Int) : Expr(line)
    class Binary(val left: Expr, val op: String, val right: Expr, line: Int) : Expr(line)
    class Compare(val left: Expr, val pairs: List<Pair<String, Expr>>, line: Int) : Expr(line)
    class Ternary(val condition: Expr, val trueExpr: Expr, val falseExpr: Expr, line: Int) : Expr(line)
    class Call(val callee: Expr, val args: List<Expr>, val kwargs: List<Pair<String, Expr>>, line: Int) : Expr(line)
    class Index(val target: Expr, val index: Expr, line: Int) : Expr(line)
    class Slice(val target: Expr, val start: Expr?, val stop: Expr?, val step: Expr?, line: Int) : Expr(line)
    class Attribute(val target: Expr, val name: String, line: Int) : Expr(line)
}
