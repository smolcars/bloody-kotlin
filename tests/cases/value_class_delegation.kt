@JvmInline value class Id(val value: Int) : Comparable<Int> by value
fun main() { println(Id(3)); println(Id(3).compareTo(4)); val c: Comparable<Int> = Id(5); println(c.compareTo(1)) }
