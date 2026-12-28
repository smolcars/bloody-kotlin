// FILE: lib/Factories.kt
package factory

object Styles {
    interface Value { val text: String }
    fun Value(label: String, weight: Float): Value = object : Value {
        override val text = label + weight
    }
}
@JvmInline value class Shade(val value: ULong)
fun Shade(code: Int) = Shade(code.toULong())
// FILE: Main.kt
import factory.Styles
import factory.Shade

class Swatch(val base: Int)
fun color(xs: List<Swatch>, code: Int): Shade = Shade(xs.firstOrNull { it.base == code }?.base ?: code)
fun main() {
    check(Styles.Value("a", 1f).text == "a1.0")
    check(color(emptyList(), 9).value == 9uL)
}
