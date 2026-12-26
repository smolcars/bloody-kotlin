// REJECT: cannot weaken access privilege 'protected' for 'name' in 'Base'
// Nor can its protected property, in an abstract class too.
// FILE: lib/Library.kt
package lib

interface Named { val name: String }
open class Base { protected val name: String = "name" }
// FILE: Main.kt
import lib.*

abstract class Child : Base(), Named

fun main() {
    println((object : Child() {} as Named).name)
}
