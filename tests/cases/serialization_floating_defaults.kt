// PLUGIN: serialization
// A property is left out if it has its default value. NaN is equal to NaN there, and -0.0 isn't 0.0.
import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*

@JvmInline @Serializable value class Wrapped(val d: Double)
@Serializable enum class Level { LOW, HIGH }
@Serializable
class Numbers(
    val d: Double = 0.0, val f: Float = 0f, val dn: Double? = 0.0, val fn: Float? = 0f,
    val nan: Double = Double.NaN, val nanF: Float = Float.NaN, val nanN: Double? = Double.NaN, val none: Double? = null,
    val w: Wrapped = Wrapped(0.0), val nanW: Wrapped = Wrapped(Double.NaN), val i: Int = 1, val l: Level = Level.LOW, val ln: Level? = null,
)
@Serializable class Generic<T>(val t: T, val d: List<Double> = listOf(Double.NaN), val c: Double = 1.0)

// A default whose type comes from the property.
fun <T> read(x: Any?): T = x as T
inline fun <reified T> shown(x: Any?): T = (x as T).also { println("${T::class} $x") }
@Serializable class Read(val d: Double = read(1.5), val f: Float = shown(1f), val dn: Double? = shown(1.5), val fn: Float? = read(null))

// Names the properties that are written.
@OptIn(ExperimentalSerializationApi::class)
class Names : AbstractEncoder() {
    val names = mutableListOf<String>()
    override val serializersModule = kotlinx.serialization.modules.EmptySerializersModule()
    override fun encodeElement(descriptor: SerialDescriptor, index: Int): Boolean { names.add(descriptor.getElementName(index)); return true }
    override fun shouldEncodeElementDefault(descriptor: SerialDescriptor, index: Int) = false
    override fun encodeValue(value: Any) {}
    override fun encodeNull() {}
    override fun encodeEnum(enumDescriptor: SerialDescriptor, index: Int) {}
}
fun names(n: Numbers) = Names().also { it.encodeSerializableValue(Numbers.serializer(), n) }.names

fun main() {
    println(names(Numbers()))
    println(names(Numbers(-0.0, -0f, -0.0, -0f)))
    println(names(Numbers(1.0, 1f, null, 1f, 0.0, 0f, null, Double.NaN, Wrapped(-0.0), Wrapped(1.0), 2, Level.HIGH, Level.LOW)))
    println(Names().also { it.encodeSerializableValue(Generic.serializer(Int.serializer()), Generic(1, listOf(Double.NaN), 1.0)) }.names)
    println(Names().also { it.encodeSerializableValue(Read.serializer(), Read()) }.names)
    println(Names().also { it.encodeSerializableValue(Read.serializer(), Read(1.0, Float.NaN, null, 0f)) }.names)
}
fun Int.Companion.serializer() = kotlinx.serialization.serializer<Int>()
object java { val lang = 1 }
