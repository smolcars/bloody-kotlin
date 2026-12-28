// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*

// A jump runs a suspending finally block around a finally block that reads a local whose slot had
// a named variable before. The return behind the copied block is in that block's range again.
var waiting: Continuation<Int>? = null
var failing = false
suspend fun next(): Int = suspendCoroutine { waiting = it }
fun start(block: suspend () -> Any?) { var n = 0; block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") }); while (n < 80) { val c = waiting ?: break; waiting = null; if (++n % 7 == 0 && failing) c.resumeWithException(IllegalStateException("r$n")) else c.resume(n) } }
class Res(val n: String) : AutoCloseable { override fun close() { println("close $n") } }
suspend inline fun <T> reused(n: String, block: () -> T): T { if (n.length > 0) { val a = "n"; val b = a + n; println(a + b) }; try { return Res(n).use { block() } } finally { println("end ${next()}") } }
suspend inline fun <T> fresh(n: String, block: () -> T): T { try { return Res(n).use { block() } } finally { println("end ${next()}") } }
suspend inline fun <T> one(n: String, block: () -> T): T { if (n.length > 0) { val a = n + n; println(a) }; try { return Res(n).use { block() } } finally { next() } }
// FILE: Main.kt
import lib.*

suspend fun fre(x: Int): Any { val u = "u"; fresh(u) { if (x == 0) return u }; return u }
suspend fun reu(x: Int): Any { val u = "u"; reused(u) { if (x == 0) return u }; return u }
suspend fun early(x: Int): Any { val u = "u"; one(u) { if (x == 0) return u }; return u }
suspend fun noj(x: Int): Any { val u = "u"; one(u) { println(x) }; return u }
suspend fun brk(x: Int): Any { val u = "u"; for (i in 0..2) { one(u) { if (x == 0) break; if (i == 1) continue; println(i) } }; return u }
suspend fun lab(x: Int): Any { val u = "u"; return listOf(1, 2).map { i -> one(u) { if (x == 0) return@map u }; i } }
suspend fun val1(x: Int): Any { val u = "u"; one(u) { if (x == 0) return next() }; return u }
suspend fun uni(x: Int) { val u = "u"; one(u) { if (x == 0) return }; println(u) }

fun main() {
    for (fail in listOf(false, true)) {
        failing = fail
        for ((name, call) in listOf<Pair<String, suspend (Int) -> Any>>("fre" to ::fre, "reu" to ::reu, "early" to ::early, "noj" to ::noj, "brk" to ::brk, "lab" to ::lab, "val1" to ::val1, "uni" to ::uni)) {
            for (x in 0..1) { println("== $name $x"); start { call(x) } }
        }
    }
}
