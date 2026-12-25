// REJECT: it is protected in
class S : l.Db() { fun ok() = field }
fun main() { val s = S(); println(s.field); s.field = 2 }
// FILE: lib/Lib.kt
package l
open class Db { @JvmField protected var field = 1 }
