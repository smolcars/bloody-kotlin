// A function value that one overload converts to a suspend function and
// another to an interface goes to the suspend function.
fun interface Run { fun go() }
fun interface SuspendRun { suspend fun go() }

class R {
    fun run(x: Run) = "Run"
    fun run(x: suspend () -> Unit) = "suspend"
    fun runnable(x: Runnable) = "Runnable"
    fun runnable(x: suspend () -> Unit) = "suspend"
    fun both(x: SuspendRun) = "SuspendRun"
    fun both(x: suspend () -> Unit) = "suspend"
    fun plain(x: suspend () -> Unit) = "suspend"
    fun plain(x: () -> Unit) = "function"
    fun any(x: suspend () -> Unit) = "suspend"
    fun any(x: Any) = "Any"
    fun mixed(x: suspend () -> Unit, y: Any) = "suspend"
    fun mixed(x: Run, y: String) = "Run"
}

fun id(x: () -> Unit) = x

fun main() {
    val f: () -> Unit = {}
    val r = R()
    println(r.run(f) + " " + r.run(id(f)) + " " + r.run(Run {}))
    println(r.runnable(f) + " " + r.runnable(id(f)) + " " + r.runnable(Runnable {}))
    println(r.both(f) + " " + r.plain(f) + " " + r.any(f) + " " + r.any(1) + " " + r.mixed(f, ""))
}
