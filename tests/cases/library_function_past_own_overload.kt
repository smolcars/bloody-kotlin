// A call that no function of the program takes goes to the standard library's, also where the call is an argument, a
// result or a branch itself.
// FILE: matchers/Matchers.kt
package matchers

inline fun <reified T : Any> check(noinline predicate: (T) -> Unit): String {
    predicate("s" as T)
    return "matcher"
}
fun <T> require(predicate: (T) -> Boolean): String = "matcher"
fun arrayOf(vararg x: Int): String = "own"
fun intArrayOf(x: String): String = "own"
fun <T> maxOf(f: (T) -> Int, b: Int): String = "own"
fun <T> Regex(f: (T) -> Boolean): String = "own"
// FILE: Main.kt
import matchers.*

fun holds() = true

fun main() {
    println(check(holds()))
    println(check { it: String -> println(it) })
    val f: () -> Unit = { check(holds()) }
    println(f())
    println(run { check(1 > 0) })
    try { check(1 > 2) } catch (e: IllegalStateException) { println(e.message) }
    val branch = if (holds()) require(holds()) else require(false)
    println(branch)
    println(require<String> { true })
    println(arrayOf("a", "b").size)
    println(arrayOf(1))
    println(intArrayOf(1, 2).sum())
    println(intArrayOf("1"))
    println(listOf(maxOf(1, 2), maxOf(maxOf(3, 4), 1)))
    println(maxOf({ x: Int -> x }, 1))
    println(Regex("a").pattern)
    println(Regex("a"))
}
