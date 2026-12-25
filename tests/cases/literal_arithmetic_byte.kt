// REJECT: candidates
fun by(x: Byte) = println("byte $x")
fun by(x: String) = println("string")
fun main() = by(1 + 2)
