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
// CASE: asserted values as receivers and results
// FILE: Main.kt
class Held<T>(var a: T?) { fun g(): T? = a }
fun Unit.own() = "own $this"
fun Unit?.either() = "either $this"
fun Any.any() = "any $this"
class Bx<T : Unit>(val t: T) { fun r() = t.own() + t.either() + t.any(); fun T.me() = own() ; fun s() = t.me() }
fun nothing() {}
fun <T> gen(t: T) = t!!
fun <T : Unit?> bnn(t: T) = t!!.own()

fun wh(u: Unit?) = when { u!! == Unit -> "eq"; else -> "ne" }
fun ret(h: Held<Unit>): Unit { return h.a!! }
fun iff(h: Held<Unit>, c: Boolean): Any? = if (c) h.a!! else null
fun iff2(h: Held<Unit>, c: Boolean) { if (c) h.a!! else println("no") }
val Held<Unit>.sure: Unit get() = a!!
suspend fun sus(h: Held<Unit>): Unit = h.a!!
fun arg(u: Unit, a: Any) = "$u $a"
fun main() {
    val h = Held<Unit>(Unit)
    println(Bx(Unit).r() + Bx(Unit).s()); println(gen(Unit)); println(gen<Unit?>(Unit).own()); println(bnn(Unit))
    println(wh(Unit)); println(ret(h)); println(iff(h, true)); iff2(h, true); iff2(h, false); println(h.sure); println(arg(h.a!!, h.a!!)); println(h.g()!!); println(h.g()!!.own())
    nothing()!!; println(nothing()!!); val l = listOf(h.a!!, h.g()!!); println(l); val f = { h.a!! }; println(f()); val s = "${h.a!!}"; println(s)
    val x = h.a; if (x != null) println(x.own() + x!!.own()); println(h.a!!.let { it.own() }); println(h.a!!!!.either()); println((h.a!! as Any).any()); println(h.a!! == Unit)
    println(h?.a!!.own()); println(mapOf("a" to Unit)["a"]!!.own()); println(mapOf("a" to Unit)["a"]!!); var v = h.a!!; v = h.g()!!; println(v); val y: Unit? = h.a!!; println(y)
    println(try { h.a!! } finally { println("f") }); println(h.a!! ?: 1); println(runCatching { Held<Unit>(null).a!! }.isFailure)
}
// CASE: calls that assert a value
// FILE: Main.kt
fun Unit.own() = "own $this"
fun <T> id(x: T?): T? = x
fun <T> same(x: T): T = x
fun <T> tk(x: T): String = "tk $x"
fun a(c: Boolean): Any? { val r = requireNotNull(id(Unit)); println(r); return if (c) checkNotNull(id(Unit)) else null }
fun main() {
    println(a(true)); requireNotNull(id(Unit)); requireNotNull(id<Unit>(Unit)) { "m" }
    println(tk(requireNotNull(id(Unit)))); println(tk(id(Unit)!!)); println(listOf(id(Unit)!!, checkNotNull(id(Unit)) { "m" })); id(Unit)!!
    println(same<Unit?>(Unit)!!); println(requireNotNull(same<Unit?>(Unit))); val u: Unit = requireNotNull(id(Unit)); println(u); val v: Unit = id(Unit)!!; println(v)
    println(try { requireNotNull(id<Unit>(null)) } catch (e: IllegalArgumentException) { "iae" }); println(run { id(Unit)!! }); println(id(Unit)!!.let { "x" })
    for (i in 0..1) { id(Unit)!!; requireNotNull(id(Unit)) }; println(mapOf(1 to Unit).get(1)!!); println(checkNotNull(mapOf(1 to Unit)[1]))
}
// CASE: asserted values in loops
// FILE: Main.kt
fun <T> id(x: T?): T? = x
fun <T> T.generic() = "generic $this"
fun Unit.own() = "own"
fun main() {
    val u: Unit? = Unit
    for (i in 0..1) {
        val text = u!!.toString()
        val class_ = u!!::class.java
        println("$text $class_ ${u!!.own()} ${u!!.generic()} ${id(Unit)!!.let { "x" }} ${u!!.let { "y" }}")
        println(id(Unit)!!.also { println(it) })
        println(id(Unit)!!.run { 3 })
        with(id(Unit)!!) { println(this) }
    }
}
// CASE: Unit for the type parameters of overrides, delegates, data classes, reified and vararg parameters
// FILE: Main.kt
import kotlin.properties.Delegates
import kotlin.reflect.*
abstract class B<T> { abstract fun f(x: T?): T?; abstract var p: T?; fun call(x: T?) = "${f(x)} $p" }
class C1 : B<Unit>() { override fun f(x: Unit?): Unit? = x; override var p: Unit? = null }
class C2 : B<Unit>() { override fun f(x: Unit?) { println("C2 $x") }; override var p: Unit? = Unit }
class C3(override var p: Unit?) : B<Unit>() { override fun f(x: Unit?): Unit = Unit }
object C4 : B<Unit?>() { override fun f(x: Unit?) = null; override var p: Unit? = null }
class Dl<T>(var v: T?) { operator fun getValue(a: Any?, k: KProperty<*>): T? = v; operator fun setValue(a: Any?, k: KProperty<*>, x: T?) { v = x } }
var top by Dl<Unit>(null)
val lz by lazy { listOf<Unit>().firstOrNull() }
data class D<T>(val a: T?, val b: List<T?>)
fun n(x: Unit?): Unit? = x
fun <T> id(x: T?): T? = x
fun <T> nn(x: T?): T & Any = x!!
inline fun <T> orElse(x: T?, f: () -> T): T = x ?: f()
inline fun <T, R> T?.mp(f: (T) -> R): R? = if (this == null) null else f(this)
inline fun <reified T> isT(x: Any?) = x is T?
inline fun <reified T> ty() = typeOf<T?>()
inline fun <reified T> arr(n: Int) = arrayOfNulls<T>(n)
fun Unit?.ext() = "ext $this"
fun Unit.ext2() = "ext2 $this"
class Box<T>(var v: T)
fun <T> bx(x: Box<T?>): Box<T?> = x
fun <T> un(x: Box<T?>): Box<T & Any> = Box(x.v!!)
fun o(x: Unit?) = "unit?"
fun o(x: Any?) = "any?"
fun pub() = id(Unit)
fun <T> vr(vararg x: T?) = x.size
fun main() {
    println(C1().call(null)); println(C1().call(Unit)); println(C2().call(null)); println(C3(null).call(Unit)); println(C4.call(Unit))
    println(top); top = Unit; println(top); println(lz)
    val d = D<Unit>(null, listOf(Unit, null)); println(d); println(d.copy(a = Unit)); val (x, y) = d; println("$x $y"); println(d == D<Unit>(null, d.b))
    println(n(null)); println(n(Unit)); println(id<Unit>(null)); println(nn<Unit>(Unit)); println(orElse<Unit>(null) { println("else") }); println(orElse(id(Unit)) { })
    println(id<Unit>(null).mp { 1 }); println(id(Unit).mp { it.toString() }); println(isT<Unit>(null)); println(isT<Unit>(1)); println(ty<Unit>()); println(arr<Unit>(2).size); println(arr<Unit>(1).javaClass)

    val b: Box<Unit?> = bx<Unit>(Box(null)); println(b.v); b.v = Unit; val u: Box<Unit> = un<Unit>(b); println(u.v)
    val u2: Box<Unit> = un<Unit?>(b as Box<Unit?>); println(u2.v)
    println(o(id<Unit>(Unit))); println(o(pub())); println(vr<Unit>(null, Unit))
    val f: (Unit?) -> Unit? = ::id; println(f(null)); val g = ::n; println(g(null)); println(C1::p.get(C1()))
    println(if (id(Unit) != null) id(Unit) else "x"); println(listOf(id(Unit), "a")); val a: Any? = id(Unit); println(a)
    var ob: Unit? by Delegates.observable(null as Unit?) { _, p, q -> println("$p->$q") }; ob = Unit; println(ob)
    println(runCatching { println("r") }.getOrNull()); println(mapOf("a" to Unit)["a"]); println(mapOf("a" to Unit)["b"] ?: "none")
    val z = id(Unit) ?: return; println(z); val w: Unit = z; println(w)
    println(sequenceOf(Unit).lastOrNull()?.ext2()); println(id<Unit>(null)?.ext2())
    run<Unit?> { id<Unit>(null) }.also { println(it) }
    val r: Unit = id(Unit).let { }; println(r)
    fun loc(q: Unit?): Unit? { return q }; println(loc(id(null)))
    println(when (val q = id(Unit)) { is Unit -> q.ext2(); else -> "e" })
}
