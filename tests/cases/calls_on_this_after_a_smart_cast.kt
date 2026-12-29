// Calls of a function by its name alone in a class whose `this` is smart cast to another type with functions of that name.
// CASE: private functions, overrides and overloads beside those of the other type
// FILE: Main.kt
interface I { fun f() = "I"; fun h(x: Any) = "Ih"; val v get() = "Iv" }
interface J { fun k(x: Int) = "Jk" }
open class S {
    private fun f() = "S"
    private fun h(x: String) = "Sh"
    private val v = "Sv"
    private fun k(x: Any) = "Sk"
    open fun o(): Any = "So"
    open fun q(x: Any) = "Sq"
    fun self() = if (this is C) f() + h("") + h(1) + v else "no"
    fun selfThis() = if (this is C) this.f() + this.h("") + this.h(1) + this.v else "no"
    fun ofI() = if (this is I) f() + h("") + v else "no"
    fun ofIThis() = if (this is I) this.f() + this.h("") + this.v else "no"
    fun ofJ() = if (this is J) k(1) + k("") else "no"
    fun over() = if (this is C) o().length else 0
    fun load() = if (this is C) q("") + q(1) else "no"
    fun loadThis() = if (this is C) this.q("") + this.q(1) else "no"
    fun S.ext() = if (this is C) f() + h("") + h(1) + v else "no"
    fun runExt() = ext()
    fun lambda() = if (this is C) run { f() + h("") } else "no"
    fun applied() = with(this) { if (this is C) f() + h("") + v else "no" }
    fun whenC() = when (this) { is C -> f() + h("") + v; else -> f() }
}
class C : S(), I, J {
    override fun o(): String = "Co"
    fun q(x: String) = "Cq"
}
fun main() {
    val c = C()
    println(c.self()); println(c.selfThis()); println(c.ofI()); println(c.ofIThis()); println(c.ofJ()); println(c.over())
    println(c.load()); println(c.loadThis()); println(c.runExt()); println(c.lambda()); println(c.applied()); println(c.whenC()); println(S().whenC())
}
// CASE: functions with default values, of the top level and of inner classes
// FILE: Main.kt
open class S {
    protected open fun f(x: Any = "d"): Any = "Sf$x"
    fun g(x: CharSequence) = "Sg"
    private fun priv() = "Sp"
    fun one() = if (this is C) f() else "no"
    fun two() = if (this is C) g("") + g(StringBuilder()) else "no"
    fun three() = if (this is C) priv() + this.priv() else "no"
    fun four() = if (this is D) f("x").length + priv().length else 0
    fun five() = if (this is C) top(1) + top("") else "no"
    fun top(x: String) = "Stop"
    inner class In { fun a() = if (this@S is C) f().toString() + g("") + priv() + priv2() else "no" }
}
fun top(x: Any) = "top"
open class C : S() {
    fun g(x: String) = "Cg"
    fun priv() = "Cp"
    fun priv2() = "Cp2"
    fun top(x: Int) = "Ctop"
}
class D : C() {
    public override fun f(x: Any): String = "Df$x"
}
sealed class T {
    fun name() = when (this) { is A -> n(); is B -> n() + m }
    val m = "Tm"
    class A : T() { fun n() = "A" }
    class B : T() { fun n() = "B"; }
}
fun main() {
    for (s in listOf(S(), C(), D())) {
        println(s.one()); println(s.two()); println(s.three()); println(s.four()); println(s.five()); println(s.In().a())
    }
    println(T.A().name() + T.B().name())
}
