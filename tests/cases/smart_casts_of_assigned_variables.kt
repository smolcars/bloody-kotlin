// What an expression says of a variable that a part of it assigns, and what the conditions of a `when` say once they have run.
import kotlin.contracts.*
class Node(val value: Int, val next: Node?)
@OptIn(ExperimentalContracts::class) fun myRequire(c: Boolean) { contract { returns() implies c }; if (!c) throw IllegalStateException() }
@OptIn(ExperimentalContracts::class) fun myRequire(c: Boolean, x: Any?) { contract { returns() implies c }; if (!c) throw IllegalStateException() }
@OptIn(ExperimentalContracts::class) fun yes(c: Boolean): Boolean { contract { returns(true) implies c }; return c }
@OptIn(ExperimentalContracts::class) fun myRequireLater(c: Boolean, message: () -> Any?) { contract { returns() implies c }; if (!c) throw IllegalStateException() }
@OptIn(ExperimentalContracts::class) fun needs(x: Any?, y: Any?): Int { contract { returns() implies (x != null) }; return x!!.hashCode() }
@OptIn(ExperimentalContracts::class) fun isThere(x: Any?, y: Any?): Boolean { contract { returns(true) implies (x != null) }; return x != null }
fun two(a: Any?, b: Any?) = 1
@OptIn(ExperimentalContracts::class) fun both(c: Boolean, d: Boolean) { contract { returns() implies (c && d) }; if (!c || !d) throw IllegalStateException() }
fun later(f: () -> Any?) = 1
fun byContract(first: Int?) { var i = first; myRequire(i != null && i++ > 0); println(i + 1) }
fun readByContract(next: () -> String?) { var line: String? = null; myRequire(next().also { line = it } != null && line != null); println(line.length) }
fun ifByContract(first: Int?) { var i = first; if (yes(i != null && i++ > 0)) println(i + 1) }
fun unlessByContract(first: Int?) { var i = first; if (!yes(i != null && i++ > 0)) return; println(i + 1) }
fun byRequire(first: Int?) { var i = first; require(i != null && i++ > 0); println(i + 1) }
fun assignedOnTheRight(first: String?, c: Boolean) { var s: String? = first; if (s != null || (if (c) { s = "abc"; true } else { s = "x"; true })) println(s.length) }
fun assignedBesideHidden(first: String?, c: Boolean) { var s: String? = first; two(if (s == null) return else 1, if (c) { s = "a"; 1 } else { var s = 1; s = 2; s }); println(s.length) }
fun assignedInAnd(first: String?, c: Boolean, b: Boolean) { var s: String? = first; if (s == null && !(if (c) { s = "abc"; true } else { s = "x"; b })) println("none") else println(s.length) }
fun assignedBeforeReturn(first: String?, c: Boolean, b: Boolean) { var s: String? = first; s != null || ((if (c) { s = "abc"; true } else { s = "x"; b }) && return); println(s.length) }
fun assignedInLoopCondition(first: String?, c: Boolean) { var s = first; while (s != null || (if (c) { s = "abc"; true } else { s = "x"; true })) { println(s.length); break } }
fun ofOldValue(first: Node) { var n = first; val a = n; n = requireNotNull(n.next); println(a.next.value + n.value) }
fun requiredOnTheRight(first: String?, b: Boolean) { if (b && requireNotNull(first).length > 0) println(first.length) }
fun requiredInOr(first: String?, b: Boolean) { if (b || requireNotNull(first).length > 1) println("or") else println(first.length) }
fun requiredVariable(first: String?, b: Boolean) { var s = first; if (b && requireNotNull(s).length > 0) println(s.length) }
fun isTrue(first: Int?) { var i = first; if ((i != null && i++ > 0) == true) println(i + 1) }
fun trueIs(first: Int?) { var i = first; if (true == (i != null && i++ > 0)) println(i + 1) }
fun isNotFalse(first: Int?) { var i = first; if ((i != null && i++ > 0) != false) println(i + 1) }
fun notIsFalse(first: Int?) { var i = first; if (!(i != null && i++ > 0) == false) println(i + 1) }
fun notByName(first: Int?) { var i = first; if ((i == null || i++ > 5).not()) println(i + 1) }
fun whenOfIt(first: Int?) { var i = first; when (i != null && i++ > 0) { true -> println(i + 1); else -> println(i) } }
fun elvis(first: String?) { var s = first; if (s?.let { true } ?: false) println(s.length) }
fun equalInSafeCall(first: String?) { var s = first; if (s?.equals("a") == true) println(s.length) }
fun castFirst(first: String?, c: Boolean) { var s = first; two(s as String, if (c) { s = "cast"; 1 } else 2); println(s.length) }
fun castAfter(first: String?, c: Boolean) { var s = first; two(if (c) { s = null; 1 } else 2, s as String); println(s.length) }
fun requiredAfter(first: String?, c: Boolean) { var s = first; two(if (c) { s = null; 1 } else 2, requireNotNull(s)); println(s.length) }
fun castAfterInCondition(first: String?, c: Boolean) { var s = first; if (two(if (c) { s = null; 1 } else 2, s as String) > 0) println(s.length) }
fun requiredAtTheEnd(first: String?, c: Boolean) { var s = first; require(two(if (c) { s = null; 1 } else 2, 1) > 0 && s != null); println(s.length) }
fun assertedAfter(first: String?, b: Boolean, c: Boolean) { var s = first; if (b && two(if (c) { s = null; 1 } else 2, s!!) > 0) println(s.length) }
fun lengthOf(first: String?) { var s = first; if ((s as String).length > 1) { s = "x" }; println(s.length) }
fun lengthOfRequired(first: String?) { var s = first; if (requireNotNull(s).length > 1) { s = "x" }; println(s.length) }
fun requiredInCondition(first: String?) { if (requireNotNull(first).length > 1) println(first.length) else println(first.length + 1) }
fun requiredInSum(first: String?, c: Boolean) { var s = first; val sum = (if (c) { s = null; 1 } else 2) + requireNotNull(s).length + s.length; println(sum + s.length) }
fun requiredInWhen(first: String?) { var s = first; when (requireNotNull(s).length) { 1 -> s = "when" }; println(s.length) }
fun required(first: String?): Int { val n = requireNotNull(first).length - first.length; return n + first.length }
fun firstCondition(x: Int, first: String?) { var s = first; when (x) { s!!.length -> println(s.length); else -> println(s.length + 1) } }
fun firstOfTwo(x: Int, first: String?) { when (x) { first!!.length, 1 -> println(first.length); else -> println(first.length + 1) } }
fun laterCondition(x: Int, first: String?) { when (x) { 1 -> println("one"); first!!.length -> println(first.length); 2 -> println(first.length + 1); else -> println(first.length + 2) } }
fun secondOfTwo(x: Int, first: String?) { when (x) { 1, first!!.length -> println("equal"); else -> println(first.length + 1) } }
fun castInSecond(x: Int, first: Any?) { when (x) { 1, (first as Int) -> println(first); else -> println(first + 1) } }
fun requiredInSecond(x: Any, first: Any?) { when (x) { 1, requireNotNull(first) -> println(first); else -> { val a: Any = first; println(a) } } }
fun rangeInSecond(x: Int, first: String?) { when (x) { 1, in 2..first!!.length -> println("in"); else -> println(first.length) } }
fun neededBefore(first: String?, c: Boolean) { var s = first; needs(s, if (c) { s = "needed"; 1 } else 2); println(s.length) }
fun isThereBefore(first: String?, c: Boolean) { var s = first; if (isThere(s, if (c) { s = "there"; 1 } else 2)) println(s.length) }
fun requiredProperty(first: Node, other: Node) { var n = first; requireNotNull(n.next) { n = other; "none" }; println(n.next.value) }
fun requiredWithLaterLambda(first: String?) { var s = first; myRequireLater(s != null) { s = "later" }; println(s.length) }
fun assignedAfterRun(first: String?, c: Boolean) { var s = first; two(run { s = null; 1 }, if (c) { s = "abc"; 1 } else { s = "x"; 2 }); println(s.length) }
fun castAfterFinishedRun(first: String?) { var s = first; two(run { s = "abcd"; 1 }.hashCode(), s as String); println(s.length) }
fun bothAfterBranch(first: String?, c: Boolean) { var s = first; both(if (c) { s = "both"; true } else true, s != null); println(s.length) }
fun jumpBeforeFitting(first: String?, c: Boolean) { var s = first; two(if (s == null) return else 2, if (c) { s = "fits"; 1 } else 2); println(s.length) }
fun jumpAfterFinishedRun(first: String?) { var s = first; two(run { s = "run"; 1 }.hashCode(), if (s == null) return else 2); println(s.length) }
fun messageKnows(first: String?) { var s = first; requireNotNull(s as Any) { s.length }; println(s.length) }
fun checkInLoopAfterLater(first: String?) { var s = first; for (i in 1..2) { later { s = "loop" }; if (s != null) println(s.length) }; if (s != null) println(s.length) }
fun checkOfValueAfterLater(first: String?) { var s = first; later { s = "later" }; s = first?.trim(); if (s != null) println(s.length) }
fun checkInLater(first: String?) { var s = first; later { s = "in"; later { if (s != null) println(s.length) } }; val t = s; if (t != null) println(t.length) }
fun checkedBeforeLater(first: String?) { var s = first; if (s != null) { later { s = "before" }; s!!; println(s.length) } }
fun checkAfterForEach(first: String?) { var s = first; listOf(1).forEach { s = "each" }; if (s != null) println(s.length) }
fun laterAfterCondition(first: String?) { var s = first; if (s == null) { later { s = "left" }; return }; println(s.length) }
fun laterInCondition(first: String?) { var s = first; if (s != null && later { s = "both" } > 0) println(s.length) }
fun runInInitializer(first: String?) { var s = first; val o = object { val n = run { s = "object"; 2 } }; if (s != null) println(s.length + o.n) }
fun assignedInLocalFunction(first: String?) { var s = first; fun change() { s = "in"; println(s.length) }; change(); println(s) }
fun filledInLocalFunction(first: String?) { var s: String? = first?.trim(); fun fill() { if (s == null) s = "filled"; println(s.length) }; fill() }
fun checkAfterChange(first: String?) { var s = first?.trim(); val o = object { fun change() { s = "changed" }; fun read() { if (s != null) println(s.length) } }; o.read(); o.change(); o.read() }
fun checkAfterInitializer(first: String?) { var s = first; if (s == null) return; class C { init { s = "class" }; val n = s.length; fun read() { println(s.length + n) } }; C().read() }
fun checkAfterSetter(first: String?) {
    var s = first?.trim()
    val o = object {
        var p = 1
            set(x) { s = "set"; field = x }
        fun read() { if (s != null) println(s.length + p) }
    }
    o.read(); o.p = 2; o.read()
}
fun checkInOmittedType(first: String?) { var s = first?.trim(); val o = object { fun change() { s = "changed"; println(read()) }; fun read() = if (s != null) s.length else 0 }; println(o.read()); o.change() }
fun checkAfterChangeInInner(first: String?) { var s = first?.trim(); class C { inner class D { fun change() { s = "inner" } }; fun read() { if (s != null) println(s.length) } }; C().read(); C().D().change(); C().read() }
fun checkAfterConstructor(first: String?) { var s = first?.trim(); class C { constructor() { s = "constructed" }; fun read() { if (s != null) println(s.length) } }; C().read() }
fun initializedInObject(first: String?) { var s = first; if (s == null) return; val o = object { init { s = "object" }; val n = s.length }; println(s.length + o.n) }
fun requiredBesideLater(first: String?) { var s = first; myRequire(s != null, later { s = "beside" }); println(s.length) }
fun assignedItself(first: String?) { var s = first; s = s; later { s = "itself" }; if (s != null) println(s.length) }
fun assignedBeforeReturn(first: String?, c: Boolean) { var s = first; if (c) { s = "left"; println(s.length); return }; if (first != null) println(first.length); if (s != null) println(s.length) }
fun assignedByClassInRun(first: String?) { var s = first; if (s == null) return; run { class C { fun change() { s = "class" } }; C().change() }; println(s.length) }
fun requiredBesideLaterInRun(first: String?) { var s = first; myRequire(s != null, run { later { s = "nested" } }); println(s.length) }
fun checkInSecondLater(first: String?) { var s = first?.trim(); later { s = "first" }; later { if (s != null) println(s.length) } }
fun checkInSecondClass(first: String?) { var s = first?.trim(); class C { fun change() { s = "other" } }; class D { fun read() { if (s != null) println(s.length) } }; D().read(); C().change(); D().read() }
fun checkBeforeLaterInLater(first: String?) { var s = first?.trim(); later { if (s != null) { later { s = "inner" }; println(s.length) } } }
fun checkAfterLaterInTry(first: String?) { var s = first; try { later { s = "try" } } catch (e: Exception) { println("caught") }; if (s != null) println(s.length) }
fun checkInInitializer(first: String?) { var s = first?.trim(); val o = object { init { if (s != null) println(s.length) } }; s = null; println(s) }
fun argumentBesideLaterInRun(first: String?) { var s = first; two(s!!, run { later { s = "nested" } }); println(s.length) }
fun checkInRunInInitializer(first: String?) { var s = first?.trim(); val o = object { init { run { if (s != null) println(s.length) } } }; s = null; println(s) }
fun assignedInBranchAfterNull(first: String?, c: Boolean) { var s = first; s = null; later { s = "later" }; if (c) s = "branch"; if (s != null) println(s.length) else println("none") }
fun assignedInRunAfterNull(first: String?) { var s = first; s = null; later { s = "later" }; run { s = "in place" }; if (s != null) println(s.length) }
fun propertyInInitializer(first: Node) { var n = first; val o = object { init { if (n.next != null) println(n.next.value) } }; n = Node(3, null); println(n.value) }
fun main() {
    propertyInInitializer(Node(1, Node(2, null))); propertyInInitializer(Node(1, null))
    for (s in listOf(null, " a")) { checkInInitializer(s); checkInRunInInitializer(s); assignedInBranchAfterNull(s, s == null); assignedInRunAfterNull(s) }
    argumentBesideLaterInRun("ab")
    for (s in listOf(null, " a")) { checkBeforeLaterInLater(s); checkAfterLaterInTry(s) }
    for (s in listOf(null, " a")) { assignedByClassInRun(s); checkInSecondLater(s); checkInSecondClass(s) }
    requiredBesideLaterInRun("a")
    for (s in listOf(null, " a")) { checkInOmittedType(s); checkAfterChangeInInner(s); checkAfterConstructor(s); initializedInObject(s); assignedItself(s); assignedBeforeReturn(s, true); assignedBeforeReturn(s, false) }
    requiredBesideLater("a")
    for (s in listOf(null, " a")) { assignedInLocalFunction(s); filledInLocalFunction(s); checkAfterChange(s); checkAfterInitializer(s); checkAfterSetter(s) }
    for (s in listOf(null, "a")) { checkInLoopAfterLater(s); checkOfValueAfterLater(s); checkInLater(s); checkedBeforeLater(s); checkAfterForEach(s); jumpBeforeFitting(s, true); jumpBeforeFitting(s, false); jumpAfterFinishedRun(s) }
    for (s in listOf(null, "ab")) { laterAfterCondition(s); laterInCondition(s); runInInitializer(s) }
    bothAfterBranch("a", true); bothAfterBranch("a", false); messageKnows("a")
    for (c in listOf(true, false)) { neededBefore("a", c); isThereBefore("ab", c); assignedAfterRun("a", c) }
    isThereBefore(null, false); requiredProperty(Node(1, Node(2, null)), Node(3, null)); requiredWithLaterLambda("a"); castAfterFinishedRun(null)
    for (i in listOf(null, -1, 0, 1, 7)) { isTrue(i); trueIs(i); isNotFalse(i); notIsFalse(i); notByName(i); whenOfIt(i) }
    for (i in listOf(1, 7)) { byContract(i); byRequire(i) }
    for (i in listOf(null, 0, 1)) { ifByContract(i); unlessByContract(i) }
    readByContract { "line" }; ofOldValue(Node(1, Node(2, null)))
    for (b in listOf(true, false)) { requiredOnTheRight("abc", b); requiredInOr("a", b); requiredVariable("abc", b) }
    for (s in listOf(null, "a", "abc")) { elvis(s); equalInSafeCall(s) }
    for (s in listOf(null, "ab")) for (c in listOf(true, false)) {
        assignedOnTheRight(s, c); assignedBesideHidden(s, c); assignedInLoopCondition(s, c)
        for (b in listOf(true, false)) { assignedInAnd(s, c, b); assignedBeforeReturn(s, c, b) }
    }
    castFirst("a", true); castFirst("a", false); castAfter("a", false); requiredAfter("a", false); castAfterInCondition("a", false); requiredAtTheEnd("a", false)
    assertedAfter("a", true, false); assertedAfter(null, false, true); lengthOf("a"); lengthOf("abc")
    for (s in listOf("a", "abc")) { lengthOfRequired(s); requiredInCondition(s); requiredInSum(s, false); requiredInWhen(s); println(required(s)) }
    for (x in 1..3) { firstCondition(x, "ab"); firstOfTwo(x, "ab"); laterCondition(x, "abc"); secondOfTwo(x, "ab"); castInSecond(x, 2); requiredInSecond(x, 2); rangeInSecond(x, "ab") }
    laterCondition(1, null); secondOfTwo(1, null); castInSecond(1, null); requiredInSecond(1, null); rangeInSecond(1, null)
}
