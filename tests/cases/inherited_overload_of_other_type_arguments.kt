// A function doesn't hide an inherited one of its name whose parameters differ only by their type arguments.
interface Repo<K> {
    fun find(ids: List<K>): Any? = "inherited $ids"
    fun own(ids: List<K>): Any? = "inherited $ids"
}

class Names : Repo<Int> {
    fun find(ids: List<String>): Int = ids.size
    override fun own(ids: List<Int>): String = "own $ids"
}

abstract class Base<K> { fun <T> pick(a: Map<K, T>): String = "inherited ${a.size}" }
class Picks : Base<Int>() { fun <T> pick(a: Map<String, T>): Int = -a.size }
open class Middle : Repo<Int> { fun find(ids: List<String>): Int = ids.size }
class Low : Middle() { override fun find(ids: List<Int>): Any? = "low $ids" }

fun main() {
    println(Names().find(listOf(1)))
    println(Names().find(listOf("a", "b")))
    println(Names().own(listOf(1)))
    println((Names() as Repo<Int>).find(listOf(2)))
    println(Picks().pick(mapOf(1 to 2)))
    println(Picks().pick(mapOf("a" to 2)))
    println(Low().find(listOf(1)))
    println(Low().find(listOf("a")))
    println(with(Names()) { find(listOf(3)) })
}
