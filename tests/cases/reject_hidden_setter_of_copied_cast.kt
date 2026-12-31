// A `var` that is declared with a value smart cast to types of which one hides the setter, and one that is assigned after that.
// REJECT: .kt:
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { fun j() }
interface K : J { var String.p: Int }
fun f(a: Any) {
    if (a is I && a is K) {
        var t: Any = a
        with(t) { "".p = 1 }
        with(t) { "".p++ }
    }
}
fun g(a: Any, b: Any) {
    if (a is K) {
        var t: Any = a
        t = b
        if (t is I) t.j()
    }
}
fun h(a: Any, b: Any) {
    if (a is K) {
        var t: Any = a
        for (x in 0..1) {
            if (t is I) t.j()
            t = b
        }
    }
}
interface L { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.q: Int }
interface N { var String.p: Int; var String.q: Int }
fun i(a: N) {
    if (a is L) {
        var t: Any = a
        if (t is I) with(t) { "".q = 1 }
    }
}
fun main() {}
