// MESSAGES: -Wextra
// Calls and arguments that say more than needed, or that don't do what they seem to.
package arguments

fun all(vararg names: String): Int = names.size
fun <T> any(vararg values: T): Int = values.size
annotation class Named(vararg val names: String)
class Pair<A, B>
typealias Text<T> = String

@Named(names = ["a", "b"]) class One
@Named(names = arrayOf("a")) class Two

fun calls(maybe: String?, list: List<Int>, listOrNull: List<Int>?) {
    println(all(names = arrayOf("a"))); println(all(*arrayOf("a"))); println(all(*arrayOf("a", "b"), "c"))
    println(any<Nothing>()); println(listOf<Nothing>())
    println(maybe.orEmpty()); println(listOrNull.orEmpty())
    println(list.filterNotNull()); println(listOf(1, null).filterNotNull()); println(list.filterIsInstance<Int>())
    println(5 downTo 1); println(1 downTo 5); println(5..1); println(1 until 1); println('b'..'a'); println(1..<1)
}
