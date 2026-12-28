// REJECT: unresolved reference: x
// Of two supertypes' properties the first stands for both.
interface Shown { val x: Int }
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int }
abstract class First : Hidden, Shown

fun read(a: First) = a.x
fun main() {}
