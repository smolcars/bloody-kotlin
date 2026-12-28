// A call of an inline override that uses inherited default values calls the interface's `$default` method and copies nothing. Others copy the body.
@file:Suppress("NOT_YET_SUPPORTED_IN_INLINE", "OVERRIDE_BY_INLINE")
import kotlin.coroutines.*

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
    println("${Cycle().a(1)} ${Cycle().a()}")
    suspend { println("${c.wait()} ${c.wait(4)} ${c.wait(5) { 6 }}") }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (waiting != null) { val next = waiting; waiting = null; next!!() }
}
