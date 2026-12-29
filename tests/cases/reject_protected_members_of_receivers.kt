// CASE: named after this
// REJECT: it is protected in 'Base'
// REJECT: the setter is protected in 'Base'
open class Base {
    protected fun f() = 1
    protected var p = 1
    var s = 1
        protected set
}
class Derived : Base() {
    fun a(b: Base) = with(b) { this.f() }
    fun b(b: Base) = with(b) { this.p }
    fun c(b: Base) { with(b) { this.p = 1 } }
    fun d(b: Base) { with(b) { s = 1 } }
    fun e(b: Base) { with(b) { s++ } }
    fun Base.g() = this.f()
    fun Base.h() = this@h.p
    fun i(d: Derived) = with(d) { this.f() + this.p }
    fun j(d: Derived) { with(d) { s = 2; this.s = 2 } }
    fun k(b: Base) { with(b) { p += 1; p++ } }
}
fun main() {}
// CASE: without another one
// REJECT: it is protected in 'Base'
open class Base { protected fun f() = 1; protected val p = 1 }
fun a(b: Base) = with(b) { f() }
fun b(b: Base) = with(b) { p }
fun Base.c() = f() + p
fun main() {}
