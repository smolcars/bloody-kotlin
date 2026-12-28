// REJECT: nope
// The receiver of the safe call is wrong, whichever overload takes its result.
fun interface H { fun h() }
class S { val f: (Int) -> (() -> Unit) = { { } }; private val s: S? = null; fun m(n: Int): S? = this }
class V { private val s: S? = S() }
fun mk(n: Int): S? = S()
fun <T> id(x: T): T = x
fun b(h: H?) = "h"
fun b(h: Any?) = "any"
fun g1(f: () -> Unit) = b(mk("bad")?.f(1) ?: id(f))
fun g2(f: () -> Unit) = b(mk(nope)?.f(1) ?: id(f))
fun g3(q: String?, f: () -> Unit) = b(mk(q.length)?.f(1) ?: id(f))
fun g4(v: V, f: () -> Unit) = b(v.s?.f(1) ?: id(f))
fun g5(f: () -> Unit) = b(S("x")?.f(1) ?: id(f))
fun g6(f: () -> Unit) = b(S().m("x")?.f(1) ?: id(f))
fun g7(f: () -> Unit) = b(mk(n = 1, 2)?.f(1) ?: id(f))
fun g8(f: () -> Unit) = b(mk(1)?.f("x") ?: id(f))
fun g9(f: () -> Unit) = b(mk(1)?.f(nope) ?: id(f))
