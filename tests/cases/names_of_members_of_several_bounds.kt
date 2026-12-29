// Each way to use a member of the second bound of a type parameter, after a check for another class.
// NAMES:
open class V { fun v() = 1; val w = 2; var m = 3; operator fun get(i: Int) = i; companion object }
interface P { fun p(): Int; val pp: Int get() = 1; fun same(): Int = 1 }
interface Q { fun q(): Int; val qq: Int get() = 1; var qm: Int; operator fun plus(o: Int): Int = o; operator fun invoke(): Int = 4; fun Int.inQ(): Int = this }
interface R { fun r(): Int; val rr: Int get() = 1 }
fun Q.ext() = 5
fun useQ(q: Q) = q.q()
fun <T> b1(x: T): Int where T : V, T : Q { if (x is P) return x.q(); return 0 }
fun <T> b2(x: T): Int where T : V, T : Q { if (x is P) return x.qq; return 0 }
fun <T> b3(x: T): Int where T : V, T : Q { if (x is P) { x.qm = 1; return x.qm }; return 0 }
fun <T> b4(x: T): Int where T : V, T : Q { if (x is P) return x.ext() + useQ(x); return 0 }
fun <T> b5(x: T): Int where T : V, T : Q { if (x is P) return x + 1; return 0 }
fun <T> b6(x: T): Int where T : V, T : Q { if (x is P) return x(); return 0 }
fun <T> b7(x: T): Int where T : V, T : Q { if (x is P) return x[1] + x.w + x.v(); return 0 }
fun <T> b8(x: T): Int where T : V, T : Q, T : R { if (x is P) return x.r() + x.rr + x.q() + x.v() + x.pp; return 0 }
fun <T> b9(x: T): Int where T : Q, T : R { if (x is P && x is V) return x.r() + x.rr + x.q() + x.v() + x.pp; return 0 }
fun <T> b10(x: T): Int where T : V, T : Q { if (x is P) return with(x) { q() + p() + v() }; return 0 }
fun <T> b11(x: T): Int where T : V, T : Q { if (x is P) return x.run { q() + p() + v() + 3.inQ() }; return 0 }
fun <T> b12(x: T): Int where T : V, T : Q { x as P; return x.q() + x.p() + x.v() }
fun <T> b13(x: T): Int where T : V, T : Q { if (x !is P) return 0; return x.let { it.q() + it.p() } }
fun <T> b14(x: T): (() -> Int)? where T : V, T : Q { if (x is P) return x::q; return null }
fun <T> b15(x: T): Int where T : V?, T : Q? { if (x is P) return x.q() + x.v() + x.p(); return 0 }
fun <T> b16(x: T): Int where T : V?, T : Q? { if (x != null) return x.q() + x.v(); return 0 }
fun <T, U : T> b17(x: U): Int where T : V, T : Q = x.q() + x.v()
fun <T, U : T> b18(x: U): Int where T : V, T : Q { if (x is P) return x.q() + x.v() + x.p(); return 0 }
fun <T> b19(x: T?): Int where T : V, T : Q { if (x is P) return x.q() + x.v() + x.p(); return x?.q() ?: 0 }
fun <T> b20(x: List<T>): Int where T : V, T : Q = x.filterIsInstance<P>().size + x.sumOf { if (it is P) it.q() + it.p() else it.q() }
fun <T> b21(x: T): Int where T : V, T : Q = when (x) { is P -> x.q() + x.p(); is R -> x.q() + x.r(); else -> x.q() }
fun <T> b22(x: T): Int where T : CharSequence, T : Comparable<T> { if (x is P) return x.length + x.compareTo(x); return 0 }
fun <T> b23(x: T): Int where T : CharSequence, T : Appendable { if (x is P) { x.append("a"); return x.length }; return 0 }
fun <T> b24(x: T): Int where T : V, T : Q { if (x is P && x is R) return x.q() + x.v() + x.p() + x.r(); return 0 }
fun <T> b25(x: T): Int where T : V, T : List<Int> { if (x is P) { var n = 0; for (i in x) n += i; return n + x.size }; return 0 }
fun <T> b26(x: T): Int where T : Q, T : P { if (x is R) return x.same() + x.q(); return 0 }
fun main() {}
