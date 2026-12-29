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
