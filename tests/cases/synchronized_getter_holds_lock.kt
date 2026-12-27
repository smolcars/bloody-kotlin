// FILE: lib/Counter.kt
package lib

class Counter {
    @get:Synchronized val locked: Boolean get() = Thread.holdsLock(this)
    var plain: Boolean = false
        @Synchronized get() = Thread.holdsLock(this)
}
// FILE: Main.kt
import lib.Counter

fun main() {
    println(Counter().locked)
    println(Counter().plain)
}
