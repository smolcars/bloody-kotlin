// A suspend function type can be a reified type argument where typeOf isn't reached: a default value that isn't used.
// FILE: lib/lib.kt
package lib
import kotlin.reflect.*
inline fun <reified T> type(n: Int = 0, t: KType? = typeOf<T>()) = "$n $t"
inline fun <reified T> run1(b: () -> T): Any? = b()
inline fun <reified T, reified U> two(x: T) = "${typeOf<U>()} ${x is T}"
inline val <reified T> List<T>.isEmptyArray get() = emptyArray<T>().size
// FILE: Main.kt
import kotlin.reflect.*
import lib.*

inline fun <reified T> own(n: Int = 0, t: KType? = typeOf<T>()) = "$n $t"
inline fun <reified T> passes() = type<T>(t = null) + own<T>(3, null)

fun main() {
    println(type<suspend () -> Unit>(t = null) + type<suspend () -> Unit>(1, null) + type<List<Int>>(2))
    println(own<suspend () -> Unit>(t = null) + own<suspend () -> Unit>(1, null) + own<List<Int>>(2) + passes<suspend () -> Unit>())
    println(run1<suspend () -> Unit> { { } } != null)
    println(two<suspend () -> Unit, Int> { })
    println(listOf<suspend () -> Unit>().isEmptyArray)
}
