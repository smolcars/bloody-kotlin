// REJECT: unresolved reference: B
// With no other property to give way to, a read is an error, also the one of `+=` and `++`.
class R
@get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 1; set(v) { println("R $v") }
fun main() {
    val r = R()
    r.B = 1
    println(r.B)
    r.B += 1
    with(r) { B += 1 }
    r.B++
}
