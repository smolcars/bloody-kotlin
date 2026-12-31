// The setter stays hidden even when the standard library is absent.
open class Parent
class R : Parent()

var Parent.B: String
    get() = "parent"
    set(value) { println("parent $value") }

var R.B: String
    get() = "R"
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    set(value) { println("R $value") }

fun R.write() { B = "1" }

fun main() {
    val r = R()
    r.write()
    r.B = "2"
    println(r.B)
}
