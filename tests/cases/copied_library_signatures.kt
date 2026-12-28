// A copy of a library's class keeps the type parameters that the class declares itself, and a default lambda gets no copy.
import java.io.File
import l.*

class Item(val name: String, val size: Int)

private fun signatures(of: Any) = of.javaClass.run { typeParameters.toList().toString() + declaredMethods.filter { !it.isBridge }.map { it.genericParameterTypes.toList() } }
private fun classesHere() = File(Item::class.java.protectionDomain.codeSource.location.toURI()).walk().map { it.name }.filter { it.endsWith(".class") }.toList()

fun main() {
    println(signatures(compareBy<Item> { it.name }))
    println(signatures(compareByDescending<Item> { it.size }))
    println(signatures(compareBy<Item> { it.name }.thenBy { it.size }))
    println(signatures(accepting<Item> { it.size > 1 }) + signatures(nested<Item> { it.size > 1 }) + signatures(nested<Item> { it.size > 1 }.inner()))
    println(listOf(Item("b", 1), Item("a", 2)).sortedBy { it.name }.map { it.name })
    println(listOf(1, 2).changed() + listOf("a").changed { it + "!" } + listOf(3).changedAfter(4) + listOf(5).changedAfter(6, last = { it }) + listOf(1).masked(4))
    println(classesHere().filter { "default" in it })
    println("MainKt.class" in classesHere())
}
// FILE: lib/l.kt
package l

fun interface Test<T> { fun test(value: T): Boolean }
class Accepting<T>(val block: (T) -> Boolean) : Test<T> { override fun test(value: T) = block(value) }
abstract class Outer<T> { abstract fun inner(): Any; abstract fun test(value: T): Boolean }
inline fun <T> accepting(crossinline block: (T) -> Boolean): Test<T> = Test { block(it) }
inline fun <T> nested(crossinline block: (T) -> Boolean): Outer<T> = object : Outer<T>() {
    override fun inner(): Any = object : Test<T> { override fun test(value: T) = block(value) }
    override fun test(value: T) = block(value)
}
inline fun <T> List<T>.changed(change: (T) -> T = { it }): List<T> = map { change(it) }
inline fun <T> List<T>.changedAfter(first: T, change: (T) -> T = { if (it == null) first else it }, last: (T) -> T = { first }): List<T> = map { last(change(it)) }
inline fun <T> List<T>.masked(bits: Int, crossinline change: (T) -> T = { it }): List<Any?> = map { if ((bits and 4) != 0) object { override fun toString() = "masked" + change(it) }.toString() else it }
