inline fun <T> twice(block: () -> T): T {
    block()
    return block()
}
fun call(): Int = twice { twice { 42 } }
inline fun once(x: Int, block: (Int) -> Int): Int {
    val y = x + 1
    return block(y)
}
fun compute(input: Int): Int = once(input) { n ->
    val local = n + 1
    local
}
inline fun consume(x: Int, block: (Int) -> Unit) {
    block(x)
}
fun example(flag: Boolean) {
    if (flag) {
        val outer = 1
        consume(outer) { println(it) }
    }
}
