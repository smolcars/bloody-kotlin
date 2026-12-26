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
fun main() {
    with(C() as I) { println("${f()} ${"".f()} $p ${"".p}") }
    with(C()) { println(p) }
}
