// REJECT: unresolved reference
// A class passes on that a property is hidden.
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val value: Int }
open class Passes(h: Hidden) : Hidden by h
class C(h: Hidden) : Passes(h), Lazy<Int> { override fun isInitialized() = true }
fun read(h: Hidden) = C(h).value

fun main() {}
