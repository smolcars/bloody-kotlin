// A condition from outside the lambda says nothing about the var inside it.
// REJECT: nullable receiver
class S(val n: Int)
fun twice(f: (Int) -> Unit) { f(1); f(2) }
fun main() { var s: S? = null; val same = s != null; twice { if (same) println(s.n); s = S(it) } }
