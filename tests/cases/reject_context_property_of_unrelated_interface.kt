// REJECT: does not implement
// OPTIONS: -jvm-default=disable
// Two unrelated interfaces have the same property with a context parameter, one of them beside a property without.
interface I {
    context(s: String) val x: Int get() = s.length
    val x: Int get() = 1
}
interface Other { context(s: String) val x: Int }
class C : I, Other
fun main() { println(with("hi") { (C() as Other).x }) }
