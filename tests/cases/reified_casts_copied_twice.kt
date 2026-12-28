// A library's inline function casts to its reified type parameter. Our module's inline function copies that, and Main copies the result. In kotlinc's
// copies, values of two classes meet as an Object, so the class of the library's own cast has to stay.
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
// FILE: Main.kt
import lib.*
import java.io.*
fun main() {
    val (x, y) = StringReader("a".repeat(20)) to CharArrayReader(CharArray(20) { 'b' })
    println(listOf(a(true, x, y), a(false, x, y), b(x, y), b(y, y), b("", y), c(true, x, y), c(false, x, y)))
    println(listOf(d(1, x, y), d(3, x, y), d(9, x, y), e(1, x, y), e(3, x, y), f(x, y, true), f(x, y, false)))
    println(runCatching { a(true, y, x) }.exceptionOrNull() is ClassCastException)
}
