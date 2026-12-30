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

// CASE: inherited_extensions
// REJECT: 'private-in-class' type
// REJECT: cannot access members of private class
// FILE: Lib.kt
open class Logger { fun String.log() = "log $this"; val String.p get() = 1; var String.v: Int get() = 1; set(x) {}; operator fun String.unaryMinus() = 1; fun plain() = 1; operator fun String.plus(x: Int) = 1; operator fun String.get(x: Char) = 1; operator fun Int.iterator() = listOf(1).iterator() }
class Q {
    private companion object : Logger()
    internal inline fun use(b: () -> String) = b().log()
    internal inline fun use2(b: () -> String) = b().p
    internal inline fun use3(b: () -> String) { b().v = 3 }
    internal inline fun use4(b: () -> String) = -b()
    internal inline fun use5(b: () -> String) = b() + 1
    internal inline fun use6(b: () -> String) = b()['1']
    internal inline fun use7(b: () -> String) { for (i in 1) println(i) }
    internal inline fun use8(b: () -> String) = with(b()) { log() }
    internal inline fun use9(b: () -> String) = with(b()) { p }
}
class R {
    private companion object { fun String.log() = "log $this"; val String.p get() = 1; fun plain() = 1 }
    internal inline fun use(b: () -> String) = b().log()
    internal inline fun use2(b: () -> String) = b().p
    internal inline fun use3(b: () -> String) = b() + plain()
}
class S : Logger() {
    internal inline fun use(b: () -> String) = b().log()
    internal inline fun use2(b: () -> String) = b().p
    internal inline fun use3(b: () -> String, l: Logger) = with(l) { b().p } + with(l) { b().log().length }
}
// FILE: Main.kt
fun main() { println(1) }
