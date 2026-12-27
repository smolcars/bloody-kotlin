// PLUGIN: serialization
// Several parts of the compiler read the same annotation, and a class in a lambda is checked more than
// once. Each has to find the arguments as they are written.
import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import kotlinx.serialization.json.*

const val PREFIX = "p"
@RequiresOptIn("ask " + "first", RequiresOptIn.Level.ERROR) @Retention(AnnotationRetention.BINARY) annotation class Ask
@Ask fun asked() = 1

@OptIn(ExperimentalSerializationApi::class) @SerialInfo
annotation class Info(val s: String, val n: Int = 1, val tags: Array<String> = [], val more: Array<Extra> = [])
@OptIn(ExperimentalSerializationApi::class) @SerialInfo
annotation class Extra(val k: kotlin.reflect.KClass<*>)

@Info("$PREFIX-${1 + 1}", PREFIX.length + 1, ["a", "b$PREFIX"], [Extra(String::class), Extra(k = Int::class)])
@OptIn(Ask::class, ExperimentalSerializationApi::class)
@SerialName(PREFIX)
@Serializable
data class Main(
    @SerialName("a.b") @Info("property") val a: Int = asked(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val b: String = "b",
    @EncodeDefault(mode = EncodeDefault.Mode.ALWAYS) val c: String = "c",
    @Serializable(with = Doubled::class) val d: Int = 2,
    @JsonNames("e" + "2", "$PREFIX-e") val e: Int = 0,
)

object Doubled : KSerializer<Int> {
    override val descriptor = PrimitiveSerialDescriptor("Doubled", PrimitiveKind.INT)
    override fun serialize(encoder: Encoder, value: Int) = encoder.encodeInt(value * 2)
    override fun deserialize(decoder: Decoder) = decoder.decodeInt() / 2
}

fun <T> twice(f: () -> T, n: Int = 0): T { f(); return f() }
fun <T> twice(f: (Int) -> T): T = f(1)

fun text(a: Annotation) = (a as Info).run { "$s $n ${tags.toList()} ${more.map { it.k.java.name }}" }
fun annotated(o: Any) = o.javaClass.getAnnotation(Seen::class.java)?.let { "${it.s} ${it.n.toList()} ${it.k.java.name}" }
annotation class Seen(val s: String, val n: IntArray, val k: kotlin.reflect.KClass<*>)

@OptIn(ExperimentalSerializationApi::class)
fun main() {
    val d = Main.serializer().descriptor
    println("${d.serialName} ${d.annotations.map(::text)} ${d.getElementName(0)} ${d.getElementAnnotations(0).map(::text)}")
    println(Json.encodeToString(Main(e = 5)))
    println(Json.decodeFromString<Main>("""{"p-e":7,"d":8}"""))
    println(twice {
        @Seen("$PREFIX${2}", [1, PREFIX.length], Main::class) class Local { @Suppress("UNUSED_" + "VARIABLE") @OptIn(Ask::class) fun f(): Int { val x = 1; return asked() } }
        "${annotated(Local())} ${Local().f()} " + twice { @Seen("o" + PREFIX, [], String::class) class Inner { @JvmName("g2") fun g() = 3 }; "${annotated(Inner())} ${Inner().g()}" }
    })
}
