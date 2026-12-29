// A `T` that is null on one way and not null on the other is still a `T`, not a `T?`.
interface I { fun i(): Int }
fun <T> f(x: T, c: Boolean): T { if (x == null || c) { val y = x; return y }; return x }
fun <T> g(x: T, c: Boolean): List<T> = if (x == null || c) listOf(x) else emptyList()
fun <T> h(x: T, c: Boolean): List<T> = if (x != null && c) emptyList() else listOf(x)
fun <T> k(x: T, c: Boolean): List<T> = when { x == null || c -> listOf(x); else -> emptyList() }
fun <T> l(x: T, c: Boolean): T { if (c || x == null) { val y = x; return y }; return x }
fun <T> m(x: T, c: Boolean): MutableList<T> { if (x == null || c) { val l = mutableListOf(x); return l }; return mutableListOf() }
fun <T : I?> n(x: T, c: Boolean): List<T> = if (x == null || c) listOf(x) else emptyList()
fun <T> o(x: T): T { if (x == null || x is I) { val y = x; return y }; return x }
fun <T> p(x: T): List<T> { if (x == null || x is I) return listOf(x); return emptyList() }
fun <T> q(x: T): T { if (x != null) { print(1) }; val y = x; return y }
fun <T> r(x: T): T { val y = when (x) { null, is I -> { val z = x; z }; else -> x }; return y }
fun main() { println(f(1, true)); println(g("a", true)); println(h("b", false)); println(k("c", true)); println(l("d", true)); println(m("e", true)); println(n<I?>(null, true)); println(o("f")); println(p<Any?>(null)); println(q("g")); println(r("h")) }
