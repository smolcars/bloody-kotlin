// The casts hide the property or its setter, and the receiver's own type has a `val`, or a setter that its projection forbids. A `var` comes before a `val`.
// REJECT: .kt:
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { val String.p: Int }
interface K { var String.p: Int }
interface L { val String.p: Any }
interface P<T> { var String.p: T }
fun J.f() {
    if (this is I && this is K && this is L) "".p = 1
}
fun J.g() {
    if (this is I && this is K && this is L) with("") { p = 1 }
}
fun P<out Int>.h() {
    if (this is I && this is K && this is L) "".p = 1
}
interface Q { val String.p: Int }
fun i(t: Any) {
    if (t is I && t is Q) with(t) { with("") { p++ } }
}
fun main() {}
