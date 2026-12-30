// CASE: inherited
// REJECT: 'private-in-class' type
// FILE: O.kt
open class Logger { fun log(s: String) = "log $s"; protected fun plog(s: String) = "plog $s"; val pv = "pv"; internal fun ilog() = "ilog" }
class Q { 
  private companion object : Logger()
  internal inline fun use(b: () -> String) = log(b())
  internal fun use2() = log("x")
}
internal inline fun use(b: () -> String) = Q().use(b)
// FILE: Main.kt
fun main() { println(use { "a" }); println(Q().use2()) }
