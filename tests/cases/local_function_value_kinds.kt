class A { fun foo() = "A.foo"; fun bar(a: Int) = "A.bar" }
class V { operator fun invoke() = "V" }
class W
operator fun W.invoke() = "W"
fun a(foo: V) = with(A()) { foo() }
fun b(foo: W) = with(A()) { foo() }
fun c(foo: (() -> String)?) = with(A()) { if (foo != null) foo() else "null" }
fun <T : () -> String> d(foo: T) = with(A()) { foo() }
fun e(foo: java.util.concurrent.Callable<String>) = with(A()) { foo() }
inline fun f(crossinline foo: () -> String): () -> String = { with(A()) { foo() } }
fun g(bar: (Int, Int) -> String) = with(A()) { bar(1) + bar(1, 2) }
fun h(bar: (String) -> String) = with(A()) { bar(1) + bar("") }
fun i() = with(A()) { val foo = { "inner" }
  with(A()) { foo() } }
fun j(foo: suspend () -> String) = with(A()) { suspend { foo() } }
fun k(p: Pair<() -> String, Int>) = p.let { (foo, _) -> with(A()) { foo() } }
fun l(foo: () -> String): String { with(A()) { return foo() } }
class X(val foo: () -> String) { fun m() = with(A()) { foo() }
  fun n(foo: () -> String) = with(A()) { foo() + this@X.foo() } }
fun main() { println(a(V()) + b(W()) + c { "p" } + c(null) + d { "p" } + e { "" } + f { "p" }() + g { _, _ -> "p" } + h { "p" } + i() + k(Pair({ "p" }, 1)) + l { "p" } + X { "x" }.m() + X { "x" }.n { "p" }) }
