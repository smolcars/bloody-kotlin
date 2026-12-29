// REJECT: ambig
// The hidden property gives way to the extensions of both bounds.
interface Shown { val y: Int }
interface HiddenVar { @Deprecated("", level = DeprecationLevel.HIDDEN) var y: Int }
val Shown.y: String get() = "shown"
val HiddenVar.y: String get() = "hidden"
fun <T> read(t: T): String where T : Shown, T : HiddenVar = t.y
fun main() { println(read(object : Shown, HiddenVar { override var y = 1 })) }
