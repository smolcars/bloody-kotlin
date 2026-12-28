// CASE: beside java.util.Arrays
import java.util.Arrays.*
class Test {
    fun encode() = toString(intArrayOf(42))
}
fun main(){ check(Test().encode() == "[42]") }
// CASE: local
object Library {
    private fun frame(name: String, size: Int) = name + size
    fun render(names: List<String>): List<String> {
        fun frame(name: String) = name.let { frame(it, it.length) }
        return names.map(::frame)
    }
}
fun main() { check(Library.render(listOf("x")) == listOf("x1")) }
// CASE: nested
object Registry {
    fun states(key: String): Map<String,Int> = mapOf(key to 42)
    class Node(key: String) {
        val states = states(key)
        val code = states.getValue(key)
    }
}
fun main() { check(Registry.Node("a").code == 42) }
