// CASE: suspend functions that return nullable value classes
// FILE: lib/Lib.kt
package lib
import kotlin.coroutines.*
val waiting = ArrayDeque<() -> Unit>()
suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }
@JvmInline value class S(val s: String) { suspend fun me(): S? = later(this); suspend fun no(): S? = null; suspend inline fun g(a: (S) -> S?): S? { later(1); return a(this) } }
@JvmInline value class N(val s: String?)
@JvmInline value class I(val i: Int)
@JvmInline value class W(val s: S)
@JvmInline value class T<A : Any>(val a: A)
@JvmInline value class U<A>(val a: A)
@JvmInline value class L(val l: List<Int>)
suspend fun s(): S? = S("s")
suspend fun sl(): S? = later(S("s"))
suspend fun sn(): S? = null
suspend fun sln(): S? = later(null)
suspend fun n(): N? = N("n")
suspend fun nl(): N? = later(N(null))
suspend fun nn(): N? = null
suspend fun i(): I? = I(1)
suspend fun il(): I? = later(I(2))
suspend fun w(): W? = W(S("w"))
suspend fun wl(): W? = later(W(S("w")))
suspend fun t(): T<String>? = T("t")
suspend fun tl(b: Boolean): T<String>? = if (b) later(T("t")) else null
suspend fun u(): U<String>? = U("u")
suspend fun l(): L? = later(L(listOf(1)))
suspend fun tail(): S? = sl()
suspend fun two(b: Boolean): S? { val x = sl(); println(x); val y = if (b) sn() else x; println(y); return y }
interface G { suspend fun g(): S? }
interface GT<X> { suspend fun g(): X }
class G1 : G { override suspend fun g(): S? = later(S("g1")) }
class G2 : G { override suspend fun g(): S = later(S("g2")) }
class G3 : GT<S?> { override suspend fun g(): S? = later(S("g3")) }
class G4 : GT<S?> { override suspend fun g(): S? = null }
class G5 : GT<S> { override suspend fun g(): S = later(S("g5")) }
open class B { open suspend fun g(): Any? = 1 }
class G6 : B() { override suspend fun g(): S? = later(S("g6")) }
class G7(g: G) : G by g
open class G8 : G { override suspend fun g(): S? = S("g8") }
class G9 : G8() { override suspend fun g(): S = later(S("g9")) }
suspend inline fun inl(a: suspend () -> S?): S? { val x = a(); println(x); return x }
suspend fun hi(a: suspend () -> S?): S? = a()
suspend fun S?.ext(): S? = later(this)
fun lam(): suspend () -> S? = { later(S("lam")) }
suspend fun gen(): S? = later<S?>(S("gen"))
suspend fun def(x: S? = S("d")): S? = later(x)

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
fun go(name: String, f: suspend () -> Any?) {
    f.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name: ${it.getOrElse { e -> e.toString() }}") })
    while (waiting.isNotEmpty()) waiting.removeFirst()()
}
class M1 : G { override suspend fun g(): S? = later(S("m1")) }
class M2 : GT<S?> { override suspend fun g(): S? = later(S("m2")) }
fun main() {
    go("s") { s() }
    go("s.s") { s()?.s }
    go("s!!") { s()!!.s }
    go("sl") { sl() }
    go("sl.s") { sl()?.s + sl()!!.s.length }
    go("sn") { sn() }
    go("sln") { sln()?.s ?: "none" }
    go("n") { "${n()} ${n()?.s} ${nl()} ${nl()?.s} ${nn()} ${nn() == null} ${nl() == null}" }
    go("i") { "${i()} ${il()?.i} ${il() == I(2)}" }
    go("w") { "${w()} ${wl()?.s} ${wl()!!.s.s}" }
    go("t") { "${t()} ${tl(true)?.a} ${tl(false)}" }
    go("u") { "${u()} ${u()?.a}" }
    go("l") { "${l()} ${l()?.l}" }
    go("tail") { tail() }
    go("two") { "${two(true)} ${two(false)}" }
    go("me") { "${S("me").me()} ${S("me").no()} ${S("me").me() == S("me")}" }
    go("g") { S("a").g { later(1); S(it.s + "b") } }
    go("g, null") { S("a").g { null } }
    go("G") { val l: List<G> = listOf(G1(), G2(), G7(G1()), M1()); var r = ""; for (x in l) r += x.g(); r }
    go("GT") { val l: List<GT<S?>> = listOf(G3(), G4(), M2()); var r = ""; for (x in l) r += "${x.g()} ${x.g()?.s} "; r }
    go("G1") { "${G1().g()} ${G1().g()?.s} ${G2().g()} ${G2().g().s} ${G8().g()?.s} ${G9().g()} ${G9().g().s}" }
    go("G1, class") { G2().g() }
    go("G1, reference") { "${hi(G1()::g)} ${hi(G2()::g)?.s} ${hi(G8()::g)}" }
    go("G3") { "${G3().g()} ${G4().g()} ${G5().g()} ${M2().g()?.s}" }
    go("B") { val b: B = G6(); "${b.g()} ${G6().g()?.s}" }
    go("inl") { inl { later(S("i")) } }
    go("inl, null") { inl { null } }
    go("hi") { "${hi { later(S("h")) }} ${hi { S("h") }?.s} ${hi { null }}" }
    go("hi, reference") { "${hi(::s)} ${hi(::sl)} ${hi(::sn)}" }
    go("ext") { "${S("e").ext()} ${(null as S?).ext()}" }
    go("lam") { "${lam()()} ${lam()()?.s}" }
    go("gen") { gen() }
    go("def") { "${def()} ${def(null)} ${def(S("x"))?.s}" }
    go("let") { s()?.let { later(it) } }
    go("elvis") { s() ?: S("other") }
    go("when") { when (val x = sl()) { null -> "null"; else -> x.s } }
    go("cast") { (sl() as Any?).toString() }
    go("list") { listOf(s(), sn(), sl()) }
    go("runCatching") { runCatching { sl() } }
}

// CASE: value classes on the left of an elvis operator, as objects
// FILE: lib/Lib.kt
package lib
@JvmInline value class S(val s: String)
@JvmInline value class I(val i: Int)
@JvmInline value class N(val s: String?)
fun s(b: Boolean): S? = if (b) S("s") else null
fun i(b: Boolean): I? = if (b) I(1) else null
interface Named { val name: String }
@JvmInline value class M(val s: String) : Named, Comparable<M> { override val name get() = s; override fun compareTo(other: M) = s.compareTo(other.s) }
fun m(b: Boolean): M? = if (b) M("m") else null
fun <T> id(x: T): T = x
fun n(b: Boolean): N? = if (b) N("n") else null
suspend fun ss(b: Boolean): S? = s(b)

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
fun go(name: String, f: suspend () -> Any?) { f.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name: ${it.getOrElse { e -> e.toString() }}") }) }
fun call(f: () -> Any?) = f()
fun <T> gen(f: () -> T) = f()
fun ret(b: Boolean): Any? = s(b) ?: S("o")
fun ret2(b: Boolean): Any? { return s(b) ?: S("o") }
fun ret3(b: Boolean): Any? { val x = s(b) ?: S("o"); return x }
fun ret4(b: Boolean): Any? = s(b) ?: "o"
fun ret5(b: Boolean): S = s(b) ?: S("o")
fun ret6(b: Boolean): Any? = if (b) s(b) else S("o")
fun named(b: Boolean): Named = m(b) ?: M("o")
fun named2(b: Boolean): Named = m(b) ?: object : Named { override val name = "obj" }
fun cmp(b: Boolean): Comparable<M>? = m(b) ?: null
fun <T : S> tp(x: T?, y: T): Any = x ?: y
fun idd(b: Boolean): Any? = id(s(b)) ?: S("o")
fun prop(b: Boolean): Any { val x: Any = s(b) ?: 5; return x }
fun unit(b: Boolean): Any = s(b) ?: println("unit")
fun nest(b: Boolean): Any? = s(false) ?: s(b) ?: i(b) ?: "end"
suspend fun sret(b: Boolean): Any? = ss(b) ?: S("o")
fun main() {
    println("ret ${ret(true)} ${ret(false)}")
    println("ret2 ${ret2(true)} ${ret2(false)}")
    println("ret3 ${ret3(true)} ${ret3(false)}")
    println("ret4 ${ret4(true)} ${ret4(false)}")
    println("ret5 ${ret5(true)} ${ret5(false)}")
    println("ret6 ${ret6(true)} ${ret6(false)}")
    println("call ${call { s(true) ?: S("o") }} ${call { s(false) ?: S("o") }}")
    println("call i ${call { i(true) ?: I(2) }} ${call { i(false) ?: I(2) }}")
    println("call n ${call { n(true) ?: N("o") }} ${call { n(false) ?: N("o") }}")
    println("gen ${gen { s(true) ?: S("o") }} ${gen { s(false) ?: S("o") }}")
    println("gen.s ${gen { s(true) ?: S("o") }.s} ${gen { s(false) ?: S("o") }.s}")
    println("arg ${listOf(s(true) ?: S("o"), s(false) ?: S("o"))}")
    println("eq ${(s(true) ?: S("o")) == S("s")}")
    println("run ${run { s(true) ?: S("o") }}")
    println("named ${named(true).name} ${named(false).name} ${named(true)} ${named2(true)} ${named2(false).name}")
    println("cmp ${cmp(true)} ${cmp(false)}")
    println("tp ${tp(S("x"), S("y"))} ${tp(null, S("y"))}")
    println("idd ${idd(true)} ${idd(false)}")
    println("prop ${prop(true)} ${prop(false)}")
    println("unit ${unit(true)} ${unit(false)}")
    println("nest ${nest(true)} ${nest(false)}")
    go("sus") { s(true) ?: S("o") }
    go("sus2") { ss(true) ?: S("o") }
    go("sus3") { ss(false) ?: S("o") }
    go("sret") { "${sret(true)} ${sret(false)}" }
    println("str ${s(true) ?: S("o")}")
    println("null ${call { s(false) ?: null }} ${call { s(true) ?: null }}")
    println("throw ${call { s(true) ?: throw Exception() }}")
    println("when ${call { when { s(true) != null -> s(true) ?: S("o"); else -> 1 } }}")
}

// CASE: suspend functions that return a type parameter bounded by a value class
// FILE: lib/Lib.kt
package lib
import kotlin.coroutines.*
val waiting = ArrayDeque<() -> Unit>()
suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }
@JvmInline value class V(val s: String)
suspend fun <T : V> opt(t: T): T? = t
suspend fun <T : V> plain(t: T): T = t
suspend fun <T : V> optLater(t: T): T? = later(t)
suspend fun <T : V> plainLater(t: T): T = later(t)
suspend fun <T : V?> same(t: T): T = t
suspend fun <T : V?> sameLater(t: T): T = later(t)
suspend fun <T : V> through(t: T): T? = opt(t)
open class Box<T : V>(val t: T) { suspend fun get(): T? = t; open suspend fun plain(): T = later(t) }
class Sub : Box<V>(V("sub")) { override suspend fun plain(): V = V("own") }
interface I<T : V> { suspend fun i(): T? }
class C : I<V> { override suspend fun i(): V? = later(V("c")) }

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
fun go(name: String, f: suspend () -> Any?) {
    f.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name: ${it.getOrElse { e -> e.toString() }}") })
    while (waiting.isNotEmpty()) waiting.removeFirst()()
}
suspend fun <T : V> own(t: T): T? = opt(t)
fun main() {
    go("opt") { opt(V("a")) }
    go("opt, s") { opt(V("a"))?.s }
    go("plain") { "${plain(V("a"))} ${plain(V("a")).s}" }
    go("later") { "${optLater(V("a"))} ${optLater(V("a"))?.s} ${plainLater(V("a"))} ${plainLater(V("a")).s}" }
    go("same") { "${same(V("a"))} ${same(V("a")).s} ${same<V?>(null)} ${same<V?>(V("b"))?.s}" }
    go("sameLater") { "${sameLater(V("a"))} ${sameLater<V?>(null)} ${sameLater<V?>(V("b"))?.s}" }
    go("through") { "${through(V("a"))} ${through(V("a"))?.s}" }
    go("own") { "${own(V("a"))} ${own(V("a"))?.s}" }
    go("Box") { "${Box(V("a")).get()} ${Box(V("a")).get()?.s} ${Box(V("a")).plain()} ${Box(V("a")).plain().s}" }
    go("Sub") { val b: Box<V> = Sub(); "${b.plain()} ${b.plain().s} ${Sub().plain()} ${Sub().plain().s} ${Sub().get()?.s}" }
    go("I") { val i: I<V> = C(); "${i.i()} ${i.i()?.s} ${C().i()} ${C().i()?.s}" }
}

// CASE: suspend functional interfaces that return a value class or a type parameter
// FILE: lib/Lib.kt
package lib
import kotlin.coroutines.*
val waiting = ArrayDeque<() -> Unit>()
suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }
@JvmInline value class V(val s: String)
@JvmInline value class N(val n: Int)
fun interface Bounded<T : V> { suspend fun run(t: T): T }
fun interface Any1<T> { suspend fun run(t: T): T }
fun interface OrNull<T> { suspend fun run(t: T): T? }
fun interface Sub : Any1<V>
fun interface Own : Any1<V> { override suspend fun run(t: V): V }
fun interface Plain { suspend fun run(t: V): V }
fun interface PlainOrNull { suspend fun run(t: V): V? }
suspend fun <T : V> via(t: T, f: Bounded<T>): T = f.run(t)
suspend fun same(v: V): V = v
suspend fun slow(v: V): V = later(v)

// FILE: Main.kt
import lib.*
import kotlin.coroutines.*

fun go(f: suspend () -> Any?) {
    f.startCoroutine(Continuation(EmptyCoroutineContext) { println("${it.getOrElse { e -> e.toString().take(60) }}") })
    while (waiting.isNotEmpty()) waiting.removeFirst()()
}
fun main() {
    val v = V("v")
    go { Bounded<V> { it }.run(v) }
    go { Bounded<V> { later(it) }.run(v).s }
    go { Bounded<V>(::same).run(v) }
    go { Bounded<V>(::slow).run(v).s }
    go { via(v) { it }.s }
    go { via(v) { later(it) } }
    go { Any1<V> { it }.run(v).s }
    go { Any1<V> { later(it) }.run(v) }
    go { Any1<V>(::slow).run(v).s }
    go { Any1<N> { later(it) }.run(N(1)).n }
    go { OrNull<V> { it }.run(v)?.s }
    go { OrNull<V> { later(null) }.run(v) }
    go { OrNull<V?> { later(it) }.run(v)?.s }
    go { Sub { it }.run(v).s }
    go { Sub { later(it) }.run(v) }
    go { Own { it }.run(v).s }
    go { Own { later(it) }.run(v) }
    go { Plain { it }.run(v).s }
    go { Plain { later(it) }.run(v) }
    go { PlainOrNull { null }.run(v) }
    go { PlainOrNull { later(it) }.run(v)?.s }
    go { (Own { later(it) } as Any1<V>).run(v).s }
}
