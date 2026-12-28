// REJECT: unresolved reference: x
// The bounds of a type parameter count as the supertypes of a class do: the first one's property stands for both.
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int }
interface Shown { val x: Int }

fun <T> read(t: T): Int where T : Hidden, T : Shown = t.x
fun main() {}
