// OPTIONS: -jvm-default=disable
// A class has a method for each body in an interface's `DefaultImpls`, with the class's type arguments in its types and the bounds of its type parameters.
// CASE: descriptors and signatures of inherited functions
interface Base<T> {
    fun <U : T> g(x: U, y: T) = "B"
    fun <W : U, U : T> h(x: W, vararg y: U) = "Bh"
    fun <U : List<T>> l(x: U): U = x
    val <U : T> U.p: U get() = this
    fun <U : T?> n(x: U, y: U?) = "Bn"
    fun all(vararg x: T) = "Ba"
    fun plain(x: T): T = x
}
interface J : Base<Number>
interface JT<T : Int> : Base<T>
interface JI : Base<Int>
interface JL<A> : Base<List<A>>
open class S : Base<Number>
open class SI : Base<Int>
open class SL<A> : Base<List<A>>
abstract class ST<T : Int> : Base<T>
class SJ : J
class SJL : JL<String>
fun main() {
    val names = listOf("J", "JI", "JL", "JT", "J\$DefaultImpls", "JI\$DefaultImpls", "JL\$DefaultImpls", "JT\$DefaultImpls", "S", "SI", "SL", "ST", "SJ", "SJL")
    for (c in names.map { Class.forName(it) }) {
        println(c.name)
        for (m in c.declaredMethods.map { Integer.toHexString(it.modifiers) + " " + it.returnType.name + " " + it.toGenericString().substringAfter(' ') }.sorted()) println("   $m")
    }
    with(SI()) { println(listOf(g(1, 2), h(1, 2, 3), l(listOf(4)), 5.p, n(6, null), all(9))) }
    with(SJ()) { println(listOf(g(1, 2), h(1, 2, 3), l(listOf(4)), 5.p, n(6, null), all(9))) }
}
// CASE: calls
interface Base<T> {
    fun <U : List<T>> list(x: U): U = x
    fun <U : T> same(x: U): U = x
    fun <U : T, W : Map<U, T>> map(x: U, y: W): W = y
    fun <U : Comparable<T>> less(x: U, y: T) = x < y
    fun <W : U, U : T> chain(x: W): U = x
    fun <U> both(x: U): T? where U : CharSequence, U : Comparable<T>
    val <U : List<T>> U.head: T get() = this[0]
    var <U : T> U.held: List<U> get() = listOf(this); set(v) { println("sets $v of $this") }
}
abstract class Impl<A> : Base<A> { override fun <U> both(x: U): A? where U : CharSequence, U : Comparable<A> = null }
class OfInt : Impl<Int>()
class OfAny<A> : Impl<A>()
class D(b: Base<Int>) : Impl<Int>()
class DG<A>(b: Base<A>) : Impl<A>()
class DS(b: Base<String>) : Impl<String>() { override fun <U : List<String>> list(x: U): U = x.also { println("own") } }
object O : Base<Int> by OfInt()
@JvmInline value class V(val i: Int) : Base<Int> { override fun <U> both(x: U): Int? where U : CharSequence, U : Comparable<Int> = i }
fun <U : List<Int>> through(b: Base<Int>, x: U): U = b.list(x)
fun main() {
    val (d, g, s) = Triple(D(OfInt()), DG<Int>(OfAny()), DS(OfAny()))
    println(d.list(listOf(1))); println(d.same(2)); println(d.map(3, mapOf(3 to 3))[3]); println(d.less(4, 5)); println(d.chain(6))
    println(g.list(listOf(1))); println(g.same(2)); println(g.map(3, mapOf(3 to 3))[3]); println(g.less(4, 5)); println(g.chain(6))
    println(s.list(listOf("a"))[0].length); println(s.same("b").length); println(s.map("c", mapOf("c" to "d")).size); println(s.less("e", "f")); println(s.both("g"))
    println(O.list(arrayListOf(1)).size); println(O.chain(7) + 1); println(through(d, listOf(8))); println(through(g, listOf(9)))
    with(d) { println(listOf(10).head + 1); println(11.held); 12.held = listOf(13) }
    with(g) { println(listOf(14).head + 1); println(15.held); 16.held = listOf(17) }
    with(s) { println(listOf("h").head.length); println("i".held[0].length); "j".held = listOf("k") }
    val f: (Int) -> Int = d::same
    println(f(18))
    println(V(19).same(20) + 1); println(V(19).list(listOf(21)).size); println(V(19).chain(22))
    for (m in D::class.java.declaredMethods.map { it.toGenericString() }.sorted()) println(m)
    for (m in DG::class.java.declaredMethods.map { it.toGenericString() }.sorted()) println(m)
}
