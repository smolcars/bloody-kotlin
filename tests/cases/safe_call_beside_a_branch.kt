// A safe call of a generic function can be null, wherever the calls around it get their types.

fun <T> List<T>.firstOr(other: T): T = firstOrNull() ?: other
fun <T> id(x: T): T = x
fun <T> two(a: T, b: T): List<T> = listOf(a, b)

fun show(list: List<Int>?, on: Boolean) {
    val a = id(list?.firstOr(2))
    println(a)
    val b = if (on) list?.firstOr(2) else 1
    println(b)
    println(id(list?.firstOr(2)) ?: 9)
    val c = try { list?.firstOr(2) } catch (e: Exception) { 1 }
    println(c)
    println(two(list?.firstOr(2), 1))
    val d: Int? = id(if (on) list?.firstOr(3) else null)
    println(d)
    println(id(list?.firstOr(2) ?: 7))
    println((if (on) list?.firstOr(2) else 5)!!)
}

fun main() {
    show(listOf(4), true)
    show(emptyList(), true)
    show(emptyList(), false)
    try {
        show(null, true)
    } catch (e: NullPointerException) {
        println("null!!")
    }
}
