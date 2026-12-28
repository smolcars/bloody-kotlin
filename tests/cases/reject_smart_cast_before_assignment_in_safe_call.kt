// An assignment that a safe call, a safe assignment, the supertypes of an object or the conditions of a `when` make ends the smart casts of the variable and of its properties.
// REJECT: nullable receiver of type Node?
class Node(val value: Int, val next: Node?)
class Box(var x: Int, var any: Any? = null) { fun f(i: Int) {}; fun g(a: Any) {} }
class Counted(val value: Int, val next: Node?) { operator fun inc() = Counted(value + 1, null) }
open class A(i: Int)
interface I { fun i() {} }
class Of : I
fun assignmentInFinally(first: Node, other: Node, p: Box?, c: Boolean) { var n = first; if (n.next == null) return; try { println("a") } finally { p?.x = if (c) { n = other; 1 } else 2 }
    println(n.next.value) }
fun callInFinally(first: Node, other: Node, p: Box?) { var n = first; try { n.next!! } finally { p?.f(run { n = other; 1 }) }
    println(n.next.value) }
fun variableInFinally(first: String?, p: Box?, c: Boolean) { var s = first; try { s!! } finally { p?.x = if (c) { s = null; 1 } else 2 }
    println(s.length) }
fun assignment(first: Node, other: Node, p: Box?) { var n = first; if (n.next == null) return; p?.x = run { n = other; 1 }
    println(n.next.value) }
fun call(first: Node, other: Node, p: Box?, c: Boolean) { var n = first; if (n.next == null) return; p?.f(if (c) { n = other; 1 } else 2)
    println(n.next.value) }
fun variable(first: String?, p: Box?, c: Boolean) { var s = first; if (s == null) return; p?.f(if (c) { s = null; 1 } else 2)
    println(s.length) }
fun invoked(first: String?, p: Box?, f: Box.(Int) -> Unit) { var s = first; if (s == null) return; p?.(f)(run { s = null; 1 })
    println(s.length) }
fun receiver(first: String?, p: Box, c: Boolean) { var s = first; if (s == null) return; (if (c) { s = null; p } else null)?.x = 1
    println(s.length) }
fun receiverOnOnePath(first: Box?) { var p = first; p?.x = run { p = Box(1); 2 }
    println(p.x) }
fun superArgument(first: Node, other: Node, c: Boolean) { var n = first; if (n.next == null) return; object : A(if (c) { n = other; 1 } else 2) {}
    println(n.next.value) }
fun superArgumentInRun(first: Node, other: Node) { var n = first; if (n.next == null) return; object : A(run { n = other; 1 }) {}
    println(n.next.value) }
fun initializer(first: Node, other: Node) { var n = first; if (n.next == null) return; object { init { run { n = other } } }
    println(n.next.value) }
fun property(first: Node, other: Node) { var n = first; if (n.next == null) return; object { val p = run { n = other; 1 } }
    println(n.next.value) }
fun delegate(first: Node, other: Node, c: Boolean) { var n = first; if (n.next == null) return; object : I by (if (c) { n = other; Of() } else Of()) {}
    println(n.next.value) }
fun guard(first: Node, other: Node, x: Any) { var n = first; if (n.next == null) return; when (x) { is Int if run { n = other; true } ->
    println(n.next.value)
    else -> {} } }
fun afterGuard(first: Node, other: Node, x: Any) { var n = first; if (n.next == null) return; when (x) { is Int if run { n = other; false } -> {}
    else -> println(n.next.value) } }
fun afterWhen(first: Node, other: Node, x: Any) { var n = first; if (n.next == null) return; when (x) { is Int if run { n = other; false } -> {}; else -> {} }
    println(n.next.value) }
fun afterCondition(first: Node, other: Node, x: Int) { var n = first; if (n.next == null) return; when (x) { run { n = other; 1 } -> {}
    else -> println(n.next.value) } }
fun deeper(first: Node, other: Node) { var n = first; if (n.next?.next != null && run { n = other; true })
    println(n.next.next.value) }
fun ownCondition(first: Node, other: Node) { var n = first; if (n.next != null && run { n = other; true })
    println(n.next.value) }
fun subject(first: Node, other: Node) { var n = first; when (n.next) { is Node if run { n = other; true } ->
    println(n.next.value)
    else -> {} } }
fun otherwise(first: Node, other: Node) { var n = first; if (n.next == null || run { n = other; false }) return
    println(n.next.value) }
fun objectAsArgument(first: String?, p: Box?) { var s = first; if (s == null) return; p?.g(object { init { s = null } })
    println(s.length) }
fun objectAsValue(first: Node, other: Node, p: Box?) { var n = first; if (n.next == null) return; p?.any = object { init { n = other } }
    println(n.next.value) }
fun objectInFinally(first: Node, other: Node, p: Box?) { var n = first; try { n.next!! } finally { p?.g(object { init { n = other } }) }
    println(n.next.value) }
fun increment(first: Counted, p: Box?) { var n = first; if (n.next == null) return; p?.g(n++)
    println(n.next.value) }
// Nor does what the right side of `&&` or `||` says after a lambda that assigns.
fun lambdaOnTheRight(b: Boolean, next: String?) { var line: String? = null; if (b && (run { line = next; true } && line != null))
    println(line.length) }
fun lambdaOnTheRightOfOr(b: Boolean, next: String?) { var line: String? = null; if (b || (run { line = next; false } || line == null)) return
    println(line.length) }
fun castAfterLambda(b: Boolean, next: String?) { var line: String? = null; if (b && (run { line = next; true } && line!!.length > 0))
    println(line.length) }
fun lambdaInGuard(x: Any, next: String?) { var line: String? = null; when (x) { is Int if run { line = next; true } && line != null ->
    println(line.length)
    else -> {} } }
fun propertyInGuard(x: Any, first: Node, other: Node) { var n = first; when (x) { is Int if run { n = other; true } && n.next != null ->
    println(n.next.value)
    else -> {} } }
fun main() {}
