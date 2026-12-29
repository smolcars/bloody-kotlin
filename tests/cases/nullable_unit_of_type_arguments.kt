// The `T?` of a declaration is `Unit?` where `T` is `Unit`, the same type in each place that gives it.
// FILE: Shared.kt
class H<T>(var a: T?) {
    var list: MutableList<T?> = mutableListOf()
    var f: (T?) -> T? = { it }
    fun size(x: MutableList<T?>) = x.size
    fun run(f: (T?) -> T?) = f(a)
}
var <T> H<T>.extended: MutableList<T?>
    get() = list
    set(v) { list = v }
fun interface Take<T> { fun take(x: T?): Any? }
fun interface Same<T> { fun take(x: T?): T? }
fun <T> takeNull(t: T, f: Take<T>) = f.take(null)
// CASE: type aliases
// FILE: Main.kt
typealias L<T> = MutableList<T?>
typealias F<T> = (T?) -> T?
typealias S<T> = Same<T?>
class A<T>(val l: L<T>, val f: F<T>, val s: S<T>)
fun size(l: L<Unit>) = l.size
fun run(f: F<Unit>) = f(Unit)
fun take(s: S<Unit>) = s.take(null)

fun main() {
    val a = A<Unit>(mutableListOf(Unit, null), { it }, { it })
    println(size(a.l))
    println(size(H<Unit>(Unit).list))
    println(run(a.f))
    println(take(a.s))
    val l: L<Unit> = a.l
    val f: F<Unit> = a.f
    val s: S<Unit> = a.s
    println("$l ${f(null)} ${s.take(Unit)}")
}
// CASE: supertypes
// FILE: Main.kt
class Lists<T> : ArrayList<T?>()
class Fn<T> : (T?) -> T? { override fun invoke(p1: T?): T? = p1 }
interface W<T> { var m: MutableList<T?> }
class Held<T>(override var m: MutableList<T?>) : W<T>
class Delegated(w: W<Unit>) : W<Unit> by w

fun main() {
    val h = H<Unit>(Unit)
    h.list = Lists<Unit>()
    h.list.add(Unit)
    println(h.list)
    println(h.size(Lists<Unit>()))
    h.f = Fn<Unit>()
    println(h.f(Unit))
    println(h.run(Fn<Unit>()))
    val w = Held<Unit>(h.list)
    val d = Delegated(w)
    d.m = w.m
    h.list = d.m
    println(h.size(d.m))
}
// CASE: references and extensions
// FILE: Main.kt
fun main() {
    val h = H<Unit>(Unit)
    val size = h::size
    println(size(h.list))
    h.extended = h.list
    h.list = h.extended
    h.extended.add(null)
    println(h.list)
}
// CASE: parameters of lambdas
// FILE: Main.kt
fun main() {
    println(Take<Unit> { it }.take(null))
    println(Take<Unit> { x -> x == null }.take(null))
    println(Take<Unit> { x -> println(x); 1 }.take(null))
    println(Same<Unit> { it }.take(null))
    println(takeNull(Unit) { it })
    println(H<Unit>(null).run { it })
    println(H<Unit>(null).run { x -> println(x == null); Unit })
}
// CASE: what a value of the type can do
// FILE: Main.kt
fun name(u: Unit?) = when (u) { Unit -> "Unit"; null -> "null" }
fun sure(u: Unit?): Unit { if (u != null) return u; println("none") }
fun Unit?.orNone() = this ?: "none"
fun Unit.own() = "own"

fun main() {
    val h = H<Unit>(null)
    println(name(h.a))
    println(h.a?.toString())
    println(h.a.toString() + h.a.hashCode())
    println(h.a?.own() ?: "no own")
    println(h.a.orNone())
    println(sure(h.a))
    h.a = Unit
    println(name(h.a) + h.a!!.toString() + h.a!!.own())
    println(h.a?.let { it.own() + it.toString() })
    println(h.a == Unit)
    println(h.a is Unit)
    println(h.a as Unit)
    println(sure(h.a))
    val u = h.a
    if (u is Unit) println(u.own() + u.equals(Unit))
    println(listOf(h.a, null).filterNotNull())
    println(listOfNotNull(h.a, null).first().own())
}
// CASE: lambdas in the arguments of other calls
// FILE: Main.kt
fun <T> pair(a: T, f: (T) -> T?, g: List<(T?) -> T?>): List<T?> = g.map { it(f(a)) }
fun main() {
    println(pair(Unit, { null }, listOf({ it }, { Unit }, { x -> println(x); null })))
    println(pair(Unit, { null }, listOf({ it })))
    println(pair(Unit, { null }, listOf<(Unit?) -> Unit?>({ it })))
}
// CASE: a delegated property of a type parameter
// FILE: Main.kt
interface I<T> { val a: T?; fun b(): T? }
class Im<T>(override val a: T?) : I<T> { override fun b() = a }
class D(i: I<Unit>) : I<Unit> by i
fun main() {
    val d = D(Im(null))
    val i: I<Unit> = d
    println("${i.a} ${d.a} ${i.b()} ${d.b()}")
}
// CASE: written aliases
// FILE: Main.kt
typealias F<T> = (T?) -> T?
typealias L<T> = List<T?>
fun take(f: F<Unit>) = f(null)
fun main() {
    val a: F<Unit> = { it }
    val b: L<Unit> = listOf(null, Unit)
    println("${a(null)} $b ${take { null }} ${take { Unit }}")
}
// CASE: bound references
// FILE: Main.kt
class Bound<T>(var a: T?) { fun same(x: T?): T? = x; fun size(x: MutableList<T?>) = x.size }
fun main() {
    val h = Bound<Unit>(null)
    val same = h::same
    println("${same(h.a)} ${same(Unit)} ${(h::size)(mutableListOf(null, Unit))} ${(h::a)()}")
}
// CASE: null of a Java list
// FILE: J.java
import java.util.*;
public class J<T> {
    public T t; public J(T t) { this.t = t; }
    public List<T> list() { return new ArrayList<>(Arrays.asList(t, null)); }
    public interface F<A> { A f(A a); }
}
// FILE: Main.kt
fun main() {
    val j = J<Unit>(Unit)
    println(j.list()[1])
    println(j.list().get(1))
    println(j.list().map { it })
    J.F<Unit> { x -> println(x); x }.f(null)
}
// CASE: extensions on type parameters
// FILE: Main.kt
fun Unit?.either() = "either $this"
fun Unit.sure() = "sure $this"
val Unit?.property get() = "property $this"
operator fun Unit?.plus(i: Int) = "plus $i"
fun <T : Unit?> bound(t: T) = t.either() + t.property + (t + 1)
fun <T : Unit> boundSure(t: T) = t.sure() + t.either()
fun <T : U, U : Unit> further(t: T) = t.sure()
fun <T> cast(t: T) = if (t is Unit?) t.either() + t.property else "no"
fun <T> castSure(t: T) = if (t is Unit) t.sure() else "no"
fun main() {
    println(bound(null))
    println(bound(Unit))
    println(boundSure(Unit) + further(Unit))
    println(cast<Any?>(Unit) + cast(null) + cast(1))
    println(castSure<Any?>(Unit) + castSure(null) + castSure(1))
}
// CASE: values that are asserted not to be null
// FILE: Main.kt
fun Unit.own() = "own"
fun Unit?.either() = "either"
fun plain() { val h = H<Unit>(Unit); println(h.a!!.own() + h.a!!.either()) }
fun assigned() { val h = H<Unit>(null); h.a = Unit; println(h.a!!.own()) }
fun twice() { val h = H<Unit>(Unit); println(h.a!!.toString() + h.a!!.own() + h.a!!) }
fun local(u: Unit?) { println(u!!.own()); val v = u!!; println(v) }
fun result(h: H<Unit>): Unit = h.a!!
fun any(h: H<Unit>): Any = h.a!!
fun statement(h: H<Unit>) { h.a!! }
fun main() {
    for (f in listOf(::plain, ::assigned, ::twice)) f()
    local(Unit)
    println(result(H(Unit)))
    println(any(H(Unit)))
    statement(H(Unit))
    try { statement(H(null)) } catch (e: NullPointerException) { println("null") }
    try { result(H(null)) } catch (e: NullPointerException) { println("null") }
}
