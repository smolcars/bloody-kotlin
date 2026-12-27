// FILE: lib/Lib.kt
package lib

import kotlin.reflect.typeOf

// Everything that a library's inline functions can do with a reified type parameter.
inline fun <reified T : Throwable> catching(block: () -> Unit): String =
    try { block(); "fine" } catch (e: T) { "caught ${e.message}" } catch (e: Exception) { "other ${e.message}" } finally { println("finally") }
inline fun <reified T> forms(value: Any?): List<Any?> = listOf(
    value is T, value !is T, value as? T, runCatching { value as T }.isSuccess, T::class.java.simpleName,
    arrayOfNulls<T>(2).javaClass.simpleName, Array<List<T>?>(1) { null }.javaClass.simpleName, typeOf<Map<String, T?>>().toString().substringBefore(" ("),
)
inline fun <reified E : Enum<E>> names(): String = enumValues<E>().joinToString { it.name } + enumValueOf<E>("B").ordinal
inline fun <reified T> filter(crossinline test: (T) -> Boolean): (Any?) -> Boolean = { it is T && test(it) }
inline fun <reified T> maker(): () -> Any = { object { val name = T::class.java.simpleName; override fun toString() = name } }
inline fun <reified A, reified B> both(a: Any?, b: Any?): String = pair<B, A>(b, a) + forms<Pair<A, B>>(a to b).first()
inline fun <reified A, reified B> pair(a: Any?, b: Any?): String = "${a is A} ${b is B?} ${A::class.java.simpleName} "
inline fun <reified T> later(noinline block: () -> Any?): Lazy<T?> = lazy { block() as? T }
// FILE: Main.kt
package app

import lib.*

enum class Letter { A, B { override fun toString() = "b" } }
class Mine(message: String) : IllegalArgumentException(message)

fun escape(): String { catching<Mine> { return "escaped" }; return "stayed" }
inline fun <reified T : Throwable> again(message: String) = catching<T> { throw Mine(message) }

fun main() {
    println(catching<Mine> { throw Mine("m") }); println(catching<ArithmeticException> { throw Mine("n") }); println(catching<Mine> { })
    println(escape()); println(again<IllegalArgumentException>("x") + again<NullPointerException>("y"))
    println(forms<String>("s")); println(forms<Int?>(null)); println(forms<IntArray>(intArrayOf(1)).drop(3)); println(forms<List<*>>(listOf(1)))
    println(names<Letter>())
    println(listOf("a", "bb", 3, null).filter(filter<String> { it.length > 1 }))
    println(maker<Letter>()()); println(maker<Array<String>>()())
    println(both<Int, String?>(1, null)); println(later<String> { "late" }.value); println(later<Int> { "late" }.value)
}
