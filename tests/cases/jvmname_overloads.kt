import l.*
fun main() = o { Events("a", "b"); Events(arrayOf("x")); i { Events(arrayOf("y")); Events("a", "b", "c") } }
// FILE: lib/Lib.kt
package l
interface En
@DslMarker annotation class D
@D open class O { fun Events(vararg e: String) = println("v" + e.size); @JvmName("ea") fun Events(e: Array<String>) = println("a" + e.size); inline fun <reified T> Events() where T : En, T : Enum<T> = println("t") }
class M1 : O()
class I { fun Events(vararg e: String) = println("iv" + e.size); @JvmName("ea") fun Events(e: Array<String>) = println("ia" + e.size); inline fun <reified T> Events() where T : En, T : Enum<T> = println("t") }
inline fun o(b: M1.() -> Unit) = M1().b()
inline fun O.i(b: I.() -> Unit) = I().b()
