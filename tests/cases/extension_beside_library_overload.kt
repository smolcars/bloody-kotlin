fun String.prependIndent(size: Int): String = prependIndent(" ".repeat(size))
fun String.pre2(size: Int): String = this.prependIndent(" ".repeat(size))
fun main() { println("a".prependIndent(3)); println("a".prependIndent("--")); println("a".pre2(2)) }
