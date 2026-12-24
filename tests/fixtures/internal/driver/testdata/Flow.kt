class Entry(val name: String, val code: Int)
class Model(val entry: Entry?)
fun text(m: Model): String {
    val phase = m.entry?.let { it.name }
    val arrival = m.entry
    return phase?.let { it + if (it == "yes") arrival.code else "" } ?: ""
}
fun main() { check(text(Model(Entry("yes", 1))) == "yes1"); check(text(Model(null)) == "") }
