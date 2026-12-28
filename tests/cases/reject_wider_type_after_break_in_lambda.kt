// REJECT: unresolved reference
// The break in the lambda leaves the loop after x can have become another type.
class A(val n: Int) { operator fun plus(o: Int): Any = "x" }
fun main() {
    var x: Any = 1
    x = A(1)
    for (i in 0..1) {
        x += 1
        run { break }
    }
    println(x.n)
}
