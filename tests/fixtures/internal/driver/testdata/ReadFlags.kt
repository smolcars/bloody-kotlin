import options.Options
import options.Options.State

fun main() {
    check(State.READY == 3)
    check(Options.State.READY == 3)
}
