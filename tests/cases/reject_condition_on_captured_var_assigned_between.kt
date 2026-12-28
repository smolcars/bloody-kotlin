// An assignment between the condition and the read ends the smart cast.
// REJECT: nullable receiver
class S(val n: Int)
fun twice(f: (Int) -> Unit) { f(1); f(2) }
fun main() { var s: S? = null; twice { val same = s != null; s = null; if (same) println(s.n) } }
