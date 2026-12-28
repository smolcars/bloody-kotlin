// LIBRARY: friend
// FILE: lib/Library.kt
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
// FILE: Main.kt
// CASE: client
package sample.tools

import java.util.Arrays.*

fun main() {
    val values = intArrayOf(2, 1)
    sort(values)
    check(values.first() == 1)
    check(sort("abc") == "cba")
    check(sample.tools.transform("abc") { it.length.toString() } == "3")
}
// CASE: navigation
package sample.tools
fun main() {
    val start = Tab.A
    val links: Map<String, Pair<Key, List<Key>>> = mapOf(
        "next" to (Tab.B to listOf(start, Tab.B)),
        "detail" to (Page("q") to listOf(start, Tab.B, Page("q"))),
        "extra" to (Detail("extra") to listOf(start, Tab.A, Detail("extra"))),
        "root" to (start to listOf(start)),
    )
    check(links.getValue("detail").second.size == 3)
}
// CASE: shadow
package sample.tools

fun sort(key: String): String = "test:" + key
fun transform(x: Int) = x + 1
fun main() {
    check(sample.tools.sort("abc") == "test:abc")
    check(sample.tools.transform(3) == 4)
    check(sample.tools.transform("abcd") { it.reversed() } == "dcba")
}
// CASE: assignments in lambdas
package sample.tools
fun main() {
    var value: String? = null
    value = "initial"
    val store = Store({ value }, { value = it })
    store.save()
    check(value.contains("updated"))
}
// CASE: var
// REJECT: only safe
package sample.tools
fun bad() {
    var raw: String? = "known"
    val store = Store({ raw }, { raw = null })
    store.save()
    check(raw.contains("known"))
}
// CASE: no friend
// LIBRARY: other
// REJECT: unresolved reference
package sample.tools
fun bad() = sample.tools.transform("x") { it }
