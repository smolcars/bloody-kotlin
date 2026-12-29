// CASE: a member that isn't there in a lambda that is checked again with the left side of an elvis
// NAMES:
fun <T> nothing(x: Any?): List<T>? = null
fun main() {
    val map = hashMapOf("a" to "x")
    val calls = intArrayOf(0)
    val a = nothing(run { map["a"] += "y"; val old = calls[calls.unknown - 1]++; old }) ?: listOf(null)
    val b = nothing(run { val old = calls[calls.unknown - 1]++; old }) ?: listOf(null)
}
// CASE: arguments of another type in such a lambda
// NAMES:
fun <T> nothing(x: Any?): List<T>? = null
fun next(from: LongArray): Int = from.size
fun main() {
    val calls = intArrayOf(0)
    val array = longArrayOf(1, 2, 3)
    val c = nothing(run { array[next(calls)] += 5L; array[next(calls)]--; "" }) ?: listOf('c')
}
