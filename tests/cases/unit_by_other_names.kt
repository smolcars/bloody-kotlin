// `Unit` by an imported name and by typealiases of the program and of a library is the same type.
// FILE: Main.kt
package app
import kotlin.Unit
import kotlin.Unit as U
import kotlin.reflect.KClass
import l.*
import l.V
import l.V as W

typealias T = Unit
typealias TU = U
fun a(u: U?): Unit? = u
fun b(u: Unit?): U? = u
fun c(u: List<U?>): List<Unit?> = u
fun d(): U {}
fun e(u: U): Unit = u
fun f(u: Unit): U = u
fun g(f: () -> U): () -> Unit = f
fun h(u: TU?): T? = u
val i: U = Unit
val j: U? = null
val k: U get() = println("k")
fun l(u: Unit?) = when (u) { U -> 1; null -> 2 }
fun m(u: U?) = when (u) { is U -> 1; null -> 2 }
fun n(u: Any?) = (u as? U) ?: "none"
fun o(u: V?): W? = u
fun q(u: W?): Unit? = u
fun r(): V { println("r") }
fun s(u: l.V?) = when (u) { is l.V -> 1; null -> 2 }
fun t(u: List<V?>): List<U?> = u
val v: Box<V?> = boxes()
val w: Box<Unit?> = aliased(null)
class C<X>(val x: X) { fun y(): X = x }
class D : Runnable { override fun run(): U { println("run") } }
class E : Above() { override val u: Unit? = Unit; override fun f(u: Unit?): U? = super.f(u); override fun g(): U { println("g") } }
inline fun <reified X> name() = X::class.java.name

fun main() {
    println(a(null)); println(b(Unit)); println(c(listOf(null))); println(d()); println(e(Unit)); println(f(U)); println(g { }()); println(h(null)); println(i); println(j); println(k)
    println(l(Unit)); println(l(null)); println(m(U)); println(m(null)); println(n(1)); println(n(U)); println(C<U>(Unit).y()); println(C<U?>(null).y()); D().run()
    println(o(null)); println(q(W)); println(r()); println(s(V)); println(s(null)); println(t(listOf(V, null))); println(v.t); println(w.t)
    println(E().f(E().u)); println(E().g()); println(bounded<V?>(null)); println(extension(null)); val x: Shown = { it }; println(x(result()))
    println(name<U>() + name<U?>() + name<V>() + name<W?>()); val y: KClass<Unit> = U::class; println(y == V::class)
    d(); val z: U = d(); println(z); listOf(1).forEach { d() }
    println(Class.forName("app.MainKt").declaredMethods.filter { it.name.length == 1 }.map { "${it.name} ${it.returnType.name} ${it.parameterTypes.map { it.name }}" }.sorted())
}
// FILE: lib/L.kt
package l
typealias V = Unit
typealias Maybe = Unit?
typealias Shown = (Unit?) -> Unit?
class Box<T>(val t: T)
fun boxes(): Box<Unit?> = Box(null)
fun aliased(v: V?): Box<V?> = Box(v)
fun result(): Maybe = null
abstract class Above { abstract val u: Unit?; open fun f(u: V?): V? = u; abstract fun g(): V }
fun <T : Unit?> bounded(t: T) = t
val extension: Unit?.() -> Unit? = { this }
