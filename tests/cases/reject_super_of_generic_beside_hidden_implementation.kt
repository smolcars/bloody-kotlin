// REJECT: abstract member cannot be accessed directly
// The hidden implementation of a generic interface's property isn't what super means.
interface Shown<T> { val x: Int }
open class HasHidden : Shown<Int> { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int get() = 5 }
open class Both : Shown<Int>, HasHidden()
class Reads : Both() { fun read(): Int = super.x }

fun main() = println(Reads().read())
