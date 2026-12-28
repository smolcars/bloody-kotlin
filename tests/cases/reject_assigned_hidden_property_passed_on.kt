// REJECT: unresolved reference
// The class passes a hidden property on, which hides the library's of that name in an assignment too.
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) var value: Int }
open class Passes(h: Hidden) : Hidden by h
class C(h: Hidden) : Passes(h), Lazy<Int> { override fun isInitialized() = true }
fun write(h: Hidden) { C(h).value = 1 }
fun main() {}
