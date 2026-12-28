// REJECT: unresolved reference
// An implicit receiver's hidden property stands for the library's, too.
open class Base { @Deprecated("", level = DeprecationLevel.HIDDEN) open val value: Int = 1 }
open class Below : Base(), Lazy<Int> { override fun isInitialized() = true }

fun main() = println(with(Below()) { value })
