// REJECT: suspend function types can't be used in 'typeOf'
// A suspend function type reaches typeOf in the default value that the call uses.
// FILE: lib/lib.kt
package lib
import kotlin.reflect.*
inline fun <reified T> type(n: Int = 0, t: KType? = typeOf<T>()) = "$n $t"
// FILE: Main.kt
import lib.*
fun main() { println(type<suspend () -> Unit>(1)) }
