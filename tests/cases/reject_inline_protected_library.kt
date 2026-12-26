// REJECT: protected function call from public-API inline function is prohibited: 'shared'
// FILE: lib/Base.kt
package lib

open class Base {
    protected fun shared() = "shared"
}
// FILE: Main.kt
import lib.Base

class Derived : Base() {
    // Its copies are in code that isn't in a subclass of Base.
    inline fun show() = shared()
}

fun main() {
    println(Derived().show())
}
