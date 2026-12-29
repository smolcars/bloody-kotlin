// REJECT: unresolved
// The hidden property comes first and has the same context parameter once `C` is known.
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) context(_: String) val x: Int }
interface Shown<C> { context(_: C) val x: Int }
fun <T> read(t: T): Int where T : Hidden, T : Shown<String> = with("") { t.x }
fun main() {}
