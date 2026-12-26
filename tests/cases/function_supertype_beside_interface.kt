// A Function<*> takes a lambda or a reference as it is, so that an overload that
// converts it to a Java interface comes after it. Not one for a Kotlin interface,
// which is more specific.

fun interface KRun {
    fun go()
}

fun u() {}
fun inc(x: Int) = x + 1

fun a(x: Function<*>) = "Function"
fun a(x: Runnable) = "Runnable"
fun b(x: Function<*>) = "Function"
fun b(x: KRun) = "KRun"
fun b(x: Any) = "Any"
fun c(x: Function<*>) = "Function"
fun c(x: () -> Unit) = "() -> Unit"
fun <T> d(x: Function<T>, y: T) = "Function"
fun <T> d(x: Runnable, y: T) = "Runnable"
fun e(x: Function<*>) = "Function"
fun e(x: String) = "String"

class C {
    fun f(x: Function<*>, y: String = "") = "Function"
    fun f(x: Runnable) = "Runnable"
}

fun main() {
    val v: () -> Unit = {}
    println(a(v) + " " + a({}) + " " + a(::u) + " " + a {})
    println(b(v) + " " + b({}) + " " + b(::u) + " " + b {})
    println(c(v) + " " + c({}) + " " + c(::u) + " " + c {})
    println(d(v, Unit) + " " + d({}, Unit) + " " + d(::u, Unit))
    println(e(v) + " " + e({ 1 }) + " " + e(::inc) + " " + e { "" })
    println(C().f(v) + " " + C().f({}) + " " + C().f(::u) + " " + C().f {})
}
