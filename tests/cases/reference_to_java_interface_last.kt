// A callable reference converted to a Java interface comes after every other
// candidate of a Kotlin function, also one that takes a suspend function.
import java.util.function.Supplier

fun interface Run { fun go() }

class R {
    fun a(r: Runnable) = "Runnable"
    fun a(f: suspend () -> Unit) = "suspend"
    fun b(r: Runnable) = "Runnable"
    fun b(r: Any) = "Any"
    fun c(r: Runnable) = "Runnable"
    fun c(r: Run) = "Run"
    fun d(r: Supplier<Int>) = "Supplier"
    fun <T> d(f: suspend () -> T) = "suspend"
    fun e(r: Run) = "Run"
    fun e(f: suspend () -> Unit) = "suspend"
}

fun a(r: Runnable) = "Runnable"
fun a(f: suspend () -> Unit) = "suspend"

fun unit() {}
fun int() = 1
suspend fun suspends() {}

fun main() {
    val r = R()
    println(r.a(::unit) + " " + r.a(::int) + " " + r.a(::suspends) + " " + a(::unit) + " " + a(::int))
    println(r.b(::unit) + " " + r.c(::unit) + " " + r.c(::int) + " " + r.d(::int))
    println(r.e(::unit) + " " + r.e(::int) + " " + r.e(::suspends))
}
