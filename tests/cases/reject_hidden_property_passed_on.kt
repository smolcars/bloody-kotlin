// REJECT: unresolved reference: x
// A property that a class passes on by delegation is hidden like the interface's.
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int }
class PassesOn(h: Hidden) : Hidden by h

fun read(a: PassesOn) = a.x
fun main() {}
