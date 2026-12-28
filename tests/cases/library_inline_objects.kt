// FILE: lib/Lib.kt
package lib

// Objects that a library's inline functions create, and that take the lambdas of their caller.
abstract class Base<T>(val first: T, val wide: Long, vararg val rest: String) {
    val log = StringBuilder("$first $wide ${rest.size}")
    abstract fun step(value: T): T
    open fun all(n: Int): T { var v = first; repeat(n) { v = step(v) }; return v }
}
inline fun <T> stepping(start: T, wide: Long, crossinline block: (T) -> T, crossinline done: () -> Unit): Base<T> =
    object : Base<T>(start, wide * 2, "a", "b") {
        private var count = 0
        private val extra = wide + 1
        init { log.append(" init $extra"); done() }
        override fun step(value: T): T { count++; return block(value) }
        override fun all(n: Int): T = super.all(n).also { log.append(" $count"); done() }
    }
inline fun <T> stepper(value: T, d: Double, crossinline a: (T, Double) -> String, noinline b: ((T) -> String)?): List<() -> String> {
    val one = object : () -> String { override fun invoke() = a(value, d) + (b?.invoke(value) ?: "none") }
    val own: () -> String = fun(): String = "own $value"
    return listOf<() -> String>(one, one, own)
}
inline fun deep(n: Int, crossinline block: (Int) -> Int): () -> () -> Int = { val m = block(n); { val k = block(m); object { fun get() = block(k) + n }.get() } }
inline fun compare(crossinline key: (String) -> Int, crossinline then: (String) -> String = { it.reversed() }): Comparator<String> =
    object : Comparator<String> {
        override fun compare(a: String, b: String): Int { val d = key(a) - key(b); return if (d != 0) d else then(a).compareTo(then(b)) }
    }
inline fun onlyMaybe(flag: Boolean, crossinline block: () -> String): Any = if (flag) object { override fun toString() = block() } else object { override fun toString() = "no" + block().length }
inline fun <T> iterating(vararg items: T, crossinline map: (T) -> T): Iterable<T> = Iterable { object : Iterator<T> { var i = 0; override fun hasNext() = i < items.size; override fun next() = map(items[i++]) } }
inline fun guarded(crossinline block: (Int) -> Int): (Int) -> Int = { n -> try { block(n) } catch (e: ArithmeticException) { -1 } finally { block(1) } }
// FILE: Main.kt
package app

import lib.*

class Holder(val n: Int) {
    fun make() = stepping(n, 3L, { it + n }, { println("done $n") })
    fun nested(items: List<Int>) = items.map { i -> deep(i) { it * n + i }()() }
}
inline fun mine(crossinline block: (Int) -> Int) = deep(1) { block(it) + block(1) }

fun main() {
    val b = Holder(4).make(); println(b.all(3)); println(b.log)
    var calls = 0L
    for (f in stepper("x", 0.5, { a, d -> calls++; a + d + calls }, { it + it })) println(f())
    for (f in stepper(7, 1.5, { a, d -> "$a$d" }, null)) println(f())
    println(Holder(3).nested(listOf(1, 2)))
    println(mine { it + 1 }()()); println(deep(2) { x -> deep(x) { y -> x + y }()() }()())
    println(listOf("bab", "aa", "abb", "b").sortedWith(compare({ it.length }))); println(listOf("bab", "aa", "abb").sortedWith(compare({ 0 }) { it }))
    println("${onlyMaybe(true) { "yes" }} ${onlyMaybe(false) { "yes" }}")
    println(iterating(1, 2, 3) { it * it }.toList()); println(iterating("a") { "$it$calls" }.toList())
    println(guarded { 6 / (it - 2) }(2)); println(guarded { 6 / it }(3))
}
