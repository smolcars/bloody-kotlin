// A superclass's private member neither implements an interface's default
// member nor weakens it.
interface I {
    fun f() = 1
    fun String.f() = 2
    val p get() = 3
    val String.p get() = 4
}
open class P {
    private fun f() = 7
    private fun String.f() = 7
    private val p = 7
    private val String.p get() = 7
}
class C : P(), I
// S has the bridges to I's defaults, which T then finds.
open class S : P(), I
class T : S()
// A private member of a generic one's own types isn't its bridge's target.
interface G<T> {
    fun f(t: T) = "G"
    val T.p: String get() = "Gp"
}
interface H<T> : G<T> { override fun f(t: T) = "H" }
open class Q {
    private fun f(s: String) = "Q"
    private val String.p: String get() = "Qp"
}
class D : Q(), G<String>
class E : Q(), H<String>
fun main() {
    println("${D().f("")} ${E().f("")}")
    for (g in listOf<G<String>>(D(), E())) with(g) { println("${f("")} ${"".p}") }
    with(C() as I) { println("${f()} ${"".f()} $p ${"".p}") }
    with(T() as I) { println("${f()} ${"".f()} $p ${"".p}") }
    with(C()) { println(p) }
}
