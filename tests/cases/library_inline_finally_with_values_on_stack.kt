// FILE: lib/Lib.kt
package lib

// A jump out of the lambda copies the finally block, whose branches have values on the stack: the lambda too,
// for its next call.
class Pair2(val a: Any?, val b: Int) { override fun toString() = "($a, $b)" }
fun h(x: Any?): Int = x.toString().length
inline fun <T> argument(b: (Int) -> T): T { try { return b(1) } finally { println(3 - h(b(try { h(1) } finally { println("in") }))) } }
inline fun <T> branch(n: Int, b: (Long, Any) -> T): T { try { return b(1L, 2) } finally { println("${h(n)}" + b(if (n > 1) 5L else h(n) * 2L, if (n > 2) "s" else n)) } }
inline fun <T> nested(b: (Int) -> T): T { try { return b(1) } finally { println(2 * h(b(try { h(b(2)) } finally { println(4 * h(b(3))) }))) } }
inline fun <T> created(n: Int, b: (Any) -> T): T { try { return b(0) } finally { println(Pair2(if (n > 1) "x" else null, if (n > 2) 7 else h(b(n)))); println(b(Pair2(n, 2))) } }
inline fun <T> two(n: Int, b: (Int) -> T, c: (T) -> Int): T { try { return b(1) } finally { println(c(b(if (n > 1) 4 else c(b(5)))) - (try { c(b(6)) } finally { println("two") })) } }
inline fun <reified T : Any> kept(n: Int, noinline k: (Int) -> Int, b: (Int) -> T): T { try { return b(1) } finally { println(k(if (n > 1) 1 else 2) + k(if (b(3) is T) 3 else 4)) } }
// FILE: Main.kt
package app

import lib.*

fun one(p: Int): Int { var m = p; m += argument { x -> if (p > 1) return 9; x }; return m }
fun two(p: Int): String { val r = "r" + branch(p) { x, y -> if (x > 1 && p == 2) return "early $y"; if (p > 2) return "late $x"; "$x$y" }; return r }
fun three(p: Int): Long { var s = 0L; for (i in 0..3) { s += i * nested { x -> if (i == p) continue; if (x == p) return s; x.toLong() } }; return s }
fun four(p: Int): Any { val r = listOf(p, created(p) { x -> if (p == 1 && x is Pair2) return x; if (p == 3) return "3$x"; x }); return r }
fun five(p: Int): String { for (i in 0..2) { val r = i.toString() + two(i, { x -> if (x == p) return "$x"; if (i == p) break; "$x" }) { it.length + i }; println(r) }; return "end" }
fun six(p: Int): String { val r = "k" + kept<String>(p, { it * p }) { x -> if (x == p) return "six $x"; "$x" }; return r }

fun main() {
    for (p in 0..7) {
        println(one(p)); println(two(p)); println(three(p)); println(four(p)); println(five(p)); println(six(p))
    }
}
