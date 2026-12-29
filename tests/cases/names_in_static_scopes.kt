// CASE: with a static method of Java that does not take the types
// FILE: J.java
public class J { public static String bar(String s) { return "J"; } }
// FILE: Main.kt
class Host {
    fun bar(x: Int) = "Host$x"
    inner class T : J() { inner class Deep { fun a(k: Int) = bar(k + 1) }; fun b(k: Int) = bar(k + 1) }
}
fun main() { println(Host().T().Deep().a(1)); println(Host().T().b(1)) }
// CASE: with generic functions that do not take them
open class P { companion object { fun <T> bar(x: List<T>) = "P"; fun <T : Number> num(x: T) = "P" } }
class Out { fun bar(x: String) = "Out"; fun num(x: String) = "Out"; inner class In : P() { fun a() = bar("a") + bar(listOf(1)) + num("") + num(1) } }
fun main() { println(Out().In().a()) }
// CASE: where the result of a reference decides
open class P { companion object { fun bar() = 1; val go = 1 } }
class Out { fun bar() = "Out"; fun go() = "Out"; inner class In : P() { fun a(): String { val f: () -> String = ::bar; return f() } } }
fun main() { println(Out().In().a()) }
// CASE: with a property called like a function
open class P { companion object { val go: (Int) -> String = { "P$it" } } }
fun go(x: Int) = "top$x"
class Out { fun go(x: Int) = "Out$x"; inner class In : P() { fun a() = go(1) } }
class In2 : P() { fun a() = go(1) }
fun main() { println(Out().In().a() + In2().a()) }
// CASE: for writes beside a variable of the file
open class P { companion object { var v = "P" } }
var v = "top"
class Out { var v = "Out"; inner class In : P() { fun f() { v = "x" } } }
class In2 : P() { fun f() { v += "y" } }
fun main() { val o = Out(); o.In().f(); println(P.v + " " + v + " " + o.v); In2().f(); println(P.v + " " + v) }
// CASE: for writes beside an import
import Cfg.foo
object Cfg { var foo = "cfg" }
open class P { companion object { var foo = "P" } }
class Out { var foo = "Out"; inner class In : P() { fun f() { foo = "x" } } }
class In2 : P() { fun f() { foo += "y" } }
fun main() { Out().In().f(); println(P.foo + " " + Cfg.foo); In2().f(); println(P.foo + " " + Cfg.foo) }
// CASE: for writes beside a static field further out
// FILE: J.java
public class J { public static String foo = "J"; }
// FILE: Main.kt
open class P { companion object { var foo = "P" } }
class Out : J() { inner class In : P() { fun f() { foo = "x" }; fun g() = foo } }
fun main() { Out().In().f(); println(P.foo + " " + J.foo + Out().In().g()) }
// CASE: where the nearest companion does not take the call
open class P { companion object { fun over(x: Int) = "P$x"; fun top(x: Int) = "P$x"; fun priv() = "P"; fun hid() = "P" } }
open class Mid : P() { companion object { fun over(x: String) = "Mid"; fun top(x: String) = "Mid"; private fun priv() = "Mid"; @Deprecated("", level = DeprecationLevel.HIDDEN) fun hid() = "Mid" } }
fun top(x: Int) = "top$x"
class Out { fun over(x: Int) = "Out$x"; fun top(x: Int) = "Out$x"; fun priv() = "Out"; fun hid() = "Out"
  inner class In : Mid() { fun a(k: Int) = over(k + 1) + top(k + 1) + priv() + hid() } }
class In2 : Mid() { fun a(k: Int) = over(k + 1) + top(k + 1) + priv() + hid() }
fun main() { println(Out().In().a(1)); println(In2().a(1)) }
// CASE: where a property of the class does not take the call
open class P { companion object { fun bar(x: Int) = "P$x"; fun nul() = "P" } }
class Out { fun bar(x: Int) = "Out$x"; fun nul() = "Out"; inner class In : P() { val bar: (String) -> String = { it }; val nul: (() -> String)? = null; fun a() = bar(1) + nul() } }
class In2 : P() { val bar: (String) -> String = { it }; val nul: (() -> String)? = null; fun a() = bar(1) + nul() }
fun main() { println(Out().In().a()); println(In2().a()) }
// CASE: with extensions of the companion
open class P { companion object }
fun P.Companion.bar() = "ext"
val P.Companion.foo get() = "ext"
var P.Companion.w: String get() = "w"; set(v) { println("set $v") }
class Out { fun bar() = "Out"; val foo = "Out"; var w = "Out"; inner class In : P() { fun a() = bar() + foo; fun s() { w = "z" } } }
class In2 : P() { fun a() = bar() + foo }
fun main() { println(Out().In().a()); Out().In().s(); println(In2().a()) }
// CASE: in the header of a class
open class P(val s: String) { companion object { fun bar() = "P"; val foo = "P"; val go = { "P" } } }
class Out { fun bar() = "Out"; val foo = "Out"; fun go() = "Out"; inner class In : P(bar() + foo + go()) }
fun main() { println(Out().In().s) }
// CASE: with a getter of Java
open class P { companion object : Thread("P") }
class Out { var name = "Out"; inner class In : P() { fun a() = name; fun s() { name = "q" } } }
fun main() { println(Out().In().a()); Out().In().s(); println(P.name) }
// CASE: before entries and companions further out
// FILE: J.java
public class J { public static String foo = "J"; public static String m() { return "J"; } }
// FILE: Main.kt
open class P { companion object { val A = "P" } }
enum class En { A, B; fun f(): Any = object : P() { fun g(): Any = A }.g() }
class Out { companion object { val foo = "C"; fun m() = "C" }; inner class In : J() { fun a() = foo + m() } }
fun main() { println(En.B.f()); println(Out().In().a()) }
// CASE: with a companion before a static member of Java
// FILE: J.java
public class J { public static String foo = "J"; public static String m() { return "J"; } public static String w = "J"; }
// FILE: Main.kt
open class P { companion object { val pf = "P"; fun pm() = "P" } }
class K : J() { companion object { val foo = "C"; fun m() = "C"; var w = "C" }; fun a() = foo + m(); fun s() { w = "x" }; val r: () -> String = ::m }
class O : J() { class N { fun a() = foo + m(); fun s() { w = "n" } } }
class O2 { companion object { val foo = "C2"; fun m() = "C2"; var w = "C2" }; class N : J() { fun a() = foo + m(); fun s() { w = "n2" } } }
fun main() { println(K().a() + K().r()); K().s(); println(J.w + K.w); println(O.N().a()); O.N().s(); println(J.w); println(O2.N().a()); O2.N().s(); println(J.w + O2.w) }
// CASE: of nested classes, objects and constructors
open class P { companion object { val pf = "P"; fun pm() = "P"; var pw = "P"; class C1(val x: Int) { override fun toString() = "C1" }; fun C2(x: Int) = "f2" } class C2(val x: Int) { override fun toString() = "C2" } }
val pf = "top"; fun pm() = "top"; var pw = "top"
class O : P() { class N { fun a() = pf + pm() + C2(1); fun s() { pw = "x" }; object Q { fun a() = pf + pm() } }; companion object { fun z() = pf + pm() + C2(2); val y = pf } }
object Ob : P() { fun a() = pf + pm(); fun s() { pw += "o" } }
class O3 : P() { companion object { val pf = "C"; fun pm(x: Int) = "C" }; fun a() = pf + pm() + pm(1) }
class H(val s: String = pf + pm()) : P() { constructor(x: Int) : this(pf + pm()) }
fun main() { println(O.N().a()); O.N().s(); println(P.pw + pw); println(O.N.Q.a() + O.z() + O.y); println(Ob.a()); Ob.s(); println(P.pw + pw); println(O3().a()); println(H().s + H(1).s) }
// CASE: before imports
import Cfg.foo
import Cfg.m
object Cfg { var foo = "cfg"; fun m() = "cfg" }
open class P { companion object { var foo = "P"; fun m() = "P"; val go: () -> String = { "P" } } }
fun go() = "top"
class K : P() { var K.foo: String get() = "x"; set(v) { println("ext $v") }
  fun a() = foo + m() + go(); fun s() { foo = "1" } }
class L : P() { fun a() = foo + m() + go(); fun b() = "s".run { foo + m() + go() + length }; fun c() = with(StringBuilder("q")) { foo + m() + go() }; fun s() { foo = "2"; foo += "3" } }
fun main() { println(K().a()); K().s(); println(L().a() + L().b() + L().c()); L().s(); println(P.foo + Cfg.foo) }
// CASE: for many kinds of members in a class without receivers
open class P { companion object { fun <T> gen(x: T): String = "P$x"; fun lam(f: (Int) -> String) = "P" + f(1); fun named(a: Int, b: String = "d") = "P$a$b"; infix fun Int.inf(x: Int) = "P"; operator fun invoke(x: Int) = "Pinv"; val String.len get() = "Plen"; fun String.ext() = "Pext"; var cnt = 0; val list = mutableListOf<String>(); val nul: String? = "n" } }
fun <T> gen(x: T): String = "top$x"; fun lam(f: (Int) -> String) = "top" + f(2); fun named(a: Int, b: String = "t") = "top$a$b"; val String.len get() = "tlen"; fun String.ext() = "text"; var cnt = 100; val list = mutableListOf("t"); val nul: String? = "t"
class A : P() {
  fun a() = gen(1) + lam { "$it" } + named(b = "q", a = 3) + named(1) + "".len + "".ext() + run { gen("r") } + listOf(1).map { gen(it) } + (1 inf 2)
  fun b(): String { cnt++; ++cnt; cnt += 3; list += "x"; list.add("y"); return "$cnt $list ${nul?.length}" }
  fun c(): Int = if (nul != null) nul.length else 0
  val d = gen("d"); val e by lazy { gen("e") }; var f = cnt; init { cnt = 50; f += cnt }
  inner class B { fun a() = gen(1) + lam { "$it" } + named(1) + "".len + "".ext() }
  class N { fun a() = gen(1) + "".len; companion object { fun z() = gen("z") + cnt } }
}
fun main() { val a = A(); println(a.a()); println(a.f); println(a.b()); println(a.c()); println(a.d + a.e + a.f); println(a.B().a()); println(A.N().a() + A.N.z()); println(cnt); println(list) }
// CASE: with enums, interfaces and visibilities
enum class E(val s: String) { A(mk("a")) { override fun f() = help() + valueOf("B").s + values().size }, B(mk("b")) { override fun f() = help() + C0 }; abstract fun f(): String; companion object { fun help() = "h"; const val C0 = "c0"; fun valueOf(x: Int) = "int$x"; fun values(x: Int) = x } ; fun g() = valueOf(1) + valueOf("A") + values(3) + entries.size }
fun mk(x: String) = "top$x"; fun help() = "tophelp"; const val C0 = "topc"; fun valueOf(x: String) = "topv"
interface I { companion object { fun i() = "I"; val iv = "I" } }
fun i() = "top"; val iv = "top"
class K : I { fun a() = i() + iv }
abstract class Base { protected companion object { fun prot() = "prot"; val pv = "pv" }; private object Hid { fun x() = 1 } }
fun prot() = "top"; val pv = "top"
class Sub : Base() { fun a() = prot() + pv; val l = { prot() + pv } }
open class Priv { private companion object { fun hh() = "priv"; val hv = "priv" }; fun own() = hh() + hv }
fun hh() = "top"; val hv = "top"
class SubP : Priv() { fun a() = hh() + hv }
fun main() { println(E.A.f() + E.B.f() + E.A.g()); println(K().a()); println(Sub().a() + Sub().l()); println(SubP().a() + SubP().own()) }
// CASE: before the standard library
import kotlin.math.max
open class P { companion object { fun max(a: Int, b: Int) = "Pmax"; fun println(x: String) = kotlin.io.println("P:$x"); fun listOf(x: Int) = "Plist"; fun require(b: Boolean) = "Preq"; fun String.trim() = "Ptrim"; fun error(x: Int) = "Perr" } }
class A : P() { fun a() { println(max(1, 2)); kotlin.io.println(listOf(1)); kotlin.io.println(listOf("s")); println(require(true)); println(" x ".trim()); println(error(1)); try { error("s") } catch (e: IllegalStateException) { println("ise") }; kotlin.io.println(max(1.0, 2.0)) }
  fun b() = apply { println("in apply") }.let { it.run { listOf(3) } }
  fun c() = P.run { listOf(1) } + with(P) { listOf(2) } }
fun main() { A().a(); println(A().b()); println(A().c()) }
// CASE: in constructors and annotations
open class P(val s: String = "") { companion object { fun make() = "P"; val v = "Pv"; fun over(x: Int) = "Pi" } }
fun make() = "top"; val v = "top"; fun over(x: String) = "tops"
class A(x: String = make() + v) : P(x + make()) { constructor(i: Int) : this(make() + v + i) }
class D(val p: P) : P(v) { fun a() = object : P(make()) { fun b() = make() + v + s }.b(); fun l(): String { fun make(): String { return "local" }; val v = "lv"; return make() + v } ; fun o() = over(1) + over("") }
@Deprecated("x") class Q { fun a() = make() }
annotation class An(val x: String)
open class C { companion object { const val K = "Ck"; const val L = "Cl" } }
const val K = "topk"
class CC : C() { @An(K + L) fun f() = K + L; fun d(a: String = K) = a; companion object { const val M = K + L } }
fun main() { println(A().s + A(1).s); println(D(A()).a() + D(A()).l() + D(A()).o() + D(A()).s); println(CC().f() + CC().d() + CC.M + CC::class.java.getMethod("f").getAnnotation(An::class.java)?.x) }
// CASE: with visibilities and overloads in Java
// FILE: J.java
public class J { public static String m(Object x) { return "Jo"; } public static String m(String x) { return "Js"; } static String pk() { return "Jpk"; } protected static String pr() { return "Jpr"; } public static int cnt = 0; public String inst = "i"; public static String getZ() { return "z"; } public interface I { int K = 1; static String si() { return "si"; } } }
// FILE: Main.kt
fun m(x: Int) = "top"; fun pk() = "top"; fun pr() = "top"; var cnt = 100; fun si() = "top"; val K = "top"
class A : J() { fun a() = m(1) + m("") + pk() + pr(); fun b(): Int { cnt++; cnt += 2; return cnt }; inner class B { fun a() = m(1) + m("") + pr() + cnt }; val f = { pr() + m('c') }; class N { fun a() = pr() + cnt }; companion object { fun z() = m("") + cnt } }
class X : J.I { fun a() = si() + K }
fun main() { println(A().a()); println(A().b()); println(A().B().a()); println(A().f() + A.N().a() + A.z()); println(X().a()); println(cnt) }
// CASE: with references
open class P { companion object { fun bar(x: Int = 1) = "P$x"; val prop = 5 } }
fun bar() = "top"; fun prop() = "topf"; fun text(f: () -> String) = f()
class Out { fun bar() = "Out"; fun prop() = "Outf"
  inner class In : P() { fun a() = text(::bar) + bar() + bar(2); fun b(): Any { val f = ::bar; return f(3) }; fun c() = prop() + prop; fun d(): String { val prop = { "local" }; return prop() } } }
class S : P() { fun a() = text(::bar) + bar() + prop() + (::bar)(4); val r: (Int) -> String = ::bar }
fun main() { println(Out().In().a()); println(Out().In().b()); println(Out().In().c() + Out().In().d()); println(S().a() + S().r(1)) }
// CASE: where the value of a property may be null or takes other arguments
open class P { companion object { fun bar(x: Int) = "P$x"; fun nul() = "P"; fun lam(f: (Int) -> Int) = "P"; fun two(x: Any) = "P"; fun inv(x: Int) = "P" } }
class I2 { operator fun invoke(s: String) = "I$s" }
class In : P() {
    val bar: (String) -> String = { it }; var nul: (() -> String)? = { "n" }; val lam: ((Int) -> Int) -> String = { "own" }; val two: (Int) -> String = { "own" }; val inv = I2()
    val nn: (() -> String)? = { "nn" }
    fun nn() = "fun"
    fun a() = bar(1) + bar("s") + nul() + lam { it } + lam({ x -> x }) + two(1) + two("") + inv(1) + inv("") + nn()
    fun b(): String { val l = nul; return if (l != null) l() + nul() else nul() }
    fun c(x: Any) = if (x is Int) bar(x) else if (x is String) bar(x) else two(x)
}
fun main() { println(In().a()); println(In().b()); println(In().c(1) + In().c("t") + In().c(1.0)) }
// CASE: where arguments have no type ahead and a property takes them
open class P { companion object { fun bar(x: String) = "P$x"; fun ref(f: (Int) -> Int) = "P"; fun an(f: (Int) -> Int) = "P"; fun ob(x: Any) = "P" } }
fun inc(x: Int) = x + 1
class K : P() {
    val bar: (String) -> String = { "own$it" }; val ref: ((Int) -> Int) -> String = { "own" }; val an: ((Int) -> Int) -> String = { "own" }; val ob: (Any) -> String = { "own" }
    fun a() = bar(buildString { append("x") }) + " " + ref(::inc) + " " + an(fun(x: Int) = x) + ob(object {}) + an { it }
}
fun main() { println(K().a()) }
// CASE: where arguments have no type ahead and an outer function takes them
interface S
open class P { companion object { fun bar(x: Int) = "P$x"; fun ob(x: Int) = "P" } }
class Out { fun bar(x: String) = "Out$x"; fun ob(x: S) = "Out"; inner class In : P() { fun a() = bar(buildString { append("s") }) + ob(object : S {}) } }
fun main() { println(Out().In().a()) }
// CASE: in the annotation of a nested class
// FILE: J.java
public class J { public static final String TAG = "J"; public static final String ONLY = "O"; }
// FILE: Main.kt
annotation class An(val x: String)
open class K : J() { @An(TAG) class N; @An(ONLY) class M; companion object { const val TAG = "C" } }
fun main() { println(K.N::class.java.getAnnotation(An::class.java)!!.x + K.M::class.java.getAnnotation(An::class.java)!!.x) }
// CASE: with a class of Java that extends one of Kotlin
// FILE: J.java
public class J extends P {}
// FILE: Main.kt
open class P { companion object { var foo = "P"; fun bar() = "P" } }
class K : J() { fun s() { foo = "x"; foo += "y" }; fun g() = foo + bar() }
class Out { val foo = "Out"; fun bar() = "Out"; inner class In : J() { fun a() = foo + bar() } }
fun main() { val k = K(); k.s(); println(k.g()); println(Out().In().a()) }
// CASE: for calls in calls beside a function of the file
interface S { fun s(): String }
fun show(x: S) = "top" + x.s()
fun f(x: Int) = x
class K { companion object { fun show(x: S) = "C" + x.s(); fun f(x: Int) = x + 1 }
    fun a() = show(object : S { override fun s() = "o" + javaClass.name })
    fun b() = f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(1)))))))))))))))))))) }
fun main() { println(K().a()); println(K().b()) }
// CASE: for a property with an argument that has no type ahead
open class P { companion object { val go: (String) -> String = { "P$it" } } }
fun go(x: String) = "top$x"
class K : P() { fun a() = go(buildString { append("s") }) }
fun main() { println(K().a()) }
// CASE: where such arguments choose between companions and properties
interface S
open class P { companion object { fun over(x: Int) = "P" } }
open class Mid : P() { companion object { fun over(x: String) = "Mid$x"; val go: (String) -> String = { "go$it" } } }
fun inc(x: Int) = x + 1
class Out { fun bar(x: String) = "Out"; fun ref(f: (Int) -> Int) = "Out"; fun an(f: (Int) -> Int) = "Out"; fun ob(x: Any) = "Out"; fun two(x: Int) = "Out"; fun go(x: String) = "Out"
    inner class In : Mid() { val bar: (String) -> String = { "own$it" }; val ref: ((Int) -> Int) -> String = { "own" }; val an: ((Int) -> Int) -> String = { "own" }; val ob: (Any) -> String = { "own" }; val two: (String) -> String = { "own" }
        fun a() = bar(buildString { append("x") }) + ref(::inc) + an(fun(x: Int) = x) + ob(object : S {}) + two(1) + go(buildString { append("y") }) + over(buildString { append("z") }) + over(listOf(1).sumOf { it }) } }
class K : Mid() { fun a() = over(buildString { append("z") }) + over(listOf(1).sumOf { it }) + go(buildString { append("y") }) }
fun main() { println(Out().In().a()); println(K().a()) }
// CASE: with private and protected companions of a library
// FILE: lib/Base.kt
package lib
open class Base { private companion object { const val TAG = "lib"; fun log() = "lib"; @JvmField val f = "lib"; @JvmStatic fun st() = "lib" } }
open class Prot { protected companion object { const val TAG = "prot"; fun log() = "prot"; val v = "prot"; @JvmField val f = "prot"; @JvmStatic fun st() = "prot" } }
open class Some { companion object { private const val TAG = "lib"; internal const val INT = "lib"; private fun log() = "lib"; const val K = "K" } }
// FILE: Main.kt
import lib.*
val TAG = "top"; fun log() = "top"; val f = "top"; fun st() = "top"; val INT = "top"; val v = "top"
class A : Base() { fun a() = TAG + log() + f + st() }
class B : Prot() { fun a() = TAG + log() + f + st() + v; fun b(): String { fun g(): String { return TAG + log() }; return g() + run { TAG + v } } }
class C : Some() { fun a() = TAG + log() + K + INT }
class Out { val TAG = "Out"; fun log() = "Out"; val f = "Out"; fun st() = "Out"; val INT = "Out"
    inner class A : Base() { fun a() = TAG + log() + f + st() }; inner class B : Prot() { fun a() = TAG + log() + f + st() }; inner class C : Some() { fun a() = TAG + log() + INT } }
fun main() { println(A().a()); println(B().a() + B().b()); println(C().a()); println(Out().A().a() + Out().B().a() + Out().C().a()) }
// CASE: beside references that their extensions don't take
fun all(x: Int = 1, y: Int = 2) = "$x$y"
fun make() = "top"
fun take(f: (Int) -> String) = "top " + f(1)
fun one(x: Int) = "one$x"
open class P { companion object { fun make() = "P"; fun take(f: () -> String) = "P " + f() } }
class C { companion object { val x = 1 }
    fun a() = run(::make) + run(::all) + 1.let(::one) }
class D : P() { fun a() = run(::make) + run(::all) + take(::one) + take(::make) }
class Out { fun out() = "out"
    inner class In : P() { fun a() = run(::out) + run(::make) + run(::all) + take(::one) + take(::make) } }
fun main() { println(C().a()); println(D().a()); println(Out().In().a()) }
