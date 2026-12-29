// REJECT: ambig
// T's bounds are U's too. Both properties can be read, and neither is more specific.
interface InContext { context(_: String) val x: Int }
interface Plain { val x: Int }
fun <T, U : T> read(u: U): Any where T : InContext, T : Plain = with("") { u.x }
fun main() {}
