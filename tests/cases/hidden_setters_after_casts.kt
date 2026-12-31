// CASE: first cast
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { var String.p: Int }
class M : I, J { override var String.p: Int get() = 1; set(v) { println("member $v") } }
var String.p: Int get() = 0; set(v) { println("top $v") }
fun f(a: Any) {
    if (a is I && a is J) with(a) { "".p = 1 }
    if (a is J && a is I) with(a) { "".p = 2 }
}
fun g(a: J) { if (a is I) with(a) { "".p = 3 } }
fun h(a: I) { if (a is J) with(a) { "".p = 4 } }
fun J.i() { if (this is I) "".p = 5 }
fun I.j() { if (this is J) "".p = 6 }
fun main() { val m = M(); f(m); g(m); h(m); m.i(); m.j() }
// CASE: update among smart casts
// NAMES:
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
fun f(t: Any) {
    if (t is I && t is J) with(t) { "".p++; with("") { p++ } }
    if (t is J && t is I) with(t) { "".p++; with("") { p++ } }
}
fun main() {}
// CASE: narrowed dispatch receiver
open class Parent {
    @set:Deprecated("", level = DeprecationLevel.HIDDEN)
    open var String.p: Int get() = 0; set(v) { println("parent $v") }
    fun write() { if (this is Child) with("") { p = 1 } }
}
class Child : Parent() { override var String.p: Int get() = 2; set(v) { println("child $v") } }
var String.p: Int get() = 3; set(v) { println("other $v") }
fun main() { Child().write() }
// CASE: copied cast gives a read only property
// NAMES:
interface I { val p: Int }
interface J
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var J.p: Int get() = 1; set(v) { println(v) }
var Any.p: Int get() = 2; set(v) { println(v) }
fun f(a: Any?, b: Any) {
    if (a is I?) {
        var t: Any? = a
        if (t is J) { t.p = 1; with(t) { p = 2 } }
        t = b
        if (t is J) t.p = 3
    }
}
// CASE: copy through a val and reassignment
// NAMES:
fun f(a: Any, b: Any) {
    if (a is String) {
        val alias = a
        var v: Any = alias
        println(v.length)
        v = b
        println(v.length)
    }
}
// CASE: the first cast survives another check
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
class Both : I, J { override var String.p: Int get() = 1; set(v) { println("member $v") } }
var String.p: Int get() = 2; set(v) { println("top $v") }
fun write(a: Any) {
    if (a is I) {
        var t: Any = a
        val alias = t
        if (alias is J) with(t) { "".p = 1 }
        when (t) { is J -> with(t) { "".p = 2 } }
        t as J
        with(t) { with("") { p = 3 } }
    }
}
fun main() { write(Both()) }
// CASE: projected dispatch receiver
// NAMES:
interface Hidden { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface Visible { var String.p: Int }
interface Container<T> { var String.p: T }
fun Container<out Int>.f() {
    if (this is Hidden && this is Visible) "".p = 1
}
// CASE: a subclass test proves the receiver non-null for a private extension
open class Scope {
    private var String.p: Int get() = 1; set(v) { println("member $v") }
    companion object {
        fun Scope?.test() { if (this is Child) { "".p = 1; println("".p) } }
        fun run() { Child().test() }
    }
}
class Child : Scope()
var String.p: Int get() = 3; set(v) { println("top") }
fun main() { Scope.run() }
