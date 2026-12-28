// REJECT: ambiguity
fun f(): Boolean = 1 < (null ?: TODO())
fun main() = println(f())
