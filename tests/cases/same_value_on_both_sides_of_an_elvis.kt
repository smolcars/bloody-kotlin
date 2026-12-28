// The l on the right of l ?: l can't be null, so it says nothing new, and a literal
// before a !! beside it is a Long too.
fun show(x: Any?) = println("$x ${x?.javaClass}")

fun main() {
    val l = 5L
    for (c in listOf(true, false)) {
        val a = if (c) (l ?: l) else (-(2147483648))!!
        show(a)
        val b = if (c) (l ?: l) else 1!!
        show(b)
        val d: Any? = try { if (c) (l ?: l) else 1!! } catch (_: Exception) { null }
        show(d)
        for (n in listOf(7L, null)) {
            show(if (c) (n ?: n) else 1)
            show((n ?: n) ?: 3)
        }
    }
}
