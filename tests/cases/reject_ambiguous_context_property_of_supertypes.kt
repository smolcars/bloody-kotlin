// REJECT: ambig
// The class has both properties.
interface InContext { context(_: String) val x: Int }
interface Plain { val x: Any }
abstract class Both : InContext, Plain
fun read(t: Both): Any = with("") { t.x }
fun main() {}
