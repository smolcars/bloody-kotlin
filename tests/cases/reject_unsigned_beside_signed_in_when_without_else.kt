// REJECT: inferred type is UInt but Int was expected
fun f(i: Int) { when (i) { 1 -> 1u; 2 -> 300 } }
fun main() { f(1) }
