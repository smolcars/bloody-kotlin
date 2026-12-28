// What the safe call of a value gives is known if neither the function nor the `invoke` has type parameters of its own.
fun interface H { fun h() }
class M { operator fun invoke(x: Int): String = "m$x" }
class N { operator fun <T> invoke(x: T): List<T> = listOf(x) }
class E
operator fun E.invoke(x: Int): () -> Unit = { println("e$x") }
class S { val m = M(); val n = N(); val e = E(); val o = O<String>() }
class O<T> { inner class J(val a: T); inner class K<U>(val a: T, val b: U) { override fun toString() = "K$a$b" } ; inner class F : () -> Unit { override fun invoke() { println("F") } } }
fun <T> id(x: T): T = x
fun b(h: H?): String { h?.h(); return "h" }
fun b(h: Any?) = "any"
fun a(x: Long?) = "long$x"
fun a(x: Any?) = "any"
fun h1(h: H?) { h?.h() }
fun l(x: List<Long>?) = x
fun k(x: O<String>.K<Long>?) = x
fun go(s: S?, f: () -> Unit) {
  println(a(s?.m(1) ?: 3)); println(a(s?.o?.J("x") ?: 3)); println(b(s?.e(1))); println(b(s?.e(2) ?: f)); println(b(s?.e(2) ?: id(f))); println(b(s?.o?.F())); h1(s?.e(3)); h1(s?.o?.F())
  println(l(s?.n(3))); println(l(s?.n(3) ?: listOf(4))); val x: List<Long>? = s?.n(5); println(x); println(k(s?.o?.K("a", 3))); println(s?.o?.K("a", 3)?.b)
  val t: CharSequence = s?.m(3) ?: "none"; println(t); println((s?.m(1) ?: "zz").length)
}
fun main() { go(S()) { println("f") }; go(null) { println("f") } }
