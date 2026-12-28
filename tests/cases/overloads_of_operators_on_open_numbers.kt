// The right side of an operator is passed to one of its overloads, so that a literal in it can
// become a Long or a ULong.

fun <T> last(a: T, b: T): T = b

fun main() {
    val c = "".isEmpty()
    val int = 3
    val long = 7L
    val longs = listOf(5L)
    val ulong = 8uL
    println(long + (if (c) last(long, 3) else 1!!))
    println(int * (try { longs.getOrNull(9)!! } catch (e: Exception) { 2!! }))
    println(ulong + (if (c) 1u!! else ulong))
    println(ulong < (if (c) 1u!! else ulong))
    println(long in (if (c) longs.getOrNull(9) ?: -3 else 1)..9L)
}
