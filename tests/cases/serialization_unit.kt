// PLUGIN: serialization
// `Unit?` has the serializer of `Unit`.
package app

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

@Serializable
data class Optional(val saved: Unit? = null, val given: Unit?, val plain: Unit = Unit)

@Serializable
data class InCollections(val list: List<Unit?>, val map: Map<String, Unit?>, val pair: Pair<Unit?, Unit>?)

@Serializable
data class Box<T>(val value: T, val other: T?)

@JvmInline @Serializable
value class Held(val value: Unit?)

inline fun <reified T> both(value: T) {
    val text = Json.Default.encodeToString(serializer<T>(), value)
    println("$value $text ${Json.Default.decodeFromString(serializer<T>(), text)}")
}

fun main() {
    both(Optional(given = null))
    both(Optional(Unit, Unit))
    both(InCollections(listOf(null, Unit), mapOf("a" to Unit, "b" to null), null))
    both(InCollections(listOf(), mapOf(), null to Unit))
    both<Unit?>(null)
    both<Unit?>(Unit)
    both<List<Unit?>>(listOf(null, Unit))
    both<Map<String, Unit?>>(mapOf("a" to Unit, "b" to null))
    both(Box<Unit?>(null, Unit))
    both(Held(null))
    both(Held(Unit))
    val box = Box.serializer(Unit.serializer())
    println(Json.Default.encodeToString(box, Box(Unit, null)) + Json.Default.decodeFromString(box, "{\"value\":{},\"other\":{}}"))
    for (d in listOf(Optional.serializer().descriptor, InCollections.serializer().descriptor)) {
        println((0 until d.elementsCount).map { d.getElementDescriptor(it).toString() + d.getElementDescriptor(it).isNullable })
    }
}
