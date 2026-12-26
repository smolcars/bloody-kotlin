// REJECT: suspend function types can't be used in 'typeOf'
// A suspend function type reaches typeOf through two inline functions of a library.
// FILE: lib/lib.kt
package lib
import kotlin.reflect.typeOf
inline fun <reified T> inner() = lazy { typeOf<T>() }
inline fun <reified T> outer() = inner<List<T>>()
// FILE: Main.kt
import lib.*
fun main() { println(outer<suspend () -> Unit>().value) }
