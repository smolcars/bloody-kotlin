// FILE: lib/Scope.kt
package library

class Scope {
    inline fun later(crossinline action: () -> Unit): Runnable =
        object: Runnable { override fun run() = action() }
}
fun setup(block: Scope.() -> Runnable): Runnable = Scope().block()
// FILE: Main.kt
import library.setup

class Storage(var seen: String = "")
fun effect(state: Storage, id: String) = setup {
    fun hidden() { state.seen = id }
    later { hidden() }
}

fun main() {
    val s = Storage()
    val call = effect(s, "passed")
    check(s.seen == "")
    call.run()
    check(s.seen == "passed")
}
