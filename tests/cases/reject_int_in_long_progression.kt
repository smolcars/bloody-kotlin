// REJECT: type inference failed
// The only contains takes an element of the progression.

fun main() {
    val long = 7L
    println(3 + long.toInt() in long downTo 0)
}
