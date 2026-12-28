// FILE: lib/NestedFlags.kt
package options

class Options {
    @Retention(AnnotationRetention.SOURCE)
    annotation class State {
        companion object {
            const val READY = 3
        }
    }
}
// FILE: Main.kt
import options.Options
import options.Options.State

fun main() {
    check(State.READY == 3)
    check(Options.State.READY == 3)
}
