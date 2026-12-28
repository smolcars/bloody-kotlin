// A variable that a branch or skipped code may have assigned can be again what it was known not to be.
// CASE: a branch without else
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    if (c) e++
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, true)) }
// CASE: a branch of a when
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E, n: Int): String {
    var e = start
    if (e == E.X) return "x"
    when (n) { 0 -> e = E.X; 1 -> println() }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, 0)) }
// CASE: the right side of &&
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, c: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    if (c && e++ == E.Y) println()
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, true)) }
// CASE: the right side of an elvis
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, other: E?): String {
    var e = start
    if (e == E.X) return "x"
    println(other ?: e++)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, null)) }
// CASE: a property of an assigned variable
// REJECT: exhaustive
enum class E { X, Y, Z }
class Box(val e: E)
fun f(start: Box, c: Boolean): String {
    var b = start
    if (b.e == E.X) return "x"
    if (c) b = Box(E.X)
    return when (b.e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(Box(E.Y), true)) }
