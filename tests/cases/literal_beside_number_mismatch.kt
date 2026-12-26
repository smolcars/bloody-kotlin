// REJECT: Int
fun f(n: Int?, l: Long) = l == (n ?: 0)
fun main() = println(f(1, 1L))
