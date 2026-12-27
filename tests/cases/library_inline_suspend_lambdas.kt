// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*

// Inline functions of a library whose lambdas suspend.
val waiting = ArrayDeque<Continuation<Int>>()
suspend fun next(): Int = suspendCoroutine { waiting.addLast(it) }
suspend inline fun direct(crossinline block: (Continuation<Int>) -> Unit): Int = suspendCoroutineUninterceptedOrReturn { block(it); COROUTINE_SUSPENDED }
suspend inline fun <T> retried(times: Int, block: (Int) -> T): T? {
    for (i in 0 until times) { try { return block(i) } catch (e: IllegalStateException) { println("again $i") } finally { println("tried $i") } }
    return null
}
suspend inline fun <T> closing(block: () -> T): T = try { block() } finally { println("closed ${next()}") }
inline fun <T, R> flow(crossinline block: suspend (T) -> R): suspend (T) -> R = { value -> println("before"); val r = block(value); println("after ${next()}"); r }
inline fun <reified T> typed(crossinline block: suspend () -> Any?): suspend () -> String = { val v = block(); "${v is T} ${T::class.java.simpleName}" }
suspend inline fun both(a: suspend () -> Int, b: (Int) -> Int = { it + 1 }): Int { val x = a(); return x * 100 + b(x) }
suspend inline fun passed(): Int = next()
fun start(block: suspend () -> Unit) {
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") })
    var n = 1
    while (true) (waiting.removeFirstOrNull() ?: break).resume(n++)
}
// FILE: Main.kt
package app

import lib.*
import kotlin.coroutines.*

suspend fun found(): String { retried(3) { if (it == 1) return "left ${next()}"; error("no") }; return "never" }
suspend fun last(): Int = passed()

fun main() {
    start { println(direct { waiting.addLast(it) }) }
    start { println(retried(2) { next() + it }); println(retried<Int>(2) { error("$it") }) }
    start { println(found()) }
    start { println(closing { next() }) }
    start { println(flow<String, Int> { it.length + next() }("abc")); println(last()) }
    start { println(typed<Int> { next() }()); println(typed<String> { next() }()) }
    start { println(both({ next() })); println(both({ 1 }) { a -> var s = a; repeat(3) { s += next() }; s }) }
}
