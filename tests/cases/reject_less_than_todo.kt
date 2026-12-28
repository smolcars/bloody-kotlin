// REJECT: ambiguity
// A value that never exists fits every compareTo of an Int.
fun f(): Boolean = 1 < TODO()
fun main() { println(f()) }
