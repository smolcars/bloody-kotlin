// REJECT: ambiguity
fun f(): Int = 1 + (null ?: null!!)
fun main() = println(f())
