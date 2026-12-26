// A companion's function of a nested object's name isn't imported with the
// object, and an object found first with nothing else to call is an error.
// REJECT: Main.kt:5:9
// REJECT: Main.kt:6:9
// FILE: lib/Lib.kt
package lib
class Holder {
    object Undefined
    companion object { fun Undefined(): Int = 3 }
}
// FILE: Main.kt
import lib.Holder.Undefined
object Alone
val a = Undefined()
val b = Alone(1)
fun main() { println(a); println(b) }
