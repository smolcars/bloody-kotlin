object Registry {
    fun states(key: String): Map<String,Int> = mapOf(key to 42)
    class Node(key: String) {
        val states = states(key)
        val code = states.getValue(key)
    }
}
fun main() { check(Registry.Node("a").code == 42) }
