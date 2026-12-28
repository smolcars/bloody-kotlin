// A call of an inline override that uses inherited default values calls the interface's `$default` method and copies nothing. Others copy the body.
// FILE: lib/Lib.kt
@file:Suppress("NOT_YET_SUPPORTED_IN_INLINE", "OVERRIDE_BY_INLINE")
package lib
interface InLib<T> { fun T.e(k: Int = 2): String; fun f(a: T, k: Int = 2): String }
open class Whole { inline fun whole(x: Int): Int = x; fun flag(x: String): Boolean = x == "123"; inline fun text(x: String) = "lib $x" }
interface Wholes<T, F> { fun whole(x: Int = 3): T; fun flag(x: String = "123"): F; fun text(x: String = "t"): String }
open class LibBoth : Whole(), Wholes<Int, Boolean>
@JvmInline value class OfLib(val x: Int) : InLib<OfLib> { override inline fun OfLib.e(k: Int): String = "$x$k"; override inline fun f(a: OfLib, k: Int): String = "$x$k" }
// FILE: Boxes.kt
// Without a parameter that is a function it needs no suppression.
import lib.*

// The superclass implements the interface's function. The `$default` method of that returns an object.
open class Super { inline fun f(x: Int): Int = x; fun g(x: String): Int = x.length; fun h(x: Long) = x; inline fun s(x: String) = "S$x"; fun b(x: Int) = x > 2; fun c(x: Int) = 'c' + x; fun v(x: Int) = V("$x") }
interface Boxes<T> { fun f(x: Int = 3): T; fun g(x: String = "123"): T; fun h(x: Long = 4): Any; fun s(x: String = "123"): String; fun b(x: Int = 3): Any?; fun c(x: Int = 1): Comparable<*>; fun v(x: Int = 1): Any }
class Both : Super(), Boxes<Int>
class OfLibs : Whole(), Wholes<Int, Boolean>
fun boxes() {
    val b = Both(); val l = LibBoth(); val o = OfLibs()
    println(listOf(b.f() + 1, b.f(1) + 1, b.g() + 1, b.g("q") + 1, b.h() + 1L, b.h(1) + 1L, b.s(), b.s("q"), if (b.b()) 1 else 2, b.b(1), b.c() + 1, b.c(2), b.v().s, b.v(2).s))
    println(listOf(l.whole() + 1, l.whole(1) + 1, l.flag(), !l.flag("q"), l.text(), l.text("q"), o.whole() + 1, o.whole(1) + 1, o.flag(), o.text(), o.text("q")))
}
// A result of `Unit` or of a value class
open class OthersUp { fun u(x: Int) { println(x) }; inline fun i(x: Int) { println("i$x") }; fun w(x: Int): UInt = 1u + x.toUInt(); inline fun wi(x: Int): UInt = x.toUInt(); fun v(x: Int): V = V("$x"); fun vn(x: Int): V? = if (x > 1) V("$x") else null; inline fun vi(x: Int) = V("i$x") }
interface Others<A, B, C> { fun u(x: Int = 1): A; fun i(x: Int = 2): A; fun w(x: Int = 1): B; fun wi(x: Int = 7): B; fun v(x: Int = 1): C; fun vn(x: Int = 1): C?; fun vi(x: Int = 3): C }
class OthersBoth : OthersUp(), Others<Unit, UInt, V>
fun others() {
    val o = OthersBoth()
    o.u(); o.i(); o.u(5)
    val l = { o.u() }
    val r: Any = o.u(); val q: Any = o.i(); val a: Any = o.v()
    println(listOf(l(), r, q, a, o.w() + 1u, o.w(3) + 1u, o.wi() + 1u, o.v().s, o.v(2).s, o.vn(), o.vn(3)?.s, o.vi().s, o.vi(2)))
}
// FILE: Main.kt
@file:Suppress("NOT_YET_SUPPORTED_IN_INLINE", "OVERRIDE_BY_INLINE")
import kotlin.coroutines.*
import lib.*

interface I {
    fun f(a: Int, g: () -> Any? = { a }): Any?
    fun plain(a: Int = 5, b: Boolean = false, s: String? = null): Any?
    fun String.ext(n: Int = 2): String
    suspend fun wait(n: Int = 3, g: () -> Int = { n }): Int
}

class C(val n: Int) : I {
    override inline fun f(a: Int, g: () -> Any?): Any? = "$n${g()}"
    override inline fun plain(a: Int, b: Boolean, s: String?): Any? = "$n $a $b $s"
    override inline fun String.ext(n: Int) = this + n + this@C.n
    override suspend inline fun wait(n: Int, g: () -> Int): Int = pause(n) + g() + this.n
    fun own() = "${plain()} ${f(4)} ${"e".ext()} ${"e".ext(6)}"
}

interface Generic<T> { fun f(a: T, b: String = "b", vararg c: Int): Any? }
class Ints : Generic<Int> { override inline fun f(a: Int, b: String, vararg c: Int): Any? = "$a$b${c.size}" }
@JvmInline value class V(val s: String)
class Values : Generic<V> { override inline fun f(a: V, b: String, vararg c: Int): Any? = "$a$b${c.size}" }

// The call comes before the declaration, whose result type is inferred, or is a box in the interface.
interface Early<T> { fun u(a: Int = 1): String; fun t(k: Int = 2): T }
class Before { fun a() = Later().u() + Later().t() }
class Later : Early<Int> { fun a() = u(); fun b() = t() + 1; override inline fun u(a: Int) = "u$a"; override inline fun t(k: Int): Int = k * 3 }

// Calls that copy nothing are no cycle.
interface Around { fun a(n: Int = 5): Int; fun b(n: Int = 5): Int }
class Cycle : Around { override inline fun a(n: Int): Int = if (n == 0) 1 else b(); override inline fun b(n: Int): Int = if (n == 5) 2 else a() }

suspend fun pause(n: Int): Int = suspendCoroutine { k -> waiting = { k.resume(n) } }
var waiting: (() -> Unit)? = null

fun main() {
    val c = C(7)
    println(c.f(1) { 2 })
    println(c.f(1))
    println("${c.plain()} ${c.plain(1)} ${c.plain(s = "x")} ${c.plain(b = true, a = 3)} ${c.plain(1, true, "y")}")
    println(c.own())
    println(with(c) { "w".ext() + "w".ext(1) + plain(b = true) })
    println((null as C?)?.plain())
    println("${Ints().f(1)} ${Ints().f(1, "x")} ${Ints().f(1, "x", 2)} ${Ints().f(1, c = intArrayOf(3, 4))}")
    println("${Values().f(V("v"))} ${Values().f(V("v"), "x")} ${Values().f(V("v"), "x", 2)}")
    println(Before().a() + Later().a() + Later().b())
    val w = OfLib(6)
    println(w.f(w) + w.f(w, 1) + with(w) { w.e(5) + w.e() })
    boxes()
    others()
    println("${Cycle().a(1)} ${Cycle().a()}")
    suspend { println("${c.wait()} ${c.wait(4)} ${c.wait(5) { 6 }}") }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (waiting != null) { val next = waiting; waiting = null; next!!() }
}
