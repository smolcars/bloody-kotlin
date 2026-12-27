// FILE: lib/Lib.kt
package lib

// Finally blocks that a jump copies: with several kinds of suspending calls, and with values on the stack.
import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*
var waiting: Continuation<Int>? = null
suspend fun next(): Int = suspendCoroutine { waiting = it }
fun start(block: suspend () -> Unit) { var n = 0; block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") }); while (n < 60) { val c = waiting ?: break; waiting = null; c.resume(++n) } }
suspend inline fun reusedIntOnly(block: () -> Unit) { run { val temp = 99; println(temp) }; try { block() } finally { val kept = 42; val n = next(); println("kept=$kept sum=${kept + n}") } }
suspend inline fun <T> rawThenNext(block: () -> T): T = try { block() } finally { val a = suspendCoroutineUninterceptedOrReturn<Int> { cont -> waiting = cont; COROUTINE_SUSPENDED }; val b = next(); println("rawThenNext $a $b") }
suspend inline fun <T> safeThenNext(block: () -> T): T = try { block() } finally { val a = suspendCoroutine<Int> { cont -> waiting = cont }; val b = next(); val c = suspendCoroutine<Int> { waiting = it }; println("safe $a $b $c") }
suspend inline fun twice(): Int { val a = suspendCoroutine<Int> { waiting = it }; return a * 10 + next() }
suspend inline fun <T> closing(name: String, block: () -> T): T = try { block() } finally { println("$name closed ${next()}") }
inline fun <T> nonSuspFinally(xs: List<Int>, block: () -> T): T { try { return block() } finally { for (x in xs) println(x) } }
// FILE: Main.kt
package app
import lib.*

suspend fun named(x: Int): String { reusedIntOnly { if (x == 1) return "early" }; return "normal" }
suspend fun raw(x: Int): String { rawThenNext { if (x == 1) return "one"; println("ok") }; return "end" }
suspend fun safe(x: Int): String { safeThenNext { if (x == 1) return "one"; println("ok") }; return "end" }
suspend fun printed(x: String?): String { closing("b") { println(x ?: return "none"); print(x.length + (x.toIntOrNull() ?: 1)) }; return "end" }
suspend fun plain(xs: List<Int>, x: Int): String = run { nonSuspFinally(xs) { if (x == 1) return "early"; return@run "ok" } } + next()
fun main() {
    for (x in 0..1) { start { println(named(x)) }; start { println(raw(x)) }; start { println(safe(x)) }; start { println(plain(listOf(1, 2), x)) } }
    start { println(twice() + twice()) }
    for (x in listOf("ok", null)) start { println(printed(x)) }
}
