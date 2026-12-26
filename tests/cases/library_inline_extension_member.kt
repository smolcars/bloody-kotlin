// A library class's inline extension function is copied, as any inline one is.
// FILE: lib/Library.kt
package lib

open class Member(val n: Int) {
    inline fun String.plain(block: (String) -> Int): Int = n + block(this)
    inline fun String.omits(block: (String) -> Int, other: Int = 2): Int = n + other + block(this)
    inline fun <reified T> Any.isA(): Boolean = this is T && n > 0
    inline fun Int.later(crossinline block: (Int) -> Int): () -> Int = { n + block(this) }
}

class Sub(n: Int) : Member(n)

object Single {
    inline fun String.plain(block: (String) -> Int): Int = 1 + block(this)
    inline fun <reified T> String.omits(other: Int = 2): String = "$this $other ${T::class.simpleName}"
    @JvmStatic inline fun String.static(block: (String) -> Int): Int = 5 + block(this)
}


@JvmInline value class Value(val n: Int) {
    inline fun String.plain(block: (String) -> Int): Int = n + block(this)
    inline fun Value.both(block: (Int) -> Int): Int = n + block(this@Value.n)
}

class Outer {
    companion object {
        inline fun Long.plain(block: (Long) -> Long): Long = 3 + block(this)
    }
}
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
import lib.Outer.Companion.plain

var paused: Continuation<Unit>? = null
suspend fun pause(x: Int): Int { suspendCoroutine<Unit> { paused = it }; return x }
suspend fun suspending(member: Member) = with(member) { "four".plain { pause(it.length) + pause(1) } }

fun returns(member: Member): String {
    with(member) { "four".plain { return "returned $it" } }
    return "no"
}

fun main() {
    with(Member(10)) {
        println("four".plain { it.length })
        println("four".omits({ it.length }))
        println("four".omits({ it.length }, 7))
        println("four".isA<String>().toString() + " " + "four".isA<Int>())
        println(5.later { it * 2 }())
    }
    with(Sub(20)) { println("four".plain { it.length }) }
    with(Single) {
        println("four".plain { it.length })
        println("four".omits<Long>())
        println("four".omits<Long>(3))
        println("four".static { it.length })
    }
    with(Value(30)) {
        println("four".plain { it.length })
        println(Value(1).both { it * 3 })
    }
    println(4L.plain { it * 2 })
    println(returns(Member(1)))
    suspend { println(suspending(Member(40))) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (paused != null) { val next = paused; paused = null; next?.resume(Unit) }
}
