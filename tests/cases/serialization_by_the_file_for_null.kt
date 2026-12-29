// CASE: a serializer of `X?` counts for `X?`, and one of `X` for both unless there is one of `X?`
// PLUGIN: serialization
@file:UseSerializers(ForNullable::class, BoxForNullable::class, BoxForValue::class, OtherForNullable::class)
package app
import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import kotlinx.serialization.json.*
import kotlin.Unit as U
class Box(val text: String) { override fun toString() = "Box($text)" }
class Other(val text: String) { override fun toString() = "Other($text)" }
abstract class Text<T>(val name: String, val of: (String) -> T) : KSerializer<T> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(name, PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: T) { encoder.encodeString("$name $value") }
    override fun deserialize(decoder: Decoder): T = of(decoder.decodeString())
}
object ForNullable : Text<U?>("null", { U })
object BoxForNullable : Text<Box?>("boxNull", { Box(it) })
object BoxForValue : Text<Box>("box", { Box(it) })
object OtherForNullable : Text<Other?>("other", { Other(it) })
@Serializable data class A(val u: U, val v: U?, val w: List<U>, val x: List<U?>)
@Serializable data class B(val u: Box, val v: Box?, val w: List<Box>, val x: List<Box?>, val y: Other?, val z: List<Other?>)
fun main() {
    val a = Json.encodeToString(A.serializer(), A(U, U, listOf(U), listOf(U)))
    println(a)
    println(Json.decodeFromString(A.serializer(), a))
    println(Json.encodeToString(A.serializer(), A(U, null, listOf(U), listOf())))
    val b = Json.encodeToString(B.serializer(), B(Box("a"), Box("b"), listOf(Box("c")), listOf(Box("d"), null), Other("e"), listOf(Other("f"), null)))
    println(b)
    println(Json.decodeFromString(B.serializer(), b))
}

// CASE: a serializer of `Unit`
// PLUGIN: serialization
@file:UseSerializers(ForUnit::class)
package app
import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import kotlinx.serialization.json.*
import kotlin.Unit as U
object ForUnit : KSerializer<U> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("ForUnit", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: U) { encoder.encodeString("$value") }
    override fun deserialize(decoder: Decoder): U { decoder.decodeString(); return U }
}
@Serializable data class A(val u: U, val v: U?, val w: List<U>, val x: List<U?>)
fun main() {
    val a = Json.encodeToString(A.serializer(), A(U, U, listOf(U), listOf(U, null)))
    println(a)
    println(Json.decodeFromString(A.serializer(), a))
    println(Json.encodeToString(A.serializer(), A(U, null, listOf(U), listOf())))
}
