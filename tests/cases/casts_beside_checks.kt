// A cast on the right of `&&` or `||` adds to what the left side says.
interface P { fun p(): Int; val v: Int }
interface Q { fun q(): Int }
open class K { fun k(): Int = 1; var w: K? = null }
class Both : K(), P, Q { override fun p() = 10; override fun q() = 1; override val v = 30; override fun toString() = "Both" }
class OnlyP : P { override fun p() = 11; override val v = 31 }
class OnlyQ : Q { override fun q() = 1 }
fun P.ext(): Int = 1
fun P?.extN(): Int = 1
fun g(a: Any?) = 1
fun g(a: P?) = 2

fun b1(x: Any): Int { if (x is P && (x as Q).q() == 1) return g(x) + x.p() + x.q(); return 0 }
fun b2(x: Any): Int { if (x is P && (x as Q).q() == 1) return x.p(); return 0 }
fun b3(x: Any): Int { if (x !is P || (x as Q).q() == 0) return 1; return x.p() + x.q() }
fun b4(x: Any?): Int { if (x is P? && x!!.hashCode() == 1) return x.p(); return 0 }
fun b10(x: Any): Int { if (x is P && ((x as Q).q() == 1 || x.p() == 1)) return x.p() + x.q(); return 0 }
fun b11(x: Any): Int { val y = x; if (x is P && (y as Q).q() == 1) return x.p() + x.q() + y.p() + y.q(); return 0 }
fun b12(x: Any): Int { val b = x is P && (x as Q).q() == 1; if (b) return x.p() + x.q(); return 0 }
fun b16(z: Any, n: Any): Int { var x = z; if (x is P && (if (n is K) { x = n; true } else false) && (x as Q).q() == 1) return x.q(); return 0 }
fun b20(x: Any): Int { while (x is P && (x as Q).q() == 1) return x.p() + x.q(); return 0 }
fun b21(x: Any): Int { while (x !is P || (x as Q).q() == 1) {}; return x.p() + x.q() }
fun b23(x: Any): Int { if (!(x is P && (x as Q).q() == 1)) return 1; return x.p() + x.q() }
fun b24(x: Any): Int { if ((x as Q).q() == 1 && x is P) return x.p() + x.q(); return x.q() }
fun b25(x: Any): Int { if ((x as Q).q() == 1 || x is P) return x.q(); return x.q() }
fun b27(x: Any): Int { if (x is P && x is K && (x as Q).q() == 1) return x.p() + x.q() + x.k(); return 0 }
fun b28(x: Any): Int = when { x is P && (x as Q).q() == 1 -> x.p() + x.q(); else -> 0 }
fun b29(x: Any): Int = when (x) { is P if (x as Q).q() == 1 -> x.p() + x.q(); else -> 0 }
fun b31(x: Any?): Int? = if (x is P? && (x as Q?)?.q() == 1) x.p() + x.q() else 1
fun b32(x: Any?): Int? = if (x is P? && (x as Q?) != null) x.p() + x.q() else 1
fun b33(x: Any?): Int? = if (x is P? && (x as? Q) != null) x.p() + x.q() else 1
fun b34(x: Any?): Int? = if (x is P && (x as? Q)?.q() == 1) x.p() + x.q() else 1
fun <T> b35(x: T): T? = if (x is P && (x as Q).q() == 1) x else null
fun <T> b36(x: T): Int = if (x is P && (x as Q).q() == 1) x.p() + x.q() else 1

fun tried(f: () -> Any?): Any? = try { f() } catch (e: Exception) { e::class.simpleName }

fun main() {
    for (x in listOf(Both(), OnlyP(), OnlyQ(), K(), "text")) {
        println(listOf("b1" to tried { b1(x) }, "b2" to tried { b2(x) }, "b3" to tried { b3(x) }, "b4" to tried { b4(x) }, "b10" to tried { b10(x) }))
        println(listOf("b11" to tried { b11(x) }, "b12" to tried { b12(x) }, "b16" to tried { b16(x, "n") }, "b20" to tried { b20(x) }))
        println(listOf("b23" to tried { b23(x) }, "b24" to tried { b24(x) }, "b25" to tried { b25(x) }, "b27" to tried { b27(x) }, "b28" to tried { b28(x) }))
        println(listOf("b29" to tried { b29(x) }, "b31" to tried { b31(x) }, "b32" to tried { b32(x) }, "b33" to tried { b33(x) }, "b34" to tried { b34(x) }))
        println(listOf("b35" to tried { b35(x) }, "b36" to tried { b36(x) }))
    }
}
