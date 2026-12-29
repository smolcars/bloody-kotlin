// CASE: suspend and other functions with value classes, bounded type parameters and contexts
// FILE: lib/Lib.kt
package lib
import kotlin.coroutines.*
val waiting = ArrayDeque<() -> Unit>()
suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }
interface HasS { val s: String }
@JvmInline value class V(override val s: String) : HasS
@JvmInline value class N(val n: Int) : Comparable<N> { override fun compareTo(other: N) = n - other.n }
@JvmInline value class A(val a: Any?)
fun interface PV { suspend fun run(): V }
fun interface PVN { suspend fun run(): V? }
fun interface PN { suspend fun run(): N }
fun interface PA { suspend fun run(): A }
fun interface PR { suspend fun run(): Result<Int> }
fun interface TV { suspend fun run(v: V, n: N, s: String): V }
fun interface BI<T : HasS> { suspend fun run(t: T): T }
fun interface BC<T : Comparable<T>> { suspend fun run(t: T): T }
fun interface BN<T : Number> { suspend fun run(t: T): T }
fun interface BS<T : CharSequence> { suspend fun run(t: T): Int }
fun interface RT<T> { suspend fun run(r: Result<Int>, t: T): String }
fun interface AT<T> { suspend fun run(a: A, t: T): String }
fun interface VT<T> { suspend fun run(v: V, t: T): String }
fun interface CX { context(v: V, n: N) suspend fun String.run(a: A): V }
fun interface CP { context(v: V) fun String.run(a: A, n: N): V }
interface Base<T> { suspend fun run(t: T, k: Int): T }
fun interface OV : Base<V> { override suspend fun run(t: V, k: Int): V }
fun interface OA : Base<A> { override suspend fun run(t: A, k: Int): A }
fun interface OR : Base<Result<Int>> { override suspend fun run(t: Result<Int>, k: Int): Result<Int> }
suspend fun <T> viaBase(b: Base<T>, t: T): T = b.run(t, 1)

// FILE: Main.kt
import lib.*
import kotlin.coroutines.*
fun go(l: String, f: suspend () -> Any?) {
    try {
        f.startCoroutine(Continuation(EmptyCoroutineContext) { println(l + " " + it.getOrElse { e -> "fail " + e.toString().take(60) }) })
        while (waiting.isNotEmpty()) waiting.removeFirst()()
    } catch (e: Throwable) { println("$l THREW " + e.toString().take(60)) }
}
fun main() {
    val f: suspend () -> V = { later(V("a")) }
    val fo: suspend () -> V? = { later(V("a")) }
    val fz: suspend () -> V? = { later(null) }
    val fn: suspend () -> N = { later(N(3)) }
    val fn1: suspend () -> N = { N(4) }
    val fa: suspend () -> A = { later(A(5)) }
    val fr: suspend () -> Result<Int> = { later(Result.success(6)) }
    val t: suspend (V, N, String) -> V = { v, n, s -> later(V(v.s + n.n + s)) }
    go("PV") { PV(f).run().s }
    go("PV fails") { PV { error("x") }.run().s }
    go("PVN") { PVN(fo).run()?.s }
    go("PVN null") { PVN(fz).run()?.s }
    go("PN") { PN(fn).run().n }
    go("PN direct") { PN(fn1).run().n }
    go("PA") { PA(fa).run().a }
    go("PR") { PR(fr).run().getOrNull() }
    go("TV") { TV(t).run(V("v"), N(7), "s").s }
    go("BI") { BI<V> { it }.run(V("v")).s }
    go("BI later") { BI<V> { later(it) }.run(V("v")).s }
    go("BC value") { BC<N> { it }.run(N(8)).n }
    go("BC later") { BC<N> { later(it) }.run(N(8)).n }
    go("BC int") { BC<Int> { it + 1 }.run(8) }
    go("BC string") { BC<String> { it + 1 }.run("s") }
    go("BN int") { BN<Int> { later(it + 1) }.run(9) }
    go("BS string") { BS<String> { it.trim().length }.run(" ab ") }
    go("RT") { RT<String> { r, s -> "${r.getOrNull()} $s" }.run(Result.success(1), "s") }
    go("RT int") { RT<Int> { r, s -> later("${r.getOrNull()} $s") }.run(Result.success(1), 2) }
    go("AT") { AT<String> { a, s -> "${a.a} $s" }.run(A(1), "s") }
    go("AT value") { AT<V> { a, s -> "${a.a} ${s.s}" }.run(A(1), V("s")) }
    go("VT") { VT<V> { a, s -> "${a.s} ${s.s}" }.run(V("1"), V("s")) }
    val cx: suspend context(V, N) String.(A) -> V = { a -> later(V(this + contextOf<V>().s + contextOf<N>().n + a.a)) }
    val cp: context(V) String.(A, N) -> V = { a, n -> V(this + contextOf<V>().s + n.n + a.a) }
    go("CX") { context(V("v"), N(1)) { with(CX(cx)) { "x".run(A(2)).s } } }
    go("CP") { context(V("v")) { with(CP(cp)) { "x".run(A(2), N(3)).s } } }
    val ov: suspend (V, Int) -> V = { v, k -> later(V(v.s + k)) }
    val oa: suspend (A, Int) -> A = { v, k -> later(A("${v.a} $k")) }
    val or: suspend (Result<Int>, Int) -> Result<Int> = { v, k -> later(v.map { it + k }) }
    go("OV") { OV(ov).run(V("v"), 1).s + viaBase(OV(ov), V("w")).s }
    go("OA") { "${OA(oa).run(A("v"), 1).a} ${viaBase(OA(oa), A("w")).a}" }
    go("OR") { "${OR(or).run(Result.success(3), 1).getOrNull()} ${viaBase(OR(or), Result.success(4)).getOrNull()}" }
}

// CASE: an interface whose method has a receiver
@JvmInline value class V(val s: String)
fun interface P2 { fun String.run(a: Int): String }
fun interface P0 { fun run(s: String, a: Int): String }
fun interface PV { fun V.run(a: Int): V }
fun interface PG<T> { fun T.run(a: Int): T }
fun interface PS { suspend fun String.run(a: Int): String }
fun interface PN { fun String?.run(): String }
class F : (String, Int) -> String { override fun invoke(s: String, n: Int) = "F$s$n" }
class G : (String, Int, Int) -> String { override fun invoke(c: String, s: Int, n: Int) = "G$c$s$n" }
fun interface P3 { context(c: String) fun Int.run(a: Int): String }
fun named(s: String, a: Int): String = "named$s$a"
fun String.ext(a: Int): String = "ext$this$a"
fun take(p: P2): String = with(p) { "t".run(5) }
fun main() {
    val a: String.(Int) -> String = { a -> this + a }
    val b: (String, Int) -> String = { s, a -> s + a }
    val v: V.(Int) -> V = { a -> V(s + a) }
    with(P2(a)) { println("x".run(1)) }
    with(P2(b)) { println("x".run(2)) }
    println(P0(a).run("x", 3))
    println(take(a)); println(take(b)); println(take(F())); println(take(::named)); println(take(String::ext))
    with(PV(v)) { println(V("v").run(1)) }
    with(PG<V>(v)) { println(V("v").run(1)) }
    with(PG(a)) { println("g".run(1)) }
    println(take { this + it })
    context("c") { with(P3(G())) { println(7.run(8)) } }
    val m: String.() -> String = { this + "!" }
    val o: String?.() -> String = { "$this" }
    with(PN(o)) { println(null.run()) }
    val e: context(String) (Int) -> String = { a -> contextOf<String>() + a }
    println(take(e))
}

// CASE: an interface whose method has context parameters
@JvmInline value class V(val s: String)
fun interface P0 { fun run(a: Int): String }
fun interface P1 { context(v: String) fun run(a: Int): String }
fun interface P2 { fun String.run(a: Int): String }
fun interface P3 { context(v: Long) fun String.run(a: Int): String }
fun take(p: P1): String = context("t") { p.run(5) }
fun main() {
    val p1: context(String) (Int) -> String = { a -> contextOf<String>() + a }
    val p3: context(Long) String.(Int) -> String = { a -> this + contextOf<Long>() + a }
    context("c") { println(P1(p1).run(1)) }
    println(take(p1))
    context(4L) { with(P3(p3)) { println("x".run(2)) } }
    context("c") { println(P1 { a -> contextOf<String>() + a }.run(1)) }
}

// CASE: an interface whose suspend method has a receiver
import kotlin.coroutines.*
fun interface PS { suspend fun String.run(a: Int): String }
fun interface PG<T> { suspend fun T.run(a: Int): T }
@JvmInline value class V(val s: String)
fun main() {
    val a: String.(Int) -> String = { a -> this + a }
    val b: suspend String.(Int) -> String = { a -> "s" + this + a }
    val v: suspend V.(Int) -> V = { a -> V(s + a) }
    val f: suspend () -> Any? = { "" + with(PS(a)) { "x".run(1) } + with(PS(b)) { "x".run(1) } + with(PG(v)) { V("x").run(1) } + with(PG<V> { this }) { V("y").run(1) } }
    f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrElse { e -> "fail $e" }) })
}
