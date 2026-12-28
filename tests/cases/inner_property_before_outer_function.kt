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
// An extension `invoke` from outside the class comes after the outer function. One of the class or a local one comes before it.
class V
class V2
class V3
operator fun V.invoke() = "top"
operator fun String.invoke() = "top"
open class Base { operator fun V2.invoke() = "base" }
class Extended {
    fun f() = "outer"
    operator fun V3.invoke() = "in outer"
    inner class A(val f: V) { fun a() = f() }
    inner class B(val f: V2) : Base() { fun a() = f() }
    inner class C(val f: V3) { fun a() = f() }
    inner class D(val f: V3) { operator fun V3.invoke() = "own"; fun a() = f() }
    inner class E(val f: V) { fun a(): String { operator fun V.invoke(): String { return "local" }; return f() } }
    inner class F(val f: String) { fun a() = f() + "".run { f() } }
    fun obj() = object { val f = V(); fun a() = f() }.a()
}
// Arguments that don't fit: a spread, one for a type parameter of the class, one whose type arguments are open, and a lambda with declared parameters
class Fits {
    fun f(a: Int, vararg b: String) = "outer $a ${b.size}"
    fun g(b: String) = "outer $b"
    fun h(t: List<Int>) = "outer $t"
    fun p(t: Pair<Int, List<Int>>) = "outer $t"
    fun k(b: (String) -> Int) = "outer ${b("")}"
    inner class A(val f: (Int, Array<String>) -> String) { fun a() = f(1, *arrayOf("a", "b")); fun b() = f(1, arrayOf("a")) }
    inner class B<T>(val g: (T) -> String, val t: T) { fun a() = g("s"); fun b() = g(t) }
    inner class B2<T : Number>(val g: (List<T>) -> String, val t: T) { fun a() = g("s"); fun b() = g(listOf(t)); fun c() = g(listOf()) }
    inner class C(val h: (String) -> String) { fun a() = h(listOf()); fun b() = h(emptyList()); fun c() = h("s") }
    inner class C2(val h: (List<String>) -> String) { fun a() = h(listOf()); fun b() = h(mutableListOf("x")) }
    inner class D(val p: (String) -> String) { fun a() = p(1 to emptyList()) }
    inner class E(val k: ((Int) -> Int) -> String) { fun a() = k { s: String -> s.length }; fun b() = k { i: Int -> i }; fun c() = k { it }; fun d() = k { a: Any -> 1 } }
}
fun fits() {
    val e = Extended()
    println(listOf(e.A(V()).a(), e.B(V2()).a(), e.C(V3()).a(), e.D(V3()).a(), e.E(V()).a(), e.F("").a(), e.obj()))
    val o = Fits()
    println(listOf(o.A { a, b -> "prop" }.a(), o.A { a, b -> "prop" }.b(), o.B({ "prop" }, 1).a(), o.B({ "prop" }, 1).b()))
    println(listOf(o.B2({ "prop" }, 1).a(), o.B2({ "prop" }, 1).b(), o.B2({ "prop" }, 1).c(), o.C { "prop" }.a(), o.C { "prop" }.b(), o.C { "prop" }.c()))
    println(listOf(o.C2 { "prop" }.a(), o.C2 { "prop" }.b(), o.D { "prop" }.a(), o.E { "prop" }.a(), o.E { "prop" }.b(), o.E { "prop" }.c(), o.E { "prop" }.d()))
}
fun main() {
    fits()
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
