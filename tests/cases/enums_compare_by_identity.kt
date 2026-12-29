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
// `this` in an interface isn't declared as an enum. In an enum and in an entry with a body it is.
interface Around {
    fun a(x: Any?) = this is F && x == this
    fun b(x: Any?): Boolean { if (this !is F) return false; val t = this; return x == t }
    fun c(x: Any?): Boolean { if (this !is F) return false; return x == this@Around }
    fun d(x: Any?): Int { if (this !is F) return 0; return when (x) { this -> 1; else -> 2 } }
}
enum class F : Around {
    A, B {
        override fun own(x: Any?) = x == this
        override fun copy(x: Any?): Boolean { val t = this; return x == t || run { x == this@B } }
    };
    open fun own(x: Any?) = x == this
    open fun copy(x: Any?) = false
}
// The `val` of a `when` is declared as what it is given.
fun subjects(x: Any, a: Any, h: Holds, n: Named): List<Any> {
    a as E
    if (n !is E) return listOf()
    return listOf(
        when (val s = a) { E.B -> 3; else -> if (x == s) 1 else 2 }, when (val s = a) { E.B -> 3; else -> { val f = { x == s }; f() } },
        if (h.any is E) when (val s = h.any) { E.A -> x == s; else -> 3 } else 0, when (val s = n) { E.A -> x == s; E.B -> 3 },
        when (val s: E = a) { E.A -> x == s; E.B -> 3 }, when (val s = a) { else -> when (x) { s -> 1; else -> 2 } }, when (val s = a) { else -> { val t = s; x == t } },
        when (val s = h.e) { E.A -> x == s; E.B -> 3 }, when (val s = a) { x -> 1; else -> 2 },
    )
}
open class Base<T>(val t: T) { @JvmField val f = t }
class Sub(e: E?) : Base<E?>(e) {
    fun a(x: Any?) = listOf(t != null && x == t, this.t != null && x == this.t, if (t == null) 0 else when (x) { t -> 1; else -> 2 }, f != null && x == f)
    fun b(x: Any?): Boolean { if (t == null) return true; val z = t; return x == z }
}
class Checked(e: E?) : Base<E?>(e) {
    fun a(x: Any?) = t is E && x == t
    fun b(x: Any?): Boolean { t as E; return x == t }
    fun c(x: Any?) = when (t) { is E -> x == t; null -> true }
    fun d(x: Any?) = t is E? && x == t
    fun e(x: Any?) = t is E && x == this.t
    fun g(x: Any?): Boolean { if (t !is E) return true; val z = t; return x == z }
    fun all(x: Any?) = listOf(a(x), b(x), c(x), d(x), e(x), g(x))
}
class Bounded<T : E>(val t: T)
fun projected(x: Any, b: Bounded<*>, c: Box<out E>, l: List<*>): List<Any> { val d = b.t; val e = c.t; val f = l[0]; return listOf(x == b.t, x == d, x == c.t, x == e, x == f, f is E && x == f) }
fun <T> openCopy(x: Any, t: T): List<Any> { if (t !is E) return listOf(); val z = t; var y = z; return listOf(x == t, x == z, x == y) }
// A variable or property that starts with a copy has the declared type of the first value.
fun later(x: Any?, a: Any?): List<Any> {
    if (a !is E) return listOf()
    val b = a
    var d = b
    class L { val z = b; fun k() = x == z }
    return listOf(
        x == d, object { val y = b; fun k() = x == y }.k(), L().k(), when (val s = a) { else -> { var e = s; x == e } },
        when (val s = a) { else -> object { val y = s; fun k() = x == y }.k() }, run { d = E.B; x == d },
    )
}
// A copy keeps its smart cast when a loop assigns it.
fun over(x: Any?) = "any"
fun over(x: E) = "e" + x.ordinal
fun loops(x: Any?, a: Any?): List<Any> {
    if (a !is E) return listOf()
    val b = a
    var u = b; for (i in 0..1) { u = E.B }
    var v = b; while (true) { if (v == E.B) break; v = E.B }
    var w = when (val s = a) { else -> { var w = s; for (e in listOf(E.B)) w = e; over(w) } }
    return listOf(over(u), over(v), w, x == u, x == v)
}
class Other(a: Any?) : Base<Any?>(a) { fun a(x: Any?) = t is E && x == t }
fun nullable(a: E?, b: E?) = listOf(a == b, a != b, a == null, a == E.A, E.A == b)

fun main() {
    val x = Liar()
    println(plain(x, E.A, E.B)); println(plain(E.A, E.A, null))
    println(members(x, Holds(E.A, E.B, E.A, E.B), Box(E.A), listOf(E.A), mapOf("a" to E.A)))
    println(casts(x, E.A, E.B, E.A, Holds(E.A, E.B, E.A, E.B)))
    println(generic(x, E.A, Box(E.A), E.A, E.A)); println(open(x, E.A))
    println(listOf(subject(x, E.A), subject(E.A, E.A), constants(x), constants(E.B), value(E.A, x), value(E.A, E.A), before(E.A, x), after(x, E.A)))
    println(copies(x, E.A, Holds(E.A, E.B, E.A, E.B))); println(E.A.receiver(x))
    println(listOf(F.A.a(x), F.A.b(x), F.A.c(x), F.A.d(x), F.A.own(x), F.B.own(x), F.B.copy(x), F.A.copy(x)))
    println(subjects(x, E.A, Holds(E.A, E.B, E.A, E.A), E.A))
    println(Sub(E.A).a(x) + Sub(E.A).b(x) + Other(E.A).a(x))
    println(Checked(E.A).all(x)); println(later(x, E.A)); println(loops(x, E.A)); println(openCopy(x, E.A)); println(projected(x, Bounded(E.A), Box(E.A), listOf(E.A)))
    println(listOf(nullable(null, null), nullable(E.A, null), nullable(E.A, E.A), nullable(E.B, E.A)))
    println(listOf(E.A.own(x), E.A.own(E.A), E.B.own(E.B), sameAs(x) { E.A }, sameAs(E.B) { E.B }))
    println(listOf(Data(E.A, null, J.X) == Data(E.A, null, J.X), Data(E.A, E.B, J.X) == Data(E.A, E.A, J.X), Value(E.A) == Value(E.A), Value(E.A).equals(Value(E.B))))
}
