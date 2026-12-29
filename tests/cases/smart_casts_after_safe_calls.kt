// After a safe call or a safe assignment a variable that its arguments assign has what its types with and without the call have in common.
class Box(var x: Int) { fun f(i: Int) = i; fun g(b: () -> Unit) { b() } }
open class A(i: Int)
class Node(val value: Int, val next: Node?)
interface B { fun b(): Boolean }
fun two(a: String, b: Int) = b >= 0
fun next(): String? = "next"
fun later(f: () -> Unit): Boolean { f(); return true }
inline fun now(f: () -> Unit): Boolean { f(); return true }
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
fun counted(first: Int?) { var i = first; if (i != null && i++ > 0) println(i + 1) }
fun countedInOr(first: Int?) { var i = first; if (i == null || i++ > 5) return; println(i + 1) }
fun countedInLoop(first: Int?) { var i = first; while (i != null && --i >= 0) println(i + 1) }
fun countedUntil(first: Int?) { var i = first; while (i == null || i++ < 5) { if (i == null) i = 3 }; println(i + 1) }
fun countedInGuard(x: Any, first: Int?) { var i = first; when (x) { is Int if i != null && i++ > 0 -> println(i + 1); else -> println(i) } }
fun countedInArgument(first: Int?) { var i = first; if (!(i != null && two("a", i++) && i < 10)) return; println(i + 1) }
fun countedOnOneWay(first: Int?, c: Boolean) { var i = first; val isSmall = i != null && (c || i++ > 0); if (isSmall) println(i + 1) }
fun assignedOnTheRight(first: String?, c: Boolean) { var s = first; if (s != null && (if (c) { s = "right"; true } else false) && c) println(s.length) }
fun assignedOnBothWays(first: String?, c: Boolean) { var s = first; if (s == null && (if (c) { s = "a"; true } else { s = "bc"; true })) println(s.length) }
fun assignedInElse(first: String?, c: Boolean) { var s = first; if (s == null) return else if (c) { s = "else" }; println(s.length) }
fun assignedInRunOfElse(first: String?) { var s = first; if (s == null) return else run { s = "in run" }; println(s.length) }
fun assignedAfterCast(first: String?, b: Boolean, c: Boolean) { var s = first; if (b && two(s!!, if (c) { s = "after"; 1 } else 2)) println(s.length) }
fun castAfterAssignment(first: String?, b: Boolean, c: Boolean) { var s = first; if (b && two(if (c) { s = "before"; "a" } else "b", s!!.length)) println(s.length) }
fun checkedAfterRun(first: String?, b: Boolean) { var s = first; if (s == null) return; if (b && (run { s = next(); true } && s != null)) println(s.length) }
fun checkedAfterRunInOr(first: String?, b: Boolean) { var s = first; if (s == null || (!run { s = next(); b } || s == null)) return; println(s.length) }
fun checkedInGuard(x: Any, first: String?) { var s = first; when (x) { is Int if run { s = next(); true } && s != null -> println(s.length); else -> println(s?.length) } }
fun propertyAfterInlineLambda(first: Node, other: Node, b: Boolean) { var n = first; if (b && (now { n = other } && n.next != null)) println(n.next.value) }
fun assignedByLambda(first: String?) { var s = first; if (s != null && later { s = "lambda" }) println(s.length) }
fun assignedByObject(first: String?) { var s = first; if (s != null && object : B { override fun b(): Boolean { s = "object"; return true } }.b()) println(s.length) }
fun lambdaInGuard(x: Any, first: String?) { var s = first; if (s == null) return; when (x) { is Int if later { s = "guard" } -> println(s.length); else -> println(s.length) }; println(s.length) }
fun main() {
    for (i in listOf(null, 0, 1, 7)) { counted(i); countedInOr(i); countedInLoop(i); countedUntil(i); countedInGuard(1, i); countedInGuard("", i); countedInArgument(i); countedOnOneWay(i, true); countedOnOneWay(i, false) }
    for (b in listOf(true, false)) {
        assignedOnTheRight("a", b); assignedOnBothWays(null, b); assignedInElse("a", b); assignedInElse(null, b); assignedAfterCast("a", true, b); castAfterAssignment("a", true, b); checkedAfterRun("a", b); checkedAfterRunInOr("a", b)
        propertyAfterInlineLambda(Node(1, null), Node(2, Node(3, null)), b)
    }
    checkedInGuard(1, null); checkedInGuard("", "a")
    assignedInRunOfElse(null); assignedInRunOfElse("a"); assignedByLambda("a"); assignedByObject("a"); lambdaInGuard(1, "a"); lambdaInGuard("", "a")
    for (p in listOf(Box(0), null)) for (b in listOf(true, false)) { jumpOfLambda("a", p); onTheRight("a", p, b, b); inElvis(1, p, null); inElvis(1, p, 2) }
    checkedAfterLambda(true, "abcd"); checkedAfterLambda(true, null)
    guardThatChecks(1, "abc"); guardThatChecks(1, null); guardThatChecks("", "abc"); guardThatCounts(1, 1); guardThatCounts(1, 0); guardThatCounts("", 5)
    guardThatKeeps(1, "a", true); guardThatKeeps(1, "a", false); guardThatKeeps("", "a", true)
    assignedBeforeCheck(Node(1, null), Node(2, Node(3, null))); skipped(Node(1, null), Node(2, Node(3, null)))
    for (p in listOf(Box(0), null)) for (c in listOf(true, false)) { call("a", p, c); assignment("a", p, c); lambda("a", p); jump("ab", p, c); jumpOfArgument("abc", p); superArgument("abcd", c) }
    notNull(null, Box(0)); notNull(null, Box(1)); receiver(Box(5)); receiver(null)
}
