// CASE: in assignments
// REJECT: on a nullable receiver of type A?
// REJECT: it is private in 'A'
class A { var y = 1; private var z = 1; private val r = 1 }
fun f(a: A?) {
    with(a) {
        y = 2
        y++
        y += 1
        y
        z = 2
        z
        z++
        r
    }
}
fun main() {}
