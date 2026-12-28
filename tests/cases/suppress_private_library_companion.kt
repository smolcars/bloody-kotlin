// REJECT: type mismatch: inferred type is String but Int was expected
// A class doesn't see the constants of its library superclass's private companion.
// FILE: lib/lib.kt
package lib

open class Base {
    private companion object {
        const val NAME = "INITIALIZER_TYPE_MISMATCH"
    }
}
// FILE: Main.kt
import lib.Base

const val NAME = "NOTHING"

class Derived : Base() {
    @Suppress(NAME)
    val shown: Int = ""
}

fun main() {}
