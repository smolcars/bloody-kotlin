// REJECT: it is private in 'Secret'
// The error of an argument that is converted, in a call that is tried first
// to choose between a member and another function.
fun interface Run { fun go() }
class Secret { private fun make(): () -> Unit = {} }

fun runs(x: Run) = "ran"

class R { fun name(x: Int) = "member" }
fun name(x: Any) = "function"

fun main() {
    with(R()) { println(name(runs(Secret().make()))) }
}
