fun bar(a: Int) = "top"
fun String.baz(a: Int) = "ext"
class C(val n: Int) { fun bar(a: Int) = "C.bar"
  fun a(bar: (String) -> String) = bar(n) + bar("")
  fun b(bar: (String) -> String) = this.bar(1) + bar(1) }
fun a(bar: (String) -> String) = bar(1) + bar("")
fun b(baz: (String) -> String) = with("") { baz(1) + baz("") }
fun c(b: (String) -> String): String { fun bar(a: Long) = "local"
  return bar(1) + bar(1L) }
fun d(n: List<Int>, bar: (String) -> String) = n.map { bar(it) }
fun main() { println(a { "p" } + b { "p" } + c { "p" } + C(1).a { "p" } + C(1).b { "p" } + d(listOf(1)) { "p" }) }
class Foo(name: () -> String) {
    val result = run { name() }
    val name = result.length
}
