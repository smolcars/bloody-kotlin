// Our module's inline functions copy those of a library by kotlinc, and Main copies the result. In kotlinc's copies, values of two classes meet as an
// Object, so casts of the library have to stay, also behind one to a reified type parameter.
// HIDDEN: jetbrains
// FILE: hidden/hidden.kt
package hidden
import java.io.Reader
inline fun choose(flag: Boolean, a: Reader, b: Reader): Reader { val y: Reader = if (flag) a else b; return y }
inline fun <reified T : Reader> branch(flag: Boolean, x: Reader, other: Reader): Int { val y: Reader = if (flag) x as T else other; return y.read() }
inline fun <reified T : Reader> safe(x: Any, other: Reader): Int { val y: Reader = x as? T ?: other; return y.read() }
inline fun <reified T : Reader> argument(flag: Boolean, x: Reader, other: Reader): Int = choose(flag, x as T, other).read()
inline fun <reified T : Reader> switch(i: Int, x: Reader, other: Reader): Int { val y: Reader = when (i) { 1 -> x as T; 2 -> other; 3 -> other; 4 -> other; else -> other }; return y.read() }
inline fun <reified T : Reader> switchWithoutLocal(i: Int, x: Reader, other: Reader): Int = when (i) { 1 -> x as T; 2 -> other; 3 -> other; 4 -> other; else -> other }.read()
inline fun <reified T : Reader> variable(x: Reader, other: Reader, flag: Boolean): Int { var y: Reader = x as T; if (flag) y = other; return y.read() }
open class Base { fun name() = "base"; inline fun orOther(flag: Boolean, other: Base): String { val y: Base = if (flag) this else other; return y.name() } }
class Sub : Base()
inline fun first(flag: Boolean, a: Array<out Number>, b: Array<out Number>): Int { val y: Array<out Number> = if (flag) a else b; return y[0].toInt() }
inline fun supply(crossinline f: () -> Int): java.util.function.Supplier<Int> = object : java.util.function.Supplier<Int> { override fun get(): Int = f() }
// CASE: functions, and the classes in them
// FILE: lib/lib.kt
package lib
import hidden.*
import java.io.*
inline fun a(flag: Boolean, x: Reader, other: Reader) = branch<StringReader>(flag, x, other)
inline fun b(x: Any, other: Reader) = safe<StringReader>(x, other)
inline fun c(flag: Boolean, x: Reader, other: Reader) = argument<StringReader>(flag, x, other)
inline fun d(i: Int, x: Reader, other: Reader) = switch<StringReader>(i, x, other)
inline fun e(i: Int, x: Reader, other: Reader) = switchWithoutLocal<StringReader>(i, x, other)
inline fun f(x: Reader, other: Reader, flag: Boolean) = variable<StringReader>(x, other, flag)
inline fun array(flag: Boolean, a: Array<Int>, b: Array<Number>) = first(flag, a, b)
inline fun receiver(flag: Boolean) = Sub().orOther(flag, Base())
class K {
    inline fun <reified T> later(flag: Boolean, a: Array<Int>, b: Array<Number>): suspend () -> Int = { if (T::class == Int::class) 0 else first(flag, a, b) }
    inline fun supplied(flag: Boolean, a: Array<Int>, b: Array<Number>) = supply { first(flag, a, b) }
}
inline fun suspending(k: K, flag: Boolean, a: Array<Int>, b: Array<Number>) =
    object : java.util.function.Supplier<suspend () -> Int> { override fun get() = k.later<String>(flag, a, b) }
inline fun template(k: K, flag: Boolean, a: Array<Int>, b: Array<Number>) =
    object : java.util.function.Supplier<Int> { override fun get(): Int = k.supplied(flag, a, b).get() }
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
import java.io.*
fun main() {
    val (x, y) = StringReader("a".repeat(20)) to CharArrayReader(CharArray(20) { 'b' })
    println(listOf(a(true, x, y), a(false, x, y), b(x, y), b(y, y), b("", y), c(true, x, y), c(false, x, y)))
    println(listOf(d(1, x, y), d(3, x, y), d(9, x, y), e(1, x, y), e(3, x, y), f(x, y, true), f(x, y, false)))
    println(listOf(array(true, arrayOf(1), arrayOf(2.5)), array(false, arrayOf(1), arrayOf(2.5)), receiver(true), receiver(false)))
    suspending(K(), true, arrayOf(1), arrayOf(2.5)).get().startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
    println(template(K(), true, arrayOf(1), arrayOf(2.5)).get())
    println(runCatching { a(true, y, x) }.exceptionOrNull() is ClassCastException)
}
// CASE: an object in a private function
// LIBRARY: friend
// FILE: lib/lib.kt
package lib
import hidden.*
import java.util.function.Supplier
private inline fun privateObject(flag: Boolean, a: Array<Int>, b: Array<Number>): Supplier<Int> = object : Supplier<Int> { override fun get(): Int = first(flag, a, b) }
internal inline fun ofObject(flag: Boolean, a: Array<Int>, b: Array<Number>) = privateObject(flag, a, b)
// FILE: Main.kt
import lib.*
fun main() { println(ofObject(true, arrayOf(1), arrayOf(2.5)).get()) }
// CASE: a suspend lambda in a private function
// LIBRARY: friend
// FILE: lib/lib.kt
package lib
import hidden.*
private inline fun privateSuspend(flag: Boolean, a: Array<Int>, b: Array<Number>): suspend () -> Int = { first(flag, a, b) }
internal inline fun ofSuspend(flag: Boolean, a: Array<Int>, b: Array<Number>) = privateSuspend(flag, a, b)
private inline fun privateLambda(n: Int): () -> Int = { n + 1 }
internal inline fun ofLambda(n: Int) = privateLambda(n)
private inline fun privateConst(): () -> Int = { 42 }
internal inline fun ofConst() = privateConst()
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
fun main() {
    println("${ofLambda(1)()}:${ofConst()()}")
    ofSuspend(true, arrayOf(1), arrayOf(2.5)).startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
}
