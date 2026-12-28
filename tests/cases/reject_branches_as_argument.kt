// REJECT: type mismatch
fun take(x: Int) = x
fun f(c: Boolean, l: Long) = take(if (c) l else 1)
fun main() { println(f(true, 1)) }
