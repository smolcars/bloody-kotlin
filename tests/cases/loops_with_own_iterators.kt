// CASE: of extensions that the standard library has too
open class Own {
    operator fun String.iterator() = listOf(1).iterator()
    operator fun Iterator<Int>.iterator() = listOf(2).iterator()
    fun f() { for (e in "a") println(e); for (e in listOf(9).iterator()) println(e) }
}
class Sub : Own() { fun g() { for (e in "a") println(e) } }
class Holder { companion object { operator fun String.iterator() = listOf(4).iterator() }; fun f() { for (e in "a") println(e) } }
object All {
    operator fun Map<Int, Int>.iterator() = listOf("map").iterator()
    operator fun CharSequence.iterator() = listOf("text").iterator()
    fun f() { for (e in mapOf(1 to 1)) println(e); for (e in "x") println(e); for (e in StringBuilder("y")) println(e) }
}
object NoOperator { fun String.iterator() = listOf("no").iterator(); fun f() { for (e in "z") println(e) } }
object OtherReceiver { operator fun Int.iterator() = listOf("int").iterator(); fun f() { for (e in "z") println(e); for (e in 1) println(e) } }
fun plain() {
    for (e in "pq") println(e)
    for ((k, v) in mapOf(1 to 2)) println("$k $v")
    for (e in listOf(5).iterator()) println(e)
}
fun main() {
    Own().f(); Sub().g(); Holder().f(); All.f(); NoOperator.f(); OtherReceiver.f(); plain()
    with(Own()) { for (e in "a") println(e) }
}
// CASE: at top level
operator fun String.iterator() = listOf("top").iterator()
operator fun <K, V> Map<K, V>.iterator() = listOf("map of $size").iterator()
fun main() {
    for (e in "abc") println(e)
    for (e in mapOf(1 to 2)) println(e)
    val text: String? = "x"
    if (text != null) for (e in text) println(e)
}
// CASE: of a receiver before one at top level
class X
class Steps { var left = 1 }
operator fun X.iterator() = listOf("top").iterator()
operator fun Steps.hasNext() = left-- > 0
operator fun Steps.next() = "top"
class Y { operator fun iterator() = Steps() }
object Scope {
    operator fun X.iterator() = listOf("scope").iterator()
    operator fun Steps.next() = "scope"
    fun f() { for (e in X()) println(e); for (e in Y()) println(e) }
}
fun main() { Scope.f(); for (e in X()) println(e); for (e in Y()) println(e) }
