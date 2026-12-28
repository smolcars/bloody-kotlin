// REJECT: type mismatch
// The overload is chosen without the expected type, though that of the other one fits.

fun <T> id(x: T): T = x
fun <T> orNull(x: T): T? = x
fun size(x: Long): Int = 1
fun size(x: Any): String = "any"
fun <T> both(x: Long, y: T): List<T> = listOf(y)
fun <T> both(x: Any, y: T): Set<T> = setOf(y)

fun main() {
    val longs: List<Long> = both(id(orNull(-3) ?: 0), 1)
    println(longs)
    val text: String = size(id(orNull(-3) ?: 0))
    val set: Set<Int> = both(id(orNull(-3) ?: 0), 1)
    println(text + set)
}
