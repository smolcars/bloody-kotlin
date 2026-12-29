// An assignment that a safe call, a safe assignment, the supertypes of an object or the conditions of a `when` make ends the smart casts of the variable and of its properties.
// REJECT: nullable receiver of type Node?
class Node(val value: Int, val next: Node?)
class Box(var x: Int, var any: Any? = null) { fun f(i: Int) {}; fun g(a: Any) {} }
interface B { fun b(): Boolean }
fun two(a: String, b: Int) = true
fun need(x: Any) {}
fun later(f: () -> Unit): Boolean { f(); return true }
inline fun now(f: () -> Unit): Boolean { f(); return true }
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
// What the right side of `&&` or `||` says of a variable is lost if a lambda in it makes that an alias of another value, even if it's checked after that.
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
fun propertyOnTheRight(first: Node, other: Node, c: Boolean) { var n = first; if (c && (run { n = other; true } && n.next != null))
    println(n.next.value) }
// `return@let` and the `return` of an anonymous function go on after the call.
fun returnFromLambda(first: String?, p: Box?) { var s = first; if (s == null) return; p?.let { s = null; if (it.x > 0) return@let; return }
    println(s.length) }
fun returnFromLambdaOfCall(first: String?, p: Box?) { var s = first; if (s == null) return; requireNotNull(p).let { s = null; if (it.x > 0) return@let; return }
    println(s.length) }
fun returnFromFunction(first: String?, p: Box?) { var s = first; if (s == null) return; p?.let(fun(b: Box) { s = null; return })
    println(s.length) }
// The conditions and the guard of a branch run before the later branches, and before the code after the `when`.
fun variableAfterGuard(x: Any, first: String?) { var s = first; if (s == null) return; when (x) { is Int if run { s = null; false } -> {}
    else -> println(s.length) } }
fun variableAfterBranchOfGuard(x: Any, first: String?, c: Boolean) { var s = first; if (s == null) return; when (x) { is Int if (if (c) { s = null; true } else false) -> {}
    else -> println(s.length) } }
fun variableAfterCondition(x: Int, first: String?) { var s = first; if (s == null) return; when (x) { run { s = null; 1 }, 2 -> {}
    else -> println(s.length) } }
fun variableAfterLaterCondition(x: Int, first: String?, c: Boolean) { var s = first; if (s == null) return; when (x) { 1 -> {}; if (c) { s = null; 1 } else 2 -> {}
    3 -> println(s.length) } }
fun variableAfterWhen(x: Any, first: String?) { var s = first; if (s == null) return; when (x) { is Int if run { s = null; false } -> return; else -> {} }
    println(s.length) }
fun otherTypeAfterGuard(x: Any, first: Any?) { var s = first; if (s !is String) return; when (x) { is Int if run { s = 1; false } -> {}
    else -> println(s.length) } }
fun nullAfterAssignment(x: Any?, c: Boolean, first: Int?) { var i = first; if (i == null) return; when (x) { if (c) { i = null; 5 } else 6 -> {}; null if c -> {}
    else -> need(x) } }
fun nullAfterOtherType(x: Any?, c: Boolean, first: Int?) { var i = first; if (i == null) return; when (x) { if (c) { i = null; 5 } else 6 -> {}; !is String if c -> {}
    else -> need(x) } }
fun stringAfterGuard(x: Any, first: String?) { var s = first; if (s == null) return; when (x) { is Int if run { s = "b"; false } -> {}
    else -> println(s.length) } }
// The branch of an `if` that goes on runs before what follows, and so does the right side of `&&` and `||`. What they assign counts, and not what was said before.
fun nullInElse(first: String?) { var s = first; if (s == null) return else { s = null }
    println(s.length) }
fun nullInPartOfElse(first: String?, c: Boolean) { var s = first; if (s == null) return else if (c) { s = null }
    println(s.length) }
fun nullBeforeElse(first: String?, c: Boolean) { var s = first; if (s != null) { if (c) s = null } else return
    println(s.length) }
fun nullOnTheRight(first: String?, c: Boolean) { var s = first; if (s != null && (if (c) { s = null; true } else false))
    println(s.length) }
fun valueOnOneWay(first: String?, c: Boolean) { var s = first; if (c && (if (c) { s = "b"; true } else false))
    println(s.length) }
fun otherTypeOnTheRight(first: Any?, c: Boolean) { var s = first; if (s is String && (if (c) { s = 1; true } else { s = 2; true }))
    println(s.length) }
fun castThenNull(first: String?, b: Boolean, c: Boolean) { var s = first; if (b && two(s!!, if (c) { s = null; 1 } else 2))
    println(s.length) }
fun castThenNullInOr(first: String?, b: Boolean, c: Boolean) { var s = first; if (!b || two(s as String, if (c) { s = null; 1 } else 2)) return
    println(s.length) }
fun nullInGuard(x: Any, first: String?, c: Boolean) { var s = first; when (x) { is Int if s != null && (if (c) { s = null; true } else false) ->
    println(s.length)
    else -> {} } }
fun castThenNullInGuard(x: Any, first: String?, c: Boolean) { var s = first; when (x) { is Int if two(s!!, if (c) { s = null; 1 } else 2) ->
    println(s.length)
    else -> {} } }
fun valueInRun(first: String?) { var s = first; if (s != null && run { s = "abc"; true })
    println(s.length) }
fun valueInInlineLambda(first: String?) { var s = first; if (s != null && now { s = "abc" })
    println(s.length) }
fun countedInRun(first: Int?) { var i = first; if (i != null && run { i++; true })
    println(i + 1) }
fun nullInLambda(first: String?) { var s = first; if (s != null && later { s = null })
    println(s.length) }
fun nullInObject(first: String?) { var s = first; if (s != null && object : B { override fun b(): Boolean { s = null; return true } }.b())
    println(s.length) }
fun propertyInLambda(first: Node, other: Node) { var n = first; if (n.next != null && later { n = other })
    println(n.next.value) }
fun main() {}
