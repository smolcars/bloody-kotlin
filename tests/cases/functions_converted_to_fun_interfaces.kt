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

// CASE: a function whose own type parameter the interface gives
fun interface Q { fun run(s: String): String }
fun q(p: Q) = p.run("q")
fun interface Mk { fun make(s: String): Int }
fun <T> mk(): (T) -> String = { "$it" }
fun <T> counts(): (T) -> Int = { "$it".length }
fun <T> same(): (T) -> T = { it }
fun <T, R> both(r: R): (T) -> R = { r }
class Taker(val q: Q)
fun main() {
    println(q(mk()))
    println(q(same()))
    println(q(both("b")))
    println(Q(mk()).run("c"))
    println(Mk(counts()).make("four"))
    println(Taker(mk()).q.run("d"))
}

// CASE: a call that gives the type of a context parameter
fun interface CT<T> { context(t: T) fun run(): String }
fun interface CR<T> { context(t: T) fun T.run(a: T): String }
fun <T> call(t: T, p: CT<T>) = context(t) { p.run() }
fun <T> callR(t: T, p: CR<T>) = context(t) { with(p) { t.run(t) } }
fun main() {
    val f: context(String) () -> String = { contextOf<String>() + "!" }
    println(call("a", f))
    println(call(1) { "${contextOf<Int>() + 1}" })
    println(callR("b") { a -> this + a })
    println(context("c") { CT(f).run() })
}

// CASE: functions that aren't suspend for a generic interface whose method is
import kotlin.coroutines.*
fun interface F<T> { suspend fun run(t: T): T }
fun interface G<T> { suspend fun T.run(): T }
fun interface H<A, B> { suspend fun run(a: A): B }
fun <T> f(t: T, f: F<T>): suspend () -> T = { f.run(t) }
fun <A, B> h(a: A, h: H<A, B>): suspend () -> B = { h.run(a) }
fun go(f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrElse { e -> "fail $e" }) })
fun main() {
    val f: (String) -> String = { it + "!" }
    val e: String.() -> String = { this + "?" }
    val n: (String) -> Int = { it.length }
    go { F(f).run("a") }
    go { with(G(e)) { "b".run() } }
    go { H(n).run("abc") }
    go(f("c", f))
    go(h("four", n))
}

// CASE: a function value after a cast to a functional interface
fun interface P0 { fun run(s: String, a: Int): String }
fun interface P1 { fun go(s: String, a: Int): String }
fun main() {
    val plain: (String, Int) -> String = { s, a -> s + a }
    try {
        val r = plain as P0
        println(P1(plain).go("a", 1))
        println(r.run("b", 2))
    } catch (e: ClassCastException) { println("not a P0") }
    val s = plain as? P0
    println(P1(plain).go("c", 3))
    if (plain is P0) println(P1(plain).go("d", 4)) else println(P1(plain).go("e", 5))
    println(s)
}

// CASE: type arguments that a function or the interface gives
import kotlin.coroutines.*
@JvmInline value class V(val s: String)
fun interface F<T> { suspend fun run(t: T): T }
fun interface G<T> { suspend fun T.run(): T }
fun interface H<A, B> { suspend fun run(a: A): B }
fun interface N<T> { fun run(t: T): String }
fun interface CS<T> { context(c: T) suspend fun run(t: T): String }
class Box<T>(val f: F<T>) { fun add(g: F<T>): Box<T> = Box(g); suspend fun go(t: T) = f.run(t) }
fun <T> f(t: T, f: F<T>): suspend () -> T = { f.run(t) }
fun <T> all(t: T, vararg fs: F<T>): suspend () -> List<T> = { fs.map { it.run(t) } }
fun <T> opt(t: T, f: F<T>?): suspend () -> T? = { f?.run(t) }
fun <A, B> h(a: A, h: H<A, B>): suspend () -> B = { h.run(a) }
fun <T> mk(): (T) -> T = { it }
fun <T> smk(): suspend (T) -> T = { it }
fun <T> cmk(): context(T) (T) -> String = { it.toString() + contextOf<T>() }
fun <T> nmk(): ((T) -> T)? = null
fun <T> named(t: T): T = t
class Impl : (Int) -> Int { override fun invoke(a: Int) = a * 2 }
fun go(f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrElse { e -> "fail $e" }) })
fun main() {
    val f: (String) -> String = { it + "!" }
    val e: String.() -> String = { this + "?" }
    val v: (V) -> V = { V(it.s + "v") }
    val nf: ((String) -> String)? = f
    go { F(f).run("a") }; go { F(v).run(V("a")).s }; go { F(Impl()).run(4) }
    go { with(G(e)) { "b".run() } }; go { with(G(f)) { "b".run() } }
    go { H(v).run(V("h")).s }
    go(f("c", f)); go(all("d", f, f, { it })); go(opt("e", nf)); go(opt("e", null))
    go(f("i", mk())); go(f("i", smk())); go(f("n", ::named))
    go { F<String>(mk()).run("j") }; go { F<Int>(smk()).run(3) }
    go { Box(f).add(mk()).add(f).go("k") }
    go(h("four", f)); go(h(V("x"), v))
    val x: F<String> = F(mk()); go { x.run("l") }
    go { f.let { F(it) }.run("n") }
    println(N<String>(mk<String>()).run("o")); println(N(mk<String>()).run("p"))
    val l = buildList { add(F(f)); add(F(mk())) }
    go { l[1].run("q") }
    context("c") { go { CS<String>(cmk()).run("r") } }
    go { listOf("s").map { F(f).run(it) } }
    go(if (l.size == 2) f("t", f) else f("u", mk()))
}

// CASE: receivers, contexts and results of value classes, and interfaces that inherit their method
import kotlin.coroutines.*
fun interface Q { fun run(s: String): String }
fun interface P2 { fun String.run(a: Int): String }
fun interface CV { context(v: V) fun V.run(a: V): V }
fun interface CI { context(i: Int) fun run(a: Long): Double }
fun interface UL { suspend fun run(u: UInt): ULong }
fun interface UU { suspend fun Unit.run(): Unit }
fun interface VU { fun String.run() }
fun interface NV { fun V?.run(): V? }
abstract class Sup<T> { abstract fun T.go(): String }
fun interface Gen<T> { fun T.run(a: Int): T }
fun interface Sub : Gen<String>
fun interface SubV : Gen<V>
fun interface J : java.util.function.Function<String, String>
@JvmInline value class V(val s: String)
class K { val p: String.(Int) -> String = { "k$this$it" }; fun a() = P2(p); fun b(x: P2) = with(x) { "b".run(1) }; fun c() = b(p) }
fun <T> mk(): (T) -> T = { it }
fun <T> take(t: T, vararg g: Gen<T>): String = g.joinToString { with(it) { "${t.run(1)}" } }
fun go(f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrElse { e -> "fail $e" }) })
fun main() {
    val cv: context(V) V.(V) -> V = { a -> V(this.s + a.s) }
    context(V("c")) { with(CV(cv)) { println(V("r").run(V("a")).s) } }
    val ci: context(Int) (Long) -> Double = { a -> contextOf<Int>() + a + 0.5 }
    context(1) { println(CI(ci).run(2L)) }
    val ul: suspend (UInt) -> ULong = { it.toULong() + 1u }
    go { UL(ul).run(3u) }
    val ul2: (UInt) -> ULong = { it.toULong() + 2u }
    go { UL(ul2).run(3u) }
    val uu: suspend Unit.() -> Unit = { println("uu$this") }
    go { with(UU(uu)) { Unit.run() } }
    val vu: String.() -> Unit = { println("vu$this") }
    with(VU(vu)) { "x".run() }
    val nv: V?.() -> V? = { this?.let { V(it.s + "n") } }
    with(NV(nv)) { println(V("v").run()?.s); println(null.run()) }
    val s: String.(Int) -> String = { "S$this$it" }
    with(Sub(s)) { println("x".run(1)) }
    val sv: V.(Int) -> V = { V("sv${this.s}$it") }
    with(SubV(sv)) { println(V("x").run(1).s) }
    println(take("t", s, s)); println(take(V("t"), sv))
    println(K().c()); with(K().a()) { println("y".run(2)) }
    println(J(mk()).apply("j"))
    val q: Q? = if (s.hashCode() != 0) Q(mk()) else null
    println(q?.run("q"))
    println(P2(s) == P2(s)); println(Q(String::trim).run(" t ") + (Q(String::trim) == Q(String::trim)))
    val pp: (String, Int) -> String = String::plus
    with(P2(pp)) { println("pl".run(3)) }
}

// CASE: what a function is after a cast to an interface
interface I { fun hi() = "hi" }
fun interface P0 { fun run(s: String, a: Int): String }
fun interface P1 { fun go(s: String, a: Int): String }
class Both : (String, Int) -> String, P0, I { override fun invoke(s: String, a: Int) = "i$s$a"
  override fun run(s: String, a: Int) = "r$s$a" }
fun takesF(f: (String, Int) -> String) = f("f", 1)
fun takes0(f: P0) = f.run("0", 1)
fun takes1(f: P1) = f.go("1", 1)
fun over(f: (String, Int) -> String) = "function"
fun over(f: P0) = "interface"
fun <T> id(t: T): T = t
fun nullable(f: ((String, Int) -> String)?): String {
    if (f is I) return f.hi() + f("n", 1) + f.invoke("n", 2) + takes1(f)
    return "no"
}
fun main() {
    val f: (String, Int) -> String = Both()
    f as P0
    println(f("a", 1)); println(f.invoke("a", 2)); println(f.run("a", 3))
    println(takesF(f)); println(takes0(f)); println(takes1(f)); println(P1(f).go("b", 1))
    val g = f
    println(g("c", 1)); println(g.run("c", 2))
    val h = id(f)
    println(h("d", 1))
    println(listOf(f).size)
    val k: P0 = f; val m: (String, Int) -> String = f
    println(k.run("e", 1) + m("e", 2))
    if (f is I) println(f.hi() + f("g", 1) + takesF(f) + takes1(f))
    println(nullable(Both())); println(nullable(null)); println(nullable { s, a -> s + a })
    val s: suspend () -> Int = { 1 }
    println(s is I)
    val e: String.(Int) -> String = Both()
    if (e is P0) { println("x".e(1)); println(e.run("y", 1)); println("z".let { it.e(2) }) }
    val o: Any = f
    println((o as P0).run("q", 1))
}

// CASE: what a function is after a cast to a class
open class Op { val size: Int get() = 7 }
interface G<T> { fun get(): T }
class A : Op(), () -> String, G<Int> { override fun invoke() = "a"; override fun get() = 3 }
fun cast(x: () -> String): String { x as Op; return x() + x.size }
fun which(x: () -> String) = when (x) { is A -> "A" + x() + x.size + x.get(); is G<*> -> "G" + x.get(); else -> "e" + x() }
fun safe(x: (() -> String)?): String { val o = x as? Op; return if (o != null) x!!() + o.size else "no" }
fun <T : () -> String> bound(x: T) = if (x is Op) x() + x.size else x()
fun kept(x: () -> String): () -> String { x as Op; return x }
fun main() {
    println(cast(A())); println(which(A())); println(which { "l" }); println(safe(A())); println(safe(null)); println(safe { "" })
    println(bound(A())); println(bound { "b" }); println(kept(A())())
}

// CASE: results of generic calls for constructors of interfaces
import kotlin.coroutines.*
fun interface Mk { fun f(): Int }
fun interface F<T> { fun run(t: T): String }
fun interface S { suspend fun run(s: String): String }
fun interface R { fun String.run(a: Int): String }
fun interface Sup<T> { fun get(): T }
val held: Any = { 5 }
@Suppress("UNCHECKED_CAST") fun <T> make(): T = held as T
@Suppress("UNCHECKED_CAST") fun <T> id(t: T): T = t
fun <T> mk(): (T) -> String = { "$it" }
fun <T> smk(): suspend (T) -> String = { "s$it" }
fun <T> pick(a: T, b: T): T = b
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
fun main() {
    println(Mk(make()).f())
    val r = Runnable(4.let { f -> { println(f) } }); r.run()
    println(Mk(id { 7 }).f())
    println(F<String>(mk()).run("a")); println(F<String>(id { it + "b" }).run("a"))
    println(F(mk<Int>()).run(1))
    go { println(S(mk()).run("x")); println(S(smk()).run("y")); println(S(id { it + "z" }).run("z")) }
    println(with(R(id { this + it })) { "q".run(3) })
    println(Mk(pick({ 1 }, { 2 })).f())
    println(Sup<String>(id { "sup" }).get())
    println(java.util.function.Supplier<String>(id { "jsup" }).get())
    println(java.util.concurrent.Callable(id { "call" }).call())
    println(Mk(run { { 9 } }).f())
}

// CASE: contexts of value classes where a generic interface has the method
import kotlin.coroutines.*
@JvmInline value class V(val v: Any?)
@JvmInline value class W(val v: String)
interface Base<T> { context(t: T) fun run(): String }
fun interface Sub : Base<V> { context(t: V) override fun run(): String }
fun interface SubW : Base<W> { context(t: W) override fun run(): String }
fun interface SubR : Base<Result<Int>> { context(t: Result<Int>) override fun run(): String }
interface SB<T> { context(t: T) suspend fun run(s: String): String }
fun interface SSub : SB<V> { context(t: V) override suspend fun run(s: String): String }
fun interface SSubR : SB<Result<Int>> { context(t: Result<Int>) override suspend fun run(s: String): String }
fun interface Own { context(t: V, r: Result<Int>) fun run(w: W): String }
fun <T> call(t: T, b: Base<T>) = context(t) { b.run() }
suspend fun <T> scall(t: T, b: SB<T>) = context(t) { b.run("s") }
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
fun main() {
    val f: (V) -> String = { it.v.toString() }
    println(call(V("ok"), Sub(f))); println(context(V("d")) { Sub(f).run() })
    println(call(V("ok2"), Sub { contextOf<V>().v.toString() }))
    val w: (W) -> String = { it.v }
    println(call(W("w"), SubW(w)))
    val r: (Result<Int>) -> String = { it.getOrNull().toString() }
    println(call(Result.success(3), SubR(r)))
    println(call(Result.success(4), SubR { contextOf<Result<Int>>().getOrNull().toString() }))
    val sf: suspend (V, String) -> String = { v, s -> "${v.v}$s" }
    val sp: (Result<Int>, String) -> String = { v, s -> "${v.getOrNull()}$s" }
    go { println(scall(V("a"), SSub(sf))); println(scall(Result.success(5), SSubR(sp))); println(scall(V("b"), SSub { s -> "${contextOf<V>().v}$s" })); println(scall(Result.success(6), SSubR { s -> "${contextOf<Result<Int>>().getOrNull()}$s" })) }
    val o: (V, Result<Int>, W) -> String = { v, x, y -> "${v.v}${x.getOrNull()}${y.v}" }
    println(context(V(1), Result.success(2)) { Own(o).run(W("3")) })
}

// CASE: parameters and contexts of value classes and Unit for lambdas and classes
@JvmInline value class V(val v: Any?)
@JvmInline value class P(val v: Int)
@JvmInline value class N(val v: String?)
interface B<T> { fun run(t: T): String }
interface BE<T> { fun T.run(a: T): String }
fun interface BR : B<Result<Int>> { override fun run(t: Result<Int>): String }
fun interface BV : B<V> { override fun run(t: V): String }
fun interface BP : B<P> { override fun run(t: P): String }
fun interface BN : B<N> { override fun run(t: N): String }
fun interface ER : BE<Result<Int>> { override fun Result<Int>.run(a: Result<Int>): String }
fun interface EP : BE<P> { override fun P.run(a: P): String }
fun interface EU : BE<Unit> { override fun Unit.run(a: Unit): String }
interface CB<T> { context(t: T) fun run(a: T): String }
fun interface CU : CB<Unit> { context(t: Unit) override fun run(a: Unit): String }
fun interface CI : CB<Int> { context(t: Int) override fun run(a: Int): String }
fun interface CP : CB<P> { context(t: P) override fun run(a: P): String }
fun interface CN : CB<N> { context(t: N) override fun run(a: N): String }
class KP : CB<P> { context(t: P) override fun run(a: P) = "k${t.v}${a.v}" }
class KN : CB<N?> { context(t: N?) override fun run(a: N?) = "k${t?.v}${a?.v}" }
class KI : CB<Int> { context(t: Int) override fun run(a: Int) = "k${t + a}" }
fun <T> go(b: B<T>, t: T) = b.run(t)
fun <T> ge(b: BE<T>, t: T) = with(b) { t.run(t) }
fun <T> gc(b: CB<T>, t: T) = context(t) { b.run(t) }
fun main() {
    println(go(BR { "${it.getOrNull()}" }, Result.success(1))); println(BR { "${it.getOrNull()}" }.run(Result.success(2)))
    println(go(BV { "${it.v}" }, V("v"))); println(go(BP { "${it.v}" }, P(3))); println(go(BN { "${it.v}" }, N(null)))
    println(ge(ER { "${this.getOrNull()}${it.getOrNull()}" }, Result.success(4))); println(ge(EP { "${this.v}${it.v}" }, P(5))); println(ge(EU { "$this$it" }, Unit))
    println(gc(CU { "${contextOf<Unit>()}$it" }, Unit)); println(gc(CI { "${contextOf<Int>() + it}" }, 6)); println(gc(CP { "${contextOf<P>().v}${it.v}" }, P(7))); println(gc(CN { "${contextOf<N>().v}${it.v}" }, N("8")))
    val fu: (Unit, Unit) -> String = { a, b -> "$a$b" }; val fi: (Int, Int) -> String = { a, b -> "${a + b}" }; val fp: (P, P) -> String = { a, b -> "${a.v}${b.v}" }; val fn: (N, N) -> String = { a, b -> "${a.v}${b.v}" }
    println(gc(CU(fu), Unit)); println(gc(CI(fi), 6)); println(gc(CP(fp), P(7))); println(gc(CN(fn), N("8")))
    println(gc(KP(), P(9))); println(gc(KN(), null)); println(gc(KN(), N("n"))); println(gc(KI(), 5)); println(context(P(1)) { KP().run(P(2)) + CP(fp).run(P(3)) })
}

// CASE: more arguments than a Function22 takes
import kotlin.coroutines.*
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
fun interface Q21 { fun String.act(a1: Int, a2: Int, a3: Int, a4: Int, a5: Int, a6: Int, a7: Int, a8: Int, a9: Int, a10: Int, a11: Int, a12: Int, a13: Int, a14: Int, a15: Int, a16: Int, a17: Int, a18: Int, a19: Int, a20: Int, a21: Int): String }
val vQ21: String.(Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int) -> String = { a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11,a12,a13,a14,a15,a16,a17,a18,a19,a20,a21 -> "${a1}${a21}" }
fun interface Q22 { fun String.act(a1: Int, a2: Int, a3: Int, a4: Int, a5: Int, a6: Int, a7: Int, a8: Int, a9: Int, a10: Int, a11: Int, a12: Int, a13: Int, a14: Int, a15: Int, a16: Int, a17: Int, a18: Int, a19: Int, a20: Int, a21: Int, a22: Int): String }
val vQ22: String.(Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int) -> String = { a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11,a12,a13,a14,a15,a16,a17,a18,a19,a20,a21,a22 -> "${a1}${a22}" }
fun interface P22 { fun act(a1: Int, a2: Int, a3: Int, a4: Int, a5: Int, a6: Int, a7: Int, a8: Int, a9: Int, a10: Int, a11: Int, a12: Int, a13: Int, a14: Int, a15: Int, a16: Int, a17: Int, a18: Int, a19: Int, a20: Int, a21: Int, a22: Int): String }
val vP22: (Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int) -> String = { a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11,a12,a13,a14,a15,a16,a17,a18,a19,a20,a21,a22 -> "${a1}${a22}" }
fun interface S22 { suspend fun String.act(a1: Int, a2: Int, a3: Int, a4: Int, a5: Int, a6: Int, a7: Int, a8: Int, a9: Int, a10: Int, a11: Int, a12: Int, a13: Int, a14: Int, a15: Int, a16: Int, a17: Int, a18: Int, a19: Int, a20: Int, a21: Int, a22: Int): String }
val vS22: String.(Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int) -> String = { a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11,a12,a13,a14,a15,a16,a17,a18,a19,a20,a21,a22 -> "${a1}${a22}" }
fun interface T22 { suspend fun act(a1: Int, a2: Int, a3: Int, a4: Int, a5: Int, a6: Int, a7: Int, a8: Int, a9: Int, a10: Int, a11: Int, a12: Int, a13: Int, a14: Int, a15: Int, a16: Int, a17: Int, a18: Int, a19: Int, a20: Int, a21: Int, a22: Int): String }
val vT22: (Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int) -> String = { a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11,a12,a13,a14,a15,a16,a17,a18,a19,a20,a21,a22 -> "${a1}${a22}" }
fun main() {
    println(with(Q21(vQ21)) { "x".act(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21) })
    println(with(Q22(vQ22)) { "x".act(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22) })
    println(P22(vP22).act(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22))
    go { println(with(S22(vS22)) { "x".act(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22) }) }
    go { println(T22(vT22).act(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22)) }
}

// CASE: a function that is the interface too
fun interface P { fun String.act(): String }
fun interface Q { fun go(s: String): String }
class Impl : (String) -> String, P, Q { override fun invoke(s: String) = "func"; override fun String.act() = "sam"; override fun go(s: String) = "go" }
fun takes(p: P) = with(p) { "x".act() }
fun takeq(q: Q) = q.go("x")
fun both(x: Any): String { if (x is Q && x is Function1<*, *>) return takeq(x); return "" }
fun main() {
    val f: (String) -> String = Impl()
    f as P
    println(with(P(f)) { "x".act() }); println(takes(f))
    f as Q
    println(Q(f).go("y")); println(takeq(f)); println(Q(Impl()).go("z")); println(takeq(Impl())); println(both(Impl()))
}

// CASE: generic calls for constructors of generic interfaces
fun interface S<T> { suspend fun run(t: T): T }
fun interface N<T> { fun run(t: T): T }
fun interface R<T> { fun T.run(): T }
fun <T> id(x: T): T = x
fun <T> ts(s: S<T>) = s != null
fun main() {
    val f: (String) -> String = { it + "!" }
    println(N(id(f)).run("n"))
    val n: N<String> = N(id(f)); println(n.run("m"))
    println(with(R(id(f))) { "r".run() })
    val s = S(id(f)); println(s != null)
    val t: S<String> = S(id(f)); println(t != null)
}

// CASE: interfaces in the lambda of a builder
import kotlin.coroutines.*
fun interface F<T> { suspend fun run(t: T): String }
fun <T> mk(): (T) -> String = { "$it" }
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
fun main() {
    val f: (String) -> String = { it }
    val l = buildList { add(F(f)); add(F(mk())) }
    go { println(l[0].run("x")); println(l[1].run("y")) }
}

// CASE: results of generic calls for parameters of suspend functions
import kotlin.coroutines.*
fun <T> mk(): (T) -> String = { "$it" }
fun s(f: suspend (String) -> String) { f.startCoroutine2("x") }
fun (suspend (String) -> String).startCoroutine2(a: String) { val b: suspend () -> String = { this(a) }; b.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow()) }) }
fun main() { s(mk()) }

// CASE: a function with a receiver after a cast to an interface that is a function
interface I0 : () -> String { fun hi() = "hi" }
interface I2 : (String, Int) -> String
class Multi : () -> String, (String, Int) -> String, I0 { override fun invoke() = "i0"; override fun invoke(s: String, a: Int) = "i2:$s:$a" }
fun nul(e: (String.(Int) -> String)?) = if (e is I0) "x".e(3) + e() else "n"
fun main() {
    val e: String.(Int) -> String = Multi()
    if (e is I0) { println("x".e(1) + "|" + e() + "|" + e.hi()); println(e("y", 2)) }
    println(nul(Multi())); println(nul(null))
}

// CASE: constructors of generic and Java interfaces
import java.util.concurrent.Callable
import java.util.function.*
import java.util.function.Function
import kotlin.coroutines.*
@JvmInline value class V(val v: Any?)
interface Base<T> { context(t: T) fun run(): String; context(t: T) fun String.ext(): String = "$t$this" }
class Impl : Base<V> { context(t: V) override fun run() = "i${t.v}" }
class ImplR : Base<Result<Int>> { context(t: Result<Int>) override fun run() = "r${t.getOrNull()}"; context(t: Result<Int>) override fun String.ext() = "x${t.getOrNull()}$this" }
@JvmInline value class VI(val n: Int) : Base<V> { context(t: V) override fun run() = "vi$n${t.v}" }
class Del(b: Base<V>) : Base<V> by b
fun <T> call(t: T, b: Base<T>) = context(t) { b.run() + with(b) { "e".ext() } }
fun <T> id(t: T): T = t
fun <T> mk(): (T) -> String = { "$it" }
fun interface S<T> { suspend fun run(t: T): T }
fun interface N<T> { fun run(t: T): T }
fun interface F<A, B> { fun run(a: A): B }
fun <T> keep(n: N<T>) = n
fun <A, B> kf(f: F<A, B>) = f
fun ns(): String? = null
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
suspend fun <T> sl(s: S<T>, t: T) = s.run(t)
fun main() {
    println(call(V("a"), Impl())); println(call(Result.success(1), ImplR())); println(call(V("b"), VI(3))); println(call(V("c"), Del(Impl())))
    println(context(V("d")) { Impl().run() }); println(context(Result.success(2)) { ImplR().run() }); println(context(V("e")) { VI(4).run() })
    val f: (String) -> String = { it + "!" }
    println(keep(N(f)).run("k")); println(keep(N(id(f))).run("k")); println(kf(F(f)).run("k")); println(kf(F<String, Any>(f)).run("k"))
    println(listOf(N(f), N(id(f))).map { it.run("l") })
    val g: F<String, Any> = F(f); println(g.run("g"))
    val c = Callable(::ns); println(c.call())
    val nf: () -> String? = { null }
    println(Supplier<String>(nf).get()); println(Supplier(nf).get()); println(Callable<String?>(nf).call())
    println(Comparator<String>(if (f("a") == "a!") String::compareTo else { a, b -> 0 }).compare("a", "b"))
    val cmp: (String, String) -> Int = { a, b -> b.compareTo(a) }
    println(listOf("a", "b").sortedWith(Comparator(cmp))); println(listOf("a", "b").sortedWith(Comparator(id(cmp))))
    val r: Runnable? = if (f("") == "!") Runnable(id { println("run") }) else null; r?.run()
    go { println(sl(S(f), "s")); println(sl(S(id(f)), "s")); val q = S(f); println(q.run("q")); println(S<String>(f).run("t")) }
    val fn: Function<String, Int> = Function(String::length); println(fn.apply("abc")); println(Function(id(String::length)).apply("abcd"))
    println(Predicate<String>(String::isEmpty).test("")); println(BiFunction<Int, Int, Int>(Int::plus).apply(1, 2))
    val u: (String) -> Unit = { println(it) }; Consumer(u).accept("c"); Consumer<String>(u).accept("d"); listOf("z").forEach(Consumer(u))
}

// CASE: value classes that implement a function type
import kotlin.coroutines.*
import kotlin.reflect.*
fun interface Q { fun String.act(): String }
fun interface QP { fun run(s: String): String }
fun interface QG<T> { fun run(s: T): String }
fun interface QS { suspend fun run(s: String): String }
@JvmInline value class V(val f: (String) -> String) : (String) -> String { override fun invoke(s: String) = "wrapped:" + f(s) }
@JvmInline value class VI(val n: Int) : (String) -> String { override fun invoke(s: String) = "n$n$s" }
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
fun tq(q: Q) = with(q) { "t".act() }
fun tp(q: QP?) = q?.run("t")
fun tf(f: (String) -> String) = f("f")
suspend fun ts(f: suspend (String) -> String) = f("s")
suspend fun tqs(q: QS) = q.run("qs")
fun <T : (String) -> String> bounded(t: T) = QP(t).run("b") + tp(t)
fun main() {
    println(with(Q(V { it })) { "ok".act() }); println(with(Q(VI(1))) { "ok".act() })
    println(tq(V { it })); println(tq(VI(2))); println(tp(VI(3))); println(QP(VI(4)).run("p")); println(QP(V { it }).run("p"))
    println(QG<String>(VI(5)).run("g")); println(QG(VI(6)).run("g")); println(tf(VI(7)))
    val n: VI? = if ("a".length == 1) VI(8) else null; println(tp(n)); println(tp(n as? Nothing?))
    go { println(ts(VI(9))); println(tqs(VI(10))); println(QS(VI(11)).run("q")) }
    println(bounded(VI(12))); val a: Any = VI(13); if (a is VI) println(tp(a))
}

// CASE: values that never return for an interface that others convert to
import kotlin.reflect.*
import kotlin.coroutines.*
fun interface Q { fun run(s: String): String }
fun interface G<T> { fun run(s: T): String }
fun interface S { suspend fun run(s: String): String }
fun interface R { fun run(s: String): String }
fun interface K { fun run(s: String): String }
fun unused(): Q = Q(error("never"))
fun unusedG(): G<String> = G<String>(error("never"))
fun unusedS(): S = S(throw Error())
fun takes(q: Q) = q.run("t")
fun unused2() = takes(error("x"))
fun up(s: String) = s.uppercase()
class MyFn : (String) -> String { override fun invoke(s: String) = "my$s" }
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
fun tryIt(b: () -> Any?) = try { b() } catch (e: Throwable) { e.message }
fun main() {
    val k: KFunction1<String, String> = ::up
    println(R(k).run("r"))
    val f: (String) -> String = { it }
    println(R(f).run("ok")); println(R(MyFn()).run("ok"))
    println(K(MyFn()).run("ok")); println(K(f).run("k")); println(K(k).run("k"))
    println(Q(f).run("ok")); println(G(f).run("g")); go { println(S(f).run("s")) }
    println(takes(f)); println(tryIt { unused() }); println(tryIt { unused2() }); println(tryIt { Q(f("a").let { error("in") }) })
    val p: KProperty1<String, Int> = String::length
    println(java.util.function.Function<String, Int>(p).apply("abc")); val g: (String) -> Int = { 5 }; println(java.util.function.Function<String, Int>(g).apply("abc"))
}

// CASE: jumps and errors for constructors of interfaces
fun interface Q { fun run(s: String): String }
fun interface G<T> { fun run(s: T): String }
fun tq(q: Q?, n: Int) = (q?.run("t") ?: "null") + n
fun <T> tg(g: G<T>, t: T) = g.run(t)
fun a(b: Boolean): Q { val q = Q(if (b) return Q { "early" } else throw Error("e")); return q }
fun b(): String = Q(error("b")).run("x")
fun c(): String = tq(Q(error("c")), 2)
fun d(b: Boolean): String { while (true) { val q = Q(if (b) break else { s: String -> "d$s" }); return q.run("1") }; return "broke" }
fun e(x: ((String) -> String)?): String { val q = Q(x ?: return "none"); return q.run("e") }
fun f(): G<Int> = G(TODO("f"))
fun g() { val l = listOf(Q(error("g"))); println(l) }
fun h() = tg(G<Int>(error("h")), 1)
fun tryIt(b: () -> Any?) = try { b() } catch (e: Throwable) { e.message }
fun main() {
    println(tryIt { a(true).run("") }); println(tryIt { a(false) }); println(tryIt { b() }); println(tryIt { c() }); println(d(true)); println(d(false))
    println(e(null)); println(e { it }); println(tryIt { f() }); println(tryIt { g() }); println(tryIt { h() })
    val z: (String) -> String = { it }; println(Q(z).run("z")); println(G(z).run("z"))
}

// CASE: constructors of interfaces whose types a builder infers later
import kotlin.coroutines.*
fun interface F<T> { fun run(t: T): String }
fun interface S<T> { suspend fun run(t: T): String }
fun interface Ph<T> { fun run(): String }
fun interface R<T> { fun T.run(): String }
fun <T> mk(): (T) -> String = { "mk:$it" }
fun <T> smk(): suspend (T) -> String = { "smk:$it" }
fun <T> id(t: T): T = t
fun <T> psl(s: suspend (T) -> String): List<T>? = null
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
class B<T> { val l = mutableListOf<F<T>>(); fun put(f: F<T>) { l.add(f) }; fun plain(t: T) {} }
fun <T> build(b: B<T>.() -> Unit): B<T> = B<T>().apply(b)
fun main() {
    val f: (String) -> String = { "f:$it" }
    val l = buildList { add(F(mk())); add(F<String> { it + "?" }) }; println(l.map { it.run("b") })
    val l2 = buildList { add(F<String> { it + "?" }); add(F(mk())); add(F(id(mk()))); add(F(f)) }; println(l2.map { it.run("b") })
    val p: () -> String = { "ph" }
    val q = buildList { add(Ph(p)); add(Ph<Int> { "x" }) }; println(q.map { it.run() })
    val s = buildList { add(S(smk())); add(S(mk())); add(S(f)); add(S<String> { it + "?" }) }; go { println(s.map { it.run("s") }) }
    val s2 = buildList { add(S<String> { it + "?" }); add(S(mk())); add(S(smk())); add(S(id(f))) }; go { println(s2.map { it.run("s") }) }
    val r = buildList { add(R(mk())); add(R<String> { this + "?" }) }; println(r.map { with(it) { "r".run() } })
    println(build { put(F(mk())); plain("x") }.l.map { it.run("b") })
    println(build { plain("x"); put(F(mk())); put(mk()); put(F(f)) }.l.map { it.run("b") })
    val m = buildMap { put("k", F(mk())); put("j", F<Int> { "i$it" }) }; println(m.values.map { it.run(1) })
    val n = buildList { add(psl(mk())); add(psl<String> { it }) }; println(n)
}

// CASE: constructors of interfaces in nested builders and scopes
import kotlin.coroutines.*
import kotlin.experimental.*
fun interface F<T> { fun run(t: T): String }
fun interface S<T> { suspend fun run(t: T): String }
fun interface P<K, V> { fun run(k: K, v: V): String }
fun <T> mk(): (T) -> String = { "mk$it" }
fun <T> id(t: T): T = t
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
class Scope<T> { val out = mutableListOf<String>(); fun reg(f: F<T>, t: T) { out += f.run(t) }; fun regs(s: S<T>, t: T) { go { out += s.run(t) } }; fun give(t: T) {}; fun many(vararg f: F<T>) { n = f.size }; var n = 0 }
fun <T> scope(b: Scope<T>.() -> Unit) = Scope<T>().apply(b).out.toString()
fun main() {
    val f: (String) -> String = { "f$it" }
    println(scope { reg(F(f), "a"); reg(F(mk()), "b"); regs(S(f), "c"); regs(S(mk()), "d"); reg(f, "e"); regs(f, "g"); give("x") })
    println(scope { give("x"); reg(F(id(f)), "a"); regs(S(id(f)), "b"); many(F(f), F(mk())) })
    val l = buildList { val x = F(f); add(x); if (size == 1) add(F(mk())) else add(x); addAll(listOf(F(f), F(id(f)))); add(run { F(mk()) }) }; println(l.map { it.run("l") })
    val m = buildMap { put("a", P(fun(k: Int, v: Long) = "$k$v")); put("b", P { k, v -> "$k-$v" }) }; println(m.map { it.value.run(1, 2L) })
    val s = sequence { yield(F(f)); yield(F(mk())); yieldAll(listOf(F(f))) }; println(s.map { it.run("s") }.toList())
    val n = buildList { add(buildList { add(F(mk())); add(F(f)) }); add(listOf(F(f))) }; println(n.map { it.map { it.run("n") } })
    val e = buildList<F<String>> { add(F(mk())); add(F(f)) }; println(e.map { it.run("e") })
    val q: List<F<String>> = buildList { add(F(mk())) }; println(q.map { it.run("q") })
    val sq: List<S<String>> = buildList { add(S(mk())); add(S(f)) }; go { println(sq.map { it.run("sq") }) }
    val nn = buildList { add(F(f).run("z")); add(F<Int>(mk()).run(1)) }; println(nn)
    val r = Runnable(buildList { add({ println("run") }) }[0]); r.run()
    val t = try { F(f) } catch (e: Exception) { F(mk()) }; println(t.run("t"))
}

// CASE: suspend interfaces for values that never return
import kotlin.coroutines.*
fun interface S { suspend fun run(): Int }
fun interface SG<T> { suspend fun run(t: T): T }
fun ts(s: S) {}
suspend fun tl(f: suspend () -> Int) = 1
fun s(b: Boolean): S = if (b) S(TODO()) else S { 43 }
fun sg(b: Boolean): SG<Int> = if (b) SG<Int>(TODO()) else SG { it }
fun sh(b: Boolean): S { if (b) ts(TODO()); return S(if (b) error("") else { -> 5 }) }
suspend fun si(b: Boolean) { if (b) tl(TODO("tl")) }
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.exceptionOrNull()?.message) })
fun main() {
    go { println(s(false).run()); println(sg(false).run(4)); println(sh(false).run()); si(false); si(true) }
}

// CASE: constructors of interfaces in many places
import kotlin.coroutines.*
fun interface F<T> { fun run(t: T): String }
fun interface G<in A, out B> { fun run(a: A): B }
fun interface S<T> { suspend fun run(t: T): T }
fun interface N { fun f(): Int }
class Box<T>(val f: F<T>) { constructor(n: Int, g: (T) -> String) : this(F(g)) { } }
fun over(f: F<String>) = "F" + f.run("o"); fun over(n: N) = "N" + n.f()
fun <T> gen(f: F<T>, t: T) = f.run(t)
fun <A, B> gg(g: G<A, B>, a: A) = g.run(a)
inline fun <reified T> kind(f: F<T>) = T::class.simpleName
fun f1(x: Int) = "f1$x"
fun <T> show(t: T) = "s$t"
val top = F(::f1)
val lz by lazy { F(::f1) }
fun dflt(x: F<Int> = F(::f1)) = x.run(3)
fun <T> pick(b: Boolean, x: (T) -> String, y: (T) -> String) = F(if (b) x else y)
fun <T> w(b: Int, x: (T) -> String, y: ((T) -> String)?) = F(when (b) { 0 -> x; else -> y ?: x })
fun <T : (Int) -> String> tp(t: T) = F(t)
fun <T> rec(n: Int, f: (T) -> String): F<T> = if (n == 0) F(f) else rec(n - 1) { f(it) + n }
object O : (Int) -> String { override fun invoke(p: Int) = "O$p" }
operator fun String.invoke(x: Int) = "inv$this$x"
fun go(b: suspend () -> Unit) = b.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
fun main() {
    val f: (Int) -> String = { "f$it" }
    println(top.run(1) + lz.run(2) + dflt() + Box(1, f).f.run(4) + Box(F(f)).f.run(5))
    println(over(F<String>(::show)) + over(F { it + "!" }) + over(N("abc"::length)))
    println(gen(F(f), 6) + gen(F(::show), 7) + gen(F<Any>(::show), 8) + gg(G(f), 9) + gg(G<Int, Any>(f), 10))
    println(kind(F(f)) + kind(F<Long>(::show)))
    println(pick(true, f, { "y$it" }).run(1) + pick(false, f, { "y$it" }).run(1) + w(0, f, null).run(2) + w(1, f, null).run(2) + w(1, f, { "z" }).run(2))
    println(tp(f).run(3) + tp(O).run(4) + F(O).run(5) + rec<Int>(2, f).run(1))
    val g: G<Int, CharSequence> = G(f); println(g.run(1)); val g2: G<Nothing, Any> = G(f); println(g2 != null)
    println(listOf(1, 2).map(F(f)::run)); println(listOf(F(f), F(O)).joinToString { it.run(0) }); println("${F(f).run(1)}${F(::f1).run(2)}")
    var h = F(f); h = F(O); println(h.run(1)); val arr = arrayOf(F(f), F<Int> { "l$it" }); arr[0] = F(::f1); println(arr.map { it.run(1) })
    val m = mapOf(1 to F(f)); println(m[1]!!.run(1)); println(F(f).let { it.run(3) }); println(with(F(f)) { run(4) })
    println(f.let(::F).run(1)); println(listOf(f).map(::F).map { it.run(2) }); val ctor: ((Int) -> String) -> F<Int> = ::F; println(ctor(f).run(3))
    go { val k: (Int) -> Int = { it + 1 }; println(S(k).run(1) + S<Int>(k).run(2)); val ks: suspend (Int) -> Int = { it + 5 }; println(S(ks).run(1)); println(listOf(S(k), S(ks)).map { it.run(0) }); val b = S(if (k(0) == 1) ks else ks).run(4); println(b) }
    println(F(fun(x: Int) = "an$x").run(1)); println(F(fun(x: Int): String { return "bn$x" }).run(1)); println(F((f)).run(1)); println(F(l@{ x: Int -> return@l "lab$x" }).run(1))
    val c: Comparator<String> = Comparator(compareBy<String> { it.length }::compare); println(listOf("aa", "b").sortedWith(c)); println(listOf("aa", "b").sortedWith(Comparator(String::compareTo)))
    println(F(function = f).run(2)); val any: Any = f; if (any is Function1<*, *>) { @Suppress("UNCHECKED_CAST") println(F(any as (Int) -> String).run(1)) }
    val ne: ((Int) -> String)? = f; if (ne != null) println(F(ne).run(1)); println(F(ne!!).run(2)); println(ne?.let { F(it) }?.run(3))
    val lam = F<F<Int>> { it.run(9) }; println(lam.run(F(f))); println(F { x: F<Int> -> x.run(8) }.run(F(O)))
    println(F(f) == F(f)); println(F(::f1) == F(::f1)); println(F(f).hashCode() == F(f).hashCode())
}

// CASE: anonymous functions for interfaces with a receiver or a context
fun interface PE { fun String.run(x: Int): Int }
fun interface PC { context(c: String) fun run(x: Int): Int }
fun interface PZ { fun run(): Int }
fun a(p: PE) = with(p) { "ab".run(3) }
fun b(p: PC) = context("abc") { p.run(3) }
fun main() {
    println(a(fun String.(x: Int) = length + x)); println(a(fun(s: String, x: Int) = s.length + x)); println(PE(fun String.(x: Int) = length * x).let(::a)); println(PE(fun(s: String, x: Int) = s.length * x).let(::a))
    println(b(context(c: String) fun(x: Int) = c.length + x)); println(b(fun(c: String, x: Int) = c.length * x))
    println(PZ(fun() = 1).run()); println(java.util.function.Function<String, Int>(fun(s: String) = s.length).apply("abcd")); println(Runnable(fun() { println("r") }).run())
    println(listOf("b", "a").sortedWith(Comparator(fun(a: String, b: String) = a.compareTo(b))))
}

// CASE: anonymous functions that choose between overloads by the receiver
fun ov2(f: Int.() -> Unit) = "int"
@JvmName("s") fun ov2(f: String.() -> Unit) = "string"
fun main() { println(ov2(fun(x: String) {})); println(ov2(fun(x: Int) {})) }

// CASE: members with a context of their class beside extensions and other functions
class M<T>(val v: String) {
    context(t: T) fun a(x: Int) = "member"
    context(t: T) fun c(x: String) = "member"
    context(t: T) fun let(x: Int) = "member"
    context(t: T) operator fun plus(x: Int) = "member"
    context(t: T) fun n(x: M<T>): M<T> = x
    context(t: T) fun n(x: Int): M<T> = this
    context(t: T) fun <R> f1(x: R.() -> R) = "member"
    context(t: T) fun <R> f2(x: (R) -> R) = "member"
    context(t: T) fun f3(x: (T) -> Int) = "member"
    context(t: T) fun f4(x: T) = "member"
}
fun M<*>.a(x: String) = "ext"
fun M<*>.c(x: () -> String) = "ext"
operator fun M<*>.plus(x: String) = "ext"
fun <T> M<T>.n(x: String): M<T> = this
class Foo { fun str(s: String) = 1 }
fun foo() = Foo()
fun f1(x: (Int) -> String) = "top"
fun f2(x: Int.() -> String) = "top"
fun f3(x: (String) -> Int) = "top"
fun f4(x: () -> Int) = "top"
fun <T> outer(m: M<T>, t: T) = context(t) { with(m) { f4 { 1 } } }
fun main() {
    val m = M<Int>("m")
    context(1) {
        println(m.a(1)); println(m.a("s")); println(m.c("x")); println(m.c { "x" }); println(m.let(1)); println(m.let { it.v }); println(m + 1); println(m + "s"); println(m.run { v })
        println(m.n(m.n(if (m == m) m.n(if (m == m) m.n(if (m == m) m.n(if (m == m) m.n(if (m == m) m.n(if (m == m) m.n(if (m == m) m.n(if (m == m) m.n(if (m == m) m.n(1) else m) else m) else m) else m) else m) else m) else m) else m) else m)) === m)
        with(m) { println(f1(fun(x: Int): String = "s")); println(f2(fun Int.(): String = "s")); println(f3(foo()::str)); println(f3 { x: String -> 1 }); println(f4 { 1 }) }
    }
    context("s") { println(m.a("s")); println(m.c { "x" }) }
    println(outer(m, 1))
}

// CASE: an extension whose context the call names beside a member with a context of its class
// OPTIONS: -Xexplicit-context-arguments
class M<T> { context(t: T) fun pick(x: Int) = "member$x$t"; context(t: T) fun run(s: String) = "run$s$t" }
context(x: String) fun M<*>.pick() = "extension$x"
context(x: String) fun M<*>.pick(y: Long) = "extension$x$y"
fun main() {
    val m = M<Int>()
    context(1) { println(m.pick(x = "s")); println(m.pick(y = 3L, x = "t")); println(m.run("s")); println(m.run(s = "n")); println(listOf(m.run(s = "q"))) }
}
