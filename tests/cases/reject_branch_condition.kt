// REJECT: Boolean
fun f(s: String): Int = if (s) 1 else 2
fun main() { println(f("")) }
