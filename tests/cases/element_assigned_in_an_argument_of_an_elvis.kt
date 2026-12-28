// The left side of an elvis can be checked a second time, with the lambdas inside its arguments. The index of an
// assignment to an element then has its type already.

fun <T> nothing(x: Any?): List<T>? = null

fun next(from: IntArray): Int = from[0]++

fun main() {
    val list = mutableListOf(1, 2)
    val a = nothing(run { list[0] += 5; "" }) ?: listOf(1)
    val b = nothing(run { list[1]++; "" }) ?: listOf(2L)
    println("$list $a $b")

    val calls = intArrayOf(0)
    val array = longArrayOf(1, 2, 3)
    val c = nothing(run { array[next(calls)] += 5L; array[next(calls)]--; "" }) ?: listOf('c')
    println("${array.toList()} ${calls[0]} $c")

    val map = hashMapOf("a" to "x")
    val d = nothing(run { map["a"] += "y"; val old = calls[calls.size - 1]++; old }) ?: listOf(null)
    println("$map ${calls[0]} $d")
}
