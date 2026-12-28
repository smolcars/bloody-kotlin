// MESSAGES: -Xcollection-literals
// The class of a collection literal is that of the parameter: the call is one of the program's function, whose result is a
// String, as the warning tells, not of kotlin.with.
fun with(x: Set<Int>, f: () -> Unit): String = "own $x"

fun main() {
    println(with([1, 2]) { println("library") }!!)
}
