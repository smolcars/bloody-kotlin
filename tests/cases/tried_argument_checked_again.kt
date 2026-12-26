// An argument that is converted to a fun interface or a suspend function, in
// a call that is tried first to choose a function and then checked again.
fun interface Run { fun go() }
fun interface Transform<T> { fun apply(x: T): T }
open class Base(val s: String)
class Sub(s: String) : Base(s)
class Box<T>(val f: Any)

fun runs(x: Run): Int { x.go(); return 1 }
fun suspends(x: suspend () -> Unit) = 2
fun <T> transform(x: Transform<T>) = Box<T>(x)
fun <T> suspendTransform(x: suspend (T) -> T) = Box<T>(x)

class R {
    fun name(x: String) = "member"
    fun box(x: Box<Int>) = "member"
}
fun name(x: Any) = "function $x"
fun box(x: Box<Base>) = "function"
fun R.name(x: Int) = "extension $x"

// The smart cast of the argument holds after the call.
fun smart(x: Any) {
    println(R().name(suspends(x as () -> Unit)))
    x()
    with(R()) { println(name(runs(x))) }
}

fun main() {
    var n = 0
    smart { n++ }
    println(n)
    val f: (Base) -> Sub = { Sub(it.s) }
    with(R()) { println(box(transform(f)) + " " + box(suspendTransform(f))) }
}
