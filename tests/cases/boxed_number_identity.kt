// A number or a value class is unboxed only where the value itself is needed.
// A smart cast, !!, as or ?. used as an object passes the box on, as do the
// branches of an if, when, try or ?: whose type is declared, so === finds the
// same object. Where a value was needed in between, there is a new one.
// FILE: lib/lib.kt
package lib
class Num(val a: Int?, val v: Val?) { var any: Any? = null; var int: Int? = null }
@JvmInline value class Val(val i: Int)
@JvmInline value class Name(val s: String)
fun any(x: Any?): Any? = x
fun int(x: Int?): Int? = x
fun <T> id(x: T): T = x
inline fun <T> same(x: T): T = x
inline fun with(x: Int?, f: (Int) -> Any): Any = f(x!!)
inline fun <reified T> cast(x: Any?): Any? = x as T
// FILE: Main.kt
@file:Suppress("DEPRECATED_IDENTITY_EQUALS", "SENSELESS_COMPARISON", "UNCHECKED_CAST", "USELESS_CAST", "UNNECESSARY_NOT_NULL_ASSERTION", "UNNECESSARY_SAFE_CALL", "USELESS_ELVIS")
import lib.*

fun p(name: String, vararg b: Boolean) = println(name + b.joinToString("") { if (it) " same" else " new" })

fun notNull(a: Int?, c: Any?) {
    p("!!", any(a!!) === c, int(a!!) === c, id(a!!) === c, same<Any>(a!!) === c, (a!! as Any) === c, listOf(a!!)[0] === c, Pair(a!!, 1).first === c, arrayOf<Any?>(a!!)[0] === c)
    val b = a!!; val back: Int? = b; val int: Int = a!!
    p("!! val", any(b) === c, back === c, any(int) === c, with(a) { it } === c)
}
fun smart(a: Int?, c: Any?) {
    if (a == null) return
    val any: Any = a; val nullable: Int? = a; val inferred = a; val int: Int = a; val more = inferred
    p("smart", any(a) === c, any === c, nullable === c, inferred === c, any(int) === c, more === c, a === c, a !== c)
    var changed = a; p("smart var", changed === c); changed = null; println(changed)
    p("smart scope", a.also { } === c, a.takeIf { it > 1 } === c, a.let { it } === c, a.run { this } === c, a?.also { } === c)
}
fun cast(c: Any) {
    val int = c as Int; val nullable: Int? = c as Int; val safe: Any? = c as? Int
    p("as", any(c as Int) === c, any(int) === c, nullable === c, safe === c, cast<Int>(c) === c)
    if (c is Int) { val x = c; p("is", any(c) === c, x === c, id(c) === c) }
}
fun safe(a: Int?, c: Any?) = p("?.", a?.also { } === c, a?.takeIf { it > 1 } === c, a?.apply { } === c, a?.let { it } === c, a?.coerceAtLeast(1) === c)
fun branches(a: Int?, c: Any?, b: Boolean, d: Int) {
    if (a == null) return
    val lit: Int? = if (b) a else 5; val int: Int? = if (b) a else d; val any: Any? = if (b) a else 5; val inferred = if (b) a else 5
    val num: Number = when { b -> a; else -> 5 }; val tried: Int? = try { a } catch (e: Exception) { 5 }; val cmp: Comparable<Int> = if (b) a else 5
    p("branches", lit === c, int === c, any === c, any(inferred) === c, num === c, tried === c, cmp === c, int(if (b) a else 5) === c)
}
fun elvis(a: Int?, c: Any?, d: Int) {
    val any: Any = a ?: 5; val int: Int? = a ?: d; val num: Number? = a ?: d; val inferred = a ?: 5; val x = Num(a, null); x.any = a ?: 5
    p("elvis", any === c, int === c, num === c, any(inferred) === c, x.any === c, any(a ?: 5) === c)
}
fun returned(a: Int?): Any { if (a == null) return 0; return a }
fun returnedNumber(a: Int?): Number = a!!
fun returnedBranch(a: Int?): Int? = if (a != null) a else 5
fun returnedAny(a: Int?): Any? = if (a != null) a else 5
fun returnedElvis(a: Int?): Any = a ?: 5
fun returnedJump(a: Int?): Any? { return a ?: return null }
fun member(x: Num, a: Any?, v: Any?) {
    if (x.a != null && x.v != null) p("member", any(x.a) === a, any(x.v) === v)
    x.int = x.a!!; x.any = x.v!!; p("set", x.int === a, x.any === v)
}
fun value(v: Val?, c: Any?, s: Name?) {
    p("value", any(v!!) === c, any(c as Val) === c, any(c as? Val) === c, any(s!!) === (s as Any))
    val w = v!!; if (v != null) { val x = v; p("value val", any(v) === c, any(x) === c, any(w) === c) }
}
fun <T : Int?> generic(a: T, c: Any?) { if (a != null) p("generic", any(a) === c, any(a!!) === c) }
fun others(l: Long?, d: Double?, s: Short?, ch: Char?) {
    val a: Any? = l; val b: Any? = d; val c: Any? = s; val e: Any? = ch
    p("others", any(l!!) === a, any(d!!) === b, any(s!!) === c, any(ch!!) === e, l === a, d === b)
}
fun values(a: Int?, b: Boolean, l: Long) {
    val x: Long? = if (b) 1 else 2; val y: Byte? = if (b) 1 else 2; val z: Short? = when { b -> 3; else -> l.toShort() }; val u: ULong? = if (b) 1u else 2u
    println("${x!! + 1} $y $z $u ${a!!} ${a!! + 1} ${a!!.toLong()} ${a!! == 1000} ${a!!.equals(1000)} ${a == any(1000)}")
}

fun main() {
    val a: Int? = "1000".toInt() as Int?; val v: Val? = Val(1000)
    notNull(a, a); smart(a, a); cast(a!! as Any); safe(a, a); branches(a, a, true, 4); elvis(a, a, 4); member(Num(a, v), a, v); value(v, v, Name("s")); generic(a, a)
    p("returned", returned(a) === a, returnedNumber(a) === a, returnedBranch(a) === a, returnedAny(a) === a, returnedElvis(a) === a, returnedJump(a) === a)
    others(1000L, 1.5, 1000, '\u1234'); values(a, true, 7); values(a, false, 7)
    for (f in listOf({ any((null as Int?)!!) }, { any(("s" as Any) as Int) }, { any((null as Any?) as Int) })) println(runCatching(f).exceptionOrNull()?.javaClass)
}
