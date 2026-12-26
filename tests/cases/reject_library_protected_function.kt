// REJECT: cannot weaken access privilege 'protected' for 'call' in 'Base'
// A library superclass's protected function can't implement an interface's.
// FILE: lib/Library.kt
package lib

open class Base { protected fun call(): String = "call" }
// FILE: Main.kt
interface Called { fun call(): String }

class Child : lib.Base(), Called

fun main() {
    println((Child() as Called).call())
}
