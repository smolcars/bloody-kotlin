// Calls that say nothing of their own type parameters, in branches of branches.

fun <T> id(x: T): T = x

fun lists(n: Int) {
    val a = if (n == 0) listOf(1) else if (n == 1) emptyList() else emptyList()
    println(a)
    val b = if (n == 0) { if (n > 5) emptyList() else listOf() } else listOf(2L)
    println(b)
    val c = if (n == 0) mutableListOf("a") else when (n) { 1 -> mutableListOf(); else -> mutableListOf() }
    c.add("b")
    println(c)
    val d = when (n) { 0 -> mapOf(1 to "x"); else -> if (n == 1) emptyMap() else emptyMap() }
    println(d)
    val e = if (n == 0) listOf(1) else if (n == 1) emptyList() else if (n == 2) emptyList() else listOf(3)
    println(e.sum())
    val f = if (n == 0) id(1) else if (n == 1) id(2) else id(3L)
    println("$f ${(f as Any).javaClass.simpleName}")
    val g = (listOf(1) + 2) ?: emptyList()
    println(g)
}

fun main() {
    for (n in 0..3) lists(n)
}
