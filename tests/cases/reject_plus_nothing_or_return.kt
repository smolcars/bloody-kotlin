// REJECT: ambiguity
fun f(n: Nothing?): Int { return 1 + (n ?: return 5) }
fun main() = println(f(null))
