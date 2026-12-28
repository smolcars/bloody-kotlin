// PLUGIN: serialization
package app
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
object Keys { const val TAG = "item_tag"; const val COUNT = "item_count" }
@Serializable class Record(@SerialName(Keys.TAG) val tag: String) {
    @SerialName(Keys.COUNT) var count: Int? = null
}
const val TAG = "top"
const val FALLBACK = "fallback"
@Serializable class Scoped(@SerialName(TAG) val tag: String) {
    companion object { const val TAG = "inner" }
    object Keys { const val COUNT = "number" }
    @SerialName(Keys.COUNT) var count: Int? = null
    @SerialName(FALLBACK) var rest: Int? = null
}
fun main() {
    val text = """{"item_tag":"test","item_count":7}"""
    val result = Json.decodeFromString<Record>(text)
    check(result.tag == "test" && result.count == 7)
    check(Json.encodeToString(result) == text)
    val scoped = """{"inner":"test","number":7,"fallback":1}"""
    val value = Json.decodeFromString<Scoped>(scoped)
    check(value.tag == "test" && value.count == 7 && value.rest == 1)
    check(Json.encodeToString(value) == scoped)
}
