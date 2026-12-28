// Nothing is both a Size and an Int, so what a builder makes of both is a Comparable<*>.

class Size(val i: Int) : Comparable<Size> {
    override fun compareTo(other: Size) = i - other.i
    override fun toString() = "Size $i"
}

fun sizes(s: Size) = sequence { yield(s); yield(s.i) }
fun <T> sizesOf(s: T) = sequence { if (s is Size) { yield(s); yield(s.i) } }

fun main() {
    println(sizes(Size(1)).toList())
    println(sizesOf(Size(2)).toList())
    println(sizesOf("none").toList())
    val list: List<Comparable<*>> = buildList { add(3); add(Size(4)) }
    println(list)
}
