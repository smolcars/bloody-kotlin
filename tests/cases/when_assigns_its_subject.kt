// A condition or guard assigns the variable that the `when` is of. The later branches test the value that it had.
class Node(val value: Int, val next: Node?)
sealed class S { class A(val a: Int) : S(); class B(val b: Int) : S(); class C : S() }
enum class E { A, B, C }
fun later(f: () -> Unit) = 1
fun afterNull(first: Int?, c: Boolean) { var i = first; when (i) { null -> println("null"); if (c) { i = 7; 5 } else 6 -> println(i + 1); else -> println(i + 2) } }
fun beforeIt(first: Int?, c: Boolean) { var i = first; when (i) { null -> println("null"); 3 -> println(i + 1); if (c) { i = null; 5 } else 6 -> println(i); else -> println("else $i") } }
fun bothWays(first: Int?, c: Boolean) { var i = first; when (i) { if (c) { i = 7; 5 } else { i = 8; 6 } -> println(i + 1); else -> println(i + 2) } }
fun bothWaysOfTheSecond(first: Int?, c: Boolean) { var i = first; when (i) { 1, if (c) { i = 7; 5 } else { i = 8; 6 } -> println(i); else -> println(i + 2) } }
fun fitting(first: Any, c: Boolean) { var x = first; when (x) { is String if (if (c) { x = "fitting"; false } else true) -> println(x.length); is String -> println("later $x"); else -> println(x) } }
fun ofOtherType(first: Any, c: Boolean) { var x = first; when (x) { is Int -> println(x + 1); is String if (if (c) { x = 1; false } else true) -> println("guard $x"); is String -> println("later $x"); else -> println(x) } }
fun ofSeveralTypes(first: Any, c: Boolean) { var x = first; when (x) { is String, is StringBuilder -> println(x.length); if (c) { x = 1; 5 } else 6 -> println("equal $x"); else -> println("else $x") } }
fun ofSeveralTypesByName(first: Any) { var x = first; when (val y = x) { is String, is StringBuilder -> println(x.length + y.length); else -> println(x) } }
fun ofSafeCall(first: Node?, c: Boolean) { var n = first; when (n?.next) { null -> println("null"); is Node if n.value > 2 -> println(n.next.value); is Node if (if (c) { n = null; false } else false) -> {}; else -> println(n?.value) } }
fun named(first: Int?, c: Boolean) { var i = first; when (val y = i) { null -> println("null"); 3 -> println(i + 1); is Int if (if (c) { i = null; false } else false) -> {}; else -> println(y + 1) } }
fun afterIt(first: Int?, c: Boolean) { var i = first; when (i) { null -> return; is Int if (if (c) { i = 6; false } else false) -> {}; else -> println(i) }
    println(i + 1) }
fun covered(first: S, c: Boolean) { var s = first; println(when (s) { is S.A if (if (c) { s = S.C(); false } else false) -> 1; is S.A -> 2; is S.B -> 3; is S.C -> 4 }) }
fun coveredBefore(first: S, c: Boolean) { var s = first; if (s is S.C) return; println(when (s) { is S.A if (if (c) { s = S.C(); false } else false) -> 1; is S.A -> 2; is S.B -> 3 }) }
fun coveredEntries(first: E?, c: Boolean) { var e = first; if (e == null || e == E.A) return; println(when (e) { E.B if (if (c) { e = E.A; false } else false) -> 0; E.B -> 1; E.C -> 2 }) }
fun laterBySameType(first: Any) { var x = first; when (x) { is String if later { x = "a" } > 5 -> println(x.length); is String -> println(x.length + 1); else -> println(x) } }
fun numbers(first: Double?, c: Boolean) { var y: Any? = first; when (y) { !is Double -> println("no"); if (c) { y = 1; 1.5 } else 2.5 -> println("equal"); 0.0 -> println("zero"); else -> println("else $y") } }
fun zero(x: Int) = 0.0
fun compared(first: Any, c: Boolean) { var y = first; when (y) { zero(if (c) { y = 1.5; 1 } else { y = 2.5; 2 }) -> println("zero $y"); else -> println("else $y") } }
fun comparedAfterGuard(first: Any, c: Boolean) { var y = first; when (y) { is Double if (if (c) { y = 1; false } else false) -> {}; 0.0 -> println("zero $y"); else -> println("else $y") } }
fun comparedAsDouble(first: Any?) { var y = first; when (y) { !is Double -> println("no"); zero(run { y = 1; 2 }) -> println("zero $y"); -0.0 -> println("minus $y"); else -> println("else $y") } }
fun parameter(a: Any, c: Boolean) { var x = a; when (x) { is Int if (if (c) { x = 1; false } else false) -> {}; is String -> println(a.length); else -> println(a) } }
fun parameterNotNull(a: Int?, c: Boolean) { var x = a; when (x) { if (c) { x = 1; 5 } else 6 -> println("equal"); null -> println("null"); else -> println(a + 1) } }
fun otherVariable(first: Node, c: Boolean) { var n = first; val a = n.next; when (n.next) { is Node if (if (c) { n = Node(1, null); false } else false) -> {}; null -> println("null"); else -> println(a.value) } }
fun value(first: Int?, c: Boolean): String { var i = first; return when (i) { 6 -> "six"; if (c) { i = 7; 1 } else 2 -> "equal $i"; 5 -> "five $i"; else -> "else $i" } }
fun counted(first: Int?) { var i = first; when (true) { (i != null && i++ > 0) -> println(i + 1); else -> println(i) } }
fun countedInOr(first: Int?) { var i = first; when (true) { (i == null || i++ > 0) -> println(i); else -> println(i + 1) } }
fun countedNot(first: Int?) { var i = first; when (false) { (i == null || i++ > 0) -> println(i + 1); else -> println(i) } }
fun checkedAfterIt(c: Boolean) { var s: String? = "checked"; when (true) { (if (c) { s = null; false } else false) -> {}; (s != null) -> println(s.length); else -> println("null") } }
fun same(s: String) = s
fun secondAssigns(first: String?, c: Boolean) { var s = first; when (s) { null, if (c) { s = "abc"; "x" } else "yy" -> println("equal $s"); else -> println(s.length) } }
fun secondReads(first: String?) { when (first) { null, same(first) -> println("same $first"); else -> println(first.length) } }
fun thirdReads(first: String?) { when (first) { "a", null, same(first) -> println("same $first"); else -> println(first.length) } }
fun secondReadsType(first: Any) { when (first) { !is String, first.uppercase() -> println("upper $first"); else -> println(first.length) } }
fun secondReadsReceiver(first: Node?) { when (first?.next) { null, first.next -> println("same"); else -> println(first.value) } }
fun main() {
    for (s in listOf(null, "a", "x", "yy")) { secondAssigns(s, true); secondAssigns(s, false); secondReads(s); thirdReads(s) }
    for (x in listOf(1, "a", "A")) secondReadsType(x)
    for (n in listOf(null, Node(1, null), Node(1, Node(2, null)))) secondReadsReceiver(n)
    for (c in listOf(true, false)) {
        for (i in listOf(null, 0, 1, 2, 3, 5, 6, 7)) { afterNull(i, c); beforeIt(i, c); bothWays(i, c); bothWaysOfTheSecond(i, c); named(i, c); afterIt(i, c); println(value(i, c)) }
        for (x in listOf(1, 5, "a", "abc", StringBuilder("sb"), 1.5)) { fitting(x, c); ofOtherType(x, c); ofSeveralTypes(x, c) }
        for (n in listOf(null, Node(1, null), Node(1, Node(2, null)), Node(3, Node(4, null)))) ofSafeCall(n, c)
        for (s in listOf(S.A(1), S.B(2), S.C())) { covered(s, c); coveredBefore(s, c) }
        for (e in listOf(null, E.A, E.B, E.C)) coveredEntries(e, c)
        for (d in listOf(null, 0.0, -0.0, 1.5, 2.5, Double.NaN)) { numbers(d, c); comparedAsDouble(d) }
        for (x in listOf("a", 1, 0.0, -0.0, 1.5)) { compared(x, c); comparedAfterGuard(x, c); parameter(x, c) }
        for (i in listOf(null, 5, 6, 7)) parameterNotNull(i, c)
        for (n in listOf(Node(1, null), Node(1, Node(2, null)))) otherVariable(n, c)
        checkedAfterIt(c)
    }
    for (x in listOf(1, "abc", StringBuilder("sb"))) { ofSeveralTypesByName(x); laterBySameType(x) }
    for (i in listOf(null, -1, 0, 1)) { counted(i); countedInOr(i); countedNot(i) }
}
