// REJECT: 'else' branches
fun f(c: Boolean): Int { val x: Int = if (c) 1; return x }
fun main() { println(f(true)) }
