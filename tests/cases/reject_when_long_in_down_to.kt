// REJECT: type mismatch
fun f(x: Long) = when (x) { in 9 downTo 1 -> 1; else -> 0 }

fun main() {}
