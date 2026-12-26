// A class named Long hides kotlin.Long before a dot even without a companion.
// REJECT: MAX_VALUE
class Long
fun main() { println(Long.MAX_VALUE) }
