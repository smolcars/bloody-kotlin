// REJECT: unresolved reference: x
// The first supertype's property stands for both, though the superclass's implements it.
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int }
open class Has(val x: Int)
class Implemented : Hidden, Has(2)

fun read() = Implemented().x
fun main() {}
