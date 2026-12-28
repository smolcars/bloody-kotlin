// REJECT: ambig
// An assignment doesn't take the first of two properties either.
interface InContext { context(_: String) var x: Int }
interface Plain { var x: Int }
fun <T> write(t: T) where T : InContext, T : Plain { with("") { t.x = 1 } }
fun main() {}
