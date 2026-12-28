// FILE: lib/Lib.kt
package lib
import kotlin.coroutines.*
var waiting: Continuation<Int>? = null
suspend fun next(): Int = suspendCoroutine { waiting = it }
// A copied finally block that suspends and then throws, or is resumed with an exception.
var bad = 0
suspend fun close(name: String) { val n = next(); println("$name $n"); if (bad > 0) { bad--; throw IllegalStateException("bad $name") } }
suspend inline fun <T> nested(block: () -> T): T? = try { try { block() } finally { close("in") } } catch (e: IllegalStateException) { println("caught ${e.message} ${next()}"); null } finally { println("out") }
suspend inline fun <T> outer(a: Long, block: () -> T): T { val b = a * 2; try { try { return block() } finally { println("plain"); if (bad > 1) throw IllegalStateException("plain") } } finally { close("o$b") } }
fun start(block: suspend () -> Unit) { var n = 0; block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") }); while (true) { val c = waiting ?: break; waiting = null; if (failNext == n) { n++; c.resumeWithException(IllegalStateException("resumed")) } else c.resume(++n) } }
var failNext = -1
// FILE: Main.kt
package app
import lib.*
suspend fun one(x: Int): String { val k = "k$x"; val r = nested { if (x == 1) return k; if (x == 2) return "$k$k"; k }; return "$r $k" }
suspend fun two(x: Int): Any { for (i in 0..2) { val r = outer(i.toLong()) { if (i == x) return i * 1.5; if (i == 1) continue; i }; println(r) }; return "end" }
fun main() {
    for (f in -1..3) for (b in 0..2) for (x in 0..2) {
        failNext = f; bad = b; start { println(one(x)) }
        bad = b; start { println(two(x)) }
        bad = b; start { val g: suspend (Int) -> Any? = l@{ y -> nested { if (y == 1) return@l "lam"; y } }; println(g(x)) }
    }
}
