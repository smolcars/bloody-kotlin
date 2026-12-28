// Unlike `1u + 2u`, `1u.inv()` is a UInt at once.

fun <T> pick(a: T, b: T): T = a
fun <T> id(x: T): T = x

fun main() {
    val on = "".isEmpty()
    val long = 9uL
    println(pick(1u.inv(), long))
    val a = if (on) 1u.inv() else 1
    println(a)
    println(id(1u.and(3u).inv()))
    val b = if (on) id(1u.inv()) else long
    println(b)
}
