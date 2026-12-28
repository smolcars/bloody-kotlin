// REJECT: many supertypes available
// A hidden property that implements a visible one is a second one that super can mean.
interface Shown { val x: Int }
open class HasHidden : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int get() = 5 }
open class Implements : Shown, HasHidden()
interface Other { val x: Int get() = 9 }
class Both : Implements(), Other {
    override val x = 1
    fun read() = super.x
}

fun main() = println(Both().read())
