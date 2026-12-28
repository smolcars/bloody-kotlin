// REJECT: unresolved reference: value
// A hidden property of the first supertype stands for a library's, too.
open class Base { @Deprecated("", level = DeprecationLevel.HIDDEN) open val value: Int = 1 }
class Below : Base(), Lazy<Int> { override fun isInitialized() = true }

fun main() = println(Below().value)
