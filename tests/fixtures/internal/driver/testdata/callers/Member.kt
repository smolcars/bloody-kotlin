import library.Parent
import library.Text
import library.label

class Child : Parent() {
    fun text(t: Text) = t
    fun run(t: Text) = label(text(t)) + label(7)
}
fun main() { check(Child().run(Text("x")) == "x7") }
