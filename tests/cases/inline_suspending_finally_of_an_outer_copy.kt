// The finally blocks of nested copies can suspend, also when a jump runs them.

import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*

var waiting: (() -> Unit)? = null
suspend fun next(n: Int): Int = suspendCoroutineUninterceptedOrReturn { c -> waiting = { c.resume(n) }; COROUTINE_SUSPENDED }

class Gate(val name: String) {
    var open = 0
    suspend inline fun <T> pass(block: () -> T): T { open += next(1); try { return block() } finally { open -= next(1); print("$name ") } }
    suspend fun through(other: Gate): Int { other.pass { pass { return next(3) + open } } }
}

suspend inline fun ended(n: Int, crossinline end: suspend (Int) -> Int, block: (Int) -> Unit) {
    val i = n * 10
    try { block(next(i)) } finally { val z = next(i); print("f$i:$z:${end(z)} ") }
}

suspend fun nested(): Int { ended(1, { next(it + 1) }) { x -> ended(2, { it + x }) { y -> if (y == 20) return next(x + y) } }; return 0 }
suspend fun loop(): Int {
    for (k in 0..2) ended(k, { it * k }) l@{ x -> ended(5, { next(it) }) { y -> if (k == 1) return@l; if (k == 2) break; print("${x + y} ") } }
    return 1
}

fun go(block: suspend () -> Any?) {
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
    while (true) { val step = waiting ?: break; waiting = null; step() }
}

fun main() {
    val (a, b) = listOf(Gate("a"), Gate("b"))
    go { "${a.through(b)} ${a.open} ${b.open}" }
    go { nested() }
    go { loop() }
}
