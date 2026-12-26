// LIBRARY: friend
// REJECT: cannot weaken access privilege 'internal' for 'name' in 'Base'
// Nor can its internal property.
// FILE: lib/Library.kt
package lib

open class Base { internal val name: String = "name" }
// FILE: Main.kt
interface Named { val name: String }

class Child : lib.Base(), Named

fun main() {
    println((Child() as Named).name)
}
