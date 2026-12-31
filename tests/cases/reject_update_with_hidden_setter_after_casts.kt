// A smart cast has the property that `+=` means, and its setter is hidden.
// CASE: the first of three
// REJECT: .kt:
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { var String.p: Int }
interface K { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var CharSequence.p: Int }
class M : I, J, K {
    override var String.p: Int get() = 1; set(v) { println("String $v") }
    override var CharSequence.p: Int get() = 2; set(v) { println("CharSequence $v") }
}
var String.p: Int get() = 3; set(v) { println("top $v") }
fun f(a: Any) { if (a is I && a is J && a is K) with(a) { "".p += 1 } }
fun main() { f(M()) }
// CASE: of a copy that may be null
// REJECT: unresolved reference: p
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface K : J
class M : K { override var String.p: Int get() = 1; set(v) { println("String $v") } }
var String.p: Int get() = 2; set(v) { println("top $v") }
fun f(a: Any?) {
    if (a is K) {
        var t: Any? = a
        if (t is J?) with(t) { "".p += 1 }
    }
}
fun main() { f(M()) }
