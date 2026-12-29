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
