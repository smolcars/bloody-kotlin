// FILE: lib/Lib.kt
package lib

import java.lang.reflect.ParameterizedType
import kotlin.reflect.typeOf

// Lambdas and objects of a library's inline functions with reified type parameters, which each
// caller gets copies of.
abstract class Token<T> { val name: String get() = (javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[0].typeName }
inline fun <reified T> token(): Token<T> = object : Token<T>() {}
inline fun <reified K, reified V> tokens(): List<Token<*>> = listOf(object : Token<Map<K, List<V>>>() {}, object : Token<Array<V>>() {})
inline fun <reified T> casts(): List<(Any?) -> Any?> = listOf({ it as T }, { it as T? }, { it as? T }, { it is T }, { it is T? }, { (it as? T) ?: "none" })
inline fun <reified T> nested(value: Any?): () -> List<() -> String> = {
    val outer = value is T
    listOf({ "T $outer ${T::class.java.simpleName}" }, { listOf(value).map { v -> { "${v is T} ${typeOf<List<T>>().arguments.size}" }() }.toString() }, { "T" })
}
inline fun <reified E : Enum<E>> letters(crossinline show: (E) -> String): () -> String = { enumValues<E>().joinToString { show(it) } + enumValueOf<E>("B") + { enumValues<E>().size }() }
inline fun <reified X : Throwable> safely(crossinline block: () -> String): () -> String = { try { block() } catch (e: X) { "X ${e.message}" } finally { { print(X::class.java.simpleName + " ") }() } }
inline fun <reified T> arrays(n: Int): (T) -> Array<T> = { value -> Array(n) { value } }
inline fun <reified `A-TT`> odd(value: Any?): () -> String = { "${value is `A-TT`} A-TT ${`A-TT`::class.java.simpleName}" }
inline fun <reified T> steps(vararg values: Any?): Sequence<T> = sequence { for (v in values) { if (v is T) { yield(v); yieldAll(listOf(v).filter { it is T }) } } }
inline fun <reified T> plain(crossinline block: (Any?) -> String): (Any?) -> String = { v -> val f = { w: Any? -> block(w) }; if (v is T) f(v) else object { fun not() = "not " + block(T::class.java.simpleName) }.not() }
// FILE: Main.kt
package app

import lib.*

enum class Letter { A, B }
class `One)J`<T>
inline fun <reified S> again(value: Any?) = nested<S>(value)().map { it() } + token<S>().name + nested<List<S>>(listOf(value))().map { it() }
inline fun <reified S : Any> twice(value: Any?) = again<S?>(value) + again<Array<S>>(value)
fun attempt(f: (Any?) -> Any?, v: Any?): String = try { "${f(v)}" } catch (e: ClassCastException) { "cast" } catch (e: NullPointerException) { "null: ${e.message}" }

fun main() {
    println(token<String>().name); println(token<List<Int>>().name); println(token<IntArray>().name); println(token<`One)J`<Letter>>().name)
    println(tokens<Int, String>().map { it.name }); println(tokens<Letter, List<*>>().map { it.name })
    for (v in listOf("s", 1, null)) {
        println(casts<String>().map { attempt(it, v) }); println(casts<Int?>().map { attempt(it, v) })
        println(casts<() -> Unit>().map { attempt(it, v) }); println(casts<List<*>>().map { attempt(it, v) }); println(casts<Any>().map { attempt(it, v) })
        println(again<Int>(v)); println(twice<String>(v)); println(nested<MutableList<Int>?>(v)().map { it() })
        println(odd<Int>(v)()); println(plain<String> { "<$it>" }(v)); println(plain<Any?> { "<$it>" }(v))
    }
    println(letters<Letter> { it.name.lowercase() }()); println(safely<ArithmeticException> { "${1 / 0}" }()); println(safely<Exception> { "fine" }())
    println(arrays<String>(2)("a").javaClass); println(arrays<Int>(2)(1).javaClass); println(arrays<IntArray>(1)(intArrayOf()).javaClass)
    println(steps<Int>(1, "a", 2, null).toList()); println(steps<Any?>(1, "a", null).toList()); println(steps<(Int) -> Int>(1, { n: Int -> n }).count())
}
