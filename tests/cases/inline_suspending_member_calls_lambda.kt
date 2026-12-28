import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*

interface S { suspend fun go(n: Int): Int }
var resume: (() -> Unit)? = null
suspend fun pause(n: Int): Int = suspendCoroutineUninterceptedOrReturn { c -> resume = { c.resume(n) }; COROUTINE_SUSPENDED }

inline fun member(crossinline b: suspend (Int) -> Int): S = object : S {
    suspend inline fun m(c: (Int) -> Int): Int { val a = b(1); return c(pause(a)) + b(2) }
    override suspend fun go(n: Int): Int = m { it * n } + m { b(it) }
}
class Counter(var n: Int) {
    inline fun counting(crossinline b: suspend Counter.(Int) -> Int): S = object : S {
        inline fun m(c: (Int) -> Int): Int { n++; return c(n * 10) }
        override suspend fun go(n: Int): Int = m { it + n } + m { b(it) }
    }
    fun other(o: Counter): S = o.counting { x -> pause(n * 100 + this@Counter.n * 10 + x) }
}
fun run(name: String, block: suspend () -> Int) {
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name ${it.getOrThrow()}") })
    while (resume != null) { val r = resume!!; resume = null; r() }
}
fun main() {
    val x = 100; var seen = 0
    run("member") { member { seen += it; pause(it + x) }.go(3) }; println(seen)
    run("counting") { val c = Counter(1); c.other(Counter(4)).go(2) + c.n }
}
