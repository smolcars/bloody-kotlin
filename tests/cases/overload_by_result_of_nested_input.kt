// A lambda that takes what a nested call gives, as with(listOf(1)) { size }, has its result
// before Kotlin chooses the overload that the outer call is passed to.
fun <A, C> val1(a: A, c: (A) -> C): C = c(a)
fun <A, C> one(a: () -> A, c: (A) -> C): C = c(a())
fun <T> id(t: T): T = t
fun <T> pair(a: T, b: T): List<T> = listOf(a, b)
fun ln(x: Long) = "long$x"
fun ln(x: Int) = "int$x"
fun ln(x: Any?) = "any$x"
fun lo(x: Long) = "lo$x"
fun main() {
    println(with(listOf("a", "b")) { size })
    println(with(listOf(1)) { size })
    println(one({ listOf(1) }) { it.size })
    println(one({ listOf("a") }, { it.size }))
    println(ln(one({ 1 to "x" }) { it.first }))
    println(StringBuilder().append(one({ listOf(1) }) { it.size }))
    println(ln(val1(listOf(1)) { it[0] }))
    println(ln(with(listOf(1L)) { first() }))
    println(ln(with(listOf(1, 2L)) { first() }))
    println(ln(with(listOf(1, "a")) { first() }))
    println(ln(one({ mapOf(1 to 2L) }) { it[1] }))
    println(ln(one({ listOf(1) }) { l -> one({ l }) { it.sum() } }))
    println(id(val1(listOf(1)) { it.size }))
    println(pair(val1(listOf(1)) { it.size }, 2))
    println(pair(val1(listOf(1)) { it[0] }, "b"))
    println(id(with(listOf(1)) { map { it + 1L } }))
    println(ln(listOf(1).fold(listOf(2)) { a, b -> a + b }))
    println(ln(listOf(1, 2).fold(0) { a, b -> a + b }))
    println(ln(val1(emptyList<Int>()) { it.firstOrNull() }))
    println(ln(val1(listOf(null)) { it.size }))
    println(ln(val1(listOf(listOf(1))) { it[0][0] }))
    println(ln(val1(setOf('a')) { it.first().code }))
    println(ln(with(arrayOf(1, 2)) { size }))
    println(ln(with(if (ln(1) == "") listOf(1) else listOf(2, 3)) { size }))
    println(ln(val1(listOf(1) to listOf("a")) { (a, b) -> b[0] + a[0] }))
    println(lo(val1(listOf(1L)) { it[0] }))
    val s: List<Long> = id(val1(listOf(1L)) { it }); println(s)
    println(ln(sequenceOf(1).let { it.toList() }.let { it.size }))
    println(StringBuilder().append(with(listOf("q")) { joinToString() }))
    println(ln(runCatching { with(listOf(1)) { size } }.getOrThrow()))
    println(ln(with(listOf(1)) { val x = this; with(listOf(x)) { size + x.size } }))
}
