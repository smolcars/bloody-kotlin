// A class that delegates to an interface, or has its members from `DefaultImpls`, sees the class's type arguments in the bounds of their type parameters.
// CASE: that fit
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
class D(b: Base<Int>) : Base<Int> by b
class DG<A>(b: Base<A>) : Base<A> by b
class DS(b: Base<String>) : Base<String> by b { override fun <U : List<String>> list(x: U): U = x.also { println("own") } }
object O : Base<Int> by OfInt()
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
    for (m in D::class.java.declaredMethods.map { it.toGenericString() }.sorted()) println(m)
    for (m in DG::class.java.declaredMethods.map { it.toGenericString() }.sorted()) println(m)
}
// CASE: that don't fit
// NAMES:
interface Base<T> { fun <U : T> same(x: U): U = x; fun <U : List<T>> list(x: U): U = x; var <U : T> U.held: List<U> get() = listOf(this); set(v) {} }
class D(b: Base<Int>) : Base<Int> by b
open class E : Base<Int>
fun main(d: D, e: E) {
    d.same("")
    d.list(listOf(""))
    e.same("")
    e.list(listOf(""))
    d.same<String>("")
    with(d) { "".held; "".held = listOf(""); 1.held = listOf("") }
    val x: String = d.same(1)
}
