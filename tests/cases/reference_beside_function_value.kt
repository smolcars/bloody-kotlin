// REJECT: ambigu
interface X
interface Y
object Z : X, Y
fun X.d(): Int = 7
fun Y.d(): Long = 8
fun <T> same(a: T, b: T) { println("same") }
fun fi(): Int = 1
fun main() { val v: () -> Int = ::fi; same(v, Z::d) }
