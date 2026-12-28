// REJECT: unresolved reference: x
// A hidden override comes before the interface that it overrides.
interface Shown { val x: Int }
interface HidesIt : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int get() = 1 }
class HiddenFirst : HidesIt, Shown

fun read() = HiddenFirst().x
fun main() {}
