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
    e.same("")
    e.same<String>("")
    d.same<Int>(1)
    with(d) { 1.held = listOf("") }
    val x: String = d.same(1)
}
// CASE: in classes with bounds of their own
interface I<T> { fun <U : T> f(x: U): U = x; fun <U : T> U.e(): U = this; val <U : T> U.p: U get() = this; fun <U : T> two(x: U, y: List<T>): U = x }
class ByDelegate<Q : Number>(b: I<Q>) : I<Q> by b { fun inside(q: Q): Q = f(q).e().p }
class Own<Q : Number> : I<Q> { override fun <U : Q> f(x: U): U { print("own "); return x }; override fun <U : Q> U.e(): U { print("own "); return this } }
class Inherits<Q : CharSequence> : I<Q>
class O : I<Int>
interface Wide<T> { fun <U : T> get(x: U): Any = "wide"; fun <U : T> U.ext(): Any = "wide" }
interface Narrow<Q : Number> : Wide<Q> { override fun <U : Q> get(x: U): String = "narrow"; override fun <U : Q> U.ext(): String = "narrow" }
class WideFirst : Wide<Int>, Narrow<Int>
class Overloads<Q : Number> : I<Q> { fun <U : Comparable<U>> f(x: U): String = "comparable" }
fun main() {
    val d = ByDelegate<Int>(O())
    println(d.f(2) + d.f<Int>(3) + d.two(1, listOf(4)) + d.inside(5))
    with(d) { println(f(1) + 4.e() + 5.e<Int>() + 6.p) }
    val o = Own<Long>()
    println(o.f(2L) + 1); println(o.f<Long>(3L) + 1)
    with(o) { println(f(4L) + 5L.e()) }
    println(Inherits<String>().f("abc").length); with(Inherits<String>()) { println("abcd".e().length) }
    println(WideFirst().get(1).length); with(WideFirst()) { println(1.ext().length) }
    println(Overloads<Int>().f("a"))
}
// CASE: that don't fit an override
// NAMES:
interface Base<T> { fun <U : T> same(x: U): U = x; fun <U : T> U.ext(): U = this }
class D(b: Base<Int>) : Base<Int> by b
class F : Base<Int> { override fun <U : Int> same(x: U): U = x }
class G<Q : Number> : Base<Q> { override fun <U : Q> same(x: U): U = x }
fun main(d: D, f: F, g: G<Int>) {
    d.same<String>("")
    f.same<String>("")
    f.same("")
    g.same<String>("")
    g.same("")
    with(d) { "".ext() }
}
// CASE: an interface before the one that overrides its functions
interface W<T> { fun get(x: T): Any = "wide"; fun same(x: T): Any = "wide"; fun Int.e(): Any = "wide"; fun T.t(): Any = "wide"; fun T.s(): Any = "wide" }
interface N : W<Int> { override fun get(x: Int): String = "narrow"; override fun same(x: Int): Any = "narrow"; override fun Int.e(): String = "narrow"; override fun Int.t(): String = "narrow"; override fun Int.s(): Any = "narrow" }
class C : W<Int>, N
fun a(c: C) = c.get(1).length
fun b(c: C) = c.same(1)
fun e(c: C) = with(c) { 1.e().length }
fun t(c: C) = with(c) { 1.t().length }
fun s(c: C) = with(c) { 1.s() }
fun main() { val c = C(); println("${a(c)} ${b(c)} ${e(c)} ${t(c)} ${s(c)}") }
// CASE: an interface before the one that overrides its functions with bounds
interface W<T> { fun <U : T> get(x: U): Any = "wide"; fun <U : T> same(x: U): Any = "wide"; fun <U : T> U.e(): Any = "wide"; fun <U : T> U.s(): Any = "wide" }
interface N<Q : Number> : W<Q> { override fun <U : Q> get(x: U): String = "narrow"; override fun <U : Q> same(x: U): Any = "narrow"; override fun <U : Q> U.e(): String = "narrow"; override fun <U : Q> U.s(): Any = "narrow" }
class C : W<Int>, N<Int>
fun a(c: C) = c.get(1).length
fun b(c: C) = c.same(1)
fun e(c: C) = with(c) { 1.e().length }
fun s(c: C) = with(c) { 1.s() }
fun main() { val c = C(); println("${a(c)} ${b(c)} ${e(c)} ${s(c)}") }
// CASE: an interface before an override whose type an extension of the same name is needed for
interface W { fun String.k(): Any = "w" }
interface N : W { override fun String.k() = m(); fun Int.k(): String = "int" }
class C : W, N
fun m() = with(C()) { 1.k() }
fun main() { with(C()) { println("".k()) } }
// CASE: an interface before an override whose type an overload is needed for
interface W<T> { fun k(x: T): Any = "w" }
interface N : W<Int> { override fun k(x: Int) = m(); fun k(x: String): String = "str" }
class C : W<Int>, N
fun m() = C().k("s")
fun main() { println(C().k(1)) }
// CASE: an interface before an override whose body calls it through the class
interface W<T> { fun k(x: T): Any = "w"; fun String.e(): Any = "we" }
interface N : W<Int> { override fun k(x: Int) = if (x > 0) b(x - 1) else "nk"; override fun String.e() = if (length > 0) d(drop(1)) else "ne" }
class C : W<Int>, N
fun b(x: Int) = C().k(x)
fun d(s: String) = with(C()) { s.e() }
fun main() { println(C().k(2)); with(C()) { println("ab".e()) } }
// CASE: an interface before an override whose type an overload declared before it is needed for
fun main() { println(C().k(1)) }
fun m() = C().k("s")
class C : W<Int>, N
interface N : W<Int> { override fun k(x: Int) = m(); fun k(x: String): String = "str" }
interface W<T> { fun k(x: T): Any = "w" }
