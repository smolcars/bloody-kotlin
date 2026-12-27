// PLUGIN: serialization
// Parentheses around an annotation's argument change nothing.
import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import kotlinx.serialization.json.*
import kotlin.annotation.AnnotationTarget.*

@RequiresOptIn(level = (RequiresOptIn.Level.ERROR)) annotation class Ask
@Ask fun asked() = 1
@Target(*arrayOf<AnnotationTarget>(CLASS)) annotation class OnClass

@OptIn(ExperimentalSerializationApi::class) @SerialInfo
annotation class Info(val s: String, val more: Extra)
@OptIn(ExperimentalSerializationApi::class) @SerialInfo
annotation class Extra(val n: Int)

object Doubled : KSerializer<Int> {
    override val descriptor = PrimitiveSerialDescriptor("Doubled", PrimitiveKind.INT)
    override fun serialize(encoder: Encoder, value: Int) = encoder.encodeInt(value * 2)
    override fun deserialize(decoder: Decoder) = decoder.decodeInt() / 2
}

@OptIn((Ask::class), (ExperimentalSerializationApi::class))
@OnClass @Info(("a"), (Extra((1 + 1) * 2))) @SerialName(("C")) @Serializable
data class C(
    @SerialName(("x")) val a: Int = asked(),
    @EncodeDefault((EncodeDefault.Mode.ALWAYS)) val b: String = "b",
    @Serializable(with = (Doubled::class)) val c: Int = 2,
)

@JvmName(("renamed")) fun name() = Throwable().stackTrace[0].methodName

@OptIn(ExperimentalSerializationApi::class)
fun main() {
    val d = C.serializer().descriptor
    println("${d.serialName} ${d.annotations.map { (it as Info).s + it.more.n }}")
    println(Json.encodeToString(C(c = 4)))
    println(name())
}
