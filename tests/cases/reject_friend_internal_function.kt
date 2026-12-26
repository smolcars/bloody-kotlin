// LIBRARY: friend
// REJECT: cannot weaken access privilege 'internal' for 'call' in 'Base'
// A test sees the internal function of its main module, but it can't implement an interface's.
// FILE: lib/Library.kt
package lib

open class Base { internal fun call(): String = "call" }
// FILE: Main.kt
interface Called { fun call(): String }

class Child : lib.Base(), Called

fun main() {
    println((Child() as Called).call())
}
