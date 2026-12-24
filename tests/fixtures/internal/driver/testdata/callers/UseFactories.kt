import factory.Styles
import factory.Shade

class Swatch(val base: Int)
fun color(xs: List<Swatch>, code: Int): Shade = Shade(xs.firstOrNull { it.base == code }?.base ?: code)
fun main() {
    check(Styles.Value("a", 1f).text == "a1.0")
    check(color(emptyList(), 9).value == 9uL)
}
