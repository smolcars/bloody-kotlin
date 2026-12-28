// FILE: lib/Extra.kt
package introspection
fun <T: Unrelated> List<T>.withKey(test: (String)->Boolean) = filter { test(it.label) }
val <T: Unrelated> List<T>.keys get() = map { it.label }
// FILE: lib/Providers.kt
package introspection
interface Provider { val key: String }
interface Unrelated { val label: String }
class Element(override val key: String): Provider
fun <T: Provider> List<T>.withKey(test: (String)->Boolean) = filter { test(it.key) }
val <T: Provider> List<T>.keys get() = map { it.key }
// FILE: Main.kt
import introspection.*
fun main() {
    val values = listOf(Element("abc"))
    check(values.withKey { it == "abc" }.size == 1)
    check(values.keys.single()=="abc")
}
