// REJECT: suspend
// A function of the program that takes the call isn't left out because the call has another error.
suspend fun arrayOf(vararg x: Int): Array<Int> = Array(x.size) { x[it] }

fun main() = println(arrayOf(1, 2).size)
