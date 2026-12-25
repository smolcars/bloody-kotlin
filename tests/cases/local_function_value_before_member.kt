class M { fun on(a: String) = "member"
  val v = "memberv" }
fun a(on: (String) -> String) = with(M()) { on("a") }
fun b(): String { fun on(a: String) = "localfun"
  return with(M()) { on("a") } }
fun c(v: String) = with(M()) { v }
fun d(on: (Int) -> String) = with(M()) { on("a") }
fun e(on: (String) -> String) = M().run { listOf(1).map { on("a") }.first() }
fun f(on: M.(String) -> String) = with(M()) { on("a") }
fun g(on: M.() -> String) = with(M()) { on("a") }
class A { fun foo() = "A.foo"
  fun String.bar() = "A.bar" }
fun h(foo: A.() -> String) = with(A()) { foo() }
fun i(foo: A.() -> String) = with(A()) { this.foo() }
fun j(bar: String.() -> String) = with(A()) { "".bar() }
fun k(foo: (A) -> String) = with(A()) { this.foo() + foo(this) }
fun l(): String { fun A.foo() = "localext"
  return with(A()) { foo() } }
fun m(): String { fun foo() = "local"
  return with(A()) { foo() } }
fun main() { println(a { "param" }); println(b()); println(c("localv")); println(d { "wrong" }); println(e { "param" }); println(f { "param" })
  println(g { "param" }); println(h { "param" }); println(i { "param" }); println(j { "param" }); println(k { "param" }); println(l()); println(m()) }
