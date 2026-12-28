// FILE: lib/Lib.kt
package lib

import kotlin.reflect.KType
import kotlin.reflect.typeOf

// The types of a library's inline functions, kept in locals and on the stack where paths meet.
class Entry(val name: String, val type: KType, val n: Long)
inline fun <reified T> entry(name: String, flag: Boolean, block: () -> Long): Entry {
    val type = typeOf<T>()
    val wide = 5L
    for (i in 0..2) { if (flag && i == 1) break }
    return Entry(if (flag) name else "no $name", type, if (flag) block() else wide)
}
inline fun <reified T> onStack(flag: Boolean, other: KType? = null): String =
    listOf(typeOf<T>(), if (flag) typeOf<List<T>>() else other, if (flag) 1L else 2L, other ?: typeOf<T?>()).toString()
inline fun <reified K, reified V> later(flag: Boolean, crossinline block: (KType) -> String): () -> String = {
    val key = typeOf<K>(); val value = typeOf<Map<K, V>>()
    try { if (flag) block(key) else block(value) } catch (e: IllegalStateException) { "$key ${e.message}" } finally { println(if (flag) key else value) }
}
inline fun <reified T> inObject(flag: Boolean): Any = object {
    val type = typeOf<T>()
    fun text(n: Int): String { val t = typeOf<Array<T>>(); var k = n; while (k > 0) k -= if (flag) 1 else 2; return "$t $k" }
    override fun toString() = "$type ${text(3)}"
}
// FILE: Main.kt
package app

import lib.*
import kotlin.reflect.typeOf

fun short(text: Any?) = text.toString().replace(" (Kotlin reflection is not available)", "")
inline fun <reified T> through(flag: Boolean) = short(onStack<Pair<T, T?>>(flag)) + short(later<T, List<T>>(flag) { short(it) }())
class Local<T> { inner class In }

fun main() {
    for (flag in listOf(true, false)) {
        val e = entry<Map<String, Int?>>("e", flag) { 9 }; println("${e.name} ${short(e.type)} ${e.n}")
        println(short(onStack<Int>(flag))); println(short(onStack<String?>(flag, typeOf<Long>())))
        println(short(later<Int, Local<String>.In>(flag) { short(it) }()))
        println(short(later<IntArray, Any>(flag) { if (flag) throw IllegalStateException("x"); short(it) }()))
        println(short(inObject<List<*>>(flag))); println(through<Char>(flag))
        println(entry<Any>("r", flag) { return println("returned") }.n)
    }
}
