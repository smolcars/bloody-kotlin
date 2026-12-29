// kotlinc keeps the smart cast of `x` after a lambda in a branch that assigns `null`, so `y` is null.
fun <T> later(f: () -> T): T = f()

fun branch(c: Boolean): Any? {
    var x: String? = "s"
    if (x == null) return 0
    val z = if (c) run { x = null; 1 } else 2
    val y = x
    return listOf(z, y)
}

fun elvis(a: Int?): Any? {
    var x: String? = "s"
    if (x == null) return 0
    val z = a ?: run { x = null; 1 }
    return listOf(z, x)
}

fun main() {
    println(branch(true))
    println(branch(false))
    println(elvis(null))
    println(elvis(1))
}
