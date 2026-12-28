// x = x - 1 must have x's declared type, whatever a loop's smart cast is.
// REJECT: P?
class P(val n: Int) { operator fun minus(o: Int): P? = if (n > o) P(n - o) else null }
fun main() { var x: Any = P(1); x = P(2); while (x.n < 9) { x -= 3 }; println(x) }
