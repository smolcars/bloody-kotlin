fun baz(a: Any) = "topany"
fun a(baz: (Any) -> String) = baz { 1 }
fun b(baz: (() -> Int) -> String) = baz { a: Int -> 1 }
fun c(baz: ((Int) -> Int) -> String) = baz { a -> 1 } + baz { it }
fun d(baz: (Comparator<Int>) -> String) = baz { a, b -> 1 }
fun e(baz: (String) -> String) = baz { }
fun f(baz: (suspend () -> Int) -> String) = baz { 1 }
class S { fun baz(f: () -> Int) = "S"
  fun a(baz: ((Int) -> Int) -> String) = baz { 1 } + baz { -> 1 } }
val baq: (String) -> String = { "val" }
fun ba(q: Int) = 1
fun baq(a: () -> Int) = "fun"
fun main() { println(a { "p" } + b { "p" } + c { "p" } + d { "p" } + e { "p" } + f { "p" } + S().a { "p" } + baq { 1 } + baq("")) }
