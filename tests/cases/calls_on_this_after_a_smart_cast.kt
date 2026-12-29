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
    fun ofI() = if (this is I) f() + h(1) + v else "no"
    fun ofIThis() = if (this is I) this.f() + this.h(1) + this.v else "no"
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
// CASE: the most specific function of the declared type and of the one of a smart cast
// FILE: Main.kt
interface Loud {
    fun say(x: Any) = "loud"
    fun log(x: CharSequence) = "Llog"
    fun n(x: Long) = "Ln"
    fun z(x: Any, y: Int = 0) = "Lz"
    fun nn(x: Any?) = "Lnn"
    fun g(x: Int = 1) = "Lg"
    fun <T> any(x: T) = "Lany"
}
abstract class Node {
    fun say(x: String) = "node"
    open fun log(x: String) = "Nlog"
    fun n(x: Int) = "Nn"
    fun z(x: Any) = "Nz"
    fun nn(x: String) = "Nnn"
    internal fun g() = "Ng"
    private fun any(x: String) = "Nany"
    fun a() = if (this is Loud) say("") + say(1) + log("") + log(StringBuilder()) + n(1) + n(1L) + z(1) + nn("") + nn(null) + g() + g(2) + any("") + any(1) else "n"
    fun b() = if (this is Loud) this.say("") + this.say(1) + this.log("") + this.n(1) + this.z(1) + this.nn("") + this.g() + this.any("") + this.any(1) else "n"
    fun c() = when (this) { is Loud -> say(""); else -> "n" }
    fun d(): String { this as Loud; return say("") }
    fun e() = (this as? Loud)?.let { say("") } ?: "n"
    fun Node.f() = if (this is Loud) say("") + n(1) else "n"
    fun g1() = f()
}
class Leaf : Node(), Loud { override fun log(x: String) = "leaf" }
fun q(a: Node) = if (a is Loud) a.say("") + a.say(1) + a.n(1) else "n"
fun r(a: Loud) = if (a is Node) a.say("") + a.say(1) + a.n(1) else "n"
fun s(a: Node) = with(a) { if (this is Loud) say("") else "n" }
fun t(a: Any) = if (a is Loud && a is Node) a.say("") + a.log("") else "n"
fun u(a: Node?) = if (a is Loud) a.say("") + a?.say("") else "n"
fun Node.w() = if (this is Loud) say("") else "n"
fun Loud.y() = if (this is Node) say("") else "n"
fun z(a: Node) = if (a is Loud) with(a) { say("") } else "n"
fun <T> both(a: T) where T : Node, T : Loud = a.say("") + a.say(1)
fun main() {
    val l = Leaf()
    println(l.a()); println(l.b()); println(l.c() + l.d() + l.e() + l.g1())
    println(q(l)); println(r(l)); println(s(l)); println(t(l)); println(u(l)); println(l.w() + l.y() + z(l)); println(both(l))
}
// CASE: overloads of a superclass and of the class that this is smart cast to
// FILE: Main.kt
open class S {
    private fun nul(x: String) = "Snul"
    private fun sub(x: String) = "Ssub"
    private fun gen(x: Int) = "Sgen"
    fun pub(x: String) = "Spub"
    private fun two(x: Int, y: Int = 1) = "Stwo"
    open fun over(x: String) = "Sover"
    fun a() = if (this is C) nul("a") + sub("a") + gen(1) + pub("a") + two(1) + over("") else "n"
    fun b() = if (this is C) this.nul("a") + this.sub("a") + this.gen(1) + this.pub("a") + this.two(1) + this.over("") else "n"
    fun c(s: S) = if (s is C) s.nul("a") + s.nul(null) + s.sub("a") + s.sub(1) + s.gen(1) + s.gen("") else "n"
    fun d(s: S) = if (s is C) listOf(1).map { s.nul("a") + s.sub("a") } else listOf()
}
class C : S() {
    fun nul(x: String?) = "Cnul"
    fun sub(x: Any) = "Csub"
    fun <T> gen(x: T) = "Cgen"
    fun pub(x: Any) = "Cpub"
    fun two(x: Int) = "Ctwo"
    override fun over(x: String) = "Cover"
    fun over(x: Any) = "Cany"
}
fun main() { val c = C(); println(c.a()); println(c.b()); println(c.c(c)); println(c.d(c)) }
// CASE: private properties beside those of the type of a smart cast
// FILE: Main.kt
interface I { var n: Int; val l: MutableList<Int>; val f: () -> String get() = { "If" }; val pl: String get() = "Ipl" }
open class S {
    private var n = 1
    private val l = mutableListOf(1)
    private var arr = intArrayOf(1)
    private var nn: String? = "abc"
    private val f: () -> String = { "Sf" }
    private val pl = "Spl"
    fun a() { if (this is C) { n = 5; println(n) }; println(n); println((this as C).n) }
    fun b() { if (this is C) { n++; println(n); n += 3; println(n); println(n++); println(--n) }; println(n) }
    fun c() { if (this is C) { l.add(9); l += 8; println(l) }; println(l) }
    fun d() { if (this is C) { if (nn != null) println(nn!!.length); nn = "de"; println(nn?.length) }; println(nn) }
    fun e() { if (this is C) { val q = { n }; println(q()); arr[0]++; println(arr[0]); println(::n.get()); println(this::n.get()) } }
    fun g() { if (this is C) { this.n = 7; println(this.n + n); n = 8; println(this.n + this.l.size) } }
    fun h() = if (this is C) f() + this.f() + f.invoke() + pl + this.pl else "n"
    fun i() = if (this is C) { val q = f; q() } else "n"
}
class C : S(), I {
    override var n = 100
    override val l = mutableListOf(100)
    val arr = intArrayOf(100)
    var nn: String? = null
}
fun main() { C().a(); C().b(); C().c(); C().d(); C().e(); C().g(); println(C().h()); println(C().i()) }

// CASE: private properties with accessors, beside those of the type of a smart cast
// FILE: Main.kt
import kotlin.reflect.KProperty
class D(var v: String) {
    operator fun getValue(a: Any?, p: KProperty<*>) = v
    operator fun setValue(a: Any?, p: KProperty<*>, x: String) { v = "$x of ${p.name}" }
}
open class S(private val e: String) {
    private val a by lazy { "Sa" }
    private val b: String get() = "Sb"
    private var c: String by D("Sc")
    private var d = "Sd"
        set(v) { field = "S$v" }
    fun f() {
        if (this is C) {
            c = "1"
            d = "2"
            println(a + b + c + d + e)
            println(this.a + this.b + this.c + this.d + this.e)
        }
        println(a + b + c + d + e)
    }
}
class C : S("Se") {
    val a = "Ca"
    val b by lazy { "Cb" }
    var c = "Cc"
    var d: String by D("Cd")
    val e get() = "Ce"
}
fun main() { C().f() }

// CASE: members of the type of a smart cast, beside those of the companion object
// FILE: Main.kt
open class L {
    fun f() = if (this is M) a(1) + b("") + c(1) + d(1) + e<Int>(1) + g { } + h else "L"
    fun k() = if (this is M && this is I) a("") + i(1) else "L"
    fun m() = if (this is M) this.h + h.length else "L"
    fun n() { if (this is M) { v = 5; v += 2; println(v); println(Companion.v) } }
    inner class In { fun f() = if (this@L is M) a(1) + h else "L" }
    companion object {
        fun a(x: Int) = "co "
        fun b(x: Any) = "co "
        fun c(x: Int) = "co "
        fun d(x: Int, y: Int = 1) = "co "
        fun <T> e(x: T) = "co "
        fun g(f: () -> Unit) = "co "
        fun i(x: Int) = "co "
        val h = "co "
        var v = 1
    }
}
interface I { fun i(x: Int) = "I " }
class M : L(), I {
    fun a(x: Int) = "M "
    fun a(x: String) = "Ms "
    fun b(x: Int) = "M "
    private fun c(x: Int) = "M "
    fun d(x: Long) = "M "
    fun <T> e(x: T) = "M "
    fun g(f: () -> Unit) = "M "
    val h = "M "
    var v = 1
}
fun main() { println(M().f()); println(M().k()); println(M().m()); M().n(); println(M().In().f()) }
// CASE: functions that the code can't call or that don't take the arguments, before those of the companion object
// FILE: Main.kt
fun <T> id(x: T) = x
open class L {
    fun t() = if (this is M) c(1) else "L"
    fun a() = if (this is M) a(id(1.0)) + b(id(1.0)) else "L"
    fun d() = if (this is M) d(id(1.0)) + e(id(1.0)) + d(1) else "L"
    fun e(x: String) = "L "
    companion object {
        fun c(x: Int) = "co "
        fun a(x: Double) = "co "
        fun b(x: Double) = "co "
        fun d(x: Double) = "co "
        fun e(x: Double) = "co "
    }
}
open class M : L() {
    protected fun c(x: Int) = "M "
    fun a(x: Int) = "M "
    fun d(x: Int) = "M "
    fun e(x: Int) = "M "
    fun b(x: Any) = "M "
    open class In : M() { fun n(m: M) = if (this is Deep) c(1) else "In" }
}
class Deep : M.In()
fun main() { println(M().t() + M().a() + M().d() + Deep().n(M())) }
// CASE: functions whose results differ, and the call of a private value
// FILE: Main.kt
interface Loud {
    fun o(): Any
    fun n(): String?
    fun w(): String
    fun p(x: Any) = "loud"
}
abstract class Named {
    fun o(): String = "named"
    fun n(): String = "n"
    open fun w(): Any = "w"
    fun t() = if (this is Loud) o().length + n().length + this.o().length + w().toString().length else 0
}
class Both : Named(), Loud { override fun w() = "both" }
fun a(x: Named) = if (x is Loud) x.o().length + x.n().length + x.w().length else 0
fun b(x: Loud) = if (x is Named) x.o().length + x.n().length + x.w().length else 0
fun c(x: Any) = if (x is Loud && x is Named) x.o().length + x.n().length + x.w().length else 0
fun d(x: Any) = if (x is Named && x is Loud) x.o().length + x.n().length + x.w().length else 0
fun <T> e(x: T) where T : Loud, T : Named = x.o().length + x.n().length + x.w().length
fun <T> f(x: T) where T : Named, T : Loud = x.o().length + x.n().length + x.w().length

open class Node {
    private fun p(x: String) = "node"
    private fun q(x: Int) = "node"
    fun <T> f(t: T) where T : Hum, T : Node = t.p("") + t.q(1)
    fun <T> g(t: T) where T : Node, T : Hum = t.p("") + t.q(1)
    fun h(a: Any) = if (a is Hum && a is Node) a.p("") + a.q(1) else "n"
    fun i(a: Any) = if (a is Node && a is Hum) a.p("") + a.q(1) else "n"
    fun j(a: Hum) = if (a is Node) a.p("") + a.q(1) else "n"
    fun k(a: Node) = if (a is Hum) a.p("") + a.q(1) else "n"
    fun l(a: Hum?) = if (a is Node) a?.p("") else "n"
}
interface Hum {
    fun p(x: Any) = "hum"
    fun q(x: Any) = "hum"
}
class Leaf : Node(), Hum

// A private function has no part in choosing the result.
open class P {
    private fun p(x: String): String = "P"
    fun t(p: P) = if (p is Q) p.p("") else "n"
}
class Q : P() { fun p(x: String): Any = "Q" }

open class S {
    private val f: () -> String = { "S" }
    private val g = "S"
    fun a(): Any = if (this is C) f() else ""
    fun b(): Any = if (this is C) f else ""
    fun c(): Any = if (this is C) g() else ""
    fun d(): Any = if (this is C) g else ""
}
class C : S() {
    val f: () -> Int = { 1 }
    val g: () -> Int = { 2 }
}
fun main() {
    val both = Both()
    println(listOf(both.t(), a(both), b(both), c(both), d(both), e(both), f(both)))
    val leaf = Leaf()
    println(Node().run { listOf(f(leaf), g(leaf), h(leaf), i(leaf), j(leaf), k(leaf), l(leaf)) })
    println(listOf(C().a(), (C().b() as () -> Any)(), C().c(), (C().d() as () -> Any)(), Q().t(Q())))
}
// CASE: a property written as a member of the type of a smart cast
// FILE: Main.kt
var top = 1
open class A {
    fun f() { if (this is B) { v = 5; v += 2; v++; top = 7; top++; only = 3; only-- } }
    fun g() = if (this is B) listOf(v, top, only, Companion.v) else emptyList()
    companion object { var v = 1 }
}
class B : A() {
    var v = 1
    var top = 1
    var only = 1
}
fun main() {
    val b = B()
    b.f()
    println(b.g())
    println(listOf(b.v, b.top, b.only, A.v, top))
}
// CASE: a private function of a class that can be null
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// FILE: Main.kt
open class S {
    private fun p(x: String) = "S"
    private fun q(x: String) = "S"
    fun t(s: S?) = if (s is C) s.p("a") else "n"
    fun u(s: S) = if (s is C) s.p("a") else "n"
    fun v(s: S?) = if (s is C) s.q("a") else "n"
    fun w(s: S?) = if (s != null && s is C) s.p("a") else "n"
    fun x(s: S?) = if (s is C) s?.p("a") else "n"
    fun <T : S?> y(s: T) = if (s is C) s.p("a") else "n"
    fun z(): String { val s = J.s(); return if (s is C) s.p("a") else "n" }
}
class C : S() { fun p(x: String) = "C" }
// FILE: J.java
public class J { public static S s() { return new C(); } }
// CASE: a value written through a smart cast that can't be
// NAMES:
// FILE: Main.kt
open class A {
    fun f() { if (this is B) { v = 5; w = 3; u = 1 } }
    companion object { var v = 1; var w = 1; var u = 1 }
}
class B : A() {
    val v = 1
    private var w = 2
    var u = 1
        private set
}
// CASE: private functions seen from a nested class, and what a type argument takes
// FILE: Main.kt
open class C {
    private fun f(x: Int) = "C "
    private fun g(x: Int) = "C "
    interface I {
        fun t() = if (this is C) f(1) + this.f(1) else "I"
        fun u() = if (this is D) f(1) else "I"
        fun g(x: Int) = "I "
        fun v() = if (this is C) g(1) + this.g(1) else "I"
        companion object { fun f(x: Int) = "co " }
    }
}
class D : C(), C.I
interface B<T> { fun a(x: T) = "B "; fun b(x: List<T>) = "B " }
open class L {
    fun t() = if (this is M) a(1) + a("") + b(listOf(1)) + b(listOf("")) else "L"
    companion object {
        fun a(x: Int) = "co "
        fun b(x: List<Any>) = "co "
    }
}
class M : L(), B<String>
interface Hum { fun p(x: String) = "hum " }
open class Node {
    private fun p(x: String) = "node "
    fun d(t: Hum) = if (t is Node) t.p("") else ""
    fun e(t: Node) = if (t is Hum) t.p("") else ""
    fun f() = if (this is Hum) p("") + this.p("") else ""
}
class Leaf : Node(), Hum
interface First { fun o(x: String): String = "first" }
interface Wide { fun o(x: Int): Any }
abstract class Narrow { fun o(x: Int): String = "narrow" }
class All : Narrow(), First, Wide
fun <T> f(t: T) where T : First, T : Wide, T : Narrow = t.o(1).length
fun <T> g(t: T) where T : Narrow, T : First, T : Wide = t.o(1).length + t.o("").length
fun h(t: First) = if (t is Wide && t is Narrow) t.o(1).length else 0
fun main() {
    println(D().t() + D().u() + D().v() + M().t())
    val leaf = Leaf()
    println(leaf.d(leaf) + leaf.e(leaf) + leaf.f())
    println(listOf(f(All()), g(All()), h(All())))
}
// CASE: a private function beside one of another type with the same parameters
// NAMES:
// FILE: Main.kt
interface Hum { fun p(x: String) = "hum" }
open class Node {
    private fun p(x: String) = "node"
    fun <T> a(t: T) where T : Hum, T : Node = t.p("")
    fun b(t: Any) = if (t is Hum && t is Node) t.p("") else ""
    fun c(t: Hum?) = if (t is Node) t.p("") else ""
    fun d(t: Hum) = if (t is Node) t.p("") else ""
    fun e(t: Node) = if (t is Hum) t.p("") else ""
    fun f(t: Node?) = if (t is Hum) t.p("") else ""
    fun <T> g(t: T) where T : Node, T : Hum = t.p("")
    fun h(t: Any) = if (t is Node && t is Hum) t.p("") else ""
    fun i(t: Hum) = if (t is Node) t.run { p("") } + with(t) { p("") } else ""
}
// CASE: the function of the smart cast if none is more specific
// FILE: Main.kt
fun <T> id(x: T) = x
interface J { fun k(x: Int?) = "Jk " }
open class S {
    private fun k(x: Any) = "Sk "
    private fun sub(x: String?) = "Ssub "
    fun pub(x: String?) = "Spub "
    fun a() = if (this is J) k(1) + k("") + k(id(1)) else "n"
    fun b() = if (this is J) this.k(1) + this.k("") + this.k(id(1)) else "n"
    fun c(s: S) = if (s is C) s.sub("") + s.sub(null) + s.sub(1) + s.pub("") + s.pub(null) + s.pub(id("")) else "n"
    fun d() = if (this is C) sub("") + sub(null) + sub(id("")) + pub("") + this.pub("") else "n"
}
class C : S(), J {
    fun sub(x: Any) = "Csub "
    fun pub(x: Any) = "Cpub "
}
fun e(s: S) = if (s is C) s.pub("") + s.pub(null) else "n"
fun main() {
    val c = C()
    println(c.a() + c.b())
    println(c.c(c) + c.d() + e(c))
}
// CASE: private properties beside those of a smart cast
// FILE: Main.kt
interface I {
    val v get() = "Iv "
    var w: String
        get() = "Iw "
        set(x) { print("set $x, ") }
    val n get() = 1
}
open class S {
    private var v = "Sv "
    private val w = "Sw "
    private var n = "Sn "
    fun a() = if (this is I) v + this.v + w + this.w else v + this.v
    fun b(s: S) = if (s is I) s.v + s.w + s.n else s.v + s.w + s.n
    fun c() { if (this is I) { w = "1"; this.w = "2"; w += "3" } else { v = "own "; n += "4" } }
    fun d(s: S) { if (s is I) s.w = "5" }
}
class C : S(), I
fun main() {
    val (c, s) = C() to S()
    c.c(); s.c(); c.d(c); s.d(s)
    println()
    println(c.a() + s.a() + c.b(c) + s.b(s))
}
// CASE: private properties of the type of a smart cast, and those of a type parameter
// FILE: Main.kt
interface I {
    val v get() = "Iv "
    var w: String
        get() = "Iw "
        set(x) { print("set $x, ") }
    val f: () -> String get() = { "If " }
}
open class S {
    private var v = "Sv "
    private var w = "Sw "
    private val f: () -> String = { "Sf " }
    fun a(i: I) = if (i is S) i.v + i.w + i.f.invoke() else i.v + i.w + i.f.invoke()
    fun b(i: I) { if (i is S) { i.w = "1"; i.w += "2 " } else i.w = "3" }
    fun c(s: S) = if (s is I) s.f.invoke() + s.v + s.w else s.f.invoke()
    fun <T : S> d(t: T) = if (t is I) t.v + t.w else t.v + t.w
    fun e() = if (this is I) f.invoke() + v else f.invoke()
}
class C : S(), I
class D : I
fun main() {
    val (c, s) = C() to S()
    println(c.a(c) + c.a(D()) + c.c(c) + c.c(s) + c.d(c) + c.d(s) + c.e() + s.e())
    c.b(c); c.b(D())
    println(c.a(c) + c.c(c))
}
// CASE: calls of private values beside those of a smart cast
// FILE: Main.kt
interface I { val f: () -> String get() = { "If " } }
open class S {
    private val f: () -> String = { "Sf " }
    fun a() = if (this is I) f() + this.f() else f()
    fun b(s: S) = if (s is I) s.f() else s.f()
    fun c(i: I) = if (i is S) i.f() else i.f()
    fun <T> d(t: T) where T : S, T : I = t.f()
    fun e(s: S) = if (s is Own) s.f() + s.f.invoke() else ""
    fun f(s: S) = if (s is C) s.f() + s.f.invoke() else ""
    fun g(s: S) = if (s is Other) s.f(1) + s.f() else ""
}
class C : S(), I
class Own : S() { val f: () -> String = { "Of " } }
interface Other { val f: (Int) -> String get() = { "O$it " } }
class Both : S(), Other
fun main() {
    val (c, s) = C() to S()
    println(c.a() + s.a() + c.b(c) + c.b(s) + c.c(c) + c.d(c) + c.e(Own()) + c.f(c) + c.g(Both()))
}
// CASE: private properties that are ambiguous beside those of another type
// NAMES:
// FILE: Main.kt
interface I { val v: String get() = ""; var w: String get() = ""; set(x) {} }
open class S {
    private val v = ""
    private var w = ""
    fun a(s: S?) = if (s is I) s.v.length + s.w.length else 0
    fun b(s: S?) { if (s is I) s.w = "5" }
    fun c(s: Any) = if (s is S && s is I) s.v else ""
    fun <T> d(t: T) where T : S, T : I = t.v
    fun <T> e(t: T) where T : I, T : S { t.w = "" }
    fun f(s: S) = if (s is I) s.run { v } else ""
    fun g(s: S?) = if (s is C) s.v.length else 0
    fun h(s: S?) { if (s is C) s.w = "" }
}
class C : S(), I
// CASE: a private property that is ambiguous in a safe call
// NAMES:
// FILE: Main.kt
interface I { val v: String get() = "" }
open class S {
    private val v = ""
    fun a(s: S?) = if (s is I) s?.v else ""
}
// CASE: arguments that none of the functions takes, and functions of generic classes
// NAMES:
// FILE: Main.kt
interface First { fun o(x: String): String = "first" }
abstract class Narrow { fun o(x: Int): String = "narrow"; fun only(x: Int) = 1 }
fun <T> a(t: T) where T : Narrow, T : First = t.o(null)
fun b(t: Any) = if (t is Narrow && t is First) t.o(null) else ""
fun c(t: First) = if (t is Narrow) t.o(1.0) else ""
fun <T> d(t: T) where T : First, T : Narrow = t.only("")
open class G<T> { fun f(x: T?) = "G"; private fun p(x: T?) = "G"; fun g(s: G<T>) = if (s is H) s.p(null) + s.f(null) else "" }
class H : G<String>() { fun f(x: Any) = "H"; fun p(x: Any) = "H" }
fun h(s: G<String>) = if (s is H) s.f("") else ""
fun i(s: H) = s.f("")
// CASE: functions with the same parameters from several supertypes of the type of a smart cast
// NAMES:
// FILE: Main.kt
interface Base { fun p(x: String?): String }
interface I : Base { fun p(x: Any): String = "Iany" }
open class S : Base {
    override fun p(x: String?) = "S"
    fun a() = if (this is C) p("") else ""
    fun b() = if (this is I) this.p("") else ""
}
class C : S(), I
fun c(s: S) = if (s is C) s.p("") else ""
fun d(s: S) = if (s is I) s.p("") else ""
interface J { fun p(x: String?): String; fun p(x: Any) = "Jany" }
open class T { open fun p(x: String?) = "T" }
class D : T(), J
class E : T() { override fun p(x: String?) = "E"; fun p(x: Any) = "Eany" }
fun e(t: T) = if (t is D) t.p("") else ""
fun f(t: T) = if (t is J) t.p("") else ""
fun g(t: T) = if (t is E) t.p("") else ""
interface K { fun p(x: String?): Any; fun p(x: Any): Any = "Kany" }
class F : T(), K
fun h(t: T) = if (t is F) t.p("") else ""
// CASE: a function that all supertypes of the type of a smart cast share, or that has the narrower result
// FILE: Main.kt
interface Base { fun p(x: String?) = "Base " }
interface I : Base { fun p(x: Any) = "Iany " }
open class S : Base
class C : S(), I
fun a(s: S) = if (s is C) s.p("") else ""
fun b(s: S) = if (s is I) s.p("") else ""
open class T { open fun p(x: String?) = "T " }
open class M : T()
class N : M() { fun p(x: Any) = "Nany " }
fun c(t: T) = if (t is N) t.p("") else ""
interface K { fun p(x: String?): Any; fun p(x: Any): Any = "Kany " }
class D : T(), K
fun d(t: T) = if (t is K) t.p("") else ""
interface L { fun p(x: String?): String }
open class U { open fun p(x: String?) = "U "; fun p(x: Any) = "Uany " }
class E : U(), L
fun e(u: U) = if (u is L) u.p("") else ""
fun main() = println(a(C()) + b(C()) + c(N()) + d(D()) + e(E()))
// CASE: a private value called on the receiver of a lambda after a smart cast
// FILE: Main.kt
interface I { val f: () -> String }
open class S(val name: String) {
    private val f: () -> String = { "S$name " }
    fun a(s: S) = s.run { if (this is I) f() + this.f() + f.invoke() else f() }
    fun b(s: S) = with(s) { if (this is C) f() + f.invoke() else f() }
}
class C : S("c"), I { override val f: () -> String = { "I$name " } }
fun main() {
    val (c, s) = C() to S("s")
    println(s.a(c) + s.a(s) + s.b(c) + c.b(s))
}
// CASE: calls of private values that have another type than those of a smart cast
// FILE: Main.kt
class Inv(val n: String) { operator fun invoke(x: Int) = n }
class Other(val n: String) { operator fun invoke(x: Int) = n }
interface J {
    val a: (Int) -> String get() = { "J" }
    val b: Int.() -> String get() = { "J" }
    val c: (Int, Int) -> String get() = { _, _ -> "J" }
    val d: (Int) -> CharSequence get() = { "J" }
    val e: Inv get() = Inv("J")
    val f: (Int) -> String get() = { "J" }
    val g: (Any) -> String get() = { "J" }
    val h: (Int) -> String get() = { "J" }
    val i: Inv get() = Inv("J")
    val j: Other get() = Other("J")
    val k: (String) -> String get() = { "J" }
    val l: (Int) -> String get() = { "J" }
    val m: (Int) -> String get() = { "J" }
    val n: ((x: Int) -> Int) -> String get() = { "J" }
    val o: (x: Int) -> String get() = { "J" }
}
interface G<T> { val a: (T) -> String get() = { "G" }; val l: (T) -> String get() = { "G" } }
interface GI : G<Int>
open class S {
    private val a: (Int) -> String = { "S" }
    private val b: (Int) -> String = { "S" }
    private val c: Int.(Int) -> String = { "S" }
    private val d: (Int) -> String = { "S" }
    private val e = Inv("S")
    private val f: (Any) -> String = { "S" }
    private val g: (Int) -> String = { "S" }
    private val h = Inv("S")
    private val i: (Int) -> String = { "S" }
    private val j = Inv("S")
    private val k: (Int) -> String = { "S" }
    private val l: (String) -> String = { "S" }
    private val m: (x: Int) -> String = { "S" }
    private val n: ((Int) -> Int) -> String = { "S" }
    private val o: (x: Int) -> String = { "S" }
    private val num = 4
    fun two() = 2
    fun text() = "s"
    fun one(s: S) = if (s is J) "a" + s.a(1) + " b" + s.b(1) + " c" + s.c(1, 2) + " d" + s.d(1) + " e" + s.e(1) + " f" + s.f(1) + " g" + s.g(1) + " h" + s.h(1) + " i" + s.i(1) + " j" + s.j(1) else ""
    fun arguments(s: S) = if (s is J) "k" + s.k(1) + s.k(num) + s.k(two()) + s.k(1 + 2) + s.k("") + s.k(text()) + " l" + s.l(num) + s.l(two()) + s.l(1 + 2) + s.l(text()) + s.l("a$num") else ""
    fun names(s: S) = if (s is J) "m" + s.m(1) + " n" + s.n { it } + " o" + s.o(1) else ""
    fun own() = if (this is J) "a" + a(1) + " d" + d(1) + " f" + f(1) + this.f(1) + " k" + this.k(two()) + this.k(text()) + " l" + this.l(two()) + this.l(text()) else ""
    fun inside(s: S) = s.run { if (this is J) "a" + a(1) + " d" + d(1) + " k" + k(two()) + k(text()) else "" }
    fun generic(s: S) = if (s is GI) "a" + s.a(1) + " l" + s.l(two()) + s.l(text()) else ""
    fun fromJ(j: J) = if (j is S) "a" + j.a(1) + " g" + j.g(1) + j.g("") + " f" + j.f(1) else ""
    fun <T> both(t: T) where T : S, T : J = "g" + t.g(1)
}
class C : S(), J
class D : S(), GI
fun main() {
    val c = C()
    println(c.one(c) + "\n" + c.arguments(c) + "\n" + c.names(c) + "\n" + c.own() + "\n" + c.inside(c) + "\n" + c.generic(D()) + "\n" + c.fromJ(c) + "\n" + c.both(c))
}
// CASE: calls of private values whose types differ in what only their declarations say
// FILE: Main.kt
typealias Click = (id: Int) -> String
class Box<T>
val top: (id: Int) -> String = { "S" }
fun named(x: Int) = "S$x"
interface J {
    val a: (Int) -> String get() = { "J" }
    val b: (Int) -> String get() = { "J" }
    val c: (Int) -> String get() = { "J" }
    val d: (Int) -> String get() = { "J" }
    val e: (Int) -> String get() = { "J" }
    val f: (List<*>) -> String get() = { "J" }
    val g: (Int) -> List<*> get() = { listOf("J") }
    val h: (Box<out Any?>) -> String get() = { "J" }
    val i: (Array<*>) -> String get() = { "J" }
    val j: (List<Click>) -> String get() = { "J" }
    val k: (Int.() -> Int) -> String get() = { "J" }
}
open class S(private val a: Click) {
    private val b = { x: Int -> "S" }
    private val c = top
    private val d = ::named
    private val e = fun(x: Int): String { return "S" }
    private val f: (List<Any?>) -> String = { "S" }
    private val g: (Int) -> List<Any?> = { listOf("S") }
    private val h: (Box<*>) -> String = { "S" }
    private val i: (Array<out Any?>) -> String = { "S" }
    private val j: (List<(Int) -> String>) -> String = { "S" }
    private val k: ((Int) -> Int) -> String = { "S" }
    fun functions(s: S) = if (s is J) "a" + s.a(1) + " b" + s.b(1) + " c" + s.c(1) + " d" + s.d(1) + " e" + s.e(1) else ""
    fun parts(s: S) = if (s is J) "f" + s.f(listOf(1)) + " g" + s.g(1) + " h" + s.h(Box<Int>()) + " i" + s.i(arrayOf(1)) + " j" + s.j(listOf()) + " k" + s.k { 1 } else ""
}
class C : S({ "S" }), J
fun main() {
    val c = C()
    println(c.functions(c) + "\n" + c.parts(c))
}
