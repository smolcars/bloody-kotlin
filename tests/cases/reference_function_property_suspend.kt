import kotlin.coroutines.*
val both = 1
fun both() = 2
class C(val m: Int) { fun m() = m + 1; fun go() = run2(::m) }
fun run2(g: suspend () -> Int) = g.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
fun <T> gen(f: () -> T): T = f()
var log = ""
var hits: Int = 0
fun hits() { log += "h" }
fun unit(vararg f: () -> Unit) = f.forEach { it() }
val u: Unit = Unit
fun main() { run2(::both); C(5).go(); run2(C(7)::m); unit(::hits, ::u); println(log); println(gen<String>(::log)); Thread(::hits).run(); println(log); val rr = Runnable(::hits); rr.run(); println(log) }
