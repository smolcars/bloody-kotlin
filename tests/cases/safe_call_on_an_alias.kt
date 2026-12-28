// CASE: read
class Entry(val name: String, val code: Int)
class Model(val entry: Entry?)
fun text(m: Model): String {
    val phase = m.entry?.let { it.name }
    val arrival = m.entry
    return phase?.let { it + if (it == "yes") arrival.code else "" } ?: ""
}
fun main() { check(text(Model(Entry("yes", 1))) == "yes1"); check(text(Model(null)) == "") }
// CASE: after a write
// REJECT: only safe
class Item(val code: Int)
class Model(var entry: Item?)
fun bad(m: Model): Int {
    val phase = m.entry?.let { it.code }
    m.entry = null
    val alias = m.entry
    return phase?.let { alias.code } ?: 0
}
