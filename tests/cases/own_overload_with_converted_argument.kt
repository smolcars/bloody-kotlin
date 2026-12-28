// FILE: Main.kt
// A function of the program takes these arguments after a conversion that their own types don't show.
fun <T : Comparable<Long>> with(x: T, f: () -> Unit) = println("own bound")
fun <T : Comparable<Long>> maxOf(a: T, b: T): String = "own maximum"

fun main() {
    with(1) { println("library") }
    println(listOf(maxOf(1, 2)))
    with("text") { with(length) { println("$this library") } }
    functions.main()
}
// FILE: Functions.kt
package functions

fun interface Test<T> { fun test(x: T): Boolean }
class Longer : (String) -> Boolean { override fun invoke(x: String) = x.length > 2 }
fun <T> with(t: Test<T>, f: () -> Unit) = println("own test")

fun main() {
    with(Longer()) { println("library") }
    with("text") { println("$this library") }
}
