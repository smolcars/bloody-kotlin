fun bar(a: Int) = "top"
fun baz(a: Any) = "topany"
fun a(bar: (Long) -> String) = bar(1)
fun b(bar: (Any) -> String) = bar(1)
fun c(bar: (Number) -> String) = bar(1)
fun d(bar: ((Int) -> Int) -> String) = bar { it }
fun e(bar: ((Int) -> Int) -> String) = bar(1)
fun f(baz: (String?) -> String, s: String?) = baz(s) + baz(null) + baz(1)
fun <T> g(bar: (T) -> String, t: T) = bar(t)
fun h(baz: (List<Int>) -> String) = baz(listOf(1)) + baz(emptyList()) + baz(listOf("x")) + baz(mutableListOf())
fun i(baz: (Runnable) -> String) = baz { } + baz(Runnable { })
fun j(baz: (UInt) -> String) = baz(1u) + baz(1)
fun main() { println(a { "p" } + b { "p" } + c { "p" } + d { "p" } + e { "p" } + f({ "p" }, null) + g({ "p" }, 1) + h { "p" } + i { "p" } + j { "p" }) }
