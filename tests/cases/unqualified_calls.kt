// FILE: lib/Library.kt
package library

class Text(val value: String)
open class Parent { fun label(id: Int): String = id.toString() }
fun label(text: Text, vararg args: Any) = text.value
fun Icon(text: Text, name: String?) = text.value + name
fun interface Wrap { fun render(body: () -> Unit) }
fun Wrap(outer: Wrap, body: () -> Unit) { outer.render(body) }
// FILE: Main.kt
// CASE: member
import library.Parent
import library.Text
import library.label

class Child : Parent() {
    fun text(t: Text) = t
    fun run(t: Text) = label(text(t)) + label(7)
}
fun main() { check(Child().run(Text("x")) == "x7") }
// CASE: constructor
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
// CASE: factory
import library.Wrap

fun box(): Wrap = Wrap { child -> child() }
fun main() {
    var value = 0
    Wrap(box()) { value++ }
    check(value == 1)
}
// CASE: implicit
private fun CharSequence.initial(): Char = get(0)
fun main() { check("works".initial() == 'w') }
// CASE: smart
sealed interface Entry {
    class Custom(val content: (Boolean) -> String) : Entry
    object Empty : Entry
    fun show(enabled: Boolean) = when (this) {
        is Custom -> content(enabled)
        Empty -> ""
    }
    fun other() = when (this) {
        is Custom -> content(3) + content(number()) + content()
        Empty -> ""
    }
}
fun content(n: Int) = n.toString()
fun content() = "!"
fun number() = 4
fun main() {
    check(Entry.Custom { it.toString() }.show(true) == "true")
    check(Entry.Custom { error("unexpected invoke") }.other() == "34!")
}
// CASE: receiver
class Insets(val value: Int)
class Adapter(val insets: Insets) {
    fun current(): Int = insets.value
}
object Device
fun Device.Insets(adapter: Adapter): String = Insets(adapter.current()).value.toString()
fun main() { check(Device.Insets(Adapter(Insets(3))) == "3") }
