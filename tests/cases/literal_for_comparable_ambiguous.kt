// REJECT: ambiguous call
fun f(x: Comparable<UByte>) = "comparable"
fun f(x: UInt) = "uint"
fun main() = println(f(1u))
