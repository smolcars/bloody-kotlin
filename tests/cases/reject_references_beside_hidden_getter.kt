// REJECT: overload resolution ambiguity
// A reference means a property with a hidden getter too, so it's as near as the function of the name.
class R
@get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden"
fun R.B() = "function"
fun R.f() {
    val h = ::B
}
fun main() {
    val f = R::B
    val g = R()::B
}
