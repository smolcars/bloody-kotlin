// REJECT: unresolved reference: x
// A superclass's hidden property stands for the interface's, too.
interface Shown { val x: Int }
open class Implements : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int = 1 }
open class Middle : Implements()
class OfSuperclass : Middle(), Shown

fun read() = OfSuperclass().x
fun main() {}
