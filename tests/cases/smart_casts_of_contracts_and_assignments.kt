import kotlin.contracts.*

fun later(f: () -> Any?) = 1
fun orNull(x: Any): Any? = x
// CASE: condition that holds in a lambda
// It holds where the lambda starts, before what that assigns.
@OptIn(ExperimentalContracts::class, ExperimentalExtendedContracts::class)
fun runIf(condition: Boolean, block: () -> Unit) {
    contract {
        condition holdsIn block
        callsInPlace(block, InvocationKind.AT_MOST_ONCE)
    }
    if (condition) block()
}
fun test(value: Any) {
    var x = orNull(value)
    runIf(x is String) {
        println(x.length)
        x = null
    }
    println(x)
}
fun main() {
    test("abc")
    test(1)
}
// CASE: calls that build on each other
@OptIn(ExperimentalContracts::class)
fun need(condition: Boolean) {
    contract { returns() implies condition }
    if (!condition) throw IllegalStateException()
}
interface Named { val name: String }
interface Sized { val size: Int }
class Both(override val name: String, override val size: Int) : Named, Sized
fun test(x: Any, isAsked: Boolean) {
    if (isAsked && (need(x is Named) == Unit && need(x is Sized) == Unit || x is Named && x is Sized)) println(x.name + x.size)
}
fun main() {
    test(Both("a", 1), true)
    test("b", false)
}
// CASE: result implied by a variable that a lambda assigns
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver
@OptIn(ExperimentalContracts::class, ExperimentalExtendedContracts::class)
fun textOf(x: Int?): String? {
    contract { (x != null) implies returnsNotNull() }
    return x?.toString()
}
fun test(first: Int) {
    var x = first
    later { x = 4 }
    println(textOf(x).length)
}
fun main() { test(1) }
