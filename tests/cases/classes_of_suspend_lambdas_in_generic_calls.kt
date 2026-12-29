import kotlin.coroutines.*
suspend fun <T> guarded(fallback: T, onFailure: suspend () -> Unit = {}, block: suspend () -> T): T = try { block() } catch (e: Exception) { println(onFailure.javaClass.name); onFailure(); fallback }
suspend fun <T> read(summary: suspend () -> Int?, extras: suspend (Int) -> T, publish: suspend (Int, T) -> Unit): Int? { println("${summary.javaClass.name} ${extras.javaClass.name} ${publish.javaClass.name}"); publish(1, extras(2)); return summary() }
suspend fun <T, R> chain(first: suspend (T) -> R, give: suspend () -> T, last: suspend (R) -> Unit) { println("${first.javaClass.name} ${give.javaClass.name} ${last.javaClass.name}"); last(first(give())) }
suspend inline fun <T> inlined(give: suspend () -> T, crossinline use: suspend (T) -> Unit, noinline after: suspend () -> Unit): T { val v = give(); use(v); after(); return v }
suspend fun one(): Int = 1
fun go(f: suspend () -> Unit) = f.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
class A(val s: Int) {
    fun snooze(id: Int) { go { guarded(fallback = Unit, onFailure = { println(id) }) { println("b"); error("$id") } } }
    fun reads() { var w = 0; go { val latest = read({ s }, { 1 }, { _, _ -> w++ }); println(latest) }; println(w) }
    fun chains() = go { chain({ n: Int -> "n$n" }, { 4 }, { text -> println(text) }); chain({ it + 1 }, ::one) { println(it) } }
    fun nested() = go { read({ guarded(1, { println("x") }) { error("y") } }, { n -> guarded(n, { println("in") }) { error("z") } }) { a, b -> guarded("f", { println("$a $b") }) { error("w") } } }
    fun inlines() = go { println(inlined({ 1 }, { println(it) }) { println("after") }) }
    val held: suspend () -> Unit = { guarded(1, { println("held") }) { error("h") } }
}
fun main() { val a = A(3); a.snooze(1); a.reads(); a.chains(); a.nested(); a.inlines(); go(a.held) }
