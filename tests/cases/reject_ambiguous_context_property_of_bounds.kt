// REJECT: ambig
// Both properties can be read, and neither is more specific.
interface InContext { context(_: String) val x: Int }
interface Plain { val x: Int }
fun <T> read(t: T): Any where T : InContext, T : Plain = with("") { t.x }
fun main() {}
