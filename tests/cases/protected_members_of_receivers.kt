// CASE: of a receiver on which they aren't visible
open class Base(val n: String) {
    protected open fun f() = n
    protected open val p get() = n
    protected var v = n
    protected fun String.e() = n
    protected val String.q get() = n
    fun a(d: Derived) = with(d) { f() }
    fun b(d: Derived) = with(d) { p }
    fun c(b: Base) = with(b) { f() + p + v }
    fun Derived.d() = f() + p
    fun Base.e() = f() + p
    fun both(d: Derived, b: Base) = d.d() + b.e()
}
open class Derived(n: String) : Base(n) {
    override fun f() = "D" + n
    override val p get() = "D" + n
    fun Base.g() = f() + p + v
    fun Derived.h() = f() + p + v
    fun i(b: Base, d: Derived) = b.g() + d.h()
    inner class Inner {
        fun j(b: Base) = with(b) { f() + p + v }
        fun Base.k() = f() + p
        fun l(b: Base) = b.k()
    }
    fun m(b: Base) = object { fun n() = with(b) { p } }.n()
    fun o(b: Any) = with(b) { if (this is Base) p else "no" }
    fun r(b: Any) = with(b) { if (this is Derived) p else "no" }
    fun w(b: Base): String { with(b) { v = "set"; v += "!" }; return v }
    fun x(b: Base) = with(b) { "".e() + "".q }
    fun lambda(b: Base) = with(b) { { v + p } }()
}
class Companion(n: String) { companion object : Base("companion"); fun a(b: Base) = with(b) { f() + p + v + "".e() } }
fun main() {
    val b = Base("b"); val d = Derived("d"); val c = Base("c"); val e = Derived("e")
    println(b.a(d)); println(b.b(d)); println(b.c(c)); println(b.both(d, c)); println(d.i(b, e))
    println(d.Inner().j(b)); println(d.Inner().l(b)); println(d.m(b)); println(d.o(b)); println(d.r(e)); println(d.x(b)); println(d.lambda(b))
    println(d.w(b)); println(b.c(b)); println(Companion("").a(b))
}
// CASE: whose property is invoked
open class Base(val n: String) { protected val g = { n } }
class Derived(n: String) : Base(n) { fun a(b: Base) = with(b) { g() } }
fun main() = println(Derived("d").a(Base("b")))
// CASE: beside visible ones of the class that are invoked
class P(val n: String) { private val g = { n } 
  private fun h() = n }
class Q(val m: String) { val g = { m }; fun h() = m; fun a(p: P) = with(p) { g() + h() } }
fun main() = println(Q("q").a(P("p")))
// CASE: whose private property gives way to one at top level
open class Base(val n: String) { protected val g = { n } }
val g = { "top" }
class Derived(n: String) : Base(n) { class N { fun a(b: Base) = with(b) { g() } } }
class P(val n: String) { private val g = { n } }
fun main() { println(Derived.N().a(Base("b"))); with(P("p")) { println(g()) } }
// CASE: that give way to functions imported from an object
import O.f
import O.gg
object O { fun f() = "O"; fun gg(x: Int) = "gg$x" }
open class Base { protected fun f() = "b"; protected fun gg(x: Int) = "b$x" }
class Derived : Base() { class N { fun a(b: Base) = with(b) { f() + gg(1) } } }
fun main() = println(Derived.N().a(Base()))
// CASE: that give way to a property at top level and a constructor
val f = { "top" }
open class Base { protected fun f() = "b"; protected fun K(b: () -> String) = "bk" }
class K(val b: () -> String)
class Derived : Base() { class N { fun a(b: Base) = with(b) { f() }; fun c(b: Base) = with(b) { K { "x" } } } }
fun main() { println(Derived.N().a(Base())); println((Derived.N().c(Base()) as K).b()) }
// CASE: that a reference passes over
fun f(x: Int) = "top$x"
open class Base { protected fun f() = "b" }
class Derived : Base() { class N { fun a(b: Base) = with(b) { ::f } } }
fun main() { val r: (Int) -> String = Derived.N().a(Base()); println(r(3)) }
// CASE: that override one of the class around the code
open class Base(val n: String) {
    protected open val p get() = n
    fun f(d: Derived) = with(d) { p }
}
open class Derived(n: String) : Base(n) { override val p get() = "D" + n }
fun main() = println(Base("b").f(Derived("d")))
