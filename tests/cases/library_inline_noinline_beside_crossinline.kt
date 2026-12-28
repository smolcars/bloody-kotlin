// FILE: lib/Lib.kt
package lib

// An object or lambda of a library's inline function gets lambdas that are inlined, and others that aren't.
inline fun made(crossinline block: () -> String, noinline other: () -> String): () -> String = object : () -> String { override fun invoke() = block() + other() }
inline fun swapped(noinline other: (Int) -> Int, n: Long, crossinline block: (Int) -> Int): (Int) -> Long = { block(other(it)) + n }
inline fun <reified T> typed(crossinline block: (Any?) -> String, noinline other: ((Any?) -> String)?): (Any?) -> String = { if (it is T) block(it) else other?.invoke(it) ?: "none" }
inline fun both(crossinline a: () -> Int, crossinline b: () -> Int, noinline c: () -> Int): List<() -> Int> = listOf({ a() * b() }, { b() - c() }, c)
inline fun String.member(crossinline block: (String) -> String, noinline other: (String) -> String = { "$it by default" }) = object { val kept = other; fun run() = block(this@member) + kept(this@member) }.run()
// FILE: Main.kt
package app

import lib.*

class Holder(var n: Int) {
    fun use() = made({ n++; "a$n" }, { n += 10; "b$n" })
}

fun main() {
    println(made({ "a" }, { "b" })())
    var count = 0
    val f = made({ count++; "count $count " }, { count += 5; "then $count" })
    println(f() + f() + count)
    val g: () -> String = { "value" }
    println(made({ "a" }, g)() + made(g, { "b" })() + made(g, g)())
    println(swapped({ it + 1 }, 7L) { it * 2 }(3))
    println(typed<String>({ "text $it" }, { "other $it" }).let { it("s") + it(1) + it(null) } + typed<Int>({ "int $it" }, null).let { it(1) + it("s") })
    println(both({ ++count }, { 3 }, { count }).map { it() })
    println("me".member({ it + count }) + "me".member({ it + count }) { "$it again" })
    val h = Holder(1); println(h.use()() + h.n)
    println(made({ made({ "in" }, { "ner$count" })() }, { made({ "x" }, { "y" })() })())
}
