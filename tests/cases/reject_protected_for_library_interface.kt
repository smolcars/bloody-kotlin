// REJECT: cannot weaken access privilege 'protected' for 'name' in 'Base'
// Nor can the program's own implement a library's.
// FILE: lib/Library.kt
package lib

interface Named { val name: String }
// FILE: Main.kt
open class Base { protected val name: String = "name" }

class Child : Base(), lib.Named

fun main() {
    println((Child() as lib.Named).name)
}
