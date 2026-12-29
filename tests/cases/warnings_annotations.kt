// CASE: suppress in annotation args
// NAMES:
@Deprecated("", level = DeprecationLevel.WARNING)
const val A_LOT = 1_000_000
@Retention(AnnotationRetention.SOURCE)
@Repeatable
annotation class VarargAnno(vararg val vs: Int)
@VarargAnno(A_LOT)
@VarargAnno(@Suppress("DEPRECATION") A_LOT)
@VarargAnno(@Suppress("DEPRECATION") A_LOT, A_LOT)
@VarargAnno(A_LOT + @Suppress("DEPRECATION") A_LOT)
@VarargAnno((@Suppress("DEPRECATION") A_LOT) + (@Suppress("DEPRECATION") A_LOT))
fun f() {}
// CASE: useless jvm expose boxed
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@file:OptIn(ExperimentalStdlibApi::class)
@JvmInline value class IC(val i: Int)
@get:JvmExposeBoxed val IC.p: Int
    get() = i
class Foo
@JvmExposeBoxed("foo") constructor()
@JvmExposeBoxed("bar")
fun named() {}
fun withLocal() {
    @JvmExposeBoxed
    fun local() {}
}
// CASE: conversion of an @UnsafeNumber typealias
// NAMES:
package kotlinx.cinterop
@Target(AnnotationTarget.TYPEALIAS)
annotation class UnsafeNumber
@UnsafeNumber typealias size_t = Int
typealias plain_t = Int
fun test(s: size_t, p: plain_t) {
    s.toInt()
    p.toInt()
}
// CASE: reflection in a contract description
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import kotlin.contracts.*
@OptIn(ExperimentalContracts::class, ExperimentalExtendedContracts::class)
inline fun test(block: () -> Unit) {
    contract { (Boolean::class.isOpen) holdsIn block }
    block()
}
// CASE: @DeprecatedSinceKotlin without versions
// NAMES: -Xallow-kotlin-package
package kotlin
@Deprecated("")
@DeprecatedSinceKotlin
fun foo() {}
fun test() { foo() }
// CASE: wrong invocation kind never returns
// NAMES:
@file:OptIn(kotlin.contracts.ExperimentalContracts::class)
import kotlin.contracts.*
inline fun <R> once(fn: () -> R): R {
    contract { callsInPlace(fn, InvocationKind.EXACTLY_ONCE) }
    TODO()
}
inline fun <R> atMost(fn: () -> R): R {
    contract { callsInPlace(fn, InvocationKind.AT_MOST_ONCE) }
    throw IllegalStateException()
}
inline fun <R> calledFirst(fn: () -> R): R {
    contract { callsInPlace(fn, InvocationKind.EXACTLY_ONCE) }
    val r = fn()
    throw IllegalStateException(r.toString())
}
// CASE: @JvmOverloads on an accessor, which has no default values
// NAMES:
class C(@get:JvmOverloads val v: Int) {
    @get:JvmOverloads val w: Int = 1
    @set:JvmOverloads var u: Int = 1
}
// CASE: a deprecated function named without a call
// NAMES:
@Deprecated("old") fun old() {}
fun use() = old
// CASE: spreads and array comparisons in annotations' arguments
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.EXPRESSION)
annotation class Ann(vararg val s: String, val x: Int)
annotation class Anno(val i: Boolean)
fun foo() {}
fun test() {
    @Ann(s = *[""], x = 1)
    foo()
    @Ann(s = [""], x = 1)
    foo()
}
@Anno(['1'] == ['2'])
class MyClass
// CASE: blank trimMargin prefix in an annotation
// NAMES:
annotation class Ann(val s: String)
@Ann("".trimMargin(" ")) val a = 1
// CASE: JvmOverloads beside IntroducedAt
// NAMES:
@file:OptIn(ExperimentalVersionOverloading::class)
class C {
    @JvmOverloads
    fun foo(a: Int = 1, @IntroducedAt("1") b: Int = 2) { }
    @kotlin.jvm.JvmOverloads fun bar(a: Int = 1, @IntroducedAt("1") b: Int = 2) { }
}
@JvmOverloads fun top(a: Int = 1, b: Int = 2) { }
// CASE: redundant return
// NAMES:
fun f1(): Int = return 42
fun f2(): Unit = return
fun f3(): Int = return@f3 1
fun f4(b: Boolean): Int = if (b) return 1 else 2
val a1: Int
    get() = return 1
var a2: Int = 1
    set(value) = return Unit
fun t() = fun(): Int = return 1
class C { fun m(): String = return "" }
fun l() { fun loc(): Int = return 1 }
fun g(): Int { return 1 }
// CASE: nothing to inline
// NAMES:
typealias Action = () -> Unit
inline fun plain(x: Int) = x
inline fun withLambda(f: () -> Unit) = f()
inline fun withAlias(f: Action) = f()
inline fun withNoinline(noinline f: () -> Unit) = f
inline fun <reified T> reified(x: Any) = x is T
inline suspend fun susp() {}
inline fun withVararg(vararg fs: () -> Unit) {}
inline fun <T : () -> Unit> bounded(t: T) = t()
inline fun (() -> Unit).receiver() = this()
inline fun withExtType(f: Int.() -> Unit) = 1.f()
@Suppress("NOTHING_TO_INLINE")
inline fun suppressed() {}
inline val prop: Int get() = 1
inline val <reified T> T.ext: Int get() = 1
// CASE: opt-in annotation class used as an annotation
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Exp
@Exp
annotation class EAnno
@EAnno fun f1() {}
fun f2(@EAnno p: String) {}
@Exp @EAnno fun f3() {}
@OptIn(Exp::class) @EAnno class C
fun f4() {
    @EAnno fun local() {}
}
val v = @EAnno fun() {}
fun f5(p: @EAnno String) {}
fun f6(): @EAnno Unit {}
@OptIn(Exp::class) fun f7(p: @EAnno String) {}
// CASE: opt-in class literals, in annotations' arguments too
// NAMES:
import kotlin.reflect.KClass
annotation class VarargAnno(vararg val kClass: KClass<*>)
annotation class ArrayAnno(val kClass: Array<KClass<*>>)
@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Marker
@Marker
class Marked
val x = Marked::class
@OptIn(Marker::class) val y = Marked::class
@VarargAnno(String::class, Marked::class)
fun a() = Unit
@VarargAnno(@OptIn(Marker::class) Marked::class, (@OptIn(Marker::class) Marked)::class)
fun b() = Unit
@ArrayAnno(arrayOf(String::class, *@OptIn(Marker::class)[String::class, Marked::class]))
fun c() = Unit
@VarargAnno(@OptIn(Marker::class) String::class, Marked::class)
fun d() = Unit
// CASE: opt-in typealias as a local's declared type
// NAMES:
@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
@Target(AnnotationTarget.TYPEALIAS, AnnotationTarget.FUNCTION)
annotation class Exp
@Exp typealias TA = String
@OptIn(Exp::class) fun g() {
    val s: TA = ""
    s.hashCode()
}
fun f() {
    val s: TA = ""
    s.hashCode()
}
// CASE: redundant conversion in an annotation argument
// NAMES:
annotation class Ann(val a: Double, val b: Double)
@Ann(1.toDouble(), 1.5.toDouble()) class C
// CASE: no tail calls found
// NAMES:
// OTHER ORDER: kotlinc prints the unused expressions before the rest
tailrec fun t1(n: Int): Int = if (n == 0) 0 else t1(n - 1)
tailrec fun t2(n: Int): Int = 1
tailrec fun t3(n: Int): Int = 1 + t3(n - 1)
tailrec fun t5(n: Int) { while (n > 0) t5(n - 1) }
class K { tailrec fun Int.t6(): Int = (this - 1).t6() }
@Suppress("x")
tailrec
fun t7(n: Int) {}
fun t9() {
    tailrec fun() {}
    fun() {}
}
// CASE: deprecation
// NAMES:
@Deprecated("use g") fun old() {}
@Deprecated("no", level = DeprecationLevel.ERROR) fun gone() {}
fun f() {
    old()
    gone()
}
// CASE: suppressed warnings
// NAMES:
@Deprecated("use g") fun old() {}
@Suppress("DEPRECATION") fun f() { old() }
fun g(s: String) {
    @Suppress("UNNECESSARY_NOT_NULL_ASSERTION") val n = s!!
    @Suppress("warnings") val m = s?.length
    s!!
}
@Suppress("warnings") fun h(@Suppress("DEPRECATION") p: Unit = old()) = 1 as Int
// CASE: division by a const zero in an annotation
// NAMES:
annotation class Ann(val i: Int)
const val z = 0
@Ann(1 / z) val a = 1
@Ann(2 * 1.rem(z)) val b = 1
val c = 1 / z
@Ann(1 / 0) val d = 1
// CASE: error suppression
// NAMES:
@Suppress("RETURN_TYPE_MISMATCH")
fun f(): Int = ""
// CASE: silent error suppression
// NAMES:
@Deprecated("no", level = DeprecationLevel.ERROR) fun gone() {}
@Suppress("return_type_mismatch")
fun f(): Int = ""
@Suppress("DEPRECATION_ERROR")
fun g() = gone()
interface I {
    @Suppress("INAPPLICABLE_JVM_NAME")
    @JvmName("h")
    fun h()
}
// CASE: file suppress
// NAMES:
@file:Suppress("UNNECESSARY_SAFE_CALL")
fun f(s: String) = s?.length
