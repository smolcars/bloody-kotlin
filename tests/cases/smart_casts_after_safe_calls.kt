// After a safe call or a safe assignment a variable that its arguments assign has what its types with and without the call have in common.
class Box(var x: Int) { fun f(i: Int) = i; fun g(b: () -> Unit) { b() } }
open class A(i: Int)
class Node(val value: Int, val next: Node?)
fun call(first: String?, p: Box?, c: Boolean) { var s = first; if (s == null) return; p?.f(if (c) { s = "xy"; 1 } else 2); println(s.length) }
fun assignment(first: String?, p: Box?, c: Boolean) { var s = first; if (s == null) return; p?.x = if (c) { s = "xyz"; 1 } else 2; println(s.length) }
fun lambda(first: String?, p: Box?) { var s = first; if (s == null) return; p?.g { s = "wxyz" }; println(s.length) }
fun jump(first: String?, p: Box?, c: Boolean) { var s = first; if (s == null) return; p?.f(if (c) { s = null; return } else 2); println(s.length) }
fun jumpOfArgument(first: String?, p: Box?) { var s = first; if (s == null) return; p?.f(run { s = null; return }); println(s.length) }
fun notNull(first: String?, p: Box?) { var s = first; requireNotNull(p).f(if (p.x > 0) { s = "a"; 1 } else { s = "bc"; 2 }); println(s.length) }
fun receiver(first: Box?) { var p = first; p?.x = run { p = Box(1); 2 }; println(p?.x) }
fun superArgument(first: String?, c: Boolean) { var s = first; if (s == null) return; object : A(if (c) { 1 } else 2) {}; println(s.length) }
fun assignedBeforeCheck(first: Node, other: Node) { var n = first; if (run { n = other; true } && n.next != null) println(n.next.value) }
fun skipped(first: Node, other: Node) { var n = first; if (n.next != null || run { n = other; false }) println(n.value) else println(n.next?.value) }
fun jumpOfLambda(first: String?, p: Box?) { var s = first; if (s == null) return; p?.let { s = null; return }; println(s.length) }
fun onTheRight(first: String?, p: Box?, b: Boolean, c: Boolean) { var s = first; if (s == null) return; if (b && p?.f(if (c) { s = "xyz"; 1 } else 2) == 1) println("a"); println(s.length) }
fun inElvis(first: Int?, p: Box?, q: Int?) { var i = first; if (i == null) return; val t = q ?: p?.f(i++ + 1); println(i + 1); println(t) }
fun guardThatChecks(x: Any, next: String?) { var line: String? = null; when (x) { is Int if (if (next != "") { line = next; true } else true) && line != null -> println(line.length); else -> println(line?.length) } }
fun checkedAfterLambda(b: Boolean, next: String?) { var line: String? = null; if (b && run { line = next; true } && line != null) println(line.length) }
fun guardThatCounts(x: Any, first: Int?) { var i = first; if (i == null) return; when (x) { is Int if i++ > 0 -> println(i + 1); else -> println(i + 2) }; println(i) }
fun guardThatKeeps(x: Any, first: String?, c: Boolean) { var s = first; if (s == null) return; when (x) { is Int if (if (c) { s = "xy"; true } else false) -> println(s.length); else -> println(s.length) }; println(s.length) }
fun main() {
    for (p in listOf(Box(0), null)) for (b in listOf(true, false)) { jumpOfLambda("a", p); onTheRight("a", p, b, b); inElvis(1, p, null); inElvis(1, p, 2) }
    checkedAfterLambda(true, "abcd"); checkedAfterLambda(true, null)
    guardThatChecks(1, "abc"); guardThatChecks(1, null); guardThatChecks("", "abc"); guardThatCounts(1, 1); guardThatCounts(1, 0); guardThatCounts("", 5)
    guardThatKeeps(1, "a", true); guardThatKeeps(1, "a", false); guardThatKeeps("", "a", true)
    assignedBeforeCheck(Node(1, null), Node(2, Node(3, null))); skipped(Node(1, null), Node(2, Node(3, null)))
    for (p in listOf(Box(0), null)) for (c in listOf(true, false)) { call("a", p, c); assignment("a", p, c); lambda("a", p); jump("ab", p, c); jumpOfArgument("abc", p); superArgument("abcd", c) }
    notNull(null, Box(0)); notNull(null, Box(1)); receiver(Box(5)); receiver(null)
}
