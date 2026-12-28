// REJECT: does not implement
// OPTIONS: -jvm-default=disable
// An interface makes a property with a context parameter abstract again.
interface I1 { context(s: String) val x: Int get() = s.length }
interface I2 : I1 { context(s: String) abstract override val x: Int }
class C : I2
fun main() { println(with("hi") { C().x }) }
