// REJECT: unresolved reference
// A hidden var outdoes the val of an earlier bound.
interface HiddenVar { @Deprecated("", level = DeprecationLevel.HIDDEN) var x: Int }
interface Shown { val x: Int }
fun <T> read(t: T): Int where T : Shown, T : HiddenVar = t.x

fun main() {}
