// NAMES:
class I
operator fun I.invoke(): E = E()
class E
val E.component1: I get() = I()
val E.component2: I get() = I()
fun f(e: E) {
    val [x, y] = e
    val (x2, y2) = e
}
