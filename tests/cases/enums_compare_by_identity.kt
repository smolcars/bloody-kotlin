// If one side has an enum class as its declared type, `==` compares by identity and doesn't ask the other side's `equals`. With a smart cast to one it does.
// FILE: lib/J.java
package lib;
public enum J { X, Y; public static J get() { return X; } }
// FILE: lib/Lib.kt
package lib
interface Named { val name: String }
enum class E : Named { A, B { override fun toString() = "b" }; fun own(x: Any?) = x == this }
class Holds(val e: E, val n: E?, var v: E, val any: Any?)
class Box<T>(val t: T)
inline fun sameAs(x: Any?, e: () -> E) = x == e()
// FILE: Main.kt
import lib.*
import java.util.concurrent.TimeUnit

/** Equal to everything */
class Liar(override val name: String = "liar") : Named {
    override fun equals(other: Any?) = true
    override fun hashCode() = 0
}
data class Data(val e: E, val n: E?, val j: J)
@JvmInline value class Value(val e: E)

fun plain(x: Any, e: E, n: E?) = listOf(x == e, x != e, x == n, x == E.A, e == x, n == x, x == E.B, x == J.X, x == J.get(), x == TimeUnit.DAYS)
fun members(x: Any, h: Holds, b: Box<E>, l: List<E>, m: Map<String, E>) =
    listOf(x == h.e, x == h.n, x == h.v, x == h.any, x == b.t, x == l[0], x == l.first(), x == m["a"], x == h.e.let { it }, x == (h.n ?: E.A))
fun casts(x: Any, a: Any, n: Named, e: E?, h: Holds) = listOf(
    a is E && x == a, n is E && x == n, x == a as E, x == (a as? E), e != null && x == e, h.any is E && x == h.any, h.n != null && x == h.n, x == e!!,
)
fun <T : E> generic(x: Any, t: T, u: Box<out E>, c: Comparable<E>, s: Enum<*>) = listOf(x == t, x == u.t, x == c, x == s)
fun <T> open(x: Any, t: T) = t is E && x == t
fun subject(x: Any, e: E) = when (x) { e -> 1; else -> 2 }
fun constants(x: Any) = when (x) { E.A -> 1; E.B -> 2; else -> 3 }
fun value(e: E, x: Any) = when (e) { x -> 1; else -> 2 }
fun before(a: Any, x: Any) = if (a is E) when (x) { a -> 1; else -> 2 } else 3
fun after(x: Any, a: Any) = when (x) { is String -> 0; a -> 1; else -> 2 }
fun copies(x: Any, a: Any, h: Holds): List<Boolean> {
    if (a !is E || h.any !is E) return listOf()
    val b = a; val c = b; var d = a; val e: E = a; val f = h.any; val g = h.e; val i = if (x == 1) a else E.A
    return listOf(x == b, x == c, x == d, x == e, x == f, x == g, x == i, a.let { x == it }, x == listOf(a)[0], with(a) { x == this })
}
fun Any.receiver(x: Any) = this is E && x == this
fun nullable(a: E?, b: E?) = listOf(a == b, a != b, a == null, a == E.A, E.A == b)

fun main() {
    val x = Liar()
    println(plain(x, E.A, E.B)); println(plain(E.A, E.A, null))
    println(members(x, Holds(E.A, E.B, E.A, E.B), Box(E.A), listOf(E.A), mapOf("a" to E.A)))
    println(casts(x, E.A, E.B, E.A, Holds(E.A, E.B, E.A, E.B)))
    println(generic(x, E.A, Box(E.A), E.A, E.A)); println(open(x, E.A))
    println(listOf(subject(x, E.A), subject(E.A, E.A), constants(x), constants(E.B), value(E.A, x), value(E.A, E.A), before(E.A, x), after(x, E.A)))
    println(copies(x, E.A, Holds(E.A, E.B, E.A, E.B))); println(E.A.receiver(x))
    println(listOf(nullable(null, null), nullable(E.A, null), nullable(E.A, E.A), nullable(E.B, E.A)))
    println(listOf(E.A.own(x), E.A.own(E.A), E.B.own(E.B), sameAs(x) { E.A }, sameAs(E.B) { E.B }))
    println(listOf(Data(E.A, null, J.X) == Data(E.A, null, J.X), Data(E.A, E.B, J.X) == Data(E.A, E.A, J.X), Value(E.A) == Value(E.A), Value(E.A).equals(Value(E.B))))
}
