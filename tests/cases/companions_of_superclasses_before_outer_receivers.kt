// CASE: for calls, reads and assignments
open class P { companion object { fun bar() = "P"; val foo = "P"; fun num(x: Int) = "P$x"; fun String.ex() = "Pex"; var set = "P" } }
open class PP : P()
class Out {
    fun bar() = "Out"; val foo = "Out"; fun num(x: String) = "Out$x"; fun String.ex() = "Outex"; var set = "Out"
    inner class In : P() { fun a() = bar() + foo + num(1) + num("a") + "".ex(); val f = foo; fun s(): String { set = "x"; val r = set + P.set; set = "P"; return r } }
    inner class In2 : PP() { fun a() = bar() + foo + num(1) + num("a") + "".ex() }
    inner class None { fun a() = bar() + foo }
    fun obj() = object : P() { fun a() = bar() + foo }.a()
    fun loc(): String { class L : P() { fun a() = bar() + foo }; return L().a() }
    fun lam() = object : P() { fun a() = run { listOf(1).map { bar() + foo }[0] } }.a()
}
class Q { companion object { fun bar() = "Q"; val foo = "Q" }
    fun Out.a() = bar() + foo
    fun b(o: Out) = with(o) { bar() + foo }
    fun c(o: Out) = with(o) { object { fun a() = bar() + foo }.a() }
}
fun Out.d(): String { class L { fun a() = bar() + foo; inner class M : P() { fun a() = bar() + foo } }; return L().a() + L().M().a() }
class R : P() { fun Out.a() = bar() + foo; fun b(o: Out) = with(o) { bar() + foo } }
interface I { companion object { fun bar() = "I"; val foo = "I" } }
class Out3 { fun bar() = "Out"; val foo = "Out"; inner class In : I { fun a() = bar() + foo } }
fun main() {
    val o = Out()
    println(o.In().a()); println(o.In().f); println(o.In().s()); println(o.In2().a()); println(o.None().a()); println(o.obj()); println(o.loc()); println(o.lam())
    with(Q()) { println(o.a()) }; println(Q().b(o)); println(Q().c(o)); println(o.d()); with(R()) { println(o.a()) }; println(R().b(o)); println(Out3().In().a())
}
// CASE: with static members of Java
// FILE: J.java
public class J { public static String bar() { return "J"; } public static String foo = "J"; }
// FILE: Main.kt
class Out {
    fun bar() = "Out"; val foo = "Out"
    inner class In : J() { fun a() = bar() + foo }
    fun obj() = object : J() { fun a() = bar() + foo }.a()
    fun lam() = object : J() { fun a() = run { bar() + foo } }.a()
}
class S : J() { fun Out.a() = bar() + foo; fun b(o: Out) = with(o) { bar() + foo } }
fun main() { println(Out().In().a()); println(Out().obj()); println(Out().lam()); with(S()) { println(Out().a()) }; println(S().b(Out())) }
// CASE: of many kinds
open class P { companion object {
    private fun priv() = "P"; private val privv = "P"
    fun <T> gen(x: T, f: (T) -> String) = "P" + f(x)
    val fn = { "P" }; val fn1: (Int) -> String = { "P$it" }
    fun nul(x: String?) = "P"; fun vv(vararg x: Int) = "P"; fun def(x: Int = 1) = "P"
    @Deprecated("x", level = DeprecationLevel.HIDDEN) fun hid() = "P"
    operator fun invoke() = "Pinv"
    fun over(x: Any) = "P"; infix fun String.inf(x: Int) = "P"; operator fun String.unaryPlus() = "P"
    val String.ep get() = "P"; lateinit var late: String; const val K = "P"; var cnt = 0
} }
open class Mid : P() { companion object { fun mid() = "Mid"; val midv = "Mid"; fun over(x: String) = "Mid" } }
class Out {
    private fun priv() = "Out"; private val privv = "Out"
    fun <T> gen(x: T, f: (T) -> String) = "Out" + f(x)
    val fn = { "Out" }; val fn1: (Int) -> String = { "Out$it" }
    fun nul(x: String) = "Out"; fun vv(x: Int) = "Out"; fun def() = "Out"; fun hid() = "Out"
    fun over(x: Int) = "Out"; infix fun String.inf(x: Int) = "Out"; operator fun String.unaryPlus() = "Out"
    val String.ep get() = "Out"; var late = "Out"; val K = "Out"; var cnt = 10; fun mid() = "Out"; val midv = "Out"
    inner class In : Mid() {
        fun a() = listOf(priv(), privv, gen(1) { "$it" }, fn(), fn1(1), nul("a"), vv(1), def(), hid(), over(1), over("a"), "" inf 1, +"", "".ep, K, mid(), midv).joinToString()
        fun b(): String { cnt++; cnt += 2; late = "z"; return "$cnt ${P.cnt} ${P.late} $late" }
        fun c() = listOf(1).map { def() + K }.first() + run { mid() }
        val d = mid(); init { cnt += 5 }; val e by lazy { mid() + midv }
        inner class Deep { fun mid() = "Deep"; fun a() = mid() + midv + K; inner class More : P() { fun a() = mid() + midv + K + def() } }
    }
    fun str() = object : Mid() { val x = midv; override fun toString() = "$midv $x $K ${mid()}" }.toString()
}
fun main() { val i = Out().In(); println(i.a()); println(i.b()); println(i.c()); println(i.d + i.e); println(P.cnt); println(i.Deep().a()); println(i.Deep().More().a()); println(Out().str()) }
// CASE: of libraries, generic classes and enums
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import kotlin.coroutines.*
class Out {
    fun nextInt() = "Out"; fun currentThread() = "Out"; val MAX_PRIORITY = "Out"; fun sleep(x: Long) = "Out"; val Key = "Out"
    inner class In : Random() { override fun nextBits(bitCount: Int) = 0; fun a() = "" + nextInt() }
    inner class Th : Thread() { fun a() = "" + (currentThread() == Thread.currentThread()) + MAX_PRIORITY + sleep(1L) }
    inner class El : AbstractCoroutineContextElement(ContinuationInterceptor) { fun a() = Key }
}
open class G<T> { companion object { fun make() = "G"; fun <T> id(x: T) = x } }
class Out2<T>(val t: T) { fun make() = "Out"; fun id(x: T) = "Out"
    inner class In : G<T>() { fun a() = make() + id(1) + id(t) } }
sealed class Se { companion object { fun of() = "Se" }; class A(val o: String) : Se() { fun of() = "A"; fun x() = of() }; class B : Se() { fun x() = of() } }
fun of() = "file"
class W { fun of() = "W"; fun t() = with("s") { object : Se2() { fun x() = of() + length }.x() } }
open class Se2 { companion object { fun of() = "Se2"; val length = "len" } }
enum class En { A { override fun x() = c() + v }; abstract fun x(): String; companion object { fun c() = "c"; val v = "v" } }
fun main() { println(Out().In().a()); println(Out().Th().a()); println(Out().El().a()); println(Out2("t").In().a()); println(Se.A("").x()); println(Se.B().x()); println(W().t()); println(En.A.x()) }
// CASE: of a class between the code and the receiver, properties called like functions and statics of Java
open class Q { companion object { val go: (Int) -> String = { "Q$it" }; val run2 = { "Q" }; operator fun String.invoke(x: Int) = "inv$x"; val txt = "Q"; var w = 1 } }
class Host {
    fun currentThread() = "Host"
    val MAX_PRIORITY = -1
    fun txt(x: Int) = "Host$x"
    fun go(x: Int) = "Host$x"
    fun run2() = "Host"
    var w = 100
    inner class T : Thread() {
        inner class Deep { fun a() = "${currentThread() is Thread} $MAX_PRIORITY" }
        fun b() = "${currentThread() is Thread} $MAX_PRIORITY"
    }
    inner class U : Q() {
        fun a() = go(1) + run2()
        inner class Deep {
            fun a() = go(1) + run2() + listOf(1).map { go(it) }
            fun b(): String { w++; w += 2; w = w * 2; return "$w ${Q.w}" }
        }
        fun c() = with(W()) { object { fun a() = go(2) + run2() + txt }.a() }
        fun d() = with(W()) { go(2) + run2() + txt }
    }
}
class W { fun go(x: Int) = "W$x"; fun run2() = "W"; val txt = "W" }
fun main() {
    val h = Host()
    println(h.T().Deep().a()); println(h.T().b())
    println(h.U().a()); println(h.U().Deep().a()); println(h.U().Deep().b()); println(h.w)
    println(h.U().c()); println(h.U().d())
}
// CASE: with superclasses at several levels
open class A { companion object { fun a() = "A.c"; fun b() = "A.c"; fun s(x: String) = "A.s"; val p = "A.p" } }
open class B { companion object { fun a() = "B.c"; fun b() = "B.c"; fun s(x: Int) = "B.s"; val p = "B.p" } }
class O : A() {
    fun b() = "O"
    fun s(x: Any) = "O.s"
    inner class I : B() {
        fun a() = "I"
        inner class D { fun r() = a() + b() + s(1) + s("") + s(1.0) + p + (::b)() }
        fun r() = a() + b() + s(1) + s("") + s(1.0) + p
    }
    inner class N { fun r() = a() + b() + s("") + p; inner class M : B() { fun r() = a() + b() + s("") + s(2) + p } }
    fun local(): String { class L : B() { fun r() = a() + b() + p; inner class LL { fun r() = a() + b() + p } }; return L().r() + L().LL().r() }
}
fun O.ext() = object : B() { fun r() = a() + b() + p + s("") }.r()
open class Printed {
    companion object {
        fun println(x: String) { kotlin.io.println("co:$x") }
        fun listOf(x: Int): String = "list:$x"
    }
}
class Printer : Printed() { fun run() { println(listOf(1)) } }
fun main() { val o = O(); println(o.I().D().r()); println(o.I().r()); println(o.N().r()); println(o.N().M().r()); println(o.local()); println(o.ext()); Printer().run() }
