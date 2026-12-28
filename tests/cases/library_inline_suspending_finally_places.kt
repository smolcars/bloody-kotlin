// FILE: lib/Lib.kt
package lib

import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*

// Suspending finally blocks with a try, long and double values, reified types and lambdas of their own.
var waiting: Continuation<Int>? = null
suspend fun next(): Int = suspendCoroutine { waiting = it }
var failing = false
suspend inline fun <T> direct(block: () -> T): T = try { block() } finally { val got = suspendCoroutine<Int> { waiting = it }; println("direct $got") }
suspend inline fun <T> raw(block: () -> T): T = try { block() } finally { val got = suspendCoroutineUninterceptedOrReturn<Int> { waiting = it; COROUTINE_SUSPENDED }; println("raw $got") }
suspend inline fun <T> wide(a: Long, d: Double, block: (Long, Double) -> T): T { val s = "s$a"; var c = 0; try { return block(a, d) } finally { c += next(); println("$s $a $d $c ${next() + a * d}") } }
suspend inline fun <T> outer(block: () -> T): T { val v = next(); return try { inner { block() } } finally { println("outer $v ${next()}") } }
suspend inline fun <T> inner(block: () -> T): T { val v = next(); return try { block() } finally { println("inner $v") } }
suspend inline fun <T> guarded(block: () -> T): T = try { block() } finally { try { next(); if (failing) throw IllegalStateException("f") } catch (e: IllegalStateException) { println("caught ${e.message} ${next()}") } finally { println("deep ${next()}") } }
suspend inline fun <T> escaping(block: () -> T): T = try { block() } finally { if (next() > 0) throw IllegalArgumentException("escaped ${next()}") }
suspend inline fun <T> withLast(crossinline last: suspend () -> Unit, block: () -> T): T = try { block() } finally { last(); println("l") }
suspend inline fun <reified T : Any> typed(block: () -> Any): T { try { return block() as T } finally { println("${T::class.simpleName} ${next()} ${T::class == String::class}") } }
suspend inline fun <T> nested(end: () -> Unit, block: () -> T): T = try { block() } finally { try { end() } finally { val got = next(); println("nested $got"); if (failing) throw IllegalStateException("n$got") } }
inline fun <T> nestedPlain(end: () -> Unit, block: () -> T): T = try { block() } finally { try { end() } finally { println("plain"); if (failing) throw IllegalStateException("p") } }
class Lock { var n = 0; suspend fun lock() { n += next() }; suspend fun unlock() { n -= next() } }
suspend inline fun <T> Lock.with(block: () -> T): T { lock(); try { return block() } finally { unlock(); println("n $n") } }
fun start(block: suspend () -> Unit) {
    var n = 0
    block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") })
    while (true) { val c = waiting ?: break; waiting = null; c.resume(++n) }
}
// FILE: Main.kt
package app
import lib.*
suspend fun a(x: Int): String { direct { if (x == 1) return "one"; if (x == 2) return "two" }; return "end" }
suspend fun b(x: Int): String { raw { if (x == 1) return "one"; if (x == 2) return "two" }; return "end" }
suspend fun c(x: Int): Any { val before = "b$x"; val r = wide(x.toLong(), 1.5) { l, d -> if (x == 1) return l; if (x == 2) return d; "$before$l" }; return r + before }
suspend fun d(x: Int): String { for (i in 0..3) { outer { if (i == x) return "o$i"; if (i == 1) continue; if (i == 2) break; println("i$i") } }; return "end" }
suspend fun e(x: Int): Long { val l = 5L; guarded { if (x == 1) return l; if (x == 2) return l * 2 }; return -l }
suspend fun f(x: Int): String { try { escaping { if (x == 1) return "one" } } catch (e: IllegalArgumentException) { return "f ${e.message} $x ${next()}" }; return "end" }
suspend fun g(x: Int): String { val t = "t$x"; withLast({ println("last $t ${next()}") }) { if (x == 1) return t; if (x == 2) return "$t$t" }; return "end" }
suspend fun h(x: Int): Any { val s = typed<String> { if (x == 1) return 1; "text" }; return s + typed<Int> { if (x == 2) return s; 7 } }
suspend fun k(lock: Lock, x: Int?): Int { lock.with { val v = x ?: return -1; if (v == 1) return lock.with { return v + 10 }; return v } }
suspend fun m(x: Int): String = "a" + x + listOf(1L, 2.0, direct { if (x == 1) return "m"; x }, wide(1, 2.0) { _, _ -> if (x == 2) return "mm"; 'c' }) + next()
suspend fun tail(x: Int) = direct { if (x == 1) return@direct 5; x }
suspend fun unit(x: Int) { direct { if (x == 1) return; println("u") } }
suspend fun ones(x: Int): Boolean { val q = raw { if (x > 1) return true; if (x == 1) return false; false }; return !q }
suspend fun twice(x: Int): String = try { nested({ println("end ${next()}"); if (x == 1) return "end" }) { if (x < 3) return "block"; "last" } } catch (e: IllegalStateException) { "twice ${e.message} ${next()}" }
fun twicePlain(x: Int): String = try { nestedPlain({ println("end"); if (x == 1) return "end" }) { if (x < 3) return "block"; "last" } } catch (e: IllegalStateException) { "twice ${e.message}" }
class C(val name: String) { var p = 0; suspend fun run(x: Int): C { direct { p++; if (x == 1) return this; if (x == 2) return C("n$p") }; return C(name + p) } }
fun main() {
    for (x in 0..3) {
        start { println(a(x)); println(b(x)); println(c(x)); println(d(x)) }
        for (fail in listOf(false, true)) { failing = fail; start { println(e(x)); println(twice(x)); println(twicePlain(x)) } }
        start { println(f(x)); println(g(x)); println(h(x)) }
        start { println(k(Lock(), x)); println(k(Lock(), null)); println(m(x)) }
        start { println(tail(x)); unit(x); println(ones(x)); println(C("c").run(x).name) }
        start { val s: suspend (Int) -> Any = l@{ y -> direct { if (y == 1) return@l "lam"; if (y == 2) return@l 2.5 }; wide(3, 0.5) { l, _ -> if (y == 3) return@l l }; 'z' }; println(s(x)) }
        start { println(listOf(1, 2, 3).map { i -> direct { if (i == x) return@map "skip"; "v$i" } }) }
    }
}
