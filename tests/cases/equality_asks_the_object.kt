// An object can say that it isn't equal to itself.
// FILE: lib/Lib.kt
package l

class Never(val n: Int) {
    override fun equals(other: Any?) = false
    override fun hashCode() = n
}
data class Holds(val of: Never)
data class HoldsAny(val of: Any?, val n: Int?, val d: Double?)
@JvmInline value class Wraps(val of: Never)
@JvmInline value class WrapsAny(val of: Any?)

inline fun <T> same(a: T, b: T) = a == b
inline fun <T> anySame(items: List<T>, item: () -> T) = items.any { it == item() }
// FILE: Main.kt
import l.*

enum class E { A, B }
interface Own { val n: Never get() = Never(1) }

fun <T> generic(a: T, b: T) = a == b
fun <T : Never?> bounded(a: T, b: T) = a != b
fun nullable(a: Never?, b: Never?) = "${a == b} ${a != b} ${a == null} ${null == b}"
fun cast(a: Any?) = a is Never && a == a
fun subject(a: Any?, b: Never) = when (a) { b -> "b"; null -> "null"; 1.5 -> "double"; "x" -> "x"; 7 -> "int"; E.B -> "enum"; else -> "else" }
fun platform(a: java.util.ArrayList<Never>) = a[0] == a[0]
fun numbers(a: Double?, b: Double?, f: Float?, i: Int?, l: Long?, any: Any?) =
    listOf(a == b, a == Double.NaN, a == a, f == f, f == -0f, i == 5, i == i, l == l, l == 5L, any == a, any == any, any == 5)

fun main() {
    val n = Never(1)
    println(listOf(n == n, n != n, n === n, n.equals(n), generic(n, n), bounded(n, n), cast(n), same(n, n), platform(arrayListOf(n))))
    println(nullable(n, n) + nullable(null, null) + nullable(n, null))
    println(listOf(n, null, 1.5, "x", 7, E.B, E.A).map { subject(it, n) })
    println(listOf(Holds(n) == Holds(n), HoldsAny(n, 1, 1.0) == HoldsAny(n, 1, 1.0), HoldsAny(null, null, null) == HoldsAny(null, null, null)))
    println(listOf(HoldsAny("a", 1, Double.NaN) == HoldsAny("a", 1, Double.NaN), HoldsAny("a", 1, 0.0) == HoldsAny("a", 1, -0.0)))
    println(listOf(Wraps(n) == Wraps(n), WrapsAny(n) == WrapsAny(n), WrapsAny(null) == WrapsAny(null), generic(Wraps(n), Wraps(n)), WrapsAny(n).equals(WrapsAny(n))))
    println(numbers(Double.NaN, Double.NaN, Float.NaN, 5, 5, Double.NaN))
    println(numbers(0.0, -0.0, 0f, null, null, null))
    println(numbers(null, null, null, 200, 5, 200))
    println(listOf(anySame(listOf(n)) { n }, listOf(n).contains(n), listOf(n).any { it == n }, (n to n) == (n to n), object : Own {}.run { this.n == this.n }))
    var x: Any = n
    println(if (x == n) "same" else if (!(x == n)) "other" else "none")
    x = E.A
    println(x == E.A)
}
