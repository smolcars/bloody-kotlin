// FILE: lib/Lib.kt
package lib
interface R { fun go(): Any? }
fun hof(f: () -> Any?) = f()
inline fun direct(crossinline f: () -> Any?): Any? = object : R { val k = 1
  override fun go(): Any? { fun h() = k
   return object : R { override fun go() = object : R {
     override fun go(): Any? { val x = f(); return listOf(h(), x) } }.go() }.go() } }.go()
inline fun inLambda(crossinline f: () -> Any?): Any? = object : R { val k = 1
  override fun go(): Any? { fun h() = k
   return object : R { val m = 2; override fun go() = object : R {
     override fun go(): Any? { val x = f(); return listOf(hof { h() }, m, x) } }.go() }.go() } }.go()
// FILE: Main.kt
import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*
import lib.*

// What local classes and functions use of the instances around them
inline fun inl(crossinline f: () -> Any?): Any? = object : R { override fun go() = f() }.go()
class A(val q: Int) {
    fun objects(): Any? { class X { fun p() = q }; return object : R { override fun go() = listOf(q, hof { X().p() }, object : R { override fun go() = listOf(q, hof { X().p() }) }.go()) }.go() }
    fun lazies(): Any? { class X { fun p() = q }; fun h() = q
        return object : R { val x = q; val y by lazy { X().p() }; val z = lazy { h() + x }; override fun go() = listOf(x, y, z.value) }.go() }
    fun locals(): Any? { class X { fun p() = q }; class Y { fun a() = q
        fun b() = hof { X().p() }
            inner class Z { fun c() = listOf(q, hof { X().p() }, a()) } }
        return listOf(Y().a(), Y().b(), Y().Z().c()) }
    fun defaults(): Any? { class X { fun p() = q }; class Y(val a: Any? = X().p(), val b: Any? = hof { X().p() }) { val c = X().p(); val d = q }; val y = Y(); return listOf(y.a, y.b, y.c, y.d) }
    fun sequences(): Any? { class X { fun p() = q }; fun h() = q
        return object : R { override fun go() = sequence { yield(q); yield(X().p()); yield(h()) }.toList() }.go() }
    fun nested(): Any? { fun h() = q
        return object : R { override fun go() = object : R { override fun go() = listOf(q, hof { h() }) }.go() }.go() }
    fun nestedK(): Any? { fun h() = q
        return object : R { val k = 1; override fun go() = object : R { override fun go() = listOf(q, k, hof { h() + k }) }.go() }.go() }
    fun comparators(): Any? { fun h() = q
        return object : R { override fun go() = object : R { override fun go(): Any? { val a = q; return listOf(3, 1, 2).sortedWith(Comparator { x, y -> (x - y) * h() + a - a }) } }.go() }.go() }
    fun recursion(n: Int): Any? { fun h(n: Int): Any? { val o = object : R { override fun go() = if (n > 0) h(n - 1) else "e" }; return "$q ${o.go()}" }; return h(n) }
    fun recursionLate(n: Int): Any? { fun h(n: Int): Any? { val o = object : R { override fun go() = hof { if (n > 0) h(n - 1) else "e" } }; val r = o.go(); return "$r $q" }; return h(n) }
    fun recursiveClass(n: Int): Any? { class X(val n: Int) { fun p(): Any? = if (n == 0) q else object : R { override fun go() = hof { X(n - 1).p() } }.go() }; return X(n).p() }
    fun inlined(): Any? { class X { fun p() = q }; fun h() = q
        return inl { listOf(q, X().p(), h(), hof { X().p() }) } }
    fun inlinedK(): Any? { class X { fun p() = q }; fun h() = q
        return object : R { val k = 2; override fun go() = inl { listOf(q, k, X().p(), h(), hof { listOf(X().p(), k) }) } }.go() }
    // Local functions of a lambda that is copied into an object
    fun copied(): Any? { class X { fun p() = q }; fun h() = q
        return inl {
            fun a() = q
            fun b() = listOf(h(), X().p())
            fun c(x: Any? = q, y: Any? = hof { h() }) = listOf(x, y)
            fun String.d() = this + h()
            fun e(n: Int): Any? = if (n == 0) q else e(n - 1)
            fun f() = hof { listOf(a(), b()) }
            class Z { fun p() = q + h() }
            fun g() = Z().p()
            listOf(a(), b(), c(), c(2), "".d(), e(2), f(), g(), (::b)(), hof { b() }, object : R { override fun go() = listOf(q, b()) }.go()) } }
    fun copiedTwice(): Any? { fun h() = q
        return inl { fun a() = h() + 1
            inl { fun b() = listOf(a(), h(), q)
                b() } } }
    fun other(o: A): Any? { class X { fun p() = q }; fun A.mk() = X().p()
        fun String.mk() = X().p()
        fun A.d(x: Any? = X().p()) = x
        fun A.r() = (::X)().p()
        fun A.l() = hof { X().p() }
        return listOf(o.mk(), "".mk(), o.d(), o.r(), o.l()) }
    fun otherFun(o: A): Any? { fun h() = q
        fun A.mk() = h()
        fun String.mk() = hof { h() }
        fun A.d(x: Any? = h()) = x
        return listOf(o.mk(), "".mk(), o.d()) }
    fun other2(): Any? { class X(val s: Int) { fun p() = q + s }; return listOf(1, 2).map { X(it).p() } + run { X(5).p() } + object : R { override fun go() = listOf(3).map { X(it) }.map { it.p() } }.go() }
    fun A.ext(): Any? { class X { fun p() = q }; fun h() = q
        return object : R { override fun go() = listOf(q, X().p(), hof { X().p() }, hof { h() }) }.go() }
    fun callExt(o: A) = o.ext()
    fun A.both(): Any? { class X { fun p() = q * 10 + this@A.q }; fun h() = q * 10 + this@A.q
        return object : R { override fun go() = listOf(this@A.q, q, X().p(), hof { X().p() }, hof { h() }) }.go() }
    fun callBoth(o: A) = o.both()
    val prop: Any? get() { class X { fun p() = q }; return object : R { override fun go() = listOf(q, hof { X().p() }) }.go() }
    val init: Any?
    init { class X { fun p() = q }; init = object : R { override fun go() = listOf(q, hof { X().p() }) }.go() }
}
enum class E(val q: Int) { P(4) { override fun m(): Any? { class X { fun p() = q + w }; fun h() = w
        return object : R { override fun go() = listOf(w, hof { X().p() }, hof { h() }) }.go() }; val w = 3 }; abstract fun m(): Any? }
@JvmInline value class V(val q: Int) {
    fun a(): Any? { class X { fun p() = q }; return hof { X().p() } }
    fun b(): Any? { class X { fun p() = q }; fun h() = q
        return object : R { override fun go() = listOf(X().p(), hof { X().p() }, h(), hof { h() }) }.go() }
    fun c(): Any? { class X { fun p() = q }; fun g() = X().p()
        return listOf(X().p(), g(), hof { g() }) }
}
@JvmInline value class W(val q: String?) {
    fun a(): Any? { class X { fun p() = q }; return hof { X().p() } }
    fun b(): Any? { class X { fun p() = q }; fun h() = q
        return object : R { override fun go() = listOf(q, hof { X().p() }, h(), hof { h() }) }.go() }
}
// A suspending local function in an interface
var paused: Continuation<Unit>? = null
suspend fun pause(): Unit = suspendCoroutineUninterceptedOrReturn { paused = it; COROUTINE_SUSPENDED }
interface S { val q: Int
    suspend fun m(): Any? { suspend fun h(k: Int): Int { pause(); return q + k }
        return h(1) } }
class T(override val q: Int) : S
fun suspended(): Any? { var r: Any? = null; suspend { T(3).m() }.startCoroutine(Continuation(EmptyCoroutineContext) { r = it.getOrThrow() }); paused!!.resume(Unit); return r }

// Copies of a library's objects
class U(val w: Int) { fun a(): Any? = direct { w }; fun b(): Any? = inLambda { w }; fun c(): Any? = direct { fun z() = w
    z() } }

fun p(n: String, f: () -> Any?) { println(n + " => " + try { f() } catch (t: Throwable) { t.toString().take(150) }) }
fun main() { val a = A(1); val o = A(9)
    p("objects") { a.objects() }; p("lazies") { a.lazies() }; p("locals") { a.locals() }; p("defaults") { a.defaults() }; p("sequences") { a.sequences() }; p("nested") { a.nested() }; p("nestedK") { a.nestedK() }
    p("comparators") { a.comparators() }; p("recursion") { a.recursion(2) }; p("recursionLate") { a.recursionLate(2) }; p("recursiveClass") { a.recursiveClass(2) }; p("inlined") { a.inlined() }; p("inlinedK") { a.inlinedK() }; p("copied") { a.copied() }; p("copiedTwice") { a.copiedTwice() }
    p("other") { a.other(o) }; p("otherFun") { a.otherFun(o) }; p("other2") { a.other2() }; p("ext") { a.callExt(o) }; p("both") { a.callBoth(o) }; p("prop") { a.prop }; p("init") { a.init }; p("enum") { E.P.m() }
    p("va") { V(7).a() }; p("vb") { V(7).b() }; p("vc") { V(7).c() }; p("wa") { W("s").a() }; p("wb") { W(null).b() }
    p("suspended") { suspended() }; p("direct") { U(9).a() }; p("inLambda") { U(9).b() }; p("copied by a library") { U(9).c() }
}
