package library

class Scope {
    inline fun later(crossinline action: () -> Unit): Runnable =
        object: Runnable { override fun run() = action() }
}
fun setup(block: Scope.() -> Runnable): Runnable = Scope().block()
