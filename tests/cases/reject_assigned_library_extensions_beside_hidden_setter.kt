// Neither of these gives way to another property of the name.
// CASE: a reference to two with hidden setters
// REJECT: unresolved reference: setValue
// LIBRARY: jetbrains
// FILE: lib/Props.kt
package lib
interface I
interface J : I
interface K
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gxI") @set:JvmName("sxI") var I.p: Int get() = 1; set(v) { println("I $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gxJ") @set:JvmName("sxJ") var J.p: Int get() = 2; set(v) { println("J $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gone") @set:JvmName("sone") var <T : J> T.p: Int get() = 6; set(v) { println("one $v") }
class M : I, J, K
// FILE: Main.kt
import lib.*
fun I.g(a: J?, f: Boolean) { if (true) { val t = a ?: M(); t as I; run { var w by t::p; w = 5 } } }
fun main() { M().g(M(), true) }
