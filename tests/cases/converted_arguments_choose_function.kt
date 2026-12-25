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

// So does a property with a function type, and an object that is a function
// value converts like one.
class Task(val name: String) : () -> Unit { override fun invoke() {} }

fun task() = Task("a")
fun post(x: Any) = "top"
fun send(x: Any) = "top"

class Properties {
    val post: (Runnable) -> String = { "property" }
    val send: (suspend () -> Unit) -> String = { "property" }
    inner class Inner {
        fun test(fn: () -> Unit) = post(fn) + " " + post(id(fn)) + " " + send(fn) + " " + send(id(fn))
    }
}

class Functions {
    fun post(x: Runnable) = "member"
    fun send(x: suspend () -> Unit) = "member"
    fun test(): String {
        val t = task()
        return post(t) + " " + post(task()) + " " + post(Task("b")) + " " + send(t) + " " + send(task()) + " " + send(Task("b"))
    }
}

// A call that converts its argument, inside another that is tried first.
class Tried {
    fun name(x: String) = "member of " + x
    fun converts(x: suspend () -> Unit) = "suspends"
    fun test(fn: () -> Unit) = name(takesSuspend(fn)) + ", " + name(takesRun(fn)) + ", " + name(name(takesSuspend(fn)))
}

fun name(x: Any) = "top of " + x
fun takesSuspend(x: suspend () -> Unit) = "top suspend"
fun takesRun(x: Run) = "top run"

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
fun String.named(x: String) = "package of " + x

fun main() {
    C().test()
    val fn: () -> Unit = {}
    with(R()) {
        println(f(fn) + " " + f(id(fn)) + " " + f(make()) + " " + f(2))
        println(g(fn) + " " + g(id(fn)) + " " + g(make()) + " " + g(2))
    }
    with(Properties()) {
        println(post(fn) + " " + post(id(fn)) + " " + post(Runnable {}) + " " + post(1))
        println(send(fn) + " " + send(id(fn)) + " " + send(make()) + " " + send(1))
        println(Inner().test(fn))
    }
    println(Functions().test())
    println(Tried().test(fn))
    with(Tried()) {
        println(name(converts(fn)) + ", " + name(takesSuspend(fn)) + ", " + name(name(converts(fn))))
    }
    println("".named(takesSuspend(fn)))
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
fun String.named(x: Any) = "imported of " + x
fun String.suspends(x: suspend () -> Unit) = "imported"
