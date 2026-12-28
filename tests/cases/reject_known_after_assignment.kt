// What code has ruled out of a variable ends with its next assignment, wherever that is, and so does its smart cast.
// CASE: inside of a skipped &&
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E, c: Boolean, d: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    if (c || d && e++ == E.Y) println()
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, false, true)) }
// CASE: an if in an elvis
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E, m: Int?, d: Boolean): String {
    var e = start
    if (e == E.X) return "x"
    val n = m ?: if (d) { e = E.X; 1 } else 2
    println(n)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, null, true)) }
// CASE: a nullable variable in an elvis
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E?, m: Int?, other: E?): String {
    var e = start
    if (e == null || e == E.X) return "x"
    val n = m ?: if (other != E.Y) { e = other; 1 } else 2
    println(n)
    return when (e) { null -> "null"; E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y, null, E.X)) }
// CASE: a while loop
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    var n = 0
    while (n++ < 2) e = next(e)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: a for loop
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    for (i in 0..1) { e = next(e) }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: a do-while loop
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    var n = 0
    do { e++ } while (n++ < 2)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: the condition of a loop
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    var n = 0
    while (e++ != E.X && n++ < 2) println()
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: the start of a loop
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    for (i in 0..1) {
        println(when (e) { E.Y -> "y"; E.Z -> "z" })
        e = next(e)
    }
    return ""
}
fun main() { println(f(E.Y)) }
// CASE: a try
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    try { e = next(e); error("") } catch (t: IllegalStateException) { println() }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Z)) }
// CASE: a lambda
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x"
    run { e = next(e) }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Z)) }
// CASE: a Boolean
// REJECT: exhaustive
fun f(start: Boolean): String {
    var b = start
    if (b == true) return "true"
    for (i in 0..0) { b = !b }
    return when (b) { false -> "false" }
}
fun main() { println(f(false)) }
// CASE: the other branch of a return
// REJECT: exhaustive
enum class E { X, Y, Z }
fun next(e: E) = E.entries[(e.ordinal + 1) % 3]
fun f(start: E): String {
    var e = start
    if (e == E.X) return "x" else e = next(e)
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Z)) }
// CASE: the rest of a condition
// REJECT: exhaustive
enum class E { X, Y, Z }
operator fun E.inc() = E.X
fun f(start: E): String {
    var e = start
    if (e == E.X || e++ == E.Z) return "x"
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: the other side of an equality
// REJECT: exhaustive
enum class E { X, Y, Z }
fun f(start: E): String {
    var e = start
    if (e == run { e = E.X; E.X }) return "x"
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(f(E.Y)) }
// CASE: an entry of another enum with the same name
// REJECT: exhaustive
sealed interface I
enum class A : I { X }
enum class B : I { X }
fun f(start: I, c: Boolean): String {
    var i = start
    if (i == A.X) return "a"
    if (c) {
        i = A.X
        if (i == B.X) return "b"
    }
    return when (i) { B.X -> "b" }
}
fun main() { println(f(B.X, true)) }
// CASE: a smart cast to not null in the other branch of a return
// REJECT: nullable
fun g(): String? = null
fun f(start: String?): Int {
    var x = start
    if (x == null) return 0 else x = g()
    return x.length
}
fun main() { println(f("a")) }
// CASE: a smart cast to not null in the rest of a condition
// REJECT: nullable
fun g(): String? = null
fun f(start: String?): Int {
    var x = start
    if (x != null && run { x = g(); true }) return x.length
    return 0
}
fun main() { println(f("a")) }
