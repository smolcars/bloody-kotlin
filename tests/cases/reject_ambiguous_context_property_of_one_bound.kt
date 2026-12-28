// REJECT: ambig
// One of the bounds has both properties.
interface InContext { context(_: String) val x: Int }
interface Plain { val x: Int }
interface Marker
interface Both : Plain, InContext
fun <T> read(t: T): Int where T : Marker, T : Both = with("") { t.x }
fun main() {}
