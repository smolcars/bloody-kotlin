// Only the code with the annotation uses the library's internal declarations. Elsewhere the same names mean public ones.
import l.*
import m.*
@Suppress("INVISIBLE_REFERENCE") fun inside() = "${hiddenFun()} ${Hidden().g()} ${Open(1).a} ${1.hiddenExtension()}"
@Suppress("INVISIBLE_REFERENCE") val property = hiddenFun()
class C { @Suppress("INVISIBLE_REFERENCE") fun f(): Int { val h: Hidden = Hidden(); return h.g() } }
fun main() {
    println(shared("a"))
    println(inside())
    println(property)
    println(C().f())
    println(shared("b"))
    @Suppress("INVISIBLE_REFERENCE") println(hiddenFun())
}
// FILE: lib/l/Lib.kt
package l
internal class Hidden { fun g() = 2 }
internal fun hiddenFun() = 3
internal fun Int.hiddenExtension() = this
internal fun shared(s: String) = "internal $s"
class Open internal constructor(val a: Int)
// FILE: lib/m/Lib.kt
package m
fun shared(s: String) = "public $s"
