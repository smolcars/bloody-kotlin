// REJECT: ambiguity
// A value that never exists fits every plus of an Int.
fun f(): Int { val x = 1 + TODO(); return x }
fun main() { println(f()) }
