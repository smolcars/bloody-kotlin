// REJECT: ambig
// The context parameter has the type that the bound gives the interface.
interface Shown<C> { context(_: C) val x: String }
interface Plain { val x: Int }
fun <T> read(t: T): Any where T : Shown<String>, T : Plain = with("") { t.x }
fun main() {}
