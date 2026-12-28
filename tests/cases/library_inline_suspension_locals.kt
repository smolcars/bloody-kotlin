// FILE: lib/Lib.kt
package lib
import kotlin.coroutines.*
var waiting: Continuation<Int>? = null
suspend fun next(): Int = suspendCoroutine { waiting = it }
fun start(block: suspend () -> Unit) { var n = 0; block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") }); while (true) { val c = waiting ?: break; waiting = null; c.resume(++n) } }
suspend inline fun over(xs: List<String>, block: (String) -> Unit): String { val all = xs.map { it + "!" }; for (q in xs) block(q); return "$all" }
suspend inline fun over2(xs: List<String>, block: (String) -> Unit): String { val all = xs.map { it + "!" }; for (q in xs) { val u = "u" + next(); block(q); println("$u ${next()}") }; return "$all" }
suspend inline fun <T> use2(name: String, block: () -> T): T { val all = name.map { it + 1 }; try { return block() } finally { val r = "r" + next(); println("${next()} $r $all") } }
inline fun over3(xs: List<String>, block: (String) -> Unit): String { val all = xs.map { it + "!" }; for ((i, q) in xs.withIndex()) block(q + i); return "$all" }
// FILE: Main.kt
package app
import lib.*
suspend fun a() = over(listOf("a", "b")) { println(it + next()) }
suspend fun b() = over2(listOf("a", "b")) { println(it + next()) }
suspend fun c(): String { use2("xy") { println(next()); if (next() > 9) return "early" }; try { use2("z") { throw IllegalStateException("t") } } catch (e: IllegalStateException) { return "late ${e.message}" } }
suspend fun d() = over3(listOf("a", "b")) { println(it + next()) }
fun main() { start { println(a()) }; start { println(b()) }; start { println(c()) }; start { println(d()) } }
