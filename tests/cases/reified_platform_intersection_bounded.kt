// REJECT: Reification of an intersection type
// Within an expected Comparable<*>, the platform type's intersection is none.
fun size(x: Array<out Comparable<*>>) = x.size
fun main() = println(size(arrayOf(1, "a", java.lang.System.getProperty("java.vendor"))))
