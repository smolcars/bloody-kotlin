import l.*
import java.lang.reflect.ParameterizedType
fun t(f: () -> Any?) = println(try { f() } catch (e: Throwable) { e.javaClass.name })
inline fun <reified S> halfA() = two<S, Int>()
inline fun <reified S> halfB() = two<String, S>()
inline fun <reified S> halfC() = safe2<S, List<S>>()
inline fun <reified S> tok() = token<List<S>>()
inline fun <reified S> tokm() = token<Map<S, Array<S?>>>()
fun main() {
    t { halfA<String>()("x") }; t { halfA<Long>()(1) }; t { halfB<Int>()(2) }; t { halfB<String>()("q") }; t { halfC<Int>()(listOf(1)) }; t { halfC<Int>()(3) }
    t { token<String>().type() }; t { token<List<Int>>().type() }; t { tok<Int>().type() }; t { tokm<Long>().type() }
    t { isT<MutableList<Int>>(listOf(1)) }; t { isT<MutableList<Int>>(mutableListOf(1)) }; t { isT<(Int) -> Int>({ a: Int -> a }) }; t { isT<() -> Int>({ a: Int -> a }) }
    t { asT<MutableList<Int>>(java.util.Collections.emptyList<Int>()).size }; t { asT<() -> Int>({ a: Int -> a }) is Any }
    t { sf<() -> Int>({ a: Int -> a }) == null }; t { lm<() -> Int>()({ a: Int -> a }) }; t { lm<(Int) -> Int>()({ a: Int -> a }) }
    t { isT<MutableMap<*, *>>(object : kotlin.collections.AbstractMap<Int, Int>() { override val entries = emptySet<Map.Entry<Int, Int>>() }) }
    t { lm<MutableMap<*, *>>()(object : kotlin.collections.AbstractMap<Int, Int>() { override val entries = emptySet<Map.Entry<Int, Int>>() }) }
    t { asT<MutableMap<*, *>>(object : kotlin.collections.AbstractMap<Int, Int>() { override val entries = emptySet<Map.Entry<Int, Int>>() }) }
}
// FILE: lib/Lib.kt
package l
import java.lang.reflect.ParameterizedType
abstract class Token<T> { fun type() = (javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[0].toString() }
inline fun <reified T> token() = object : Token<T>() {}
inline fun <reified A, reified B> two(): (Any?) -> String = { x -> "" + (x as? A) + (x as? B) + (x is A) + (x is B) }
inline fun <reified A, reified B> safe2(): (Any?) -> String = { x -> "" + (x as? A) + (x as? B) + { y: Any? -> y as? B }(x) }
inline fun <reified T> isT(a: Any?) = a is T
inline fun <reified T> asT(a: Any?) = a as T
inline fun <reified T> sf(a: Any?) = a as? T
inline fun <reified T> lm(): (Any?) -> String = { a -> "" + (a is T) + ((a as? T) == null) }
