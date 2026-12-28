// FILE: lib/Open.kt
package nav
fun open(list: List<String>, item: String): String = list.first() + item
fun openOther(item: String, list: List<String>, saved: Boolean = false): String = if (saved) item else list.first()
// FILE: Main.kt
// CASE: block in a template
fun render(xs: List<String>) = """${xs.joinToString("") { x ->
    val last = x.substringAfterLast('/')
    val text = last.trim()
    if (text.isEmpty()) "-" else text
}}"""
fun main() { check(render(listOf("a/b", "/")) == "b-") }
// CASE: function value of a field
fun field(name: String) = "[$name]"
class Record {
    val text: String get() = field("a")
    val value: (String) -> String = { it + "!" }
        get() = { field.invoke(it) }
}
fun main() {
    check(Record().text == "[a]")
    check(Record().value("b") == "b!")
}
// CASE: runCatching
class Handler {
    fun message(block: () -> Unit): String = runCatching(block).exceptionOrNull()?.message.orEmpty()
    private companion object { const val DAY = 1 }
}
fun main() { check(Handler().message { error("bad") } == "bad") }
// CASE: open member of a library
import nav.open
import nav.openOther
fun main() {
    val xs = listOf("a")
    fun open(item: String) { check(open(xs, item) == "ab") }
    fun openOther(item: String) { check(openOther(item = item, list = xs, saved = true) == "b") }
    open("b")
    openOther("b")
}
