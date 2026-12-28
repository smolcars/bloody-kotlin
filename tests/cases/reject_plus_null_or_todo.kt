// REJECT: ambiguity
fun f(): Int = 1 + (null ?: TODO())
fun main() = println(f())
