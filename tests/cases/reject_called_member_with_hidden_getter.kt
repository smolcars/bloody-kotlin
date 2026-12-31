// REJECT: unresolved reference: f
// A call of its value finds the member, before an extension or a function further out, and is an error.
class R {
    @get:Deprecated("", level = DeprecationLevel.HIDDEN) val f: () -> String get() = { "hidden" }
    fun g() = f()
}
val R.f: () -> String get() = { "visible" }
fun f() = "top"
fun main() {
    val r = R()
    println(r.f())
    println(with(r) { f() })
}
