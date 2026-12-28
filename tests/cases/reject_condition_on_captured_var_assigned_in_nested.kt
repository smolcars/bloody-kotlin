// A nested lambda that assigns the var makes the smart cast unstable.
// REJECT: calls are allowed on a nullable receiver
class S(val n: Int)
fun twice(f: (Int) -> Unit) { f(1); f(2) }
fun main() { var s: S? = null; twice { val same = s != null; twice { s = null }; if (same) println(s.n) } }
