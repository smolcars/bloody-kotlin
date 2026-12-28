// The right side of an operator is passed to one of its overloads, so that a literal in it can
// become a Long. A type that is an Int and something else is passed as an Int.

fun <T> last(a: T, b: T): T = b
fun <T> id(x: T): T = x
fun <T> maybe(x: T): T? = x
fun <T> none(): T? = null
fun <T> head(list: List<T>): T = list[0]
fun <T : Comparable<Long>> bound(x: T): T = x

fun several(c: Boolean, long: Long, short: Short) {
    println(long + bound(1)!!)
    println(long + (if (!c) bound(1) else 2))
    println(long + (if (!c) bound(1)!! else 2))
    println(long + (if (c) bound(1) else id(2))!!)
    println(long.minus((maybe(3) ?: bound(1))!!))
    println(5 + bound(1))
    println(1.5f / bound(2)!!)
    println(short * bound(1))
    println(long.compareTo(bound(1)))
    println(long + (if (!c) head(listOf(long, 300)) else 1!!))
    println(long + (if (!c) none()!! else 1))
    println(long + (none() ?: 1))
    val sum: Number = 5 + bound(1)
    println(sum::class.simpleName)
    var total = 5L
    total -= bound(2)!!
    total += (if (c) id(1) else bound(2))!!
    println(total)
}

fun ranges(c: Boolean) {
    println((1..bound(4)).last)
    println((1L..bound(4)!!).last)
    println(1.rangeTo(bound(4)).last)
    println((1 until bound(4)).last)
    println((5 downTo bound(4)!!).last)
    println(1 in 0L..bound(4)!!)
    println((if (c) bound(1) else bound(2)) in 1L..3L)
}

// Only another Char ends a range of them, so that the call is one.
@Suppress("UNCHECKED_CAST")
fun <T> read(x: Any): T? = x as T?

fun characters(last: Char) {
    for (each in 'a'..read(last)!!) print(each)
    for (each in 'e' downTo read(last)!!) print(each)
    for (each in 'a' until read(last)!!) print(each)
    for (each in 'a'.rangeTo(read(last)!!)) print(each)
    println('b' in 'a'..(read(last) ?: 'b'))
}

// An `x` that is a Char and a T.
fun <T : Comparable<T>> smartCast(x: T) {
    if (x !is Char) return
    for (each in 'e' downTo id(x)) print(each)
    for (each in 'a' until maybe(x)!!) print(each)
    println('b' in 'e' downTo maybe(x)!!)
}

fun branchesAsBounds(c: Boolean) {
    for (each in 1..(if (c) read(3)!! else 4)) print(each)
    for (each in 3 downTo (read(1) ?: read(2)!!)) print(each)
    println(5 in 1..(read(4) ?: 6))
}

fun main() {
    val c = "".isEmpty()
    val int = 3
    val long = 7L
    val longs = listOf(5L)
    println(long + (if (c) last(long, 3) else 1!!))
    println(int * (try { longs.getOrNull(9)!! } catch (e: Exception) { 2!! }))
    println(long in (if (c) longs.getOrNull(9) ?: -3 else 1)..9L)
    several(c, long, 3)
    ranges(c)
    characters('c')
    smartCast('c')
    branchesAsBounds(c)
}
