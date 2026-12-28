// REJECT: infer
// A function of the program that takes the call isn't left out because its type parameter can't be inferred.
fun <T> intArrayOf(vararg x: Int): List<T> = emptyList()

fun main() {
    val a = intArrayOf(1, 2)
}
