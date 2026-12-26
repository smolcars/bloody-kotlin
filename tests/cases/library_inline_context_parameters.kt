// A lambda passed to a library's inline function with context parameters is
// inlined: it can suspend, return from the caller and be looked at for a try.
// FILE: lib/Library.kt
package lib

context(c: Int) inline fun first(block: () -> Int): Int = c + block()
context(c: Int, s: String) inline fun Int.second(noinline kept: () -> Int, block: (Int) -> Int): Int =
    this + c + s.length + kept() + block(this)
context(c: Int) inline fun third(crossinline block: () -> Int): () -> Int = { c + block() }
class Member(val n: Int) {
    context(c: Int) inline fun call(block: (Int) -> Int): Int = n + c + block(c)
    context(c: Int) inline fun String.extension(block: (String) -> Int, other: Int = 1): Int = n + c + other + block(this)
}
@JvmInline value class Value(val n: Int) {
    context(c: Int) inline fun call(block: (Int) -> Int): Int = n + c + block(c)
}
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

class Holder(val value: Int)

var paused: Continuation<Unit>? = null
suspend fun pause(x: Int): Int { suspendCoroutine<Unit> { paused = it }; return x }

suspend fun suspending(): Int = context(10, "text") {
    val a = Holder(first { pause(1) })
    val b = 2.second({ 3 }) { pause(it) + try { pause(4) } finally { print("finally ") } }
    val m = Member(5).call { pause(it) }
    a.value + b + m + Value(6).call { pause(it) }
}

fun returns(): String = context(10, "text") {
    first { if (contextOf<Int>() == 10) return "returned"; 1 }.toString()
}

fun loops(): Int = context(1, "s") {
    var sum = 0
    for (i in 1..4) {
        sum += 1.second({ i }) { if (i == 2) continue; if (i == 4) break; it }
        sum += with(Member(1)) { "four".extension({ it.length }) }
    }
    sum
}

fun main() {
    println(returns())
    println(loops())
    println(context(7) { third { 1 } }())
    suspend { println(suspending()) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (paused != null) { val next = paused; paused = null; next?.resume(Unit) }
}
