// PLUGIN: serialization
// A serializer's descriptor makes the annotation again from its arguments, whatever constant they are.
import kotlinx.serialization.*

@OptIn(ExperimentalSerializationApi::class) @SerialInfo
annotation class Info(
    val s: String = "", val c: Char = 'c', val n: Int = 0, val l: Long = 0, val d: Double = 0.0, val f: Float = 0f,
    val b: Boolean = false, val u: UInt = 0u, val all: IntArray = [],
)
@OptIn(ExperimentalSerializationApi::class) @SerialInfo
annotation class Many(vararg val s: String)

fun label() = 1
const val `a b` = 3
object Names { const val `in` = "in" }

@Serializable
class Main(
    @Info(::label.name) val name: Int,
    @Info("abc"[1].toString() + "abc"[2], c = "xyz"[1]) val index: Int,
    @Info(d = 1e400, f = 1e40f) val infinite: Int,
    @Info(d = -1e400, f = -1e40f) val negative: Int,
    @Info(n = -(-1), l = -9223372036854775807L - 1, d = -1.5e-9, f = +2f) val signs: Int,
    @Info(n = 0x7f_ff, l = 0b1L, u = 4_000_000_000u) val digits: Int,
    @Info("\u0041\n\$", c = '\'') val escapes: Int,
    @Info(n = (1 + 2) * `a b`, b = !(1 > 2) && 3 % 2 == 1) val order: Int,
    @Info(Names.`in`, n = 1 shl 3 or 1, all = [1 + 1, `a b`]) val names: Int,
    @Many(*["a", "b"], "c") val spread: Int,
)

@OptIn(ExperimentalSerializationApi::class)
fun main() {
    val d = Main.serializer().descriptor
    for (i in 0 until d.elementsCount) println(d.getElementName(i) + d.getElementAnnotations(i).map {
        if (it is Many) it.s.toList() else (it as Info).run { "$s|$c|$n|$l|$d|$f|$b|$u|${all.toList()}" }
    })
}
