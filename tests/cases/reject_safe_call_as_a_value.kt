// REJECT: type mismatch: inferred type is
// The list has a null if the receiver is one.

fun <T> List<T>.firstOr(other: T): T = firstOrNull() ?: other
fun <T> two(a: T, b: T): List<T> = listOf(a, b)

fun main() {
    val list: List<Int>? = null
    val values: List<Int> = two(list?.firstOr(2), 1)
    println(values)
}
