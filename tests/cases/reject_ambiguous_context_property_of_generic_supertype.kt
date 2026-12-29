// REJECT: ambig
// The context parameter has the type that the class gives the interface.
interface Shown<C> { context(_: C) val x: Int }
interface Plain { val x: Int }
interface Both : Plain, Shown<String>
fun read(t: Both): Int = with("") { t.x }
fun main() {}
