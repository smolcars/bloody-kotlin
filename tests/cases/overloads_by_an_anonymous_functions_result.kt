// The result that an anonymous function declares has to be one of the parameter's function type. Only a lambda's value becomes a Unit.
import java.util.concurrent.Callable
import java.util.concurrent.Executors

fun interface Run { fun run() }
fun interface Get<T> { fun get(): T }
class G {
    fun <Q> s(q: Q, r: Run) = "run"
    fun <T> s(q: T, g: Get<T>) = "get"
}
fun a(r: () -> Unit) = "unit"
@JvmName("a2") fun a(r: () -> Int) = "int"
fun b(r: Run) = "run"
fun b(r: () -> Int) = "int"
fun e(r: Callable<Int>) = "callable"
fun e(r: Runnable) = "runnable"
fun o(r: () -> Any) = "any"
@JvmName("o2") fun o(r: () -> Unit) = "unit"
fun n(r: (() -> Unit)?) = "unit"
fun n(r: Any) = "any"
fun <T> t(x: T, f: (T) -> T) = "same"
@JvmName("t2") fun <T> t(x: T, f: (T) -> String) = "text"

fun main() {
    println(G().s(1, fun(): Int = 7))
    println(G().s(1, fun() { }))
    println(a(fun(): Int = 7) + a(fun() { return }))
    println(b(fun(): Int = 7) + b(fun() { }))
    println(e(fun(): Int = 7) + e(fun() { }))
    println(o(fun(): Int = 7) + o(fun() { }))
    println(n(fun(): Int = 7))
    println(t(1, fun(x: Int): Int = x) + t(1, fun(x: Int): String = "$x"))
    val x = Executors.newSingleThreadExecutor()
    println(x.submit(fun(): Int = 7).get())
    println(x.submit(fun() { }).get())
    x.shutdown()
}
