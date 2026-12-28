// LIBRARY OPTIONS: -module-name library
// FILE: lib/RowLib.kt
package display
private class Row(val count: Int)
fun Row(text: String) = text.uppercase()
// FILE: Main.kt
// CASE: member
interface Entry { val key: String }
data class Item(override val key: String) : Entry
class Index {
    private operator fun <T : Entry> Map<String, T>.plus(item: T) = plus(item.key to item)
    fun add(item: Item) = emptyMap<String, Item>() + item
}
fun main() {
    val item = Item("key")
    check(Index().add(item)["key"] === item)
}
// CASE: private class beside a function
package client
import display.Row
fun main() {
    check(Row("abc") == "ABC")
}
// CASE: private class
// REJECT: class Row is not public
package client
import display.Row
fun leak(): Any = Row(1)
