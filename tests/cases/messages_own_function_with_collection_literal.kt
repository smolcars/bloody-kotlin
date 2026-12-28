// MESSAGES: -Xcollection-literals
// The class of a collection literal is that of the parameter: the call is one of the program's function, whose deprecation
// tells, not of kotlin.with.
@Deprecated("own")
fun with(x: Set<Int>, f: () -> Unit) = println("own $x")

fun main() {
    with([1, 2]) { println("library") }
}
