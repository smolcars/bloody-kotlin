// REJECT: unresolved reference
// A hidden property of a more specific type stands for the library's that comes first.
open class Base { @Deprecated("", level = DeprecationLevel.HIDDEN) open val value: Int = 1 }
class C : Lazy<Any>, Base() { override fun isInitialized() = true }

fun main() = println(C().value)
