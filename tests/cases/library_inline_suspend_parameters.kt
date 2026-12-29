// CASE: values and lambdas among the arguments of other calls
// FILE: lib/Lib.kt
package lib

suspend inline fun <A, B> pair(a: suspend () -> A, crossinline b: suspend () -> B, f: (A) -> A): List<Any?> = listOf(f(a()), b())
suspend inline fun plain(a: () -> Int, b: () -> Int, f: (Int) -> Int): List<Int> = listOf(f(a()), b())
suspend inline fun cross(crossinline a: suspend () -> Int, crossinline b: suspend () -> Int, crossinline f: suspend (Int) -> Int): List<Int> = listOf(f(a()), b())
fun same(x: Int) = x
suspend fun hop(x: Int) = x
suspend inline fun top(a: () -> Int, b: () -> Int): List<Int> = listOf(same(a()), b())
suspend inline fun hops(a: () -> Int, b: () -> Int): List<Int> = listOf(hop(a()), b(), hop(b()))
interface Go { suspend fun go(): Any? }
inline fun obj(crossinline a: suspend () -> Int, crossinline b: suspend () -> Int): Go = object : Go { override suspend fun go(): Any? = listOf(same(a()), b()) }
inline fun lam(crossinline a: suspend () -> Int, crossinline b: suspend () -> Int): suspend () -> Any? = { listOf(same(a()), b()) }
class M(val v: Int) {
    suspend inline fun m(a: () -> Int, b: (Int) -> Int): String = "$v" + listOf(same(a()), b(v)) + v
    suspend inline fun <reified T> r(a: () -> T, b: () -> T): String = "${T::class}" + arrayOf(a(), b()).toList() + v
}
suspend inline fun dflt(n: Int = 3, a: suspend () -> Int, b: suspend () -> Int): List<Int> = listOf(same(a()), b(), n)
suspend inline fun unit(a: () -> Unit, b: () -> Unit): List<Any> = listOf(a(), b())
suspend inline fun long(a: () -> Long, b: () -> Double): String = java.lang.String.format("%s %s", a(), b())
// Calls of a parameter for which a caller passes a value: these suspend in the copy too.
suspend inline fun one(a: suspend () -> Int): Int = a()
suspend inline fun two(a: suspend () -> Int, b: suspend (Int) -> Int): Int { var s = 0; for (i in 0..1) { s += a(); s += b(s) }; return s }
suspend inline fun both(crossinline a: suspend (Int) -> Int): Int { val f: suspend () -> Int = { a(1) + 1 }; return a(5) + f() }
suspend inline fun kept(noinline a: suspend () -> Int, b: () -> Int): List<Int> = listOf(a(), b(), a())
suspend inline fun (suspend () -> Int).twice(): Int = this() + this()
suspend inline fun guarded(a: suspend () -> Int): Int = try { a() + 1 } catch (e: IllegalStateException) { -1 } finally { println("finally " + a()) }
class C(val n: Int) { suspend inline fun m(a: suspend C.(Int) -> Int): Int = n + a(this, n) }
suspend inline fun outer(crossinline a: suspend () -> Int): Int = one(a) + two(a) { it + a() }
class P(val a: Any?, val b: Any?)
suspend inline fun made(a: suspend () -> Int): P = P(P(1, a()), a())

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

val waiting = ArrayDeque<() -> Unit>()

suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }

fun go(name: String, f: suspend () -> Any?) {
    f.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name: ${it.getOrElse { e -> e.toString() }}") })
    while (waiting.isNotEmpty()) waiting.removeFirst()()
}
suspend fun named(): Any? = plain({ later(1) }, { later(2) }) { it + later(3) }
suspend fun used(): Any? { val k = 5L; val x = plain({ later(1) }, { later(2) }) { it + later(3) }; return "$x$k" }

fun main() {
    go("pair") { pair({ later(1) }, { later("b") }) { it + 1 } }
    go("pair, f") { pair({ later(1) }, { later("b") }) { it + later(1) } }
    go("plain") { plain({ later(1) }, { later(2) }) { it + 1 } }
    go("plain, f") { plain({ 1 }, { 2 }) { it + later(1) } }
    go("named") { named() }
    go("used") { used() }
    go("cross") { cross({ later(1) }, { later(2) }) { it + later(1) } }
    go("top") { top({ later(1) }, { later(2) }) }
    go("hops") { hops({ later(1) }, { later(2) }) }
    go("obj") { obj({ later(1) }, { later(2) }).go() }
    go("lam") { lam({ later(1) }, { later(2) })() }
    go("m") { M(4).m({ later(1) }) { later(it) } }
    go("r") { M(4).r({ later(1) }) { later(2) } }
    go("dflt") { dflt(a = { later(1) }, b = { later(4) }) }
    go("unit") { unit({ later(1) }) { later(2) } }
    go("long") { long({ later(1L) }) { later(2.0) } }
    go("args") { listOf(top({ later(1) }, { later(2) }), later(3), plain({ later(4) }, { 5 }) { later(it) }) }
    go("direct") { plain({ later(1) }, { later(2) }, ::same) }
    val f: (Int) -> Int = { it + 1 }
    go("value") { plain({ later(1) }, { later(2) }, f) }
    val g: suspend () -> Int = { later(9) }
    go("suspend value") { pair(g, g) { it } }
    go("suspend values") { dflt(1, g, g) }
    go("reference") { pair(::two, ::two) { it } }
    val h: suspend (Int) -> Int = { later(it) + 1 }
    val p: () -> Int = { 8 }
    go("one") { one(g) }
    go("one, more") { one(g) + one(g) }
    go("two") { two(g, h) }
    go("two, mixed") { two(g) { later(it) } }
    go("two, plain") { two(p, h) }
    go("both") { both(h) }
    go("kept") { kept(g) { later(1) } }
    go("twice") { g.twice() }
    go("guarded") { guarded(g) }
    go("guarded, throws") { var n = 0; guarded(suspend { if (n++ == 0) { later(1); error("x") } else later(n) }) }
    go("member") { C(3).m { later(it) + n } }
    val m: suspend C.(Int) -> Int = { later(it) + n }
    go("member, value") { C(3).m(m) }
    go("outer") { outer(g) }
    go("outer, lambda") { outer { later(1) } }
    go("made") { made(g).let { "${(it.a as P).b} ${it.b}" } }
    go("returned") { returned(g) }
    go("passed on") { passed(g) + passed { later(2) } }
    go("locals") { var a = 1; val b = 2L; val c = "c"; a += one(g); a += one(g); "$a$b$c" }
}
suspend fun two() = later(2)
suspend fun returned(g: suspend () -> Int): Int = one(g)
suspend inline fun passed(crossinline g: suspend () -> Int): Int = one(g) + one { g() }

// CASE: results and exceptions of parameters that suspend
// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*

val waiting = ArrayDeque<() -> Unit>()
suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }
suspend fun <T> fails(s: String): T = suspendCoroutine { c -> waiting.addLast { c.resumeWithException(IllegalStateException(s)) } }
suspend inline fun before(a: suspend () -> Unit): String { a(); return later("after") }
suspend inline fun g4(a: suspend () -> Boolean): String { if (a()) return later("yes"); return later("no") }
suspend inline fun g5(l: List<Int>, a: suspend (Int) -> Unit): Any? { for (i in l) a(i); return later("end") }
suspend inline fun caught(a: suspend () -> Any?): Any? { try { return a() } catch (e: Exception) { return "caught" } }
suspend inline fun caught2(s: String): String { try { return fails<String>(s) } catch (e: Exception) { return "caught" } }
suspend inline fun last(a: suspend () -> Any?): Any? { println("first"); return a() }
class R(val n: Int) { suspend inline fun m(a: suspend (Int) -> Any?): Any? { if (n > 1) a(n); return later(n) } }

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

fun go(name: String, f: suspend () -> Any?) {
    f.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name: ${it.getOrElse { e -> e.toString() }}") })
    while (waiting.isNotEmpty()) waiting.removeFirst()()
}

suspend fun t1(g: suspend () -> Unit): String = before(g)
suspend fun t4(g: suspend () -> Boolean): String = g4(g)
suspend fun t5(g: suspend (Int) -> Unit): Any? = g5(listOf(1, 2, 3), g)
suspend fun t6(g: suspend () -> Any?): Any? = caught(g)
suspend fun t7(): String = caught2("x")
suspend fun t8(g: suspend () -> Any?): Any? = last(g)
suspend fun t9(g: suspend (Int) -> Any?): Any? = R(2).m(g)
suspend fun t10(): Any? = caught { later(1); throw Exception("one") }
suspend fun t11(): String = before { println(later("lambda")) }

fun main() {
    go("t1") { t1 { later(1); println("a") } }
    go("t4") { t4 { later(true) } + t4 { later(false) } }
    go("t5") { t5 { println("item ${later(it)}") } }
    go("t6") { t6 { later(1); throw Exception("one") } }
    go("t7") { t7() }
    go("t8") { t8 { later(8) } }
    go("t9") { t9 { println("m ${later(it)}") } }
    go("t10") { t10() }
    go("t11") { t11() }
}

// CASE: lambdas that suspend, inlined in the library's own inline functions
// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*
import kotlin.coroutines.jvm.internal.CoroutineStackFrame

val waiting = ArrayDeque<() -> Unit>()
suspend fun <T> later(v: T): T = suspendCoroutine { c -> waiting.addLast { c.resume(v) } }
suspend inline fun ret(a: suspend () -> Any?): Any? = a()
suspend inline fun one(a: suspend () -> Any?): Any? { val t = a(); return later(t) }
// The value at the end of the outer call isn't an Object.
suspend inline fun text(a: suspend () -> Any?): Any? { val r = ret { "p" + a() }; return r }
suspend inline fun cast(a: suspend () -> Any?): Any? { val r = ret { a() as String }; return "$r${a()}" }
suspend inline fun number(a: suspend () -> Int): Any? { val r = ret { a() + 1 }; return "$r" }
suspend inline fun nothing(a: suspend () -> Any?): Any? { val r = ret { a(); null }; return "$r" }
suspend inline fun jump(a: suspend () -> Any?): Any? = "j" + ret { if (a() == null) return "n"; 1 }
// The local for the continuation lives on behind a frame.
suspend inline fun nested(b: Boolean, a: suspend () -> Any?): Any? = one { one { if (b) a(); 1 } }
suspend inline fun two(a: suspend () -> Any?): Any? = ret { val x = a(); one { "$x${a()}" } }
suspend inline fun waits(a: suspend () -> Any?): Any? = ret { suspendCoroutine<Any?> { c -> waiting.addLast { c.resume("c") } } }.toString() + a()
suspend inline fun tried(a: suspend () -> Any?): Any? = one { try { "${a()}" } catch (e: Exception) { "caught ${a()}" } finally { println("f" + a()) } }
// COROUTINE_SUSPENDED is an entry of an enum, so it passes these casts.
class Slot<T : Comparable<T>> {
    var waiter: Continuation<T>? = null
    fun poll(c: Continuation<T>): T { waiter = c; waiting.addLast { c.resume("late" as T) }; return COROUTINE_SUSPENDED as T }
}
suspend inline fun <T : Comparable<T>> Slot<T>.take(): T = suspendCoroutineUninterceptedOrReturn { c -> poll(c) }
suspend inline fun enum(s: Slot<String>): Any? = suspendCoroutineUninterceptedOrReturn<Any?> { c -> s.poll(c as Continuation<String>) as Enum<*> }
suspend inline fun now(a: suspend () -> Any?): Any? { val r: Any? = ret { suspendCoroutineUninterceptedOrReturn<Any?> { "now" } }; return "$r${a()}" }
suspend fun line(): Int? = suspendCoroutineUninterceptedOrReturn { c -> (c as CoroutineStackFrame).getStackTraceElement()?.lineNumber }

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

fun go(name: String, f: suspend () -> Any?) {
    f.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name: ${it.getOrElse { e -> e.toString() }}") })
    while (waiting.isNotEmpty()) waiting.removeFirst()()
}

fun main() {
    val p: suspend () -> Any? = { later("P") }
    go("text") { "${text(p)} ${text { later("L") }}" }
    go("cast") { "${cast(p)} ${cast { later("L") }}" }
    go("cast, null") { cast { later(null) } }
    go("number") { "${number { later(1) }}" }
    go("nothing") { "${nothing(p)} ${nothing { later("L") }}" }
    go("jump") { "${jump(p)} ${jump { later(null) }}" }
    go("nested") { "${nested(true, p)} ${nested(false) { later(1) }}" }
    go("two") { "${two(p)} ${two { later("L") }}" }
    go("waits") { "${waits(p)} ${waits { later("L") }}" }
    val s = Slot<String>()
    go("take") { val r = s.take(); "got $r" }
    go("take, Any") { val r: Any? = s.take(); "got $r" }
    go("enum") { "got ${enum(s)}" }
    go("now") { "${now(p)} ${now { later("L") }}" }
    // Stack traces have the lines of the points.
    go("lines") {
        text { println(line()); 1 }
        println(line())
        nested(true) { println(line()) }
        line()
    }
    go("tried") { "${tried(p)} ${tried { later("L") }}" }
}
