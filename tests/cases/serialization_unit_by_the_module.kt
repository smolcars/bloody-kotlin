// PLUGIN: serialization
// The file says that the format's module gives the serializer of `Unit`, also for `Unit?`.
@file:UseContextualSerialization(kotlin.Unit::class)
package app
import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import kotlinx.serialization.json.*
import kotlinx.serialization.modules.*

object Mine : KSerializer<Unit> {
    override val descriptor = PrimitiveSerialDescriptor("Mine", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: Unit) = encoder.encodeString("mine")
    override fun deserialize(decoder: Decoder) { decoder.decodeString() }
}
@Serializable data class A(val u: Unit?, val v: Unit?, val l: List<Unit?>, val m: Map<String, Unit>, @Serializable(Mine::class) val w: Unit?)
@Serializable data class B(val u: Unit)
fun main() {
    val j = Json { serializersModule = SerializersModule { contextual(Unit::class, Mine) } }
    val a = j.encodeToString(A.serializer(), A(Unit, null, listOf(Unit, null), mapOf("a" to Unit), Unit))
    println(a); println(j.decodeFromString(A.serializer(), a))
    println(j.encodeToString(B.serializer(), B(Unit)))
}
