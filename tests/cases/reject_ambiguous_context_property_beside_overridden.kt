// REJECT: ambig
// The second bound has the first one's property and another.
interface InContext { context(_: String) val x: Int }
interface Plain { val x: Int }
interface Sub : Plain
interface Both : Plain, InContext
fun <T> read(t: T): Int where T : Sub, T : Both = with("") { t.x }
fun main() {}
