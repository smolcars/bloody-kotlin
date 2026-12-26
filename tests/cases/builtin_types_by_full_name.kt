// kotlin.Int is Int's companion object as a value and before a dot, and
// kotlin.Unit is Unit, also beside classes of those names.
class Int(val z: kotlin.Int = 4)
class Unit { val z = 3 }
const val MAX = kotlin.Int.MAX_VALUE
annotation class Range(val from: kotlin.Int = kotlin.Int.MIN_VALUE, val to: Long = kotlin.Long.Companion.MAX_VALUE)
enum class Value(val of: Any) { UNIT(kotlin.Unit), TEXT(kotlin.String) }
fun unit(): kotlin.Unit { return kotlin.Unit }
fun own(u: Unit) = u.z
val block: () -> kotlin.Unit = { kotlin.Unit }
class Named(val Int: Long)
fun local(kotlin: Named) = kotlin.Int
fun main() {
    println("$MAX ${kotlin.Double.NaN} ${kotlin.String.format("%d", 3)} ${with(kotlin.Byte) { MIN_VALUE }}")
    println("${kotlin.Long == Long} ${kotlin.String.CASE_INSENSITIVE_ORDER.compare("a", "A")} ${Value.TEXT.of == String}")
    println("${unit()} ${block()} ${Value.UNIT.of} ${unit() == kotlin.Unit} ${listOf(kotlin.Unit)}")
    val u = kotlin.Unit
    println("$u ${when (u) { kotlin.Unit -> 1; else -> 2 }} ${own(Unit())} ${Int().z} ${local(Named(5))}")
    println(kotlin.runCatching { kotlin.Unit })
}
