// REJECT: nullable
// The break in the lambda leaves the loop after an assignment that can make x null.
class S(val n: Int) { operator fun times(o: Int): S? = null }
fun main() {
    var x: S? = null
    x = S(1)
    while (true) {
        x *= 1
        run { break }
    }
    println(x.n)
}
