// NAMES:
import first.*
import second.*

fun values(): Any = listOf(both, one, Both(), fromBoth(1), fromBoth("a"))
fun types(a: Both, b: One, m: Map<Int, Int>) {}
fun qualified() { Both.x; Both.Companion; One.x }
fun library(): Any = listOf(HashMap<Int, Int>(), println(1), DEFAULT_BUFFER_SIZE)

// FILE: first.kt
package first
class Both { companion object { val x = 1 } }
class One { companion object { val x = 1 } }
class HashMap<K, V>
val both = 1
val one = 1
fun fromBoth(x: Int) = 1
fun println(x: String) {}

// FILE: second.kt
package second
class Both { companion object { val x = 1 } }
class HashMap<K, V>
val both = 2
fun fromBoth(x: String) = 1
