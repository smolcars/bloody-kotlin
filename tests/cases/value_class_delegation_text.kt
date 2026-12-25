@JvmInline value class S(val value: String) : CharSequence by value
fun main() { println(S("abc").length); val c: CharSequence = S("hey"); println(c.subSequence(0, 2)) }
