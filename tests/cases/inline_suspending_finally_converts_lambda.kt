import kotlin.coroutines.*

// The finally block calls the lambda again that the jump is in, which gives an ordinary function value to a suspending
// inline function.
var log = ""
suspend fun next(x: Int): Int = suspendCoroutine { it.resume(x) }
suspend inline fun outer(a: (Int) -> Int) { try { a(1) } finally { a(2) } }
suspend inline fun take(x: Int, block: suspend () -> Unit): Int { val y = next(x); log += "take($y):"; block(); return y }
suspend fun value(early: Boolean, f: () -> Unit): Int { outer { v -> take(if (early && v == 1) return 42 else v, f) }; return 0 }
suspend fun loop(f: () -> Unit): Int { for (i in 0..3) { outer { v -> take(if (i == 1 && v == 1) continue else if (i == 2 && v == 1) break else v * i, f) } }; return 5 }

fun main() {
    suspend {
        for (early in listOf(false, true)) { log = ""; println("${value(early) { log += "called " }} $log") }
        log = ""; println("${loop { log += "x " }} $log")
    }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
}
