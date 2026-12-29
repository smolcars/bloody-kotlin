// A loop that ends only where it first checks its condition keeps the values that a variable is known not to have.
enum class E { X, Y, Z }
operator fun E.inc() = if (this == E.Y) E.Z else E.Y
fun after(start: E?): String {
    var e = start
    if (e == null || e == E.X) return "none"
    for (i in 0..2) { e++ }
    var n = 0
    while (n++ < 2) { e++ }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun notNull(start: E): String {
    var e = start
    if (e == E.X) return "none"
    for (i in 0..2) { e++ }
    var n = 0
    while (n++ < 2) { e++ }
    return when (e) { E.Y -> "y"; E.Z -> "z" }
}
fun main() { println(after(E.Y)); println(after(E.Z)); println(after(E.X)); println(after(null)); for (e in E.entries) println(notNull(e)) }
