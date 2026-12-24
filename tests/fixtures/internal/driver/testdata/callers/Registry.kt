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
