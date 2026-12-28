// REJECT: nullable receiver of type
import kotlin.contracts.*
class Checker {
    @OptIn(ExperimentalContracts::class)
    fun needs(x: Any?): Int {
        contract { returns() implies (x != null) }
        return x!!.hashCode()
    }
}
class Node(val value: Int, val next: Node?)
@OptIn(ExperimentalContracts::class) fun myRequire(c: Boolean, x: Any?) { contract { returns() implies c }; if (!c) throw IllegalStateException() }
fun two(a: Any?, b: Any?) = 1
@OptIn(ExperimentalContracts::class) fun needsLast(x: Any?, y: Any?) { contract { returns() implies (y != null) }; y!! }
@OptIn(ExperimentalContracts::class) fun both(c: Boolean, d: Boolean) { contract { returns() implies (c && d) }; if (!c || !d) throw IllegalStateException() }
fun later(f: () -> Any?) = 1
fun nextRequired(first: Node) { var n = first; n = requireNotNull(n.next)
    println(n.next.value) }
fun nextCast(first: Node) { var n = first; n = n.next as Node
    println(n.next.value) }
fun nextAsserted(first: Node) { var n = first; n = n.next!!
    println(n.next.value) }
fun byContract(first: Int?, c: Boolean) { var i = first; myRequire(i != null, if (c) { i = null; 1 } else 2)
    println(i + 1) }
fun byContractWithFitting(first: Int?, c: Boolean) { var i = first; myRequire(i != null, if (c) { i = 5; 1 } else 2)
    println(i + 1) }
fun either(first: String?, c: Boolean) { var s = first; if (s != null || (if (c) { s = "a"; true } else { s = "b"; true }))
    println(s.length) }
fun eitherByRun(first: Any?) { var s = first; if (s is Int || run { s = 5; true })
    println(s + 1) }
fun elvis(first: String?) { var s = first; if (s?.let { s = null; true } ?: false)
    println(s.length) }
fun elvisWithArgument(first: String?, c: Boolean) { var s = first; if (s?.equals(if (c) { s = null; "a" } else "b") ?: false)
    println(s.length) }
fun elvisOfCount(first: Int?) { var i = first; if ((i != null && i++ > 0) ?: false)
    println(i + 1) }
fun equalToTrue(first: String?) { var s = first; if (s?.let { s = null; true } == true)
    println(s.length) }
fun equalElvis(first: String?, c: Boolean) { var s = first; if ((s ?: (if (c) { s = null; "a" } else "b")) == "x")
    println(s.length) }
fun castFirst(first: String?, c: Boolean) { var s = first; two(s as String, if (c) { s = null; 1 } else 2)
    println(s.length) }
fun requiredFirst(first: String?, c: Boolean) { var s = first; two(requireNotNull(s), if (c) { s = null; 1 } else 2)
    println(s.length) }
fun castInValue(first: String?, c: Boolean) { var s = first; val t = two(s as String, if (c) { s = null; 1 } else 2)
    println(s.length) }
fun castInAssignment(first: String?, c: Boolean) { var s = first; var t = 0; t = two(s as String, if (c) { s = null; 1 } else 2)
    println(s.length + t) }
fun castBeforeRun(first: String?) { var s = first; two(s as String, run { s = null; 1 })
    println(s.length) }
fun castBeforeFittingRun(first: String?) { var s = first; two(s as String, run { s = "b"; 1 })
    println(s.length) }
fun castInCondition(first: String?, c: Boolean) { var s = first; if (two(s as String, if (c) { s = null; 1 } else 2) > 0)
    println(s.length) }
fun castInReceiver(first: String?) { var s = first; (s as String).let { s = null; 1 }
    println(s.length) }
fun castBeforeBranch(first: String?) { var s = first; if ((s as String).length > 1) { s = null }
    println(s.length) }
fun orNull(s: String): String? = null
fun castOfTarget(first: String?) { var s = first; s = orNull(s as String)
    println(s.length) }
fun requiredTarget(first: String?) { var s = first; s = orNull(requireNotNull(s))
    println(s.length) }
fun requiredBeforeBranch(first: String?) { var s = first; if (requireNotNull(s).length > 1) { s = null }
    println(s.length) }
fun requiredIfPresent(first: String?, checker: Checker?) { checker?.needs(first)
    println(first.length) }
fun requiredInElvis(first: String?, n: Int?) { val m = n ?: requireNotNull(first).length
    println(first.length + m) }
fun requiredOnTheRight(first: String?, c: Boolean) { val b = c && requireNotNull(first).length > 1
    println(first.length) }
fun requiredInArgumentOfSafeCall(first: String?, checker: Checker?) { checker?.needs(requireNotNull(first))
    println(first.length) }
fun requiredAfterwards(first: String?, checker: Checker) { println(first
    .length); checker.needs(first) }
fun secondCondition(x: Int, first: String?) { when (x) { 1, first!!.length
    -> println(first.length); else -> {} } }
fun secondConditionOfVar(x: Int, first: String?) { var s = first; when (x) { 1, s!!.length
    -> println(s.length); else -> {} } }
fun castInSecond(x: Int, first: Any?) { when (x) { 1, (first as Int)
    -> println(first + 1); else -> {} } }
fun rangeInSecond(x: Int, first: String?) { when (x) { 1, in 1..first!!.length
    -> println(first.length); else -> {} } }
fun castInGuard(x: Any, first: Any?) { when (x) { is Int if x == (first as Int) -> println(first + 1)
    2 -> println(first + 1); else -> {} } }
fun afterSecond(x: Int, first: String?) { when (x) { 1, first!!.length -> {}; else -> {} }
    println(first.length) }
fun afterLater(x: Int, first: String?) { when (x) { 1 -> {}; first!!.length -> {}; else -> {} }
    println(first.length) }
fun castAfterRun(first: String?) { var s = first; two(run { s = null; 1 }, s as String)
    println(s.length) }
fun castAfterFittingRun(first: String?) { var s = first; two(run { s = "b"; 1 }, s as String)
    println(s.length) }
fun requiredAfterRun(first: String?) { var s = first; if (two(run { s = null; 1 }, requireNotNull(s)) > 0)
    println(s.length) }
fun castAfterRunInBranch(first: String?, c: Boolean) { var s = first; two(if (c) run { s = null; 1 } else 2, s as String)
    println(s.length) }
fun castAfterNestedRun(first: String?) { var s = first; two(two(run { s = null; 1 }, 1), s as String)
    println(s.length) }
fun castInSumAfterRun(first: String?) { var s = first; two(1 + run { s = null; 1 }, s as String)
    println(s.length) }
fun propertyAfterRun(first: Node) { var n = first; two(run { n = Node(1, null); 1 }, n.next!!)
    println(n.next.value) }
fun requiredWithMessage(first: String?) { var s = first; require(s != null) { s = null; "none" }
    println(s.length) }
fun requiredWithFittingMessage(first: String?, c: Boolean) { var s = first; check(s != null) { "${if (c) { s = "a"; 1 } else 2}" }
    println(s.length) }
fun requiredPropertyWithMessage(first: Node) { var n = first; require(n.next != null) { n = Node(1, null); "none" }
    println(n.next.value) }
fun requiredValueWithMessage(first: String?) { var s = first; requireNotNull(s) { s = null; "none" }
    println(s.length) }
fun lastAfterRun(first: Node?) { var n = first; needsLast(run { n = null; 1 }, n?.next)
    println(n.value) }
fun lastOfPathAfterRun(first: Node) { var n = first; needsLast(run { n = Node(1, null); 1 }, n.next?.next)
    println(n.next.value) }
fun bothAfterRun(first: String?, c: Boolean) { var s = first; both(run { s = null; c }, s != null)
    println(s.length) }
fun jumpAfterRun(first: String?) { var s = first; two(run { s = null; 1 }, if (s == null) return else 2)
    println(s.length) }
fun jumpAfterFittingRun(first: String?) { var s = first; two(run { s = "a"; 1 }, if (s == null) return else 2)
    println(s.length) }
fun jumpInNestedCall(first: String?) { var s = first; two(run { s = null; 1 }, two(if (s == null) return else 2, 1))
    println(s.length) }
fun jumpBeforeAssignment(first: String?, c: Boolean) { var s = first; two(if (s == null) return else 2, if (c) { s = null; 1 } else 2)
    println(s.length) }
fun jumpOfPathAfterRun(first: Node) { var n = first; two(run { n = Node(1, null); 1 }, if (n.next == null) return else 2)
    println(n.next.value) }
fun castWithFittingMessage(first: String?) { var s = first; requireNotNull(s as Any) { s = "a"; 2 }
    println(s.length) }
fun checkAfterLater(first: String?) { var s = first; later { s = "a" }
    if (s != null) println(s.length) }
fun assertedAfterLater(first: String?) { var s = first; two(later { s = "a" }, s!!)
    println(s.length) }
fun checkAfterLocalFunction(first: String?) { var s = first; fun change() { s = "a" }; change()
    if (s != null) println(s.length) }
fun checkAfterObject(first: Any?) { var s = first; val o = object { fun change() { s = "a" } }; o.change()
    if (s is String) println(s.length) }
fun checkAfterLaterInRun(first: String?) { var s = first; run { later { s = "a" } }
    if (s != null) println(s.length) }
fun jumpAfterLater(first: String?) { var s = first; later { s = "a" }; if (s == null) return
    println(s.length) }
fun whenAfterLater(first: Any?) { var s = first; later { s = "a" }; when (s) { is String -> println(1)
    else -> println(2) }; when (s) { is String ->
    println(s.length); else -> {} } }
@OptIn(ExperimentalContracts::class) fun needsWithLater(x: Any?, f: () -> Any?) { contract { returns() implies (x != null) }; x!! }
fun requiredWithLater(first: String?) { var s = first; needsWithLater(s) { s = "a" }
    println(s.length) }
fun filledInLocalFunction(first: String?) { var s = first; fun fill() { if (s == null) s = "x"
    println(s.length) }; fill() }
fun assignedLaterInLocalFunction(first: String?) { var s = orNull(first ?: "a"); fun change() { if (s != null)
    println(s.length); s = "x" }; change() }
fun checkBesideChange(first: String?) { var s = first; val o = object { fun change() { s = "a" }; fun read() { if (s != null)
    println(s.length) } }; o.read() }
fun checkBeforeChange(first: String?) { var s = orNull(first ?: "a"); val o = object { fun read() { if (s != null)
    println(s.length) }; fun change() { s = "a" } }; o.read() }
fun checkBeforeInitializer(first: String?) { var s = orNull(first ?: "a"); class C { init { if (s != null)
    println(s.length) }; init { s = "a" } }; C() }
fun checkBeforeSetter(first: String?) { var s = orNull(first ?: "a"); val o = object { fun read() { if (s != null)
    println(s.length) }
    var p = 1
        set(x) { s = "a" } }; o.p = 2 }
fun checkInObjectOfClass(first: String?) { var s = orNull(first ?: "a"); class C { fun read() { if (s != null)
    println(s.length) }; fun other() = object { fun change() { s = "a" } } }; C().read() }
fun loopAroundSetter(first: String?) { var s = first; if (s == null) return; for (i in 1..2) {
    println(s.length)
    val o = object {
        var p = 1
            set(x) { s = null } }; o.p = 2 } }
fun loopAroundConstructor(first: String?) { var s = first; if (s == null) return; for (i in 1..2) {
    println(s.length)
    class C { constructor() { s = null } }; C() } }
fun checkBeforeInferred(first: String?) { var s = orNull(first ?: "a"); val o = object { fun read() { if (s != null)
    println(s.length) }; val n = run { s = "a"; 2 } }; o.read() }
fun checkBeforeConstructor(first: String?) { var s = orNull(first ?: "a"); class C { fun read() { if (s != null)
    println(s.length) }; constructor(); constructor(x: Int) { s = "a" } }; C(1).read() }
fun checkInInnerClass(first: String?) { var s = orNull(first ?: "a"); class C { inner class D { fun read() { if (s != null)
    println(s.length) } }; fun change() { s = "a" } }; C().D().read() }
fun checkAfterMisfit(first: String?) { var s = orNull(first ?: "a"); val o = object { fun change() { s = null }; fun read() = if (s != null)
    s.length else 0 }; o.change(); o.read() }
fun assignedBeforeReturn(first: String?, c: Boolean) { var s = first; if (c) { s = "x"; return }; later { s = "a" }; if (s != null)
    println(s.length) }
fun requiredBesideNull(first: String?) { var s = first; myRequire(s != null, later { s = null })
    println(s.length) }
fun checkAfterLaterInTry(first: String?) { var s = first; try { later { s = "a" } } finally {}; if (s != null)
    println(s.length) }
fun returnInTry(first: String?, c: Boolean) { var s = first; try { if (c) { s = "x"; return } } finally {}; later { s = "a" }; if (s != null)
    println(s.length) }
fun requiredBesideInitializer(first: String?) { var s = first; myRequire(s != null, object { init { s = null } })
    println(s.length) }
fun checkInLaterAfterNull(first: String?) { var s = orNull(first ?: "a"); later { s = null }; later { if (s != null)
    println(s.length) } }
fun checkInLaterOfNull(first: String?) { var s = orNull(first ?: "a"); s = null; later { s = "a" }; later { if (s != null)
    println(s.length) } }
fun checkInInitializerAfterNull(first: String?) { var s = orNull(first ?: "a"); later { s = null }; val o = object { init { if (s != null)
    println(s.length) } } }
fun requiredWithLaterInMessage(first: String?) { var s = first; require(s != null) { later { s = "a" }; "none" }
    println(s.length) }
fun checkAfterNull(first: String?) { var s = first; s = null; later { s = "a" }; if (s != null)
    println(s.length) }
fun checkInRunAfterNull(first: String?) { var s = first; s = null; later { s = "a" }; run { if (s != null)
    println(s.length) } }
fun changeInInitializer(first: String?) { var s = orNull(first ?: "a"); val o = object { init { if (s != null) { later { s = "a" }
    println(s.length) } } }; s = null }
fun returnAfterNull(first: String?, c: Boolean) { var s = first; s = null; later { s = "a" }; if (c) { s = "x"; return }; if (s != null)
    println(s.length) }
fun checkInOtherBranch(first: String?, c: Boolean) { var s = first; later { s = "a" }; if (c) s = "x" else if (s != null)
    println(s.length) }
fun laterInArgumentAfterNull(first: String?) { var s = first; s = null; two(later { s = "a" }, 2); if (s != null)
    println(s.length) }
fun laterInBranch(first: String?, c: Boolean) { var s = first; if (c) later { s = "a" }; if (s != null)
    println(s.length) }
fun main() {}
