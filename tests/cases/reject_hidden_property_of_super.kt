// REJECT: unresolved reference: x
// Nor does super find a hidden property.
interface Shown { val x: Int }
interface HidesIt : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int get() = 1 }
interface Other
class OfSuper : HidesIt, Other { fun read() = super.x }

fun main() {}
