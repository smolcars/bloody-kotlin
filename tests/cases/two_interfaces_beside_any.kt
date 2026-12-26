// A function value that several candidates convert to an interface each is taken
// by one that converts none, an Any's or a function type's, though that is less
// specific. So is a literal by one that takes it as a Long.
fun interface A { fun go() }
fun interface B { fun go() }

fun a(x: A) = "A"
fun a(x: B) = "B"
fun a(x: Any) = "Any"
fun b(vararg x: A) = "A"
fun b(vararg x: B) = "B"
fun b(vararg x: Any) = "Any"
fun c(x: A) = "A"
fun c(x: B) = "B"
fun c(x: () -> Unit) = "function"
fun c(x: Any) = "Any"
fun <T> d(x: A, y: T) = "A"
fun <T> d(x: B, y: T) = "B"
fun <T> d(x: Any, y: T) = "Any"
fun <T> e(y: T, vararg x: Runnable) = "Runnable"
fun <T> e(y: T, vararg x: B) = "B"
fun <T> e(y: T, vararg x: Any) = "Any"
fun f(x: Runnable, y: Int) = "Runnable Int"
fun f(x: Any, y: Long) = "Any Long"
fun g(x: Runnable, y: Int) = "Runnable Int"
fun g(x: suspend () -> Unit, y: Long) = "suspend Long"
fun <T> h(x: Runnable, y: Int, z: T) = "Runnable Int"
fun <T> h(x: Any, y: Long, z: T) = "Any Long"

fun unit() {}

fun main() {
    val v: () -> Unit = {}
    println(a(v) + " " + a({}) + " " + a(::unit) + " " + a(A {}))
    println(b(v) + " " + b({}) + " " + b(::unit) + " " + b(v, v) + " " + b(B {}, B {}))
    println(c(v) + " " + c({}) + " " + c(::unit))
    println(d(v, 1) + " " + d({}, 1) + " " + d(::unit, 1))
    println(e(1, v) + " " + e(1, {}) + " " + e(1, ::unit))
    println(f(v, 1) + ", " + f({}, 1) + ", " + f(::unit, 1) + ", " + f(Runnable {}, 1))
    println(g(v, 1) + ", " + g({}, 1) + ", " + g(::unit, 1))
    println(h(v, 1, "") + ", " + h({}, 1, "") + ", " + h(::unit, 1, ""))
}
