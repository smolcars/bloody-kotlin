// REJECT: ambiguous call
// Each candidate converts one of the arguments to a Java interface.
fun f(a: Runnable, b: Any) = "Runnable Any"
fun f(a: Any, b: Runnable) = "Any Runnable"

fun main() {
    val v: () -> Unit = {}
    println(f(v, {}))
}
