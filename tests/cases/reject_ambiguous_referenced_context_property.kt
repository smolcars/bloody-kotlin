// REJECT: ambig
// Both properties have a type that fits.
interface InContext { context(_: String) val x: String }
interface Plain { val x: Int }
fun <T> read(t: T): Any where T : InContext, T : Plain = with("") { val r: () -> Any = t::x; r() }
fun main() {}
