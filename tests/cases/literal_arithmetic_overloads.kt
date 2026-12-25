fun by(x: Long) = println("long $x")
fun by(x: String) = println("string")
fun <T> gen(x: Long, t: T) = println("long $x")
fun <T> gen(x: String, t: T) = println("string")
fun any(x: Long) = println("long $x")
fun any(x: Any) = println("any $x")
fun int(x: Long) = println("long $x")
fun int(x: Int) = println("int $x")
class A(val x: Long) { constructor(s: String) : this(1L) }
class M { fun by(x: Long) = println("member $x"); fun by(x: String) = println("string") }
fun main() {
    by(1 + 2); by(60 * 1000); by(-(3)); by(2.plus(3)); by((5 + 6)); by(1 shl 4); by(-5)
    gen(3 * 4, "s"); gen(-5, "s")
    any(1 + 2); any(-5)
    int(1 + 2); int(4000000000 - 1)
    println(A(5 * 6).x)
    M().by(1 + 2)
    with(M()) { by(3 * 4) }
}
