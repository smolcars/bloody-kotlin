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
