package sample.tools

internal fun sort(key: String): String = key.reversed()
internal fun transform(s: String, action: (String) -> String) = action(s)
internal class Store(val load: () -> String?, val write: (String) -> Unit) {
    fun save() = write("updated")
}
interface Key
enum class Tab : Key { A, B; companion object }
data class Page(val name: String) : Key
data class Detail(val name: String) : Key
