// PLUGIN: serialization
package app
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.Json

@Serializable sealed class Base(@Transient val stream: String = "") {
    private val meta = Meta(stream)
    @Serializable private class Meta(val stream: String)
    fun origin(): String = meta.stream
}
@Serializable class Record(val label: String) : Base("events")

fun main() {
    val data = Record("first")
    val json = Json { encodeDefaults = true }
    val text = json.encodeToString(Record.serializer(), data)
    check(text == """{"meta":{"stream":"events"},"label":"first"}""")
    val decoded = json.decodeFromString(Record.serializer(), text)
    check(decoded.label == data.label && decoded.origin() == "events")
}
// CASE: used by the plugin
// CASE: used by a program
// REJECT: cannot access 'Base.Meta'
// FILE: Leak.kt
package app

fun leak(value: Record): Any = Base.Meta(value.label)
