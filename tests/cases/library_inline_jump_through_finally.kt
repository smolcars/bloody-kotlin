// FILE: lib/Lib.kt
package lib

inline fun <T> ended(end: () -> Unit, block: () -> T): T =
    try { block() } finally { try { end() } catch (e: IllegalStateException) { println("lib caught ${e.message}") } }
// FILE: Main.kt
package app

import lib.ended

// The library's catch isn't around the caller's own finally block, which a jump out of `end` runs.
var n = 0
fun both(): Int { try { ended({ return 1 }) { return 2 } } finally { println("mine"); if (n++ < 2) throw IllegalStateException("from mine") } }
fun loop(): String { for (i in 0..3) try { ended({ if (i < 2) continue; if (i == 3) break }) { println("block $i") } } finally { println("finally $i") }; return "end" }
fun caught(): String { ended({ throw IllegalStateException("from end") }) { return "caught" } }

fun main() {
    repeat(3) { println(runCatching { both() }) }
    println(loop())
    println(caught())
}
