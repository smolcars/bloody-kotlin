// PLUGIN: serialization
// `Unit?` as the type that a serializer is asked for, or that a generic class has.
package app

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

@Serializable
data class Plain(val saved: Unit = Unit, val given: Unit, val list: List<Unit>, val pair: Pair<Unit, Int>?)

@Serializable
data class Box<T>(val value: T, val other: T?)

inline fun <reified T> both(value: T) {
    val text = Json.Default.encodeToString(serializer<T>(), value)
    println("$value $text ${Json.Default.decodeFromString(serializer<T>(), text)}")
}

fun main() {
    both(Plain(given = Unit, list = listOf(Unit, Unit), pair = Unit to 1))
    both<Unit?>(null)
    both<Unit?>(Unit)
    both<List<Unit?>>(listOf(null, Unit))
    both<Map<String, Unit?>>(mapOf("a" to Unit, "b" to null))
    both(Box<Unit?>(null, Unit))
    val box = Box.serializer(Unit.serializer())
    println(Json.Default.encodeToString(box, Box(Unit, null)) + Json.Default.decodeFromString(box, "{\"value\":{},\"other\":{}}"))
}
