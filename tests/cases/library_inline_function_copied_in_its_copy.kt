// FILE: lib/Lib.kt
package lib

inline fun cross(crossinline block: (Int) -> Int): (Int) -> Int = { block(it) + 1 }
inline fun dflt(n: Int = 7, crossinline block: (Int) -> Int = { it * 3 }): (Int) -> Int = { block(it) + n }
inline fun dflt2(n: Int = 7, m: Int = n + 1, crossinline block: (Int) -> Int = { it * n }): (Int) -> Int = { block(it) + m }
inline fun <reified T> reif(crossinline block: (Int) -> Any): (Int) -> String = { val v = block(it); (v is T).toString() + v + T::class.simpleName }
inline fun <reified T : Any> robj(crossinline block: (Int) -> Any): () -> String = object : () -> String { val a = block(1) is T; override fun invoke() = "$a${block(2) as? T}" }
inline fun ping(crossinline block: (Int) -> Int): (Int) -> Int = { block(it) * 2 }
inline fun pong(crossinline block: (Int) -> Int): (Int) -> Int = { block(it) - 1 }
inline fun viaPing(crossinline block: (Int) -> Int): (Int) -> Int = ping { block(it) + 5 }
inline fun viaBoth(crossinline block: (Int) -> Int): (Int) -> Int = ping { a -> pong { b -> block(a + b) }(a) }
inline fun plain(block: (Int) -> Int): Int { val a = block(1); return a + block(2) }
inline fun mixed(block: (Int) -> Int, crossinline late: (Int) -> Int): (Int) -> Int { val a = block(1); return { late(it) + a } }
inline fun no(noinline f: (Int) -> Int, crossinline block: (Int) -> Int): (Int) -> Int = { f(it) + block(it) }
inline fun Int.ext(crossinline block: Int.(Int) -> Int): (Int) -> Int = { this.block(it) + this }
inline fun <T> gen(v: T, crossinline block: (T) -> T): () -> T = { block(v) }
inline fun loc(crossinline block: (Int) -> Int): Int { val q = 3; val f = { x: Int -> block(x) + q }; return f(q) }
class C(val k: Int) { inline fun mem(crossinline block: (Int) -> Int): (Int) -> Int = { block(it) + k }
  fun go() = mem { x -> mem { y -> x * y + k }(x) }(3)
  fun other(o: C) = mem { x -> o.mem { y -> x * y + k }(x) }(3) }
inline val ((Int) -> Int).twice: (Int) -> Int get() = { this(this(it)) }
inline fun susp(crossinline block: suspend (Int) -> Int): suspend (Int) -> Int = { block(it) + 1 }
fun interface Op { fun op(x: Int): Int }
inline fun sam(crossinline block: (Int) -> Int): Op = Op { block(it) + 1 }
inline fun full(n: Int, crossinline block: (Int) -> Int): Op = object : Op { val a = block(n); var b = 0; override fun op(x: Int): Int { b += x; return block(b) + a + n } }
inline fun pair(crossinline block: (Pair<Int, Int>) -> Int): (Int) -> Int = { block(it to it + 1) }
inline fun <reified T, R> both(v: Any, crossinline block: (T?) -> R): () -> R = { block(v as? T) }
inline fun late(crossinline block: () -> Int): Lazy<Int> = lazy { block() + 1 }
// FILE: Main.kt
package app

import kotlin.coroutines.*
import lib.*

// A library's inline function is called again in a lambda that it copies.
fun abs(x: Int) = if (x < 0) -x else x
fun (suspend (Int) -> Int).go(x: Int, d: (String) -> Unit) = startCoroutine(x, Continuation(EmptyCoroutineContext) { d(it.toString()) })

fun main() {
    println(cross { x -> cross { y -> x * y }(x + 1) }(3))
    println(cross { x -> val z = x + 1; cross { y -> cross { w -> w + x + y + z }(y) }(z) }(3))
    println(dflt { x -> dflt { y -> x * y }(x) }(3))
    println(dflt { x -> dflt()(x) + x }(3))
    println(dflt(2) { x -> dflt(x) { y -> x * y }(x) }(3))
    println(dflt { x -> dflt(n = x)(x) }(3))
    println(dflt2 { x -> dflt2 { y -> x * y }(x) }(3))
    println(dflt2 { x -> dflt2()(x) + dflt2(x)(x) }(3))
    println(dflt2 { x -> dflt2(m = x) { y -> x - y }(x) + dflt2(m = x)(x) }(3))
    println(reif<Int> { x -> reif<String> { y -> x + y }(x) }(3))
    println(reif<String> { x -> reif<Int> { y -> x + y }(x) + reif<Long> { x.toLong() }(1) }(3))
    println(robj<String> { x -> robj<Int> { y -> x * y }() }())
    println(robj<Int> { x -> robj<String> { y -> "$x$y" }().length }())
    println(ping { x -> pong { y -> ping { z -> x * 100 + y * 10 + z }(y) }(x) }(3))
    println(ping { x -> pong { y -> ping { z -> pong { w -> x * 1000 + y * 100 + z * 10 + w }(z) }(y) }(x) }(3))
    println(viaPing { x -> ping { y -> x * y }(x) }(3))
    println(ping { x -> viaPing { y -> x * y }(x) }(3))
    println(viaPing { x -> viaPing { y -> x * y }(x) }(3))
    println(viaBoth { x -> viaBoth { y -> x * y }(x) }(3))
    println(viaBoth { x -> pong { y -> viaPing { z -> x * y + z }(y) }(x) }(3))
    println(cross { x -> plain { y -> cross { z -> x + y * z }(y) } }(3))
    println(plain { x -> cross { y -> plain { z -> cross { x + y + z + it }(z) } }(x) })
    println(mixed({ it + 1 }) { x -> mixed({ it * x }) { y -> x * y }(x) }(3))
    println(mixed({ x -> mixed({ it + x }) { y -> x * y }(x) }, { it + 1 })(3))
    println(no({ it + 1 }) { x -> no({ it * x }) { y -> x - y }(x) }(3))
    println(no({ x -> no({ it + x }) { y -> x * y }(x) }) { it }(3))
    println(4.ext { x -> x.ext { y -> x * y + this }(this) }(3))
    println(4.ext { x -> val t = this; 5.ext { y -> x * y + this + t }(this) }(3))
    println(gen(3) { x -> gen(x + 1) { y -> x * y }() }())
    println(gen("a") { x -> x + gen(4) { y -> y + x.length }() + gen(x) { it + x }() }())
    println(gen(3L) { x -> gen(2.5) { y -> x * y }().toLong() }())
    println(loc { x -> loc { y -> x * y + loc { x - it } } })
    println(C(2).go())
    println(C(2).other(C(5)))
    println(run { var s = 1; val r = cross { x -> s += x; cross { y -> s += y; s * x }(x) }(3); "$r $s" })
    println(run { val f: (Int) -> Int = { it + 9 }; cross { x -> cross(f)(x) + cross(::abs)(-x) }(3) })
    println(run { val f: (Int) -> Int = { it + 9 }; dflt { x -> dflt(block = f)(x) }(3) })
    println(listOf(1, 2).map(cross { x -> listOf(x, x + 1).map(cross { y -> x * y }).sum() }))
    println(cross { x -> try { cross { y -> if (y > 2) throw IllegalStateException("$x$y") else x }(x) } catch (e: IllegalStateException) { e.message!!.length } }(3))
    println(cross { x -> when (x) { 3 -> cross { y -> x + y }(1); else -> cross { y -> x - y }(1) } }(3))
    println(cross(fun(x: Int): Int { return cross(fun(y: Int): Int { return x * y })(x) })(3))
    println({ x: Int -> x + 1 }.twice(3))
    println(cross { x -> object { val v = cross { y -> x * y }(x) }.v }(3))
    println(cross { x -> val o = { q: Int -> cross { y -> x * y + q }(x) }; o(4) }(3))
    println(run { var r = ""; val f = susp { x -> susp { y -> x * y }(x) + 1 }; f.go(3, { r = it }); r })
    println(full(2) { x -> full(x) { y -> x * y }.op(x) }.op(3))
    println(full(2) { x -> full(x) { y -> full(y) { x * y + it }.op(x) }.op(x) }.op(3))
    println(pair { (a, b) -> pair { (c, d) -> a * 1000 + b * 100 + c * 10 + d }(b) }(3))
    println(both<Int, String>(3) { x -> both<String, String>("s") { y -> "$x$y" }() + both<String, Any?>(x!!) { it }() }())
    println(late { val q = 5; late { q * 2 + late { q }.value }.value }.value)
    println(cross { x -> if (x > 2) return@cross cross { y -> if (y > 0) return@cross y * x; 1 }(1); 0 }(3))
    println(cross { x -> var n = 0; for (i in 1..x) n += cross { y -> y * i + n }(x); n }(3))
    println(cross { x -> val (a, b) = x to x + 1; cross { y -> a * b + y }(cross { y -> a - b + y }(x)) }(3))
}
