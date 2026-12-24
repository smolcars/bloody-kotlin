class Item(val code: Int)
class Model(var entry: Item?)
fun bad(m: Model): Int {
    val phase = m.entry?.let { it.code }
    m.entry = null
    val alias = m.entry
    return phase?.let { alias.code } ?: 0 // ERROR only safe
}
