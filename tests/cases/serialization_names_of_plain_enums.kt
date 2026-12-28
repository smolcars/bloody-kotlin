// PLUGIN: serialization
// FILE: lib/EnumLibrary.kt
package lib
import kotlinx.serialization.SerialName

enum class LibNamedPlain { A, @SerialName("external") B, C }
// FILE: Main.kt
package app
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class Mode {
    @SerialName("auto") AUTO, OFF;
    companion object
}
@Serializable
data class Config(val mode: Mode)

@Serializable
data class Imported(val mode: lib.LibNamedPlain)

fun main() {
    val value = Config(Mode.AUTO)
    val text = """{"mode":"auto"}"""
    check(Json.encodeToString(Config.serializer(), value) == text)
    check(Json.decodeFromString(Config.serializer(), text) == value)
    check(Json.encodeToString(Config.serializer(), Config(Mode.OFF)) == """{"mode":"OFF"}""")
    val external = """{"mode":"external"}"""
    val imported = Imported(lib.LibNamedPlain.B)
    check(Json.encodeToString(Imported.serializer(), imported) == external)
    check(Json.decodeFromString(Imported.serializer(), external) == imported)
    check(Json.encodeToString(Imported.serializer(), Imported(lib.LibNamedPlain.C)) == """{"mode":"C"}""")
}
