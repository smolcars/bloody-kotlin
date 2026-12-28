// LIBRARY: friend
// An object expression inherits the property, but its type isn't one that kotlinc calls final.
// REJECT: smart cast to 'Int' is impossible
import lib.*
fun take(i: Int) = i
fun main() { val o = object : Op() {}; if (o.w != null) take(o.w) }
// FILE: lib/Lib.kt
package lib
open class Op { open val w: Int? = 2 }
