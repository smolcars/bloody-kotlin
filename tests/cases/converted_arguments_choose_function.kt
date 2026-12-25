import a.*

fun <T> id(x: T): T = x
fun make(): () -> Unit = {}

// A member takes a function value that converts, before a top-level function.
fun f(x: Any) = "top"
fun g(x: Any) = "top"

class C {
    fun f(x: suspend () -> Unit) = "member"
    fun g(x: Run) = "member"
    fun test() {
        val fn: () -> Unit = {}
        println(f(id(fn)) + " " + f(fn) + " " + f(make()) + " " + f(1))
        println(g(id(fn)) + " " + g(fn) + " " + g(make()) + " " + g(1))
    }
}

class R {
    fun f(x: suspend () -> Unit) = "receiver"
    fun g(x: Run) = "receiver"
}

// So does a local function value, before an extension.
fun Int.of(x: Any) = "extension"

fun sam(of: Int.(Run) -> String) {
    val fn: () -> Unit = {}
    println(0.of(fn) + " " + 0.of(make()) + " " + 0.of(Run {}) + " " + 0.of(1))
}

fun suspends(of: Int.(suspend () -> Unit) -> String) {
    val fn: () -> Unit = {}
    println(0.of(fn) + " " + 0.of(make()) + " " + 0.of(1))
}

fun java(of: Int.(Runnable) -> String) {
    val fn: () -> Unit = {}
    println(0.of(fn) + " " + 0.of(make()) + " " + 0.of(1))
}

// An imported function that converts doesn't make the package's own one
// take the same arguments.
fun String.sam(x: Base) = "package"
fun String.suspends(x: Function<Unit>) = "package"

fun main() {
    C().test()
    val fn: () -> Unit = {}
    with(R()) {
        println(f(fn) + " " + f(id(fn)) + " " + f(make()) + " " + f(2))
        println(g(fn) + " " + g(id(fn)) + " " + g(make()) + " " + g(2))
    }
    sam { "value" }
    suspends { "value" }
    java { "value" }
    println("".sam(fn) + " " + "".sam(id(fn)))
    println("".suspends(fn) + " " + "".suspends(id(fn)))
}
// FILE: a/A.kt
package a

fun interface Run { fun go() }
interface Base
fun interface Sub : Base { fun go() }
fun String.sam(x: Sub) = "imported"
fun String.suspends(x: suspend () -> Unit) = "imported"
