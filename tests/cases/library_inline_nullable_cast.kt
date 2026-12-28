// FILE: lib/Lib.kt
package lib

// A cast to T? lets a null through, also in a class that has a cast to T.
inline fun <reified T> both(): (Any?) -> String = { if (it == "s") "${it as T}!" else "${it as T?}" }
inline fun <reified T> turned(): (Boolean, Any?) -> String = { nullable, it -> if (nullable) "${it as T?}?" else "${it as T}!" }
inline fun <reified S> chained() = both<S>()
inline fun <reified A, reified B> two(): (Any?) -> String = { "${it as A?} ${it as? A} ${it is A?} ${it as B?} " + runCatching { it as B }.exceptionOrNull()?.message }
inline fun <reified T> member(value: Any?) = object {
    val nullable = value as T?
    fun strict() = value as T
    fun again(other: Any?) = if (other == null) other as T? else other as T
}.run { "$nullable ${again(null)} " + try { "${strict()}" } catch (e: NullPointerException) { "${e.message}" } }
// FILE: Main.kt
package app

import lib.*

inline fun <reified S> through() = both<S>()
inline fun <reified S : Any> list() = turned<List<S>>()
fun attempt(block: () -> Any?): String = try { "${block()}" } catch (e: ClassCastException) { "cast" } catch (e: NullPointerException) { "null: ${e.message}" }

fun main() {
    for (v in listOf("s", 1, null)) {
        println(attempt { both<String>()(v) } + attempt { both<Int>()(v) } + attempt { both<String?>()(v) } + attempt { both<() -> Unit>()(v) })
        for (nullable in listOf(true, false)) println(attempt { turned<String>()(nullable, v) } + attempt { turned<IntArray>()(nullable, v) } + attempt { list<Int>()(nullable, v) }.take(5))
        println(attempt { through<String>()(v) } + attempt { through<Int?>()(v) } + attempt { chained<String>()(v) } + attempt { two<String, Int>()(v) } + attempt { two<Int, Int>()(v) })
        println(attempt { member<String>(v) } + attempt { member<Map<String, Int>>(v) } + attempt { member<(Int) -> Int>(v) })
    }
}
