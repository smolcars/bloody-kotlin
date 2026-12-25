// REJECT: deprecated with level ERROR
fun main() = println(l.Db().field)
// FILE: lib/Lib.kt
package l
class Db { @Deprecated("gone", level = DeprecationLevel.ERROR) @JvmField var field = 1 }
