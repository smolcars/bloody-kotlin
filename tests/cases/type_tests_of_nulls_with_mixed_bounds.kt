// For `x: T?` that is null, `x is T` is true if a bound of `T` is nullable, though the others rule out that a `T` is null.

// CASE: the order and the kinds of the bounds
// FILE: Main.kt
fun <T> first(x: T?): Any? where T : Any?, T : CharSequence = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" }, x is T?)
fun <T> last(x: T?): Any? where T : CharSequence, T : Any? = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" }, x is T?)
fun <T> recursive(x: T?): Any? where T : CharSequence?, T : Comparable<T> = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" }, x is T?)
fun <T> recursiveLast(x: T?): Any? where T : CharSequence, T : Comparable<T>? = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" }, x is T?)
fun <T> none(x: T?): Any? where T : CharSequence, T : Comparable<T> = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" }, x is T?)
fun <T : Any> one(x: T?): Any? = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" }, x is T?)
fun <T> all(x: T?): Any? where T : CharSequence?, T : Comparable<T>? = listOf(x is T?, x !is T?, when (x) { is T? -> "y"; else -> "n" })
fun <T> open(x: T?): Any? = listOf(x is T?, x !is T?, when (x) { is T? -> "y"; else -> "n" })
fun <T> definite(x: T & Any): Any? = listOf(x is (T & Any), x is T, x is T?)
fun <U, V : U, T : V> above(x: T?): Any? where U : CharSequence?, U : Comparable<*> = listOf(x is T, x !is T, x is T?)
fun <U, T : U> noneAbove(x: T?): Any? where U : CharSequence, U : Comparable<*> = listOf(x is T, x !is T, x is T?)
fun main() {
    for (s in listOf(null, "s")) {
        println("$s ${first<String>(s)} ${last<String>(s)} ${recursive<String>(s)} ${recursiveLast<String>(s)} ${none<String>(s)} ${one<String>(s)}")
        println("$s ${all<String>(s)} ${open<String>(s)} ${above<String, String, String>(s)} ${noneAbove<String, String>(s)}")
    }
    println(definite<String?>("s"))
}

// CASE: every form of the test, and the smart cast after it
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
fun <T> same(x: T?): T? = x
fun <T> forms(x: T?): Any? where T : CharSequence?, T : Comparable<*> {
    val r = ArrayList<Any?>()
    r += if (x is T) "y" else "n"; r += if (x !is T) "y" else "n"; r += !(x is T); r += x is T && r.size > 1; r += x !is T || r.size == 0
    var n = 0; while (x is T && n < 3) n++; r += n
    r += when { x is T -> "y"; else -> "n" }
    r += when (x) { !is T -> "y"; else -> "n" }
    r += when (val z = x) { is T -> "y$z"; else -> "n$z" }
    r += when (x) { "a", is T -> "y"; else -> "n" }
    r += when (x) { null -> "null"; is T -> "y"; else -> "n" }
    val y = x; r += y is T
    var v = x; v = same(x); r += v is T
    val l = { x is T }; r += l(); r += run { x is T }
    return r
}
fun <T> length(x: T?): Any? where T : CharSequence, T : Any? = if (x is T) x.length else "no"
fun <T> known(x: T?): Any? where T : CharSequence?, T : Comparable<*> = if (x is T) x!!.length else "no"
fun <T> returned(x: T?): T where T : CharSequence, T : Any? = when (x) { is T -> x; else -> throw IllegalStateException() }
class C<T>(val x: T?) where T : CharSequence?, T : Comparable<*> {
    val p get() = x is T
    inner class I { fun q() = x is T }
    fun T?.e() = this is T
    fun extension() = x.e()
    fun anonymous(y: T?) = object { fun z() = y is T }.z()
    fun other(o: C<T>) = o.x is T
    fun captured(o: C<out T>) = when (o.x) { is T -> "y"; else -> "n" }
}
fun main() {
    for (s in listOf(null, "s")) {
        t("$s forms") { forms<String>(s) }; t("$s length") { length<String>(s) }; t("$s known") { known<String>(s) }; t("$s returned") { returned<String>(s) }
        val c = C<String>(s); t("$s class") { listOf(c.p, c.I().q(), c.extension(), c.anonymous(s), c.other(c), c.captured(c)) }
    }
}

// CASE: the type of the value still counts
// FILE: J.java
import java.util.*; public class J<T> { public T f; public T get() { return null; } public List<T> list() { return Collections.singletonList(null); } public static <T> T id(T x) { return x; } }
// FILE: Main.kt
fun <A> definite(l: List<A & Any>): A & Any = l[0]
fun <T> definite(l: List<T>, unused: Int): Any? where T : CharSequence?, T : Comparable<*> = listOf(definite<T>(l) is T, definite<T>(l) !is T, when (definite<T>(l)) { is T -> "y"; else -> "n" })
fun <T> declared(l: List<T>): Any? where T : CharSequence?, T : Comparable<*> { val x: T? = definite<T>(l); return listOf(x is T, when (x) { is T -> "y"; else -> "n" }) }
fun <T> none(l: List<T>): Any? where T : CharSequence, T : Comparable<*> { val x: T? = l[0]; return listOf(l[0] is T, when (l[0]) { is T -> "y"; else -> "n" }, x is T) }
fun <T : Any> one(l: List<T>) = listOf(l[0] is T, when (l[0]) { is T -> "y"; else -> "n" })
fun <T> platform(j: J<T>): Any? where T : CharSequence?, T : Comparable<*> = listOf(j.f is T, j.get() is T, J.id(j.f) is T, j.list()[0] is T, when (j.f) { is T -> "y"; else -> "n" })
fun <T> platformNone(j: J<T>): Any? where T : CharSequence, T : Comparable<*> = listOf(j.f is T, j.get() is T, when (j.f) { is T -> "y"; else -> "n" })
fun main() {
    val l: List<String> = J<String>().list()
    println(listOf(definite<String>(l, 0), declared(l), none(l), one(l), platform(J<String>()), platformNone(J<String>())))
}

// CASE: other classes as bounds
// FILE: Main.kt
interface I
@JvmInline value class V(val s: String) : I
abstract class K
class L : K(), I
enum class E { A }
fun <T> number(x: T?): Any? where T : Number?, T : Comparable<T> = listOf(x is T, x !is T)
fun <T> value(x: T?): Any? where T : I, T : Any? = listOf(x is T, x !is T)
fun <T> late(x: T?): Any? where T : I, T : K? = listOf(x is T, x !is T)
fun <T> enum(x: T?): Any? where T : Enum<T>?, T : Comparable<T> = listOf(x is T, x !is T)
fun <T> mutable(x: T?): Any? where T : MutableList<Int>?, T : Any = listOf(x is T, x !is T)
fun <T> function(x: T?): Any? where T : Function0<*>?, T : Any = listOf(x is T, x !is T)
fun main() {
    println(listOf(number<Int>(null), number(5), value<V>(null), value(V("a")), late<L>(null), late(L()), enum<E>(null), enum(E.A)))
    println(listOf(mutable<ArrayList<Int>>(null), mutable(arrayListOf(1)), function<() -> Unit>(null), function({ })))
}

// CASE: copies take null by the bounds, and by the argument of a reified parameter
// FILE: lib/Lib.kt
package lib
inline fun <T> copied(x: T?): Any? where T : CharSequence?, T : Comparable<T> = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" })
inline fun <T> later(x: T?): () -> Any? where T : CharSequence?, T : Comparable<T> = { listOf(x is T, x !is T) }
inline fun <reified T> reified(x: T?): Any? where T : CharSequence?, T : Comparable<T> = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" }, x is T?)
inline fun <reified T> any(x: Any?): Any? where T : CharSequence?, T : Comparable<T> = listOf(x is T, x !is T, x is T?)
inline fun <reified T> reifiedLater(x: T?): () -> Any? where T : CharSequence?, T : Comparable<T> = { listOf(x is T, x !is T) }
inline fun <reified T> passed(x: T?): Any? where T : CharSequence?, T : Comparable<T> = listOf(reified<T>(x), copied<T>(x))
inline fun <T> tested(x: T?, test: (T?) -> Any?): Any? = test(x)
// FILE: Main.kt
import lib.*
inline fun <T> own(x: T?): Any? where T : CharSequence?, T : Comparable<T> = listOf(x is T, x !is T)
inline fun <reified T> ownReified(x: T?): Any? where T : CharSequence?, T : Comparable<T> = listOf(x is T, x !is T)
fun <T> outer(x: T?): Any? where T : CharSequence?, T : Comparable<T> = listOf(copied(x), own(x), tested(x) { it is T })
fun main() {
    for (s in listOf(null, "s")) {
        println(listOf(copied<String>(s), later<String>(s)(), own<String>(s), outer<String>(s)))
        println(listOf(reified<String>(s), any<String>(s), reifiedLater<String>(s)(), passed<String>(s), ownReified<String>(s)))
    }
}
