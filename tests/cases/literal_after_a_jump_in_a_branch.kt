// The Long after the return is never the value of its branch.
fun value(a: Boolean, b: Boolean): Number? {
    val x: Number? = if (a) 1 else if (b) return null else { return null; 2L }
    val y: Number? = when { a -> 3; else -> { return x; 4L } }
    val z: Number? = try { 5 } catch (e: Exception) { throw e; 6L }
    println("${x?.javaClass} $x ${y?.javaClass} $y ${z?.javaClass} $z")
    return z
}

fun main() {
    println(value(true, false))
    println(value(false, true))
    println(value(false, false))
}
