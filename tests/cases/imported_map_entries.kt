// Map.Entry and MutableMap.MutableEntry are one class on the JVM, but two
// in Kotlin, also where an import names them.
import kotlin.collections.Map.Entry
import kotlin.collections.MutableMap.MutableEntry
import kotlin.collections.MutableMap.MutableEntry as Changing

// Needs no setValue.
class Fixed(override val key: Int, override val value: String) : Entry<Int, String>

class Own<K, V>(override val key: K, override var value: V) : MutableEntry<K, V> {
    override fun setValue(newValue: V): V = value.also { value = newValue }
}

fun MutableEntry<String, Int>.increase() = setValue(value + 1)
fun <T : Entry<*, *>> key(e: T) = e.key

fun main() {
    val map = mutableMapOf("a" to 1, "b" to 2)
    map.entries.forEach { it.increase() }
    val first: Entry<String, Int> = mapOf("c" to 3).entries.first()
    val (k, v) = first
    println("$map $k $v ${Fixed(4, "d").value}")
    val own = Own("e", 5)
    println("${own.increase()} ${own.value} ${key(own)} ${key(Fixed(6, "f"))}")
    val any: Any = own
    println("${any is Entry<*, *>} ${any is MutableEntry<*, *>} ${any is Changing<*, *>} ${(Fixed(7, "g") as Any) is MutableEntry<*, *>}")
    println(map.entries.map(Entry<String, Int>::value))
    println(Stars().f(first, own))
}
// FILE: Stars.kt
import kotlin.collections.Map.*
import kotlin.collections.MutableMap.*

class Stars {
    fun f(e: Entry<String, Int>, m: MutableEntry<String, Int>) = e.value + m.setValue(10)
}
// FILE: Java.kt
import java.util.Map.Entry

fun java(e: Entry<String, Int>) = e.key + e.value
