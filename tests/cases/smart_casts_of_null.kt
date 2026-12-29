// A variable that is known to be null has the members of all types that smart casts give it.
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

fun null1(x: Any?): Int? { val b = x is P?; if (x != null) return 0; return if (b) x?.p() else 1 }
fun null3(x: Any?): P? { val b = x is P?; if (x != null) return null; return if (b) x else null }
fun null4(x: Q?): Int? { val b = x is P?; if (x != null) return 0; return if (b) x?.p() else 1 }
fun null5(x: Q?): Int? { val b = x is P?; if (x != null) return 0; return if (b) x?.q() else 1 }
fun null6(x: Q?): Int? { if (x != null) return 0; return x?.q() }
fun null8(x: Any?): Int? { if (x is P?) { if (x != null) return 0; return x?.p() }; return 1 }
fun null9(x: Any?): Int? { if (x !is P?) return 1; if (x is Q?) { if (x != null) return 0; return x?.p() }; return 1 }
fun null10(x: Any?): Int? { if (x !is P?) return 1; if (x is Q?) { if (x != null) return 0; return x?.q() }; return 1 }
fun null12(x: Any?): Int? { val b = x == null; if (x !is Q?) return 1; return if (b) x?.q() else 2 }
fun null14(x: Any?): Int? { val b = x == null; if (x !is Q?) return 1; return if (!b) x.q() else 2 }
fun null15(x: Any?): Int? { val b = x is P; if (x !is Q?) return 1; return if (!b) x?.q() else 2 }
fun null16(x: Any?): Int? { val b = x is P; if (x != null) return 1; return if (b) x.p() else 2 }
fun null17(x: Any?): Int? { val b = x is P?; if (x !== null) return 0; val y = x; return if (b) y?.p() else 1 }
fun null18(x: String?): Int? { val b = x == null; return if (b) x?.length else 1 }
fun null19(x: String?): String? { val b = x == null; return if (b) x else null }
fun null24(x: Any?): Int? { x as P?; if (x != null) return 0; return x?.p() }
fun null25(x: Any?): Int? { x as P?; if (x != null) return 0; x as Q?; return x?.p() }
fun null27(x: Any?): Int { val b = x is P?; if (x != null) return 0; return if (b) x.hashCode() else 1 }
fun null28(x: Any?): Int { x as P?; if (x != null) return 0; return when (x) { null -> 1 } }
fun known1(x: Any?): Int? { x as P?; if (x != null) return 0; return x!!.p() }
fun known2(x: Any?): Int? { val b = x is P?; if (x != null) return 0; return if (b) x!!.p() else 1 }
fun known3(x: Any?): Int? { x as P?; if (x != null) return 0; return x?.v }
fun known4(x: Any?): Int? { x as P?; if (x != null) return 0; return x?.ext() }
fun known5(x: Any?): Int? { x as P?; if (x != null) return 0; return x.extN() }
fun known6(x: Any?): Int? { x as P?; if (x != null) return 0; return x?.let { it.p() } }
fun known7(x: Any?): Int? { x as P?; if (x != null) return 0; return x?.run { p() } }
fun known8(x: Any?): Int { x as P?; if (x != null) return 0; return g(x) }
fun known9(x: Any?): P? { x as P?; if (x != null) return null; return x }
fun known10(x: Any?): Int? { x as K?; if (x != null) return 0; return x?.k() }
fun known11(x: Any?) { x as K?; if (x != null) return; x?.w = K() }
fun known12(x: Any?): K? { x as K?; if (x != null) return x; return x?.w?.w }
fun known13(z: Any?): Int? { var x = z; x as P?; if (x != null) return 0; return x?.p() }
fun known15(z: Any?, y: P?): Int? { var x = z; x = y; if (x != null) return 0; return x?.p() }
fun known18(z: Any?, c: Boolean): Int? { if (c) { z as P? } else { z as P? }; if (z != null) return 0; return z?.p() }
fun known20(z: Any?): Int? { var x = z; val b = x is P?; if (x != null) return 0; return if (b) x?.p() else 1 }
fun known22(x: Any?): Int? = when { x !is P? -> 1; x != null -> 2; else -> x?.p() }
fun known23(x: Any?): Int? = when (x) { !is P? -> 1; null -> x?.p(); else -> x.p() }
fun known24(x: Any?): Int? = if (x is P? && x == null) x?.p() else 1
fun known25(x: Any?): Int? = if (x !is P? || x != null) 1 else x?.p()
fun known27(x: String?): Int? { val b = x == null; if (b) return x?.length; return x.length }
fun known28(x: Any?): Int? { x as String?; if (x != null) return x.length; return x?.length }
fun known29(x: Any?): Int? { x as Int?; if (x != null) return x + 1; return x?.plus(1) }
fun known30(x: Any?): Int? { x as List<String>?; if (x != null) return x.size; return x?.get(0)?.length }
fun known32(x: Any?): Int { x as P?; if (x != null) return 0; val y = x; return y?.p() ?: 4 }
fun known33(x: Any?): Int { x as P?; val y = x; if (x != null) return 0; return y?.p() ?: 4 }
fun known34(x: K?): Int { val b = x is P?; if (x != null) return 0; return if (b) (x?.p() ?: 1) + (x?.k() ?: 1) else 4 }

fun tried(f: () -> Any?): Any? = try { f() } catch (e: Exception) { e::class.simpleName }

fun main() {
    for (x in listOf(null, Both(), OnlyP(), OnlyQ(), K(), "text", 5, listOf("one"))) {
        println(listOf("null1" to tried { null1(x) }, "null3" to tried { null3(x) }, "null4" to tried { null4(x as? Q) }, "null5" to tried { null5(x as? Q) }, "null6" to tried { null6(x as? Q) }))
        println(listOf("null8" to tried { null8(x) }, "null9" to tried { null9(x) }, "null10" to tried { null10(x) }, "null12" to tried { null12(x) }))
        println(listOf("null14" to tried { null14(x) }, "null15" to tried { null15(x) }, "null16" to tried { null16(x) }, "null17" to tried { null17(x) }, "null18" to tried { null18(x as? String) }))
        println(listOf("null19" to tried { null19(x as? String) }, "null24" to tried { null24(x) }, "null25" to tried { null25(x) }))
        println(listOf("null27" to tried { null27(x) }, "null28" to tried { null28(x) }, "known1" to tried { known1(x) }, "known2" to tried { known2(x) }))
        println(listOf("known3" to tried { known3(x) }, "known4" to tried { known4(x) }, "known5" to tried { known5(x) }, "known6" to tried { known6(x) }, "known7" to tried { known7(x) }))
        println(listOf("known8" to tried { known8(x) }, "known9" to tried { known9(x) }, "known10" to tried { known10(x) }, "known11" to tried { known11(x) }, "known12" to tried { known12(x) }))
        println(listOf("known13" to tried { known13(x) }, "known15" to tried { known15(x, null) }, "known18" to tried { known18(x, true) }, "known20" to tried { known20(x) }, "known22" to tried { known22(x) }))
        println(listOf("known23" to tried { known23(x) }, "known24" to tried { known24(x) }, "known25" to tried { known25(x) }, "known27" to tried { known27(x as? String) }))
        println(listOf("known28" to tried { known28(x) }, "known29" to tried { known29(x) }, "known30" to tried { known30(x) }, "known32" to tried { known32(x) }, "known33" to tried { known33(x) }))
        println(listOf("known34" to tried { known34(x as? K) }))
    }
}
