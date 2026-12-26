// An unsigned literal passed for a type parameter takes the type of the
// other arguments, or the one expected, as a signed one does.
val byte: UByte = 3u
val short: UShort = 3u
val long: ULong = 3u
val int: UInt = 3u

fun one(x: Any?) = "$x:${x?.let { it::class.simpleName }}"
fun show(vararg xs: Any?) = println(xs.joinToString { one(it) })
fun <T> first(a: T, b: T): T = a
fun <T> id(a: T): T = a
fun <T> all(vararg a: T): List<T> = listOf(*a)
fun <T : UByte> bounded(a: T): T = a
fun <T : Comparable<T>> max(a: T, b: T): T = if (a > b) a else b
fun <T> inList(l: List<T>, x: T): String = one(x)
fun takesByte(x: UByte) = one(x)
fun takesLong(x: Long?) = one(x)
class Two<T>(val a: T, val b: T)

fun beside() {
    show(first(1u, byte), first(1u, short), first(1u, long), first(1u, int), first(300u, byte), first(70000u, short))
    show(first(1, byte), first(1u, "a"), first(1u, null), first(1u, byte as UByte?), first(1u, 2u), first(1u, 5L))
    show(bounded(1u), max(1u, byte), max(9u, long), all(1u, byte, 2u)[0], all(1u, 2u, 300u)[0], Two(1u, byte).a)
    show(listOf(byte, 4u)[1], listOf(byte, short, 4u)[2], listOf(byte, 4u, 5)[1], inList(listOf(byte), 1u), inList(mutableListOf(long), 1u))
    show(listOf(byte, 4u).contains(4u), byte in listOf(4u, byte), maxOf(byte, 4u), arrayOf(1u, byte)[0])
}

fun expected() {
    val a: List<UByte> = listOf(byte, 0x04u, 5u)
    val b: Set<UShort> = setOf(4u, byte.toUShort())
    val c: Map<String, UByte> = mapOf("a" to 4u, "b" to byte)
    val d: Array<UByte> = arrayOf(byte, 4u)
    val e: List<ULong> = listOf(1u, 2u)
    val f: UByte = first(1u, 2u)
    val g: Two<UShort> = Two(1u, 2u)
    show(a[1], b.first(), c["a"], d[1], e[0], f, g.b, takesByte(id(1u)), takesByte(first(byte, 2u)))
}

fun besideNull() {
    val a: List<UByte?> = listOf(1u, null)
    val b: List<Byte?> = listOf(null, -1)
    val c: Map<String, Long?> = mapOf("a" to 1, "b" to null)
    val d: List<Number?> = listOf(1, null)
    show(a[0], b[1], c["a"], d[0], takesLong(first(1, null)), listOf(null, 1L, 2)[2], listOf(null, 1)[1])
}

fun main() {
    beside()
    expected()
    besideNull()
}
