// REJECT: type mismatch
fun f(s: Int?): Int { val x: Int = s ?: return "a"; return x }
fun main() { println(f(1)) }
