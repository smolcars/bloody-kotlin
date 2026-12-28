// REJECT: many supertypes available
// A call of a function value that a hidden property implements counts among those that super can mean.
interface Shown { val f: () -> Int }
open class HasHidden : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val f: () -> Int get() = { 5 } }
open class Implements : Shown, HasHidden()
interface Other { fun f(): Int = 9 }
class Both : Implements(), Other {
    override val f = { 1 }
    fun read() = super.f()
}

fun main() = println(Both().read())
