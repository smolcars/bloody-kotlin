// Every safe call of a value beside a branch: the overload is chosen as for a call of a function, and the arguments keep their smart casts.
fun interface H { fun h() }
class M { operator fun invoke(x: Long): Long = x }
class S(val s: String = "s") { val f: (Int) -> (() -> Unit) = { { } }; val m = M(); val t: String = "tt"; val n: (Int, Long) -> Long = { a, b -> a * b } }
class O { inner class I(val a: Int = 0, val b: Int = 0) : () -> Unit { override fun invoke() { } } ; inner class J(val a: Int, val b: Int) { override fun toString() = "$a $b" } }
class G<T>(val v: T)
operator fun O.invoke(n: Int): Long = n.toLong()
class W { val o = O() }
fun mk(n: Int): S? { println("mk$n"); return S() }
fun <T> id(x: T): T = x
fun <T> maybe(x: T): T? = x
fun b(h: H?) = "h"
fun b(h: Any?) = "any"
fun c(h: H?, n: Int) = "h$n"
fun c(h: Any?, n: Int) = "any$n"
fun a(x: Long?) = "long$x"
fun a(x: Any?) = "any$x"
fun p1(q: String?, f: () -> Unit) = c(mk(q!!.length)?.f(3) ?: id(f), q.length)
fun p2(o: Any, f: () -> Unit) = c((o as S)?.f(1) ?: id(f), o.t.length)
fun go(s: S?, o: O?, g: G<(Int) -> Long>?, w: W?, p: S.(Int) -> Long, q: S.() -> (() -> Unit), f: () -> Unit) {
  println(a(s?.p(3) ?: 4)); println(a(s?.m(3) ?: 4)); println(a(g?.v(3) ?: 4)); println(b(o?.I() ?: f)); println(b(s?.q() ?: f)); println(a(w?.o(3) ?: 4))
  println(a(if (s != null) s?.p(3) else 4)); println(a(when { s != null -> s?.m(3); else -> 4 })); println(b(s?.q())); println(b(s?.q() ?: id(f))); println(a(s?.p(id(3)) ?: maybe(4)))
  println(b(o?.I(b = 1, a = 2) ?: f)); println(a(o?.J(b = 1, a = 2) ?: 3)); println(a(s?.n(2, 3) ?: id(1)))
  println(a(s?.m(maybe(3) ?: 5) ?: maybe(4) ?: 7)); println(b(mk(1)?.f(mk(2)?.p(3)?.toInt() ?: 5) ?: id(f)))
  val z = s?.p(3) ?: 0; println(z + 1); val y = g?.v(3) ?: 0; println(y + 1); println(maxOf(s?.p(3) ?: 0, 2)); println(b(if (s != null) s?.f(1) else id(f)))
  println(a(s?.p(s?.p(3)?.toInt() ?: 4) ?: (o?.J(1, 2) ?: 5)))
}
fun main() {
  println(p1("abc") {}); println(p2(S()) {})
  go(S(), O(), G { it.toLong() }, W(), { it * 2L }, { { } }, {}); go(null, null, null, null, { it * 2L }, { { } }, {})
}
