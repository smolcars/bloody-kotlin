// FILE: lib/Lib.kt
package lib

// Where the lambdas of a library's inline functions go: every way through the bodies.
inline fun twice(first: Boolean, block: (Int) -> String): String = if (first) block(1) else block(2) + block(3)
inline fun <T> kept(value: T, crossinline block: (T) -> Unit): () -> Unit = { block(value); block(value) }
inline fun <T> made(value: T, crossinline block: (T) -> String, crossinline other: (T) -> String): List<() -> String> = listOf<() -> String>(
    object : () -> String { override fun invoke() = block(value) + "/" + other(value) },
    { { block(value) }() },
)
inline fun moved(noinline block: () -> Int): Int { val same = block; val again = same; return twice(true) { "${same() + again()}" }.length }
inline fun <T> locked(lock: Any, block: () -> T): T = synchronized(lock) { synchronized(lock) { block() } }
inline fun <T> guarded(log: MutableList<String>, block: (MutableList<String>) -> T): T? {
    try {
        try { return block(log) } catch (e: IllegalStateException) { log += "caught ${e.message}"; return null }
        finally { try { log += "inner" } finally { log += "innermost" } }
    } finally { for (i in 0..2) { if (i == 1) continue; log += "outer $i" } }
}
inline fun late(n: Int, message: () -> Any = { "default $n" }, then: (String) -> Unit = { println("then $it") }) { if (n > 0) then(message().toString()) }
inline fun wide(a: Long, block: (Long, Double, Int) -> Double, b: Double): Double { var s = b; for (i in 1..3) s = block(a + i, s, i); return s }
inline fun chain(a: () -> Int, b: (Int) -> Int, c: (Int) -> Int): Int = c(b(a()) + b(a() * 2))
inline fun <T, R> each(items: Iterable<T>, block: (T) -> R): List<R> { val all = ArrayList<R>(); for (item in items) all.add(block(item)); return all }
inline fun choose(n: Int, a: () -> String, b: () -> String, c: () -> String) = when (n) { 0 -> a(); 1 -> b(); 7 -> c(); else -> a() + b() + c() }
inline fun Any?.orElse(block: (Any?) -> Nothing): Any = this ?: block(this)
class Box(@PublishedApi internal val n: Int) {
    inline fun with(block: Box.(Int) -> Int): Int = block(hidden()) + this.block(1)
    @PublishedApi internal fun hidden() = n * 10
    inline val plus: (Int) -> Int get() = { it + n }
}
// FILE: Main.kt
package app

import lib.*

fun first(items: List<Int>): Int { each(items) { if (it > 2) return it }; return -1 }
fun left(log: MutableList<String>, n: Int): String {
    for (i in 0..3) {
        guarded(log) {
            if (i == n) return "left $i"
            if (i == 0) return@guarded "zero"
            if (i == 1) throw IllegalStateException("one")
            it += "at $i"
        }
    }
    return "end"
}
fun nested(log: MutableList<String>): Long {
    guarded(log) { a -> guarded(a) { b -> b += "deep"; return guarded(b) { it.size.toLong() } ?: 0L } }
    return -1
}
fun lockedReturn(lock: Any): Int { locked(lock) { println(Thread.holdsLock(lock)); return 5 } }
fun missing(text: String?): String { val found = text.orElse { return "none $it" }; return "found $found" }

fun main() {
    println(twice(true) { "a$it" } + twice(false) { if (it == 2) return@twice "two"; "b$it" })
    var sum = 0
    kept(4) { sum += it }(); println(sum)
    for (f in made("x", { it + sum }, { it + it })) println(f())
    println(moved { ++sum })
    val lock = Any()
    println(locked(lock) { Thread.holdsLock(lock) }); println(lockedReturn(lock)); println(Thread.holdsLock(lock))
    for (n in intArrayOf(0, 1, 2, 9)) { val log = mutableListOf<String>(); println(left(log, n)); println(log) }
    val log = mutableListOf<String>(); println(nested(log)); println(log)
    late(0); late(1); late(2, { 5L }); late(3) { println(it.length) }; late(4, then = { print(it); println() })
    println(wide(1L, { a, b, c -> a * b + c }, 0.5))
    println(chain({ sum }, { it + 1 }, { -it }))
    println(first(listOf(1, 2, 3, 4))); println(first(listOf()))
    for (n in listOf(0, 1, 7, 8)) print(choose(n, { "a" }, { "b" }, { "c$n" }) + " ")
    println(missing(null) + missing("t"))
    println(Box(3).with { it + hidden(this) } + Box(4).plus(5))
}
fun hidden(b: Box) = b.plus(100)
