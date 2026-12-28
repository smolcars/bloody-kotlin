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
fun main() { val o = Outer(); val i = o.I({ 4 }, { it * 2 })
  println(listOf(i.a(), i.b(), i.c(), i.d(), i.e(), o.loc(), o.obj(), o.lam { 3 }, o.ext(Outer2()), o.ext3(Outer3())))
  println(listOf(K { 1 }.a(), D { 2 }.a(), R { 3 }.t(), S { 4 }.a(), T().U(Inv()).a(), T().W(1).a()))
}
