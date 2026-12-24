class List<T>(val value: T, val next: List<T>? = null)
fun <T> List<T>.change(transform: (T) -> T) = List<T>(transform(value), null)
fun main() { check(List(1).change { it + 1 }.value == 2) }
