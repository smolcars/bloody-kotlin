// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*

// A jump out of the lambda of an inline function runs its finally block, which can suspend.
var waiting: Continuation<Int>? = null
suspend fun next(): Int = suspendCoroutine { waiting = it }
suspend inline fun <T> closing(name: String, block: () -> T): T = try { block() } finally { println("$name closed ${next()}") }
suspend inline fun <T> checked(name: String, block: (Long) -> T): T {
    val start = next().toLong()
    try { return block(start) } finally {
        for (i in 0..1) if (next() > 0) println("$name $i ${start + next()}")
        try { if (start % 2 == 0L) error("even") } catch (e: IllegalStateException) { println("${e.message} ${next()}") }
    }
}
suspend inline fun <T> last(block: () -> T, end: () -> Unit): T = try { block() } finally { end() }
fun start(block: suspend () -> Unit) {
    var n = 0
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") })
    while (true) { val c = waiting ?: break; waiting = null; c.resume(++n) }
}
// FILE: Main.kt
package app

import lib.*

suspend fun left(): String { closing("a") { return "left" }; return "never" }
suspend fun value(n: Long): Double { checked("b") { return n * it + 0.5 }; return 0.0 }
suspend fun deep(items: List<String>): String {
    for (item in items) { val got = closing(item) { val it = next(); if (item == "skip") continue; if (item == "stop") break; if (item == "out") return "out $it"; "$item $it" }; println(got) }
    return "end"
}
suspend fun loops(): Int { var sum = 0; while (true) { val kept = sum + 1; last({ if (sum > 4) return sum; sum += next() }) { sum += next() - next() + kept }; if (sum > 100) break }; return -1 }
suspend fun nothing() { closing("c") { return } }
suspend fun argument(text: String?): String = "<" + listOf("x", closing("d") { text ?: return "none" }, next()) + ">"
suspend inline fun own(flag: Boolean): String { closing("e") { if (flag) return "own" }; return "after" }
class Holder(val name: String) { suspend fun run(): String { checked(name) { closing(name) { return name + it } }; return "" } }

fun main() {
    start { println(left()) }
    start { println(value(3)); println(value(4)) }
    start { println(deep(listOf("one", "skip", "two", "stop", "three"))); println(deep(listOf("out"))) }
    start { println(loops()) }
    start { nothing(); println(argument("y")); println(argument(null)) }
    start { println(own(true) + own(false)); println(Holder("h").run()) }
    start { val f: suspend (Int) -> String = { closing("f") { if (it > 0) return@closing "positive"; "other" } }; println(f(1) + f(0)) }
    start { try { closing("g") { throw IllegalStateException("thrown") } } catch (e: IllegalStateException) { println(e.message) } }
}
