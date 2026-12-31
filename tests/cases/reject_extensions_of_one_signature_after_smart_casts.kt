// The error about the signatures is the one to report, not one about the setter.
// REJECT: platform declaration clash
interface I
interface J
class M : I, J
var <T> T.p: Int where T : J, T : I
    get() = 1
    set(v) { println("both") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var J.p: Int get() = 2; set(v) { println("J") }
var Any.p: Int get() = 3; set(v) { println("any") }
fun f(a: Any) {
    if (a is I) {
        var t: Any = a
        if (t is J) with(t) { p = 1 }
    }
}
fun main() { f(M()) }
