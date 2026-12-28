// FILE: lib/Registry.kt
package registry
open class Key
class Small: Key()
interface Index<K, out V> { fun read(): V }
class Mapping<K, out V>(val value: V): Index<K, V> { override fun read() = value }
fun <K,V> map(vararg entries: Pair<K,V>): Mapping<K,V> = Mapping(entries.first().second)
class State<T>(val value: T)
class Registry(val names: State<Index<Int,String>>, val labels: State<Index<Key,String>>) {
    constructor(names: Index<Int,String>, labels: Index<Key,String>) : this(State(names), State(labels))
}
// FILE: Main.kt
// CASE: after when
sealed interface Entry
class Open : Entry
class Closed : Entry
class Ignore : Entry
private fun Entry.total(): Int {
    val a = when (this) {
        is Open -> 1
        is Closed -> 2
        is Ignore -> return 0
    }
    val b = when(this) {
        is Open -> 10
        is Closed -> 20
    }
    return a + b
}
fun main() {
    check(Open().total() == 11)
    check(Closed().total() == 22)
    check(Ignore().total() == 0)
}
// CASE: in run
class Scope
class Machine { fun run(s: Scope) = "ok" }
fun launch(body: Scope.() -> String) = Scope().body()
fun Machine.start() = launch { run(this) }
fun main() { check(Machine().start() == "ok") }
// CASE: extension property of a library
import registry.*
fun main() {
    val n = Registry(names = map(1 to "test"), labels = map(Small() to "label"))
    check(n.labels.value.read()=="label")
}
