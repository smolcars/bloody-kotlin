// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*

var waiting: Continuation<Int>? = null
suspend fun next(): Int = suspendCoroutine { waiting = it }
inline fun <T> last(block: () -> T, end: () -> Unit): T = try { block() } finally { end() }
inline fun <T> guarded(block: () -> T, end: () -> Unit): T =
    try { block() } finally { try { end() } catch (e: IllegalStateException) { println("caught ${e.message}") } }
suspend inline fun <T> lastSuspending(crossinline end: suspend () -> Unit, block: () -> T): T = try { block() } finally { end() }
// FILE: Main.kt
package app

import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*
import lib.*

// A jump with values on the stack runs a finally block with a lambda or a try in it.
class Box(val s: String)
suspend fun a(x: String?): Box { last({ Box(x ?: return Box("early")) }) { next() }; return Box("end") }
suspend fun b(x: String?): String { last({ println(x ?: return "none") }) { println("end ${next()}") }; return "end" }
suspend fun c(x: String?): String { guarded({ println(x ?: return "none") }) { if (next() > 0) throw IllegalStateException("boom") }; return "end" }
suspend fun d(x: String?): Box { lastSuspending({ println("end ${next()}") }) { Box(x ?: return Box("early")) }; return Box("end") }
suspend fun e(x: String?): String { val all = "e" + last({ "f" + (x ?: return "g" + next()) }) { println("end ${next()}") }; return all + next() }
fun f(x: String?): String { guarded({ println(x ?: return "none") }) { check(x != null) { "null" } }; return "end" }
fun g(x: String?): String { for (i in 0..2) { println(listOf(i, guarded({ x ?: if (i == 0) continue else break }) { println("g$i") })) }; return "end" }
fun h(x: String?): Box { guarded({ Box(x ?: return Box("early")) }) { println("h") }; return Box("end") }
// This one never resumes.
suspend fun never(x: Int): Int { val y = "$x"; if (x > 0) return y.length; return suspendCoroutineUninterceptedOrReturn<Int> { while (true) { println(y) } } }

fun start(block: suspend () -> Any?) {
    var n = 0
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") })
    while (true) { val c = waiting ?: break; waiting = null; c.resume(++n) }
}

fun main() {
    for (x in listOf(null, "x")) {
        start { a(x).s }
        start { b(x) }
        start { c(x) }
        start { d(x).s }
        start { e(x) }
        println(f(x) + g(x) + h(x).s)
    }
    start { never(1) }
}
