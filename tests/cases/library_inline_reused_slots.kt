// FILE: lib/Lib.kt
package lib
import kotlin.coroutines.*
var waiting: Continuation<Int>? = null
suspend fun next(): Int = suspendCoroutine { waiting = it }
fun start(block: suspend () -> Unit) { var n = 0; block.startCoroutine(Continuation(EmptyCoroutineContext) { println("done $it") }); while (n < 60) { val c = waiting ?: break; waiting = null; c.resume(++n) } }
// kotlinc gives the slot of an ended variable to a later one: the last name of a slot says nothing about its value.
suspend inline fun <T> closing(names: List<String>, block: () -> T): T { val all = names.map { it + "!" }; try { return block() } finally { val r = "r" + next(); println("${next()} $r $all") } }
suspend inline fun <T> counted(n: Int, block: () -> T): T { var s = 0; for (i in 0 until n) { val a = i; val b = a + 1; val c = b + 2; val d = c * 2; s += a + b + c + d }; try { return block() } finally { var sum = 0; for (k in 1..2) sum += next(); println("s $s $sum") } }
suspend inline fun <T> each(s: List<String>, block: () -> T): T { val m = s.map { it + "!" }; try { return block() } finally { for (q in s) println("${next()} $q $m") } }
suspend inline fun <T> primitives(s: List<String>, block: () -> T): T { val m = s.sumOf { it.length }; try { return block() } finally { val i = next(); val l = i * 3L; val f = i / 2f; val d = i / 4.0; val b = i > 0; println("$i $l $f $d $b ${next()} $m") ; println("$i $l $f $d $b ${next()}") } }
suspend inline fun <T : AutoCloseable, R> T.using(block: (T) -> R): R { val seen = toString().map { it }; var cause: Throwable? = null; try { return block(this) } catch (e: Throwable) { cause = e; throw e } finally { val c = cause; next(); if (c == null) close() else try { close() } catch (x: Throwable) { c.addSuppressed(x) }; println("${next()} ${c?.message} ${seen.size}") } }
suspend inline fun `$i$odd`(`$i$x`: Int, block: (Int) -> Unit): Int { val `$i$y` = `$i$x` * 2; block(`$i$y`); return `$i$x` + `$i$y` + next() }
suspend inline fun folded(xs: List<Int>, op: (Int, Int) -> Int): Int { val all = xs.map { it * 2 }; var acc = 0; for ((i, x) in xs.withIndex()) { val old = acc; acc = op(acc, x) + i; println("$old $acc ${all[i]}") }; return acc }
suspend inline fun swapped(xs: List<Int>, op: (Int) -> Unit) { xs.forEachIndexed { i, x -> val t = x.toLong(); op(i); println("$t ${next()}") }; var k = 3; while (k > 0) { val z = k--; op(z); println("z$z k$k") } }
// FILE: Main.kt
package app
import lib.*
class R(val n: String) : AutoCloseable { override fun close() { println("close $n"); if (n == "bad") throw IllegalStateException("close") }; override fun toString() = n }
suspend fun a(x: Int): Int { closing(listOf("p")) { if (x == 1) return 1 }; return 0 }
suspend fun b(x: Int): Int { counted(3) { if (x == 1) return 1 }; return 0 }
suspend fun c(x: Int): Int { each(listOf("p", "q")) { if (x == 1) return 1 }; return 0 }
suspend fun d(x: Int): Int { primitives(listOf("p", "q")) { if (x == 1) return 1 }; return 0 }
suspend fun e(x: Int): String { for (n in listOf("good", "bad")) try { val r = R(n).using { if (x == 1) return "early ${it.n}"; if (x == 2) throw IllegalArgumentException("mine"); it.n + next() }; println(r) } catch (e: Exception) { println("${e.message} ${e.suppressed.size}") }; return "end" }
suspend fun f() = `$i$odd`(4) { println(it + next()) }
suspend fun g() = folded(listOf(1, 2, 3)) { p, q -> p * q + next() }
suspend fun h() { swapped(listOf(5, 6)) { println("op $it ${next()}") } }
suspend fun i(xs: List<String>): String { val out = xs.map { x -> val y = xs.filter { it != x }; for (z in y) println(z + next()); y.size.toString() + next() }; return out.joinToString { it } + xs.associateWith { it.length + next() } + xs.groupBy { next() % 2 } + xs.sumOf { next() } + xs.mapIndexedNotNull { i, s -> if (i > 0) s + next() else null } + buildList { add(1) } }
fun main() { for (x in 0..2) { start { println(a(x)) }; start { println(b(x)) }; start { println(c(x)) }; start { println(d(x)) }; start { println(e(x)) } }; start { println(f()) }; start { println(g()) }; start { h() }; start { println(i(listOf("a", "b", "cc"))) } }
