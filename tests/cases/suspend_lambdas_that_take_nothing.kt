// CASE: parameters and receivers of the type `Nothing?`
import kotlin.coroutines.*

fun <T> go(f: suspend () -> T): T {
    var r: Result<T>? = null
    f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it })
    return r!!.getOrThrow()
}
suspend fun s(n: Any?): String = suspendCoroutine { it.resume("s$n") }

suspend fun one(f: suspend (Nothing?) -> String) = f(null)
suspend fun two(f: suspend (Int, Nothing?, String) -> String) = f(1, null, "z")
suspend fun on(f: suspend Nothing?.() -> String) = null.f()
suspend fun onTwo(f: suspend Nothing?.(Nothing?, Long) -> String) = null.f(null, 5)
suspend fun inContext(f: suspend context(Nothing?) (Int) -> String) = f(null, 1)

fun main() {
    println(go { one { "a" } })
    println(go { one { x -> "b$x" } })
    println(go { one { x -> s(x) + s(1) + x } })
    println(go { two { a, b, c -> s(a) + s(b) + s(c) + a + b + c } })
    println(go { two { a, _, c -> "$a$c" } })
    println(go { on { "r" } })
    println(go { on { s(this) + this } })
    println(go { onTwo { a, b -> s(this) + s(a) + s(b) + this + a + b } })
    println(go { inContext { s(it) + it } })
    val same: suspend (Nothing?) -> Nothing? = { x -> s(x); x }
    println(go { same(null) })
    val anonymous = suspend { val n: Nothing? = null; s(n) + n }
    println(go(anonymous))
    val captured: Nothing? = null
    println(go { one { x -> s(captured) + x + captured } })
}

// CASE: functions, references and interfaces
import kotlin.coroutines.*

fun <T> go(f: suspend () -> T): T {
    var r: Result<T>? = null
    f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it })
    return r!!.getOrThrow()
}
suspend fun s(n: Any?): String = suspendCoroutine { it.resume("s$n") }

suspend fun one(f: suspend (Nothing?) -> String) = f(null)
suspend fun on(f: suspend Nothing?.() -> String) = null.f()
fun interface Taker { suspend fun take(x: Nothing?, n: Int): String }
fun interface TakerOf<T> { suspend fun take(x: T): String }

suspend fun resumed(x: Nothing?): String = s(x) + s(2) + x
suspend fun several(a: Int, x: Nothing?, b: Long): String { val y = s(x); return y + s(a) + x + b }
suspend fun Nothing?.extension(): String = s(this) + s(3) + this
fun plain(x: Nothing?) = "p$x"
class C { suspend fun member(x: Nothing?) = s(x) + x }

fun main() {
    println(go { resumed(null) })
    println(go { several(1, null, 3) })
    println(go { null.extension() })
    println(go { one(::resumed) })
    println(go { on(Nothing?::extension) })
    println(go { one(::plain) })
    println(go { one(C()::member) })
    val unbound: suspend (C, Nothing?) -> String = C::member
    println(go { unbound(C(), null) })
    val reference: suspend (Int, Nothing?, Long) -> String = ::several
    println(go { reference(1, null, 2) })
    println(go { Taker { x, n -> s(x) + n + x }.take(null, 4) })
    println(go { TakerOf<Nothing?> { x -> s(x) + x }.take(null) })
    println(go { TakerOf<Nothing?>(::resumed).take(null) })
}

// CASE: parameters of the type `Nothing`, called with what an unchecked cast lets in
import kotlin.coroutines.*

fun <T> go(f: suspend () -> T): T {
    var r: Result<T>? = null
    f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it })
    return r!!.getOrThrow()
}
suspend fun s(n: Any?): String = suspendCoroutine { it.resume("s$n") }
fun tried(f: suspend () -> Any?) { try { println(go(f)) } catch (e: Exception) { println(e.javaClass.name) } }

val unused: suspend (Nothing) -> String = { x -> "unused" }
val implicit: suspend (Nothing) -> String = { "implicit" }
val second: suspend (Int, Nothing) -> String = { a, _ -> s(a) + "second" }
val receiver: suspend Nothing.() -> String = { "receiver" }
val read: suspend (Nothing) -> String = { x -> s(1); s(x) }
suspend fun function(x: Nothing): String = s(1) + s(2)
suspend fun Nothing.extension(): String = s(3)
val nullable: suspend (Nothing?) -> String = { "nullable" }

@Suppress("UNCHECKED_CAST")
fun main() {
    val f: suspend (Nothing) -> String = ::function
    val g: suspend Nothing.() -> String = Nothing::extension
    tried { (unused as suspend (Any?) -> String)(null) }
    tried { (implicit as suspend (Any?) -> String)(null) }
    tried { (second as suspend (Int, Any?) -> String)(1, null) }
    tried { (receiver as suspend (Any?) -> String)(null) }
    tried { (read as suspend (Any?) -> String)(null) }
    tried { (f as suspend (Any?) -> String)(null) }
    tried { (g as suspend (Any?) -> String)(null) }
    tried { (unused as suspend (Any?) -> String)("x") }
    tried { (nullable as suspend (Any?) -> String)("x") }
}
