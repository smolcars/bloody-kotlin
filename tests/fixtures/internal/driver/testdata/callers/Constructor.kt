import library.Icon
import library.Text

class Image(val label: String?) { fun painter() = Text("x") }
interface Items {
    class Icon(val image: Image, val action: () -> Unit) : Items {
        fun run(): String = run { Icon(image.painter(), image.label) }
        fun create(n: Image) = Icon(n) {}
    }
}
fun main() { check(Items.Icon(Image("a")) {}.create(Image("y")).run() == "xy") }
