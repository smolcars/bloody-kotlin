// The lambda may run again, so an assignment after the read makes the smart cast unstable.
// REJECT: smart cast to
class S(val n: Int)
fun twice(f: (Int) -> Unit) { f(1); f(2) }
fun main() { var s: S? = null; twice { val same = s != null; if (same) println(s.n); s = S(it) } }
