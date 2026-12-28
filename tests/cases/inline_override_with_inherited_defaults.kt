// A call of an inline override that uses inherited default values calls the interface's `$default` method and copies nothing. Others copy the body.
// FILE: lib/Lib.kt
@file:Suppress("NOT_YET_SUPPORTED_IN_INLINE", "OVERRIDE_BY_INLINE")
package lib
interface InLib<T> { fun T.e(k: Int = 2): String; fun f(a: T, k: Int = 2): String }
@JvmInline value class OfLib(val x: Int) : InLib<OfLib> { override inline fun OfLib.e(k: Int): String = "$x$k"; override inline fun f(a: OfLib, k: Int): String = "$x$k" }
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
    println("${Cycle().a(1)} ${Cycle().a()}")
    suspend { println("${c.wait()} ${c.wait(4)} ${c.wait(5) { 6 }}") }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (waiting != null) { val next = waiting; waiting = null; next!!() }
}
