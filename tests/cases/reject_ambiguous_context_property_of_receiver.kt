// REJECT: ambig
// Neither of the implicit receiver's properties is more specific, and the property of the file isn't asked.
interface InContext { context(_: String) val x: Int }
interface Plain { val x: Int }
val x = 99
fun <T> read(t: T): Int where T : InContext, T : Plain = with("") { with(t) { x } }
fun main() {}
