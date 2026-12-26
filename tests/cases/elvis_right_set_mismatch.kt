// REJECT: Nothing was expected
// A MutableSet<Long>? beside mutableSetOf(1), a MutableSet<Int>, is a set of out
// Number & Comparable<*>, which takes no Long.
fun main() {
    val longs: MutableSet<Long>? = null
    val both = longs ?: mutableSetOf(1)
    both.add(2L)
}
