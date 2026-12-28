// To the right of `s ?:`, s is null, so it adds no String to the type of the inner if.
fun f(s: String?, i: Int, d: Boolean, e: Boolean): Any? {
    val x = s ?: if (d) (if (e) i else s) else (if (e) 1u else 1)
    return x
}

fun number(n: Int?, e: Boolean): Any? {
    val x = n ?: (if (e) 300 else n)
    return x
}

fun main() {
    for (s in listOf("a", null)) for (d in listOf(true, false)) for (e in listOf(true, false)) println(f(s, 7, d, e))
    for (n in listOf(5, null)) for (e in listOf(true, false)) println(number(n, e))
}
