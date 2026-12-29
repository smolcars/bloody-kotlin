// A class gets a bridge from a member of one interface to one of another only if they override each other, not if they are overloads.
// CASE: a function that a superclass has beside an overload of an interface
// FILE: Main.kt
interface Base {
    fun p(x: String?) = "B"
    fun q(x: Any) = "Bq"
    fun r(x: List<Int>) = "Br"
}
interface I : Base {
    fun p(x: Number) = "I"
    fun q(x: String) = "Iq"
    fun r(x: Set<Int>) = "Ir"
}
open class S : Base
open class S0 : S()
open class T : Base { override fun p(x: String?) = "T" }
class A : S(), I
class B : S0(), I
class C : I
class D : T(), I
class E : S(), I { override fun p(x: Number) = "E" }
class F : S(), I {
    override fun p(x: String?) = "F"
    fun supers() = super<I>.p(1) + super<S>.p("") + super<I>.p("")
}
fun main() {
    for (c in listOf(A(), B(), C(), D(), E(), F())) {
        said({ c.p("") }, { c.p(null) }, { c.p(1) }, { (c as Base).p("") }, { c.q(1) }, { c.q("") }, { (c as Base).q("") }, { c.r(listOf()) }, { c.r(setOf()) })
    }
    println(F().supers())
    show(A::class.java, B::class.java, C::class.java, D::class.java, E::class.java, F::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: generic interfaces
// FILE: Main.kt
interface Base<T> { fun p(x: T) = "B" }
interface I : Base<String> { fun p(x: Number) = "I" }
interface J : Base<String> { override fun p(x: String) = "J"; fun p(x: Number) = "Jn" }
interface K<U> : Base<U> { fun p(x: Number) = "K" }
interface L : Base<Int> { override fun p(x: Int) = "L"; fun p(x: String) = "Ls" }
interface M : Base<Int> { fun p(x: String) = "M" }
interface N : Base<Int?> { fun p(x: Int) = "N" }
interface O : Base<Int?> { override fun p(x: Int?) = "O"; fun p(x: Int) = "On" }
interface P<A : Number> : Base<A> { override fun p(x: A) = "P"; fun p(x: String) = "Ps" }
interface Q : Base<Array<String>> { override fun p(x: Array<String>) = "Q"; fun p(x: Array<Int>) = "Qn" }
open class S : Base<String>
open class SG<T> : Base<T>
open class SI : Base<Int>
open class SN<A : Number> : Base<A>
open class SM<A : Number> : SN<A>()
class CI : S(), I
class CIG : SG<String>(), I
class CJ : S(), J
class CJG : SG<String>(), J
class CK : S(), K<String>
class CL : SI(), L
class CLN : SN<Int>(), L
class CLM : SM<Int>(), L
class CM : SI(), M
class CN : SG<Int?>(), N
class CO : SG<Int?>(), O
class CP : SI(), P<Int>
class CQ : SG<Array<String>>(), Q
fun main() {
    for (c in listOf(CI(), CIG())) said({ c.p("") }, { c.p(1) }, { (c as Base<String>).p("") })
    for (c in listOf(CJ(), CJG())) said({ c.p("") }, { c.p(1) }, { (c as Base<String>).p("") })
    for (c in listOf(CL(), CLN(), CLM())) said({ c.p("") }, { c.p(1) }, { (c as Base<Int>).p(1) })
    val (k, m, n) = Triple(CK(), CM(), CN())
    said({ k.p("") }, { k.p(1) }, { (k as Base<String>).p("") }, { m.p("") }, { m.p(1) }, { (m as Base<Int>).p(1) }, { n.p(null) }, { n.p(1) }, { (n as Base<Int?>).p(1) })
    val (o, p, q) = Triple(CO(), CP(), CQ())
    said({ o.p(null) }, { o.p(1) }, { (o as Base<Int?>).p(1) }, { p.p(1) }, { p.p("") }, { (p as Base<Int>).p(1) })
    said({ q.p(arrayOf("")) }, { q.p(arrayOf(1)) }, { (q as Base<Array<String>>).p(arrayOf("")) })
    show(CI::class.java, CIG::class.java, CJ::class.java, CJG::class.java, CK::class.java, CL::class.java, CLN::class.java, CLM::class.java)
    show(CM::class.java, CN::class.java, CO::class.java, CP::class.java, CQ::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: properties, extensions, suspend functions, value classes, varargs and default values
// FILE: Main.kt
import kotlin.coroutines.*
@JvmInline value class V(val s: String)
interface Base {
    val String?.e get() = "Be"
    var Int.w: String get() = "Bw"; set(v) { println("Base sets $v") }
    fun String?.x() = "Bx"
    suspend fun u(x: String?) = "Bu"
    fun v(x: V) = "Bv"
    fun two(a: Int, b: String?) = "B2"
    fun d(x: String? = "none") = "Bd$x"
    fun va(vararg x: String) = "Bva${x.size}"
    var y: String get() = "By"; set(v) { println("Base has $v") }
}
interface I : Base {
    val Number.e get() = "Ie"
    var Long.w: String get() = "Iw"; set(v) { println("I sets $v") }
    fun Number.x() = "Ix"
    suspend fun u(x: Number) = "Iu"
    fun v(x: String) = "Iv"
    fun two(a: Int, b: Number) = "I2"
    fun d(x: Number = 5) = "Id$x"
    fun va(x: String) = "Iva"
    override var y: String get() = "Iy"; set(v) { println("I has $v") }
}
open class S : Base
class C : S(), I
suspend fun suspending(c: C) = c.u("") + c.u(1) + (c as Base).u("")
fun main() {
    val c = C()
    with(c) {
        said({ "".e }, { 1.5.e }, { 1.w }, { 1L.w }, { "".x() }, { 1.x() }, { 1.w = "a" }, { 1L.w = "b" }, { y = "c" }, { y })
        said({ v(V("")) }, { v("") }, { two(1, "") }, { two(1, 2) }, { d(x = "a") }, { d(x = 1) }, { va("") }, { va("", "") }, { va() })
    }
    with(c as Base) { said({ "".e }, { 1.w }, { "".x() }, { 1.w = "d" }, { y = "e" }, { v(V("")) }, { two(1, "") }, { d() }, { va("") }) }
    val block: suspend () -> String = { suspending(c) }
    block.startCoroutine(Continuation(EmptyCoroutineContext) { said({ it.getOrThrow() }) })
    show(C::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: members of generic interfaces that take their type parameters in other ways
// FILE: Main.kt
import kotlin.coroutines.*
interface Base<K, T> {
    val T.e get() = "Be"
    var T.w: Any get() = "Bw"; set(v) { println("Base sets $v") }
    var held: T? get() = null; set(v) { println("Base has $v") }
    fun T.x(k: K) = "Bx"
    context(t: T) fun c() = "Bc"
    context(t: T) val i get() = "Bi"
    suspend fun u(x: T) = "Bu"
    fun all(vararg x: T) = "Ba${x.size}"
    fun d(k: K, x: T? = null) = "Bd$x"
}
interface Swapped<T, K> : Base<K, T>
interface I : Swapped<String, Int> {
    override val String.e get() = "Ie"
    val Number.e get() = "Ien"
    override var String.w: Any get() = "Iw"; set(v) { println("I sets $v") }
    var Number.w: Any get() = "Iwn"; set(v) { println("I sets $v of a number") }
    override var held: String? get() = "Ih"; set(v) { println("I has $v") }
    override fun String.x(k: Int) = "Ix"
    fun Number.x(k: Int) = "Ixn"
    fun String.x(k: String) = "Ixs"
    context(t: String) override fun c() = "Ic"
    context(t: Number) fun c() = "Icn"
    context(t: String) override val i get() = "Ii"
    override suspend fun u(x: String) = "Iu"
    suspend fun u(x: Number) = "Iun"
    override fun all(vararg x: String) = "Ia${x.size}"
    fun all(x: Number) = "Ian"
    override fun d(k: Int, x: String?) = "Id$x"
    fun d(k: String, x: String?) = "Ids$x"
}
interface J : Swapped<String, Int> {
    val Number.e get() = "Jen"
    var Number.w: Any get() = "Jwn"; set(v) { println("J sets $v") }
    fun Number.x(k: Int) = "Jxn"
    context(t: Number) fun c() = "Jcn"
    suspend fun u(x: Number) = "Jun"
    fun all(x: Number) = "Jan"
    fun d(k: String, x: String?) = "Jds$x"
}
open class S : Swapped<String, Int>
open class SK<A> : Swapped<A, Int>
class CI : S(), I
class CIK : SK<String>(), I
class CJ : S(), J
class CJK : SK<String>(), J
fun started(block: suspend () -> Any?) { block.startCoroutine(Continuation(EmptyCoroutineContext) { said({ it.getOrThrow() }) }) }
fun inherited(b: Base<Int, String>) {
    with(b) {
        said({ "".e }, { "".w }, { "".w = "a" }, { held }, { held = "b" }, { "".x(1) }, { all("", "") }, { d(1) }, { d(1, "c") })
        context("") { said({ c() }, { i }) }
        started { u("") }
    }
}
fun main() {
    for (c in listOf(CI(), CIK())) {
        inherited(c)
        with(c) { said({ "".e }, { 1.e }, { "".w }, { 1.w }, { 1.w = "d" }, { "".x(1) }, { 1.x(1) }, { "".x("") }, { all("") }, { all(1) }, { d(1) }, { d("", "") }) }
        context(1) { said({ c.c() }) }
        started { c.u("") + c.u(1) }
    }
    for (c in listOf(CJ(), CJK())) {
        inherited(c)
        with(c) { said({ "".e }, { 1.e }, { "".w }, { 1.w }, { 1.w = "d" }, { "".x(1) }, { 1.x(1) }, { all("") }, { all(1) }, { d(1) }, { d("", "") }) }
        context(1) { said({ c.c() }) }
        started { c.u("") + c.u(1) }
    }
    show(CI::class.java, CIK::class.java, CJ::class.java, CJK::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: functions with type parameters of their own
// FILE: Main.kt
interface Base<T> { fun <U : T> g(x: U) = "G"; fun <U> h(x: U, y: T) = "H" }
interface I : Base<Number> {
    override fun <U : Number> g(x: U) = "Ig"
    fun <U : CharSequence> g(x: U) = "Igc"
    override fun <W> h(x: W, y: Number) = "Ih"
    fun <W> h(x: W, y: String) = "Ihs"
}
interface J : Base<Number> { fun <U : CharSequence> g(x: U) = "J"; fun <W> h(x: W, y: String) = "Jh" }
open class S : Base<Number>
class CI : S(), I
class CJ : S(), J
fun main() {
    val (i, j) = CI() to CJ()
    said({ i.g(1) }, { i.g("") }, { (i as Base<Number>).g(1) }, { i.h("", 1) }, { i.h("", "") }, { (i as S).h("", 1) })
    said({ j.g(1) }, { j.g("") }, { (j as Base<Number>).g(1) }, { j.h("", 1) }, { j.h("", "") }, { (j as S).h("", 1) })
    show(CI::class.java, CJ::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: bounds that name other type parameters or come in another order
// FILE: Main.kt
interface Base<T> {
    fun <W : U, U : T> chain(x: W) = "B"
    fun <W : U, U : T> many(vararg x: W) = "Bm"
    fun <U : T> inside(x: Array<U>, y: List<U>) = "Bi"
    fun <U : T> U.e(y: U?) = "Be"
    val <U : T> U.p get() = "Bp"
}
interface I : Base<Number> {
    override fun <W : U, U : Number> chain(x: W) = "I"
    fun <W : U, U : CharSequence> chain(x: W) = "In"
    override fun <W : U, U : Number> many(vararg x: W) = "Im"
    fun <W : U, U : CharSequence> many(vararg x: W) = "Imn"
    override fun <U : Number> inside(x: Array<U>, y: List<U>) = "Ii"
    fun <U : CharSequence> inside(x: Array<U>, y: List<U>) = "Iin"
    override fun <U : Number> U.e(y: U?) = "Ie"
    fun <U : CharSequence> U.e(y: U?) = "Ien"
    override val <U : Number> U.p get() = "Ip"
    val <U : CharSequence> U.p get() = "Ipn"
}
open class S : Base<Number>
open class SK<T> : Base<T>
class C : S(), I
class CK : SK<Number>(), I
/// Which of the two methods is the bridge differs from JetBrains', so they aren't shown.
interface Both { fun <U> both(x: U) where U : CharSequence, U : Comparable<U> = "Bb" }
interface IBoth : Both { override fun <U> both(x: U) where U : Comparable<U>, U : CharSequence = "Ib" }
open class SBoth : Both
class CBoth : SBoth(), IBoth
fun base(b: Base<Number>) = with(b) { said({ chain(1) }, { many(1) }, { inside(arrayOf(1), listOf()) }, { 1.e(null) }, { 1.p }) }
fun main() {
    said({ CBoth().both("") }, { (CBoth() as Both).both("") })
    base(C()); base(CK())
    with(C()) { said({ chain(1) }, { chain("") }, { many(1) }, { many("") }, { inside(arrayOf(1), listOf()) }, { inside(arrayOf(""), listOf()) }, { 1.e(null) }, { "".e(null) }, { 1.p }, { "".p }) }
    show(C::class.java, CK::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: abstract overloads, delegation, objects and enums
// FILE: Main.kt
interface Base { fun p(x: String?) = "B"; fun q(x: Any): Any = "Bq" }
interface A : Base {
    fun p(x: Number): String
    override fun q(x: Any): String = "Aq"
    fun q(x: String): Any = "Aqs"
}
interface X : Base { fun p(x: Number) = "X" }
interface Y : Base { fun p(x: Number) = "Y"; override fun p(x: String?) = "Yp" }
abstract class S : Base
abstract class SA : S(), A
class C : SA() { override fun p(x: Number) = "C" }
class D(b: A) : S(), A by b
class E : S(), X, Y { override fun p(x: Number) = super<X>.p(x) + super<Y>.p(x) + super<X>.p("") + super<Y>.p("") }
enum class F : X { ONE, TWO { override fun p(x: Number) = "TWO" } }
object O : S(), X
private val anonymous = object : S(), X {}
fun main() {
    for (c in listOf(C(), D(C()))) said({ c.p("") }, { c.p(1) }, { c.q("") }, { c.q(1) }, { (c as Base).q("") })
    val e = E()
    said({ e.p("") }, { e.p(1) }, { (e as Base).p("") })
    for (x in listOf<X>(O, anonymous, F.ONE, F.TWO)) said({ x.p("") }, { x.p(1) }, { (x as Base).p("") })
    show(SA::class.java, C::class.java, D::class.java, E::class.java, O::class.java, anonymous.javaClass)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: value classes beside what they hold
// FILE: Main.kt
@JvmInline value class V(val s: String)
@JvmInline value class W(val v: V)
interface Base<T> {
    fun p(x: T) = "B"
    fun two(a: Int, x: T) = "B2"
    val T.e get() = "Be"
    var T.w: Int get() = 1; set(v) { println("Base sets $v") }
    fun array(x: Array<T>) = "Ba"
    suspend fun s(x: T) = "Bs"
    fun d(x: T, y: Int = 1) = "Bd$y"
}
interface I : Base<V> {
    fun p(x: String) = "I"
    fun two(a: Int, x: String) = "I2"
    val String.e get() = "Ie"
    var String.w: Int get() = 2; set(v) { println("I sets $v") }
    fun array(x: Array<String>) = "Ia"
    suspend fun s(x: String) = "Is"
    fun d(x: String, y: Int = 1) = "Id$y"
}
interface J : Base<V> {
    override fun p(x: V) = "J"
    fun p(x: String) = "Js"
    override val V.e get() = "Je"
    val String.e get() = "Jes"
    override fun array(x: Array<V>) = "Ja"
    fun array(x: Array<String>) = "Jas"
    override fun d(x: V, y: Int) = "Jd$y"
    fun d(x: String, y: Int = 1) = "Jds$y"
}
interface K : Base<V?> { fun p(x: String?) = "K"; fun p(x: V) = "Kv" }
interface L : Base<W> { fun p(x: V) = "L"; fun p(x: String) = "Ls" }
interface M : Base<UInt> { override fun p(x: UInt) = "M"; fun p(x: Int) = "Mi" }
interface N : Base<UByte> { fun p(x: Byte) = "N" }
interface O : Base<String> { fun p(x: V) = "O" }
open class S<T> : Base<T>
open class SV : Base<V>
class CI : SV(), I
class CIG : S<V>(), I
class CIN : I
class CJ : SV(), J
class CJG : S<V>(), J
class CJN : J
class CK : S<V?>(), K
class CL : S<W>(), L
class CM : S<UInt>(), M
class CMN : M
class CN : S<UByte>(), N
class CO : S<String>(), O
fun <T> all(b: Base<T>, x: T) = with(b) { said({ p(x) }, { two(1, x) }, { x.e }, { x.w }, { x.w = 3 }, { d(x) }, { d(x, 2) }) }
fun main() {
    all(CI(), V("")); all(CIG(), V("")); all(CIN(), V("")); all(CJ(), V("")); all(CJG(), V("")); all(CJN(), V(""))
    all(CK(), V("")); all(CK(), null); all(CL(), W(V(""))); all(CM(), 1u); all(CMN(), 1u); all(CN(), 1.toUByte()); all(CO(), "")
    for (c in listOf(CI(), CIG(), CIN())) with(c) { said({ p("") }, { p(V("")) }, { two(1, "") }, { "".e }, { V("").e }, { "".w = 4 }, { d("") }, { d(V("")) }, { array(arrayOf("")) }, { array(arrayOf(V(""))) }) }
    for (c in listOf(CJ(), CJG(), CJN())) with(c) { said({ p("") }, { p(V("")) }, { "".e }, { V("").e }, { d("") }, { d(V("")) }, { array(arrayOf("")) }, { array(arrayOf(V(""))) }) }
    said({ CK().p("") }, { CK().p(V("")) }, { CK().p(null as V?) }, { CL().p("") }, { CL().p(V("")) }, { CL().p(W(V(""))) }, { CM().p(1) }, { CM().p(1u) }, { CMN().p(1) }, { CN().p(1.toByte()) }, { CO().p(V("")) })
    show(CI::class.java, CIG::class.java, CJ::class.java, CJG::class.java)
    show(CK::class.java, CL::class.java, CM::class.java, CN::class.java, CO::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: a type parameter with a bound beside its bound
// FILE: Main.kt
interface Base<T> {
    fun <U : T> g(x: U, y: T) = "B"
    fun <U : T> h(x: T, y: U) = "Bh"
    fun <U : T> array(x: Array<U>, y: T) = "Ba"
    fun <U : T> U.e(y: T) = "Be"
}
interface I : Base<Number> {
    fun g(x: Any, y: Number) = "I"
    fun <U> h(x: Number, y: U) = "Ih"
    fun <U> array(x: Array<U>, y: Number) = "Ia"
    fun Any.e(y: Number) = "Ie"
}
interface J : Base<Number> {
    override fun <U : Number> g(x: U, y: Number) = "J"
    fun g(x: Any, y: Number) = "Ja"
    override fun <U : Number> h(x: Number, y: U) = "Jh"
    fun <U : Any> h(x: Number, y: U) = "Jha"
}
interface K : Base<Number> {
    fun g(x: Any, y: Number) = "Ka"
    override fun <U : Number> g(x: U, y: Number) = "K"
    fun <U, W> h(x: Number, y: U) = "Kh2"
    override fun <U : Number> h(x: Number, y: U) = "Kh"
}
interface L : Base<Number> { fun <U : Number> g(x: Any, y: Number) = "L" }
open class S : Base<Number>
open class SG<T> : Base<T>
class CI : S(), I
class CIG : SG<Number>(), I
class CIN : I
class CJ : S(), J
class CJG : SG<Number>(), J
class CJN : J
class CK : S(), K
class CKN : K
class CL : S(), L
fun main() {
    for (c in listOf<Base<Number>>(CI(), CIG(), CIN(), CJ(), CJG(), CJN(), CK(), CKN(), CL())) with(c) { said({ g(1, 2) }, { h(1, 2) }, { array(arrayOf(1), 2) }, { 1.e(2) }) }
    for (c in listOf(CI(), CIG(), CIN())) with(c) { said({ g("", 2) }, { h(1, "") }, { "".e(2) }, { array(arrayOf(""), 2) }) }
    for (c in listOf(CJ(), CJG(), CJN())) with(c) { said({ g(1, 2) }, { g("", 2) }, { h(1, "") }) }
    for (c in listOf(CK(), CKN())) with(c) { said({ g(1, 2) }, { g("", 2) }, { h<Int>(1, 2) }, { h<Int, String>(1, 2) }) }
    said({ CL().g(1, 2) }, { CL().g<Int>("", 2) })
    show(CI::class.java, CIG::class.java, CIN::class.java, CJ::class.java, CJG::class.java, CJN::class.java, CK::class.java, CKN::class.java, CL::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: an interface that overrides nothing comes first
// FILE: Main.kt
import kotlin.coroutines.*
@JvmInline value class V(val s: String)
interface Base<T> {
    fun p(x: T) = "B"
    fun T.e(y: List<T>) = "Be"
    var T.w: T get() = this; set(v) { println("Base sets $v") }
    var held: T? get() = null; set(v) { println("Base has $v") }
    suspend fun s(x: T) = "Bs"
    fun d(x: T, y: Int = 1) = "Bd$y"
    fun array(x: Array<T>) = "Ba"
    fun <U : T> own(x: U) = "Bo"
    fun <W : U, U : T> chain(vararg x: W) = "Bc"
    val <U : T> U.i get() = "Bi"
}
interface J<T> : Base<T>
interface I : Base<Int> {
    override fun p(x: Int) = "I"
    override fun Int.e(y: List<Int>) = "Ie"
    override var Int.w: Int get() = 5; set(v) { println("I sets $v") }
    override var held: Int? get() = 6; set(v) { println("I has $v") }
    override suspend fun s(x: Int) = "Is"
    override fun d(x: Int, y: Int) = "Id$y"
    override fun array(x: Array<Int>) = "Ia"
    override fun <U : Int> own(x: U) = "Io"
    override fun <W : U, U : Int> chain(vararg x: W) = "Ic"
    override val <U : Int> U.i get() = "Ii"
}
interface IV : Base<V> {
    override fun p(x: V) = "V"
    override fun V.e(y: List<V>) = "Ve"
    override var V.w: V get() = V("w"); set(v) { println("V sets $v") }
    override suspend fun s(x: V) = "Vs"
    override fun d(x: V, y: Int) = "Vd$y"
    override fun array(x: Array<V>) = "Va"
}
interface I2 : I { override fun p(x: Int) = "I2" }
interface IA : Base<Int> { override fun p(x: Int): String; override var held: Int?; override fun <U : Int> own(x: U): String }
interface N : Base<CharSequence> { override fun <U : CharSequence> own(x: U) = "N"; fun <U : Number> own(x: U) = "Nn" }
interface NA : Base<CharSequence> { override fun <U : CharSequence> own(x: U): String; fun <U : Number> own(x: U) = "Na" }
class A : J<Int>, I
class B : I, J<Int>
class C : J<V>, IV
class D : IV, J<V>
class E : J<Int>, I, I2
class F : J<Int>, I2
class G : J<Int>, IA { override fun p(x: Int) = "G"; override var held: Int? = 3; override fun <U : Int> own(x: U) = "Go" }
abstract class H : J<Int>, IA
class K : H() { override fun p(x: Int) = "K"; override var held: Int? = 4; override fun <U : Int> own(x: U) = "Ko" }
class L : J<CharSequence>, N
class M : NA, N { override fun <U : CharSequence> own(x: U) = "M"; override fun <U : Number> own(x: U) = super<N>.own(x) + super<NA>.own(x) }
object O : J<Int>, I
enum class P : J<Int>, I { X, Y { override fun p(x: Int) = "Y" } }
fun <T> all(b: Base<T>, x: T, array: Array<T>) = with(b) {
    x.w = x; held = x
    said({ p(x) }, { x.e(listOf()) }, { x.w }, { held }, { d(x) }, { d(x, 2) }, { array(array) }, { own(x) }, { x.i })
    val block: suspend () -> String = { s(x) }
    block.startCoroutine(Continuation(EmptyCoroutineContext) { said({ it.getOrThrow() }) })
}
fun main() {
    for (b in listOf<Base<Int>>(A(), B(), E(), F(), G(), K(), O, P.X, P.Y, object : J<Int>, I {})) all(b, 1, arrayOf(1))
    for (b in listOf<Base<V>>(C(), D())) all(b, V("x"), arrayOf(V("y")))
    for (b in listOf<Base<CharSequence>>(L(), M())) all(b, "x", arrayOf("y"))
    with(A()) { said({ p(1) }, { 1.e(listOf()) }, { 1.w }, { held }, { d(1) }, { array(arrayOf(1)) }, { own(1) }, { chain(1, 2) }, { 1.i }) }
    with(C()) { said({ p(V("")) }, { V("").e(listOf()) }, { V("").w }, { held }, { d(V("")) }, { array(arrayOf(V(""))) }, { own(V("")) }) }
    said({ L().own("") }, { L().own(1) }, { M().own("") }, { M().own(1) })
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: an interface between with a bound for the type parameter
// FILE: Main.kt
interface Base<T> { fun p(x: T) = "B" }
interface Bounded<T : Comparable<T>> : Base<T> { override fun p(x: T) = "C" }
interface I : Bounded<String> { fun p(x: Int) = "I" }
interface J : Bounded<String> { override fun p(x: String) = "J"; fun p(x: Int) = "Ji" }
open class S : Bounded<String>
open class SG<T : Comparable<T>> : Bounded<T>
open class SB : Base<String>
class A : I
class B : S(), I
class C : SG<String>(), I
class D : SB(), I
class E : J
class F : S(), J
class G : SG<String>(), J
class H : SB(), J
class K : Bounded<String>, I
class L : Base<String>, J
fun main() {
    for (c in listOf<Base<String>>(A(), B(), C(), D(), E(), F(), G(), H(), K(), L())) said({ c.p("") }, { (c as Bounded<String>).p("") }, { if (c is I) c.p("") + c.p(1) else (c as J).p("") + c.p(1) })
    show(A::class.java, B::class.java, C::class.java, D::class.java, E::class.java, F::class.java, G::class.java, H::class.java, K::class.java, L::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: descriptors and signatures of inherited functions
// FILE: Main.kt
interface Base<T> {
    fun <U : T> g(x: U, y: T) = "B"
    fun <W : U, U : T> h(x: W, vararg y: U) = "Bh"
    fun <U : List<T>> l(x: U): U = x
    val <U : T> U.p: U get() = this
    fun <U : T?> n(x: U, y: U?) = "Bn"
    fun all(vararg x: T) = "Ba"
    fun plain(x: T): T = x
}
interface J : Base<Number>
interface JT<T : Int> : Base<T>
interface JI : Base<Int>
interface JL<A> : Base<List<A>>
open class S : Base<Number>
open class SI : Base<Int>
open class SL<A> : Base<List<A>>
abstract class ST<T : Int> : Base<T>
class SJ : J
class SJL : JL<String>
fun main() {
    val names = listOf("J", "JI", "JL", "JT", "J\$DefaultImpls", "JI\$DefaultImpls", "JL\$DefaultImpls", "JT\$DefaultImpls", "S", "SI", "SL", "ST", "SJ", "SJL")
    for (c in names.map { Class.forName(it) }) {
        println(c.name)
        for (m in c.declaredMethods.map { Integer.toHexString(it.modifiers) + " " + it.returnType.name + " " + it.toGenericString().substringAfter(' ') }.sorted()) println("   $m")
    }
    with(SI()) { println(listOf(g(1, 2), h(1, 2, 3), l(listOf(4)), 5.p, n(6, null), all(9))) }
    with(SJ()) { println(listOf(g(1, 2), h(1, 2, 3), l(listOf(4)), 5.p, n(6, null), all(9))) }
}
// CASE: interfaces of a library
// FILE: lib/Lib.kt
package lib
interface Base<T> { fun p(x: T) = "B"; fun q(): Any = "Bq" }
interface I : Base<String> { fun p(x: Number) = "I"; override fun q(): String = "Iq" }
interface J : Base<String> { override fun p(x: String) = "J"; fun p(x: Number) = "Jn" }
interface K : Base<Int> { fun p(x: Number) = "Kn"; override fun p(x: Int) = "K" }
interface L : Base<Int> { fun p(x: Number) = "Ln"; override fun p(x: Int): String }
interface M : Comparable<Int> { override fun compareTo(other: Int) = 1; fun compareTo(other: String) = 2 }
interface N : Comparator<Int> { override fun compare(a: Int, b: Int) = 1; fun compare(a: String, b: String) = 2 }
interface One : Comparable<Int> { override fun compareTo(other: Int) = 3 }
open class S : Base<String>
open class SI : Base<Int>
// FILE: Main.kt
import lib.*
open class T : Base<String>
class A : S(), I
class B : T(), I
class C : I
class D : S(), J
class E : T(), J
class F : J
class G : SI(), K
class H : K
abstract class LA : L
class LB : LA() { override fun p(x: Int) = "LB" }
class MA : M
class NA : N
class OneA : One
fun main() {
    for (c in listOf(A(), B(), C())) said({ c.p("") }, { c.p(1) }, { (c as Base<String>).p("") }, { c.q() }, { (c as Base<String>).q() })
    for (c in listOf(D(), E(), F())) said({ c.p("") }, { c.p(1) }, { (c as Base<String>).p("") })
    for (c in listOf(G(), H())) said({ c.p(1.5) }, { c.p(1) }, { (c as Base<Int>).p(1) })
    val (l, m) = LB() to MA()
    said({ l.p(1.5) }, { l.p(1) }, { (l as Base<Int>).p(1) }, { m.compareTo(1) }, { m.compareTo("") }, { (m as Comparable<Int>).compareTo(1) })
    show(A::class.java, B::class.java, C::class.java, D::class.java, E::class.java, F::class.java, G::class.java, H::class.java)
    val (n, one) = NA() to OneA()
    said({ n.compare(1, 1) }, { n.compare("", "") }, { (n as Comparator<Int>).compare(1, 1) }, { one.compareTo(1) }, { (one as Comparable<Int>).compareTo(1) })
    show(LA::class.java, LB::class.java, MA::class.java, NA::class.java, OneA::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: value classes and bounded type parameters of a library
// FILE: lib/Lib.kt
package lib
@JvmInline value class V(val s: String)
interface Base<T> {
    fun p(x: T) = "B"
    var T.w: Any get() = "Bw"; set(v) { println("Base sets $v") }
    fun <U : T> own(x: U, y: T) = "Bo"
}
interface OfV : Base<V> {
    override fun p(x: V) = "V"
    fun p(x: String) = "Vs"
    override var V.w: Any get() = "Vw"; set(v) { println("V sets $v") }
    var String.w: Any get() = "Vsw"; set(v) { println("V sets $v of a string") }
}
interface BesideV : Base<V> { fun p(x: String) = "Bs"; val String.w: Any get() = "Bsw" }
interface OfInt : Base<UInt> { override fun p(x: UInt) = "U"; fun p(x: Int) = "Ui" }
interface OfNumber : Base<Number> { override fun <U : Number> own(x: U, y: Number) = "N"; fun own(x: Any, y: Number) = "Na" }
interface BesideNumber : Base<Number> { fun own(x: Any, y: Number) = "Ba" }
interface Bounded<T : Comparable<T>> : Base<T> { override fun p(x: T) = "C" }
interface OfBounded : Bounded<String> { override fun p(x: String) = "Cs"; fun p(x: Int) = "Ci" }
interface BesideBounded : Bounded<String> { fun p(x: Int) = "Bi" }
open class S<T> : Base<T>
open class SV : Base<V>
open class SB : Bounded<String>
// FILE: Main.kt
import lib.*
interface J<T> : Base<T>
class A : SV(), OfV
class B : S<V>(), OfV
class C : OfV
class D : J<V>, OfV
class E : SV(), BesideV
class F : J<V>, BesideV
class G : S<UInt>(), OfInt
class H : J<UInt>, OfInt
class I : S<Number>(), OfNumber
class K : J<Number>, OfNumber
class L : S<Number>(), BesideNumber
class M : BesideNumber, J<Number>
class N : SB(), OfBounded
class O : S<String>(), OfBounded
class P : SB(), BesideBounded
class Q : J<String>, BesideBounded
fun <T> all(b: Base<T>, x: T) = with(b) { said({ p(x) }, { x.w }, { x.w = "a" }, { own(x, x) }) }
fun main() {
    for (c in listOf<Base<V>>(A(), B(), C(), D(), E(), F())) all(c, V(""))
    for (c in listOf<Base<UInt>>(G(), H())) all(c, 1u)
    for (c in listOf<Base<Number>>(I(), K(), L(), M())) all(c, 1)
    for (c in listOf<Base<String>>(N(), O(), P(), Q())) all(c, "")
    for (c in listOf<OfV>(A(), B(), C(), D())) with(c) { said({ p(V("")) }, { p("") }, { V("").w }, { "".w }, { V("").w = "b" }, { "".w = "c" }) }
    for (c in listOf<BesideV>(E(), F())) with(c) { said({ p(V("")) }, { p("") }, { V("").w }, { "".w }, { V("").w = "b" }) }
    said({ G().p(1u) }, { G().p(1) }, { H().p(1u) }, { H().p(1) }, { I().own(1, 2) }, { I().own("", 2) }, { K().own(1, 2) }, { K().own("", 2) })
    said({ L().own("", 2) }, { M().own("", 2) }, { N().p("") }, { N().p(1) }, { O().p(1) }, { P().p("") }, { P().p(1) }, { Q().p("") }, { Q().p(1) })
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: interfaces from Java
// FILE: lib/JB.java
package lib;
public interface JB { default String p(String x) { return "JB"; } }
// FILE: lib/JS.java
package lib;
public class JS implements JB { }
// FILE: lib/JG.java
package lib;
public interface JG<T> { default String p(T x) { return "JG"; } }
// FILE: lib/JGS.java
package lib;
public class JGS implements JG<String> { }
// FILE: lib/JGI.java
package lib;
public class JGI implements JG<Integer> { }
// FILE: Main.kt
import lib.*
interface I : JB { fun p(x: Number) = "I" }
interface G : JG<String> { fun p(x: Number) = "G" }
interface O : JG<String> { override fun p(x: String) = "O"; fun p(x: Number) = "On" }
open class KS : JB
interface P : JG<Int> { override fun p(x: Int) = "P"; fun p(x: String) = "Ps" }
interface Q : JG<Int> { fun p(x: String) = "Q" }
open class KGS : JG<String>
open class KGI : JG<Int>
class A : JS(), I
class B : KS(), I
class C : JGS(), G
class D : KGS(), G
class E : JGS(), O
class F : KGS(), O
class GP : JGI(), P
class HP : KGI(), P
class IQ : KGI(), Q
fun main() {
    for (c in listOf(A(), B())) said({ c.p("") }, { c.p(1) }, { (c as JB).p("") })
    for (c in listOf(C(), D())) said({ c.p("") }, { c.p(1) }, { (c as JG<String>).p("") })
    for (c in listOf(E(), F())) said({ c.p("") }, { c.p(1) }, { (c as JG<String>).p("") })
    for (c in listOf(GP(), HP())) said({ c.p("") }, { c.p(1) }, { (c as JG<Int>).p(1) })
    val q = IQ()
    said({ q.p("") }, { q.p(1) }, { (q as JG<Int>).p(1) })
    show(A::class.java, B::class.java, C::class.java, D::class.java, E::class.java, F::class.java)
    show(GP::class.java, HP::class.java, IQ::class.java)
}
fun show(vararg classes: Class<*>) {
    for (c in classes) {
        val methods = ArrayList<String>()
        for (m in c.declaredMethods) {
            val parameters = ArrayList<String>()
            for (p in m.parameterTypes) parameters.add(p.simpleName)
            if ('$' !in m.name) methods.add("${Integer.toHexString(m.modifiers)} ${m.returnType.simpleName} ${m.name}$parameters")
        }
        println(c.simpleName + methods.sorted())
    }
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
// CASE: names that look as if they had the hash of a value class
// FILE: lib/Lib.kt
package lib
@JvmInline value class V(val s: String)
interface Base<T> {
    fun get(x: T): Any = "B"
    fun `get-default`(x: T): Any = "Bd"
    fun `get-default`(x: V): Any = "Bv"
    val a: Any get() = "Ba"
    val `a-bcdefgh`: Any get() = "Bab"
}
interface I : Base<String> { override fun `get-default`(x: String): Any = "Id"; override val `a-bcdefgh`: Any get() = "Iab" }
interface J : Base<String> { override fun get(x: String): String = "J"; override val a: String get() = "Ja" }
interface K : Base<String> { override fun `get-default`(x: String): String = "K"; override fun `get-default`(x: V): String = "Kv" }
open class S : Base<String>
// FILE: Main.kt
import lib.*
interface I2 : Base<String> { override fun `get-default`(x: String): Any = "I2d"; override val `a-bcdefgh`: Any get() = "I2ab" }
interface J2 : Base<String> { override fun get(x: String): String = "J2"; override val a: String get() = "J2a" }
interface K2 : Base<String> { override fun `get-default`(x: String): String = "K2"; override fun `get-default`(x: V): String = "K2v" }
class A1 : I
class A2 : J
class A3 : K
class A4 : S(), I
class A5 : S(), J
class A6 : S(), K
class A7 : I, J
class B1 : I2
class B2 : J2
class B3 : K2
class B4 : S(), I2
class B5 : S(), J2
class B6 : S(), K2
class B7 : I2, J2
@JvmInline value class W(val i: Int) : I
@JvmInline value class W2(val i: Int) : K2
fun main() {
    for (c in listOf(A1(), A2(), A3(), A4(), A5(), A6(), A7(), B1(), B2(), B3(), B4(), B5(), B6(), B7(), W(1), W2(2))) {
        said({ c.get("") }, { c.`get-default`("") }, { c.`get-default`(V("")) }, { c.a }, { c.`a-bcdefgh` })
    }
    said({ A4().get("") }, { A4().`get-default`("") }, { A6().`get-default`(V("")) }, { B5().a }, { B5().`a-bcdefgh` }, { W(1).get("") }, { W(1).`get-default`("") }, { W2(1).`get-default`(V("")) })
    show(A1::class.java, A4::class.java, B1::class.java, B4::class.java, W::class.java)
}
fun said(vararg calls: () -> Any?) = println(calls.map { call -> try { call() } catch (e: Throwable) { e.javaClass.simpleName } })
fun show(vararg classes: Class<*>) { for (c in classes) println(c.simpleName + c.declaredMethods.map { m -> (if (m.isBridge) "~" else "") + m.name + m.parameterTypes.map { it.simpleName } + m.returnType.simpleName }.sorted()) }
