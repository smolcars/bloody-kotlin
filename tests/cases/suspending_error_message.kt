import kotlin.coroutines.*

// The argument of error() can suspend, as every other argument.
var waiting: Continuation<Unit>? = null
suspend fun <T> later(value: T): T { suspendCoroutine<Unit> { waiting = it }; return value }
fun start(block: suspend () -> Any?) {
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
    while (true) { val c = waiting ?: break; waiting = null; c.resume(Unit) }
}
suspend fun text(x: Int): String { val before = "b$x"; if (x == 1) error(later("mine")); if (x == 2) error("$before ${later(x)}"); return before }
suspend fun other(x: Long): Long = x + later(2L) * if (x > 1) x else error(listOf(later(x), later(null)))
suspend fun tail(): Nothing = error(later(1.5))
suspend fun caught(names: List<String>): String = try { names.map { if (it == "c") error(later(it) + it) else later(it) }.toString() } catch (e: IllegalStateException) { "caught ${later(e.message)}" } finally { later(0) }
suspend fun others(x: Int): String { require(x > 0) { later("require") }; check(x > 1) { later("check") }; if (x == 2) TODO(later("todo")); return checkNotNull(if (x == 3) null else later("x")) { later("null") } }

// The message suspends in a lambda that inline functions pass on, in a reference's receiver and in a when's condition.
inline fun <T> id(f: () -> T): T = f()
inline fun fail(message: () -> Any): Nothing = error(message())
inline fun failNested(message: () -> Any): Nothing = fail { message() }
inline fun failPassed(message: () -> Any): Nothing = error(id(message))
inline fun failRun(message: () -> Any): Nothing = error(run(message))
class Box { suspend operator fun contains(x: Int): Boolean = later(x > 0) }
suspend fun hidden(x: Int): Any? = when (x) {
    0 -> fail { later("fail") }
    1 -> failNested { later("nested") }
    2 -> failPassed { later("passed") }
    3 -> failRun { later("run") }
    4 -> error((later("abc")::length)())
    5 -> error(when (x) { in Box() -> later("in"); else -> "not in" })
    6 -> error(try { later("try") } finally { later(0) })
    else -> listOf(x, later(x), x + (if (x == 7) error("plain ${later(x)}") else 1))
}

fun main() {
    for (x in 0..8) start { hidden(x) }
    for (x in 0..2) start { text(x) }
    for (x in 1L..2L) start { other(x) }
    start { tail() }
    start { caught(listOf("a", "b")) }
    start { caught(listOf("a", "c")) }
    for (x in 0..4) start { others(x) }
    start { val f: suspend (Any) -> Unit = { error(later(it)) }; f('q') }
}
