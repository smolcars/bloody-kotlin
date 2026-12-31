// REJECT: unresolved reference: B
// With no other property to give way to, a read is an error, also the one of `+=` and `++`.
class R {
    @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: Int = 1
    fun f() { B = 2; this.B = 3; println(B); this.B += 1 }
}
fun main() {
    val r = R()
    r.B = 1
    println(r.B)
    r.B += 1
    with(r) { B += 1 }
    r.B++
}
