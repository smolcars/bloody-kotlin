// REJECT: unresolved reference
// The first bound's hidden property stands for the other one in an assignment, too.
interface HiddenVar { @Deprecated("", level = DeprecationLevel.HIDDEN) var x: Int }
interface Changes { var x: Int }
fun <T> set(t: T) where T : HiddenVar, T : Changes { t.x = 1 }

fun main() {}
