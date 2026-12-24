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
