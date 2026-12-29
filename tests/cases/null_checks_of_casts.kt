// `(x as Q?) != null` says that `x` is a Q, not only that it's a `Q?`.
interface P { fun p(): Int }
interface Q { fun q(): Int }
class Both : P, Q { override fun p() = 10; override fun q() = 1; override fun toString() = "Both" }
class OnlyQ : Q { override fun q() = 1; override fun toString() = "OnlyQ" }
class H(val v: Any?)
@JvmInline value class V(val s: String) : P { override fun p() = 3 }
class HV(val v: V)
fun g(x: Any): Int = 1

fun cast1(x: Any?): Int = if ((x as Q?) != null) x.q() else 2
fun cast2(x: Any?): Int = if ((x as Q?)?.q() == 1) x.q() else 2
fun cast3(x: Any?): Int { x as P?; return if ((x as Q?) != null) x.p() + x.q() else 2 }
fun cast4(x: Any?): Int = if (x is P? && x as Q? != null) x.p() + x.q() else 2
fun cast5(x: Any?): Int = if (x is P? && (x as Q?)?.q() == 1) x.p() + x.q() else 2
fun cast6(x: Any?, c: Boolean): Int = if (c && (x as Q?) != null) x.q() else 2
fun cast7(x: Any?): Int { val n = x as Q?; return if (n != null) x.q() else 2 }
fun cast8(x: Any?): Int { (x as Q?) ?: return 2; return x.q() }
fun cast9(x: Any?): Int = if ((x as Any?) != null) x.hashCode() - x.hashCode() + g(x) else 2
fun cast10(x: Q?): Int = if ((x as Any?) != null) x.q() else 2
fun cast11(x: Any?): Int = if ((x as Q?) == null) 2 else x.q()
fun cast12(x: Any?, y: Any): Int = if ((x as Q?) == y) x.q() else 2
fun cast13(x: Any?): Int { requireNotNull(x as Q?); return x.q() }
fun cast14(x: Any?): Int = (x as Q?)?.let { x.q() } ?: 2
fun cast15(x: Any?): Int = when { (x as Q?) != null && x.q() == 1 -> x.q(); else -> 2 }
fun cast16(z: Any?): Int { var x = z; val n = if ((x as Q?) != null) x.q() else 2; x = n; return x }
fun cast17(x: Any?): Int = if ((x as String?) != null) x.length else 2
fun cast18(x: Any?): Int = if ((x as Int?) != null) x + 1 else 2
fun <T> cast19(x: T): Int = if ((x as Q?) != null) x.q() else 2
fun cast20(x: Any?): Int { val n = (x as Q?)?.q(); return if (n != null) x.q() else 2 }
fun cast21(x: Any?): Int = when (x as Q?) { null -> 2; else -> x.q() }
fun cast22(x: Any?): Int { while ((x as Q?) != null) return x.q(); return 2 }
fun cast23(x: H): Int = if ((x.v as Q?) != null) x.v.q() else 2
fun cast24(x: H?): Int = if ((x?.v as Q?) != null) x.v.q() else 2
fun cast25(x: H?): Int = if ((x?.v as? Q) != null) x.v.q() else 2
fun cast26(x: H?): Int { (x?.v as? Q) ?: return 2; return x.v.q() }
fun cast27(x: H?): Int = if ((x?.v as? Q)?.q() == 1) x.v.q() else 2
fun cast28(x: H?): Int { val n = x?.v as? Q; return if (n != null) x.v.q() else 2 }
fun cast29(x: H?): Int { requireNotNull(x?.v as? Q); return x.v.q() }
fun cast30(x: H?): Int = when (x?.v as? Q) { null -> 2; else -> x.v.q() }
fun cast31(x: H?): Int = if (x?.v is P && (x?.v as? Q) != null) x.v.p() + x.v.q() else 2
fun cast32(x: H?): Int { (x?.v as? Q)!!; return x.v.q() }
fun cast33(x: H?): Int { x?.v as Q; return x.v.q() }
fun cast34(x: H?): Int = g(x?.v as Q) + x.v.q()
fun cast35(x: H?): Int { x?.v as Any; return g(x.v) }
fun cast36(x: H?): Int { val n = x?.v as Q; return n.q() + x.v.q() }
fun cast37(x: H?): Int { x?.v?.hashCode() as Int; return g(x.v) }
fun cast38(x: Any?): Int = if (g(x as Q) == 1 && x.q() == 1) x.q() else 2
fun cast39(x: Any?, c: Boolean): Int = if (c && (x as Q?)!!.q() == 1) x.q() else 2
fun cast40(x: Any?, c: Boolean): Int = if (c || (x as? Q)!!.q() == 3) 2 else x.q()
fun cast41(x: H?, c: Boolean): Int = if (c && (x?.v as? Q)!!.q() == 1) x.v.q() else 2
fun cast42(x: Any?): Int = listOf((x as Q?)!!.q(), x.q()).sum()
fun cast43(z: H?): Int { var x = z; x?.v as Q; val n = x.v.q(); x = null; return n + (x?.v?.hashCode() ?: 5) }
// A value class keeps its members after a cast to a type parameter.
@Suppress("UNCHECKED_CAST") fun <T : Any> cast44(x: HV?): String { val r = x?.v as T; return "${x.v.s} ${x.v} $r" }
@Suppress("UNCHECKED_CAST") fun <T : P> cast45(x: HV?): String = if ((x?.v as? T) != null) x.v.s + x.v else "none"
@Suppress("UNCHECKED_CAST") fun <T : Any> cast46(x: H?): T { x?.v as T; return x.v }

fun tried(f: () -> Any?): Any? = try { f() } catch (e: Exception) { e::class.simpleName }

fun main() {
    for (x in listOf(null, Both(), OnlyQ(), "text", 5)) {
        println(listOf(tried { cast1(x) }, tried { cast2(x) }, tried { cast3(x) }, tried { cast4(x) }, tried { cast5(x) }, tried { cast6(x, true) }, tried { cast7(x) }, tried { cast8(x) }))
        println(listOf(tried { cast9(x) }, tried { cast10(x as Q?) }, tried { cast11(x) }, tried { cast12(x, x ?: 1) }, tried { cast13(x) }, tried { cast14(x) }, tried { cast15(x) }, tried { cast16(x) }))
        println(listOf(tried { cast17(x) }, tried { cast18(x) }, tried { cast19(x) }, tried { cast20(x) }, tried { cast21(x) }, tried { cast22(x) }, tried { cast23(H(x)) }, tried { cast24(H(x)) }))
        println(listOf(tried { cast25(H(x)) }, tried { cast26(H(x)) }, tried { cast27(H(x)) }, tried { cast28(H(x)) }, tried { cast29(H(x)) }, tried { cast30(H(x)) }, tried { cast31(H(x)) }, tried { cast32(H(x)) }))
        println(listOf(tried { cast33(H(x)) }, tried { cast34(H(x)) }, tried { cast35(H(x)) }, tried { cast36(H(x)) }, tried { cast37(H(x)) }, tried { cast38(x) }))
        println(listOf(tried { cast39(x, true) }, tried { cast40(x, false) }, tried { cast41(H(x), true) }, tried { cast42(x) }, tried { cast43(H(x)) }, tried { cast46<Any>(H(x)) }))
    }
    println(listOf(tried { cast29(null) }, tried { cast32(null) }, tried { cast33(null) }, tried { cast34(null) }, tried { cast35(null) }, tried { cast36(null) }, tried { cast37(null) }, tried { cast41(null, true) }))
    println(listOf(cast44<Any>(HV(V("v"))), cast45<P>(HV(V("v"))), cast45<P>(null), tried { cast44<Any>(null) }, tried { cast46<Any>(null) }))
    println(listOf(cast24(null), cast25(null), cast26(null), cast27(null), cast28(null), cast30(null), cast31(null)))
}
