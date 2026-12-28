// REJECT: nullable receiver of type
class Node(val value: Int, val next: Node?)
sealed class S { class A(val a: Int) : S(); class B(val b: Int) : S(); class C : S() }
fun later(f: () -> Unit) = 1
fun byGuard(first: Int?, c: Boolean) { var i = first; when (i) { is Int if (if (c) { i = null; false } else false) -> {}; null -> {}
    else -> println(i + 1) } }
fun byFittingGuard(first: Int?, c: Boolean) { var i = first; when (i) { is Int if (if (c) { i = 5; false } else false) -> {}; null -> {}
    else -> println(i + 1) } }
fun byCondition(first: Int?, c: Boolean) { var i = first; when (i) { if (c) { i = null; 5 } else 6 -> {}; null -> {}
    else -> println(i + 1) } }
fun byFittingCondition(first: Int?, c: Boolean) { var i = first; when (i) { if (c) { i = 7; 5 } else 6 -> {}; null -> {}
    else -> println(i + 1) } }
fun byRun(first: Int?) { var i = first; when (i) { run { i = 7; 5 } -> {}
    null -> println(i + 1)
    else -> println(i + 1) } }
fun inItsBranch(first: Int?) { var i = first; when (i) { run { i = 7; 5 } -> println(i + 1); else -> {} } }
fun afterNull(first: Int?, c: Boolean) { var i = first; when (i) { null -> {}; if (c) { i = null; 5 } else 6 -> {}
    else -> println(i + 1) } }
fun bySecond(first: Int?, c: Boolean) { var i = first; when (i) { 1, if (c) { i = 7; 5 } else { i = 8; 6 }
    -> println(i + 1); else -> {} } }
fun type(first: Any, c: Boolean) { var x = first; when (x) { is String if (if (c) { x = 1; false } else false) -> {}
    is String -> println(x.length); else -> {} } }
fun typeInItsBranch(first: Any, c: Boolean) { var x = first; when (x) { is String if (if (c) { x = 1; false } else true)
    -> println(x.length); else -> {} } }
fun typeAfterFirst(first: Any, c: Boolean) { var x = first; when (x) { if (c) { x = 1; 5 } else 6, is String
    -> println(x.length); else -> {} } }
fun types(first: Any, c: Boolean) { var x = first; when (x) { if (c) { x = 1; 5 } else 6 -> {}
    is String, is StringBuilder -> println(x.length); else -> {} } }
fun safeCall(first: Node?, c: Boolean) { var n = first; when (n?.next) { is Node if (if (c) { n = null; false } else false) -> {}; null -> {}
    else -> println(n.value) } }
fun safeCallAfterNull(first: Node?, c: Boolean) { var n = first; when (n?.next) { null -> {}; is Node if (if (c) { n = null; false } else false) -> {}
    else -> println(n.value) } }
fun safeCallOfType(first: Node?, c: Boolean) { var n = first; when (n?.next) { is Node if (if (c) { n = null; false } else false) -> {}
    is Node -> println(n.value); else -> {} } }
fun safeCallByCondition(first: Node?, c: Boolean) { var n = first; when (n?.next) { if (c) { n = null; null } else null -> {}
    else -> println(n.value) } }
fun safeCallNamed(first: Node?, c: Boolean) { var n = first; when (val y = n?.next) { is Node if (if (c) { n = null; false } else false) -> {}; null -> {}
    else -> println(n.value) } }
fun safeCallNamedOfType(first: Node?, c: Boolean) { var n = first; when (val y = n?.next) { is Node if (if (c) { n = null; false } else false) -> {}
    is Node -> println(n.value); else -> {} } }
fun property(first: Node, c: Boolean) { var n = first; when (n.next) { is Node if (if (c) { n = Node(1, null); false } else false) -> {}; null -> {}
    else -> println(n.next.value) } }
fun propertyAfterNull(first: Node, c: Boolean) { var n = first; when (n.next) { null -> {}; is Node if (if (c) { n = Node(1, null); false } else false) -> {}
    else -> println(n.next.value) } }
fun named(first: Int?, c: Boolean) { var i = first; when (val y = i) { is Int if (if (c) { i = null; false } else false) -> {}; null -> {}
    else -> println(i + 1) } }
fun afterIt(first: Int?, c: Boolean) { var i = first; when (i) { is Int if (if (c) { i = null; false } else false) -> {}; null -> return; else -> {} }
    println(i + 1) }
fun afterItWithNullFirst(first: Int?, c: Boolean) { var i = first; when (i) { null -> return; is Int if (if (c) { i = null; false } else false) -> {}; else -> {} }
    println(i + 1) }
fun member(first: S, c: Boolean) { var s = first; when (s) { is S.A if (if (c) { s = S.C(); false } else false) -> {}
    is S.A -> println(s.a); else -> {} } }
fun byLambda(first: Any) { var x = first; when (x) { is String if later { x = 1 } > 0
    -> println(x.length)
    is String -> println(x.length); else -> {} } }
fun comparison(c: Boolean) { var s: String? = "a"; when (s != null) { if (c) { s = null; false } else false -> {}
    true -> println(s.length); else -> {} } }
fun comparisonByGuard(c: Boolean) { var s: String? = "a"; when (s != null) { false -> {}; true if (if (c) { s = null; false } else false) -> {}
    else -> println(s.length) } }
fun constant(c: Boolean) { var s: String? = "a"; when (s) { if (c) { s = null; "b" } else "c" -> {}
    "abc" -> println(s.length); else -> {} } }
fun ofTrue(first: String?, c: Boolean) { var s = first; when (true) { (s != null) if (if (c) { s = null; false } else false) -> {}
    else -> println(s.length) } }
fun ofTrueAfterNull(first: String?, c: Boolean) { var s = first; when (true) { (s == null) -> {}; (if (c) { s = null; false } else false) -> {}
    else -> println(s.length) } }
fun same(s: String) = s
fun afterNullInBranch(first: String?) { when (first) { null, same(first) ->
    println(first.length); else -> {} } }
fun secondAssignsNull(first: String?, c: Boolean) { var s = first; when (s) { null, if (c) { s = null; "x" } else "yy" -> {}
    else -> println(s.length) } }
fun main() {}
