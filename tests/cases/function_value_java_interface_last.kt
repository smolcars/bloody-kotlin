// A function value converted to a Java interface comes after every other
// candidate of a Kotlin function, as a lambda and a callable reference do.
// Two candidates that both convert something compare by function types.
import java.util.concurrent.Callable
import java.util.function.Supplier

fun interface Run { fun go() }

fun f(x: Any) = "Any"
fun f(x: Runnable) = "Runnable"
fun g(x: Run) = "Run"
fun g(x: Runnable) = "Runnable"
fun <T> h(x: T) = "T"
fun <T> h(x: Callable<T>) = "Callable"
fun <T : Any> i(x: T) = "T"
fun <T : Any> i(x: Runnable) = "Runnable"
fun j(a: Int, x: Runnable) = "Int Runnable"
fun j(a: Any, x: Any) = "Any Any"
fun k(a: Runnable, b: Any) = "Runnable Any"
fun k(a: () -> Unit, b: Runnable) = "function Runnable"
fun l(a: Runnable, b: Runnable) = "Runnable Runnable"
fun l(a: Any, b: Runnable) = "Any Runnable"
fun m(a: () -> Unit) = "function"
fun m(a: Supplier<Int>) = "Supplier"
fun n(vararg a: Any) = "Any"
fun n(vararg a: Runnable) = "Runnable"

class C(val s: String) {
    constructor(x: Any) : this("Any")
    constructor(x: Runnable) : this("Runnable")

    operator fun get(x: Any) = "Any"
    operator fun get(x: Runnable) = "Runnable"
    operator fun contains(x: Any) = true
    operator fun contains(x: Runnable) = false
    infix fun to(x: Any) = "Any"
    infix fun to(x: Runnable) = "Runnable"
}

class Both : Runnable, () -> Unit {
    override fun run() {}
    override fun invoke() {}
}

fun unit() {}

fun main() {
    val v: () -> Unit = {}
    val int: () -> Int = { 1 }
    println(f(v) + " " + f(x = v) + " " + f(if (v === int) v else ::unit) + " " + f(Runnable {}) + " " + f(Both()) + " " + v.let(::f))
    println(g(v) + " " + h(int) + " " + i(v) + " " + j(1, v) + " " + j(1, Runnable {}) + " " + m(int) + " " + m(v) + " " + n(v))
    println(k(v, v) + ", " + k({}, v) + ", " + k(v, {}) + ", " + k(::unit, v) + ", " + l(v, v) + ", " + l(v, {}))
    val c = C(v)
    println(c.s + " " + c[v] + " " + (v in c) + " " + (c to v))
    val executor = java.util.concurrent.Executors.newSingleThreadExecutor()
    println(executor.submit(int).get().toString() + executor.submit(v).get())
    executor.shutdown()
}
