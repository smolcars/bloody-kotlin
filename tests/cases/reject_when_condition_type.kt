// REJECT: incompatible types
fun f(x: Int) = when (x) { "a" -> 1; else -> 2 }
fun main() { println(f(1)) }
