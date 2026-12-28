// REJECT: ambiguity
fun f(l: Long): Boolean = l >= null!!
fun main() { println(f(1)) }
