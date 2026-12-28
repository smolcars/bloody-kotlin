// The type expected of a generic call isn't one of its argument's branches: the inner
// `if`, of which one branch never ends, stays a Long.
fun <T> id(x: T): T = x
fun <T, R> both(a: T, b: R, f: (T, R) -> T): T = f(a, b)

fun inner(c: Boolean, d: Boolean, long: Long): Long? {
    val x: Long? = id(if (c) long else if (d) throw IllegalStateException("d") else 3)
    return x
}

fun nested(c: Boolean, long: Long): Long? {
    var x: Long? = null
    x = both(try { if (c) long else error("no") } catch (e: Exception) { try { error("") } catch (e: Exception) { -3 } }, 1) { y, _ -> y }
    return x
}

fun main() {
    println("${inner(true, true, 7)} ${inner(false, false, 7)}")
    println("${nested(true, 7)} ${nested(false, 7)}")
}
