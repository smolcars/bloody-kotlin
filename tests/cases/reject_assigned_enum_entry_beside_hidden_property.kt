// REJECT: cannot be reassigned
// The property is hidden from assignments too, so the name means the entry.
class R
@property:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "hidden"; set(v) { println(v) }
enum class E { B; fun f() = with(R()) { B = "write" } }
fun main() { E.B.f() }
