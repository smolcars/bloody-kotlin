// PLUGIN: serialization
package app

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

@Serializable
@SerialName("\$record")
class CollectionRecord(@SerialName("\$schema") val schema: String, val labels: Collection<String>? = null)

@Serializable
class CollectionBatch<T> {
    var items: Collection<T>? = null
}

fun main() {
    val record = CollectionRecord.serializer()
    val text = Json.Default.encodeToString(record, CollectionRecord("v1", setOf("a", "b")))
    require(text == "{\"\$schema\":\"v1\",\"labels\":[\"a\",\"b\"]}")
    require(Json.Default.decodeFromString(record, text).labels == listOf("a", "b"))
    require(Json.Default.decodeFromString(record, "{\"\$schema\":\"v2\"}").labels == null)
    val batch = CollectionBatch.serializer(Int.serializer())
    val decoded = Json.Default.decodeFromString(batch, "{\"items\":[1,2]}")
    require(decoded.items == listOf(1, 2))
    require(Json.Default.encodeToString(batch, decoded) == "{\"items\":[1,2]}")
    require(Json.Default.decodeFromString(batch, "{\"items\":null}").items == null)
}
