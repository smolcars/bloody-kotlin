// FILE: lib/Lib.kt
package l
open class OfLib { private val s: () -> String = { "hidden" }; internal val u: () -> String = { "internal" }; protected val t: () -> String = { "shown" }; val n: (() -> String)? = { "null" }; val g: (Int) -> String = { "P $it" } }
// FILE: Main.kt
import l.*

class Outer { fun f() = "outer"; val h = "oh"; fun g(x: Int) = "outer $x"
  inner class I(val f: () -> Int, val g: (Int) -> Int) { fun a() = f(); fun b() = g(1); fun c() = this.f(); fun d() = this@Outer.f(); val h = { 7 }; fun e() = h() }
  fun loc(): Any { class L(val f: () -> Int) { fun g() = f() }; return L { 5 }.g() }
  fun obj(): Any = object { val f = { 6 }; fun g() = f() }.g()
  fun lam(f: () -> Int) = f()
  fun ext(o: Outer2) = with(o) { f() }
  fun ext3(o: Outer3) = with(o) { f() }
  companion object { val g = { x: Int -> x + 100 } }
}
class Outer2 { val f = { 8 } }
class Outer3 { fun f() = "3"; val f = { 8 } }
fun k() = "top"
class K(val k: () -> Int) { fun a() = k() ; class N { fun k() = "n" } }
open class B { fun m() = "base" }
class D(val m: () -> Int) : B() { fun a() = m() }
class R(val r: () -> Int) { fun R2.x() = r(); fun t() = R2().x() }
class R2 { fun r() = "r2" }
class S(val s: () -> Int) { fun a() = s(); fun s(vararg i: Int) = "vararg" }
class Inv { operator fun invoke() = "inv" }
class T { fun q() = "t"; inner class U(val q: Inv) { fun a() = q() } ; inner class W(val q: Int) { fun a() = q() } }
// A property gives way that the code cannot see, or whose value may be null or takes other arguments.
class Takes { operator fun invoke(s: String) = "inv $s" }
open class P { private val s: () -> String = { "hidden" }; protected val t: () -> String = { "shown" }; val gen: (Int) -> String = { "P $it" } }
class Gives {
    fun f() = "outer"
    fun g(x: String) = "outer $x"
    fun s() = "outer s"
    fun t() = "outer t"
    fun <A> h(x: A) = "outer $x"
    fun i(x: Int) = "outer $x"
    fun gen(x: Int) = "outer $x"
    fun two(x: Int, y: String) = "outer $x$y"
    inner class A(val f: (() -> String)?) { fun a() = f(); fun b() = if (f != null) f() else "null"; fun c() = f!!() }
    inner class A2(var f: (() -> String)?) { fun a() = f(); fun b() = if (f != null) f() else "null" }
    inner class B(val g: (Int) -> String) { fun a() = g("x"); fun b() = g(1) }
    inner class C : P() { fun a() = s(); fun b() = t(); fun c() = gen(1) }
    inner class D(val h: (Int) -> String) { fun a() = h<Int>(1); fun b() = h(1); fun c() = h<String>("s") }
    inner class E(val i: Takes) { fun a() = i(1); fun b() = i("s") }
    inner class F(val two: (Int, Int) -> String) { fun a() = two(1, "s"); fun b() = two(1, 2) }
    inner class G<X : (() -> String)?>(val f: X) { fun a() = f() }
    inner class H(val i: (Any) -> String) { fun a() = i(1) }
    inner class I(val i: (Long) -> String) { fun a() = i(1) }
    inner class J(val g: Any) { fun a() = if (g is Function1<*, *>) g("x") else "no" }
}
class OfLibrary {
    fun s() = "outer s"
    fun t() = "outer t"
    fun u() = "outer u"
    fun n() = "outer n"
    fun g(x: String) = "outer $x"
    inner class C : OfLib() { fun a() = listOf(s(), t(), u(), n(), g("x"), g(1)) }
    fun obj() = object : OfLib() { fun a() = listOf(s(), t(), u(), n(), g("x"), g(1)) }.a()
}
fun main() {
    val o = Outer(); val i = o.I({ 4 }, { it * 2 })
  println(listOf(i.a(), i.b(), i.c(), i.d(), i.e(), o.loc(), o.obj(), o.lam { 3 }, o.ext(Outer2()), o.ext3(Outer3())))
  println(listOf(K { 1 }.a(), D { 2 }.a(), R { 3 }.t(), S { 4 }.a(), T().U(Inv()).a(), T().W(1).a()))
    gives()
    println(OfLibrary().C().a()); println(OfLibrary().obj())
}
fun gives() {
    val o = Gives()
    println(listOf(o.A { "prop" }.a(), o.A { "prop" }.b(), o.A { "prop" }.c(), o.A2 { "prop" }.a(), o.A2 { "prop" }.b()))
    println(listOf(o.B { "prop" }.a(), o.B { "prop" }.b(), o.C().a(), o.C().b(), o.C().c()))
    println(listOf(o.D { "prop" }.a(), o.D { "prop" }.b(), o.D { "prop" }.c(), o.E(Takes()).a(), o.E(Takes()).b()))
    println(listOf(o.F { a, b -> "prop" }.a(), o.F { a, b -> "prop" }.b(), o.H { "prop" }.a(), o.I { "prop" }.a(), o.G { "prop" }.a(), o.J("").a()))
}
