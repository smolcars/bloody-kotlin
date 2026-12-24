fun <T> compute(block: () -> T) = block()
fun count(flag: Boolean): Int {
    val result = compute {
        if (flag) return@compute emptyList()
        val items = mutableListOf<String>()
        items.add("yes")
        items
    }
    return result.size
}
fun main() { check(count(true)==0 && count(false)==1) }
