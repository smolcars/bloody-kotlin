// Inline functions whose parameters, or whose bodies' types, have a class with unusual characters in its name.
import l.*

fun main() {
    val a = `A)J`(3)
    println(fold(a)); println(fold(a, 5L)); println(fold(a) { x, l -> x.v * l })
    println(a.scaled()); println(a.scaled(4L) { it + 1 })
    println(kind<`A)J`>(a)); println(kind<String>(a))
    println(own(a)); println(own(a, by = 9L))
    for (m in listOf(holder("s", `A-TT`()), holder(1, `A-TT`()))) println("$m ${m.javaClass.genericInterfaces.toList()} ${m.javaClass.declaredMethods.map { it.toGenericString() }.sorted()}")
    println(shared(a) { "$it" }); println(Tools(7L).use(a)); println(Tools(7L).use(a, 1L))
}
inline fun own(a: `A)J`, by: Long = 2L, body: (`A)J`, Long) -> Long = { x, l -> x.v + l }): Long = body(a, by)
// FILE: lib/l.kt
package l

class `A)J`(val v: Int)
class `A-TT`
interface Two<A, B>
class Outer<X> { inner class `A-TT` }
inline fun fold(a: `A)J`, l: Long = 2L, body: (`A)J`, Long) -> Long = { x, y -> x.v + y }): Long = body(a, l)
inline fun `A)J`.scaled(by: Long = 3L, then: (Long) -> Long = { it }): Long = then(v * by)
inline fun <reified T> kind(a: `A)J`, l: Long = 1L): String = "${(a as Any) is T} ${T::class.java.name} $l"
inline fun <reified T> holder(t: T, a: `A-TT`): Any = object : Two<T, `A-TT`> {
    fun both(t: T, a: `A-TT`): List<T>? = null
    fun more(i: Int, a: `A-TT`, t: T, l: Long, b: `A-TT`, u: Array<T>): List<T>? = null
    fun <U : T> bound(u: U, i: Int, t: List<T>): Two<in T, out U>? = null
    fun inner(a: Outer<T>.`A-TT`, t: T): List<T>? = null
    fun <`A-TT`> named(i: Int, x: `A-TT`, t: T): Two<`A-TT`, T>? = null
    // Not a signature.
    override fun toString() = T::class.java.name + " (TT;"
}
inline fun shared(a: `A)J`, l: Long = 1L, crossinline body: (Long) -> String): String { val r = object { fun go(b: `A)J`, m: Long) = body(b.v + m) }; return r.go(a, l) }
class Tools(val n: Long) { inline fun use(a: `A)J`, l: Long = n, f: (`A)J`) -> Long = { it.v.toLong() }): Long = f(a) + l }
