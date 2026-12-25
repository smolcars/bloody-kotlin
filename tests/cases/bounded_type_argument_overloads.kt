interface Pa
class RM : Pa
class Q
class Src { fun <T : Pa> par(): T? = RM() as T? }
fun <T : Pa> rd(): T? = RM() as T?
fun f(r: RM) = "rm"
fun f(r: Q) = "q"
fun h(l: List<RM>, n: Int) = "rm"
fun h(l: String, n: Int) = "q"
fun <T> many(vararg t: T): List<T>? = listOf(*t)
fun s(a: Any?) = "any"
fun s(a: String) = "str"
fun s(a: Int) = "int"
fun str(): String? = "a"
fun <T> id(t: T): T? = t
class Trig(val r: RM, val s: String) {
  constructor(p: Src) : this(p.par() ?: throw IllegalArgumentException("no"), "one")
  constructor(p: Src, i: Int) : this(p.par()!!, "two")
}
fun g(x: Src): String { return f(x.par() ?: return "none") + h(many(RM())!!, 1) + h(many(RM()) ?: throw Exception(), 1) }
fun main() {
  println(Trig(Src()).s + Trig(Src(), 1).s + g(Src()) + f(rd()!!))
  println(s(str()!!) + s(str() ?: throw Exception()) + s(id(1)!!) + s(id("") ?: throw Exception()) + s(id(null)) + s(id(1L)!!))
  println(maxOf(id(1)!!, id(2) ?: throw Exception()))
  println(id("x")!!)
  println(listOf(1).firstOrNull() ?: throw Exception())
}
