// What a Boolean `val`, or a value of a safe call, says of a value adds to what was found out since. So does each cast in an expression, a safe call's arguments or an object.
interface P { fun p(): String }
interface Q { fun q(): String }
class Both(val name: String) : P, Q { override fun p() = "$name.p"; override fun q() = "$name.q" }
class OnlyP : P { override fun p() = "only p" }
class OnlyQ : Q { override fun q() = "only q" }
open class Base { fun base() = "base" }
class Low : Base(), P { override fun p() = "low.p"; fun low() = "low" }
class Box(val v: Any?) { fun two(a: Any?, b: Any?): Any? = v }
class Generic<T>(val v: T)
sealed interface S { val s: String }
class A : S { override val s = "a" }
class B : S, P { override val s = "b"; override fun p() = "b.p"; fun b() = "b" }
open class Two(val a: Any?, val b: Any?)
fun <T> next(value: T): T = value

fun type(x: Any): String { val b = x is P; if (x !is Q) return "no Q"; return if (b) x.p() + x.q() else x.q() }
fun notNull(x: Any?): String { val b = x != null; if (x !is Q?) return "no Q"; return if (b) x.q() else "null" }
fun isNull(x: Any?): String { val b = x == null; if (x !is Q?) return "no Q"; if (b) return "null"; return x.q() }
fun checkedForNull(x: Any?): String { val b = x is P?; if (x == null) return "null"; return if (b) x.p() else "no P" }
fun never(x: Any?): String { val b = x == null; if (x !is Q) return "no Q"; return if (b) { val s: String = x; s } else x.q() }
fun subclass(x: Base): String { val b = x is P; if (x !is Low) return x.base(); return if (b) x.low() + x.p() + x.base() else x.low() }
fun superclass(x: Any): String { val b = x is CharSequence; if (x !is String) return "no String"; return if (b) x.uppercase() + x.length else x }
fun number(x: Any?): Int { val b = x is Int?; if (x == null) return 0; return if (b) x + 1 else -1 }
fun boxed(x: Any?): Int { val b = x != null; if (x !is Int?) return 0; return if (b) x + 1 else -1 }
fun several(x: Any): String { val b = x is P; val c = x is Q; return if (b && c) x.p() + x.q() else if (b) x.p() else if (c) x.q() else "neither" }
fun negated(x: Any): String { val b = x !is P; val c = x !is Q; if (b || c) return "not both"; return x.p() + x.q() }
fun inWhen(x: Any): String { val b = x is P; return when { x !is Q -> "no Q"; b -> x.p() + x.q(); else -> x.q() } }
fun afterCast(x: Any): String { val b = x is P; x as Q; return if (b) x.p() + x.q() else x.q() }
fun variable(start: Any): String { var x = next(start); val b = x is P; if (x !is Q) return "no Q"; val s = if (b) x.p() + x.q() else x.q(); x = 1; return s + x }
fun property(box: Box): String { val b = box.v is P; if (box.v !is Q) return "no Q"; return if (b) box.v.p() + box.v.q() else box.v.q() }
fun generic(box: Generic<out Any?>): String { val b = box.v != null; if (box.v !is Q?) return "no Q"; return if (b) box.v.q() else "null" }
fun <T> parameter(x: T): String { val b = x is P; if (x !is Q) return "no Q"; return if (b) x.p() + x.q() else x.q() }
fun <T : Q?> bound(x: T): String { val b = x is P?; if (x == null) return "null"; return if (b) x.p() + x.q() else x.q() }
fun alias(x: Any): String { val b = x is P; val y = x; if (y !is Q) return "no Q"; return if (b) y.p() + x.q() else y.q() }
fun aliasAfter(start: String?): String { val x = next(start); val b = x != null; val y = x; return if (b) y.uppercase() + x.length else "null" }
fun <T> parts(x: T): String { val b = x is P && x is Comparable<*>; if (x !is Q?) return "no Q"; return if (b) x.p() + x.q() else "not all" }
fun knownNull(x: Q?): String { val b = x is P; if (x != null) return x.q(); return if (b) x.q() + x.p() else "null" }
fun checkedNull(x: Any?): String { if (x != null) return "a value"; return if (x is P) x.p() else "null" }
fun ruledOut(s: S?): String { val b = s == null; if (s is A) return s.s; return if (b) "null" else when (s) { is B -> s.b() } }
fun inLambda(x: Any): String { val b = x is P; if (x !is Q) return "no Q"; return listOf(1).joinToString { if (b) x.p() + x.q() else x.q() } }
fun Any?.receiver(): String { val b = this is P; if (this !is Q) return "no Q"; return if (b) p() + this.q() else q() }
fun contract(x: CharSequence?): String { val b = x.isNullOrEmpty(); if (x !is String?) return "no String"; return if (b) "empty" else x.uppercase() }

fun safeCall(x: Any?): String { val n = x?.hashCode(); if (x !is Q?) return "no Q"; return if (n != null) x.q() else "null" }
fun safeCast(x: Any?): String { val n = x as? P; if (x !is Q) return "no Q"; n ?: return x.q(); return x.p() + x.q() }

fun castsInObject(x: Any): String { val o = object { val a = x as P; val b = x as Q }; return x.p() + x.q() }
fun castsInArguments(x: Any): String { val o = object : Two(x as P, x as Q) {}; return x.p() + x.q() + (o.a === o.b) }
fun castsInSafeCall(box: Box?, x: Any): String { if (box?.two(x as P, x as Q) != null) return x.p() + x.q(); return "null" }

fun main() {
    val values = listOf(Both("both"), OnlyP(), OnlyQ(), Low(), "text", 1)
    for (x in values) {
        println(listOf(type(x), notNull(x), isNull(x), checkedForNull(x), never(x), superclass(x), several(x), negated(x), inWhen(x), variable(x)))
        println(listOf(property(Box(x)), generic(Generic(x)), parameter(x), alias(x), inLambda(x), x.receiver(), safeCall(x), safeCast(x)))
        println(listOf(number(x), boxed(x)))
    }
    println(listOf(notNull(null), isNull(null), checkedForNull(null), never(null), generic(Generic(null)), null.receiver(), safeCall(null), safeCast(null)))
    println(listOf(number(null), boxed(null), subclass(Low()), subclass(Base()), bound(OnlyQ()), bound(Both("bound")), bound(null), ruledOut(null), ruledOut(A()), ruledOut(B())))
    println(listOf(aliasAfter(null), aliasAfter("text"), parts(Both("parts")), parts(1), knownNull(null), knownNull(OnlyQ()), checkedNull(null), checkedNull(1)))
    println(listOf(contract(""), contract(null), contract("text"), contract(StringBuilder("text")), afterCast(Both("cast")), afterCast(OnlyQ())))
    val both = Both("casts")
    println(listOf(castsInObject(both), castsInArguments(both), castsInSafeCall(Box(1), both), castsInSafeCall(null, both)))
}
