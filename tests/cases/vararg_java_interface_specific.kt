// A Java interface that a vararg takes a reference or a lambda as is not less
// specific for it.
fun g() {}
fun a(vararg x: Runnable) = "Runnable"
fun a(vararg x: suspend () -> Unit) = "suspend"
fun d(vararg x: Any) = "Any"
fun d(vararg x: Runnable) = "Runnable"
fun one(x: Any) = "Any"
fun one(x: Runnable) = "Runnable"

fun main() {
    println(a(::g))
    println(d(::g))
    println(d({}))
    println(d(::g, ::g))
    println(one(::g))
}
