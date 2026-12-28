// With `@Suppress("INVISIBLE_REFERENCE")` a call means a function that is normally invisible only if it fits no other.
// CASE: functions, constructors and operators of delegates
import l.*
import m.*
@Suppress("INVISIBLE_REFERENCE") fun inside() = shared("a") + " " + "".ext() + " " + only(1) + " " + only("") + " " + Two("x").a + " " + l.only(1) + " " + l.only("")
@Suppress("INVISIBLE_REFERENCE") fun shown(s: String) = f(s) + " " + s.g()
@Suppress("INVISIBLE_REFERENCE") fun referred() = (::f)("a")
@Suppress("INVISIBLE_REFERENCE") fun referredAs(): String { val r: (String) -> String = ::f; return r("a") }
fun f(x: Any) = "public"
fun Any.g() = "public g"
@Suppress("INVISIBLE_REFERENCE") val topQ by Q()
@Suppress("INVISIBLE_REFERENCE") val top: String? by Box()
@Suppress("INVISIBLE_REFERENCE") class C { var mem: String? by Box(); val q by Q() }
class D { @Suppress("INVISIBLE_REFERENCE") var mem: String? by Box() }
@Suppress("INVISIBLE_REFERENCE") fun main() {
    println(inside())
    println(shown("a"))
    println(referred() + " " + referredAs())
    println(1)
    println(topQ)
    println(top)
    val c = C()
    c.mem = "x"
    println(c.mem)
    println(c.q)
    println(D().mem)
    val loc by Q()
    println(loc)
    val box: String? by Box("local")
    println(box)
}
// FILE: Other.kt
private fun f(x: String) = "private"
private fun String.g() = "private g"
// FILE: lib/l/L.kt
package l
internal fun shared(s: String) = "internal $s"
internal fun String.ext() = "internal ext"
internal fun println(x: Int) = kotlin.io.println("internal println")
internal fun only(x: Int) = "internal only"
fun only(x: String) = "public only"
class Two internal constructor(val a: String) { constructor(a: Any) : this("public") }
class Q { operator fun getValue(t: Any?, p: kotlin.reflect.KProperty<*>) = "plain Q" }
internal operator fun Q.provideDelegate(t: Any?, p: kotlin.reflect.KProperty<*>): Q { println("hidden provide"); return Q() }
class Box<T>(var v: T? = null)
internal operator fun <T> Box<T>.getValue(t: Any?, p: kotlin.reflect.KProperty<*>): T? = v
internal operator fun <T> Box<T>.setValue(t: Any?, p: kotlin.reflect.KProperty<*>, x: T?) { v = x }
// FILE: lib/m/M.kt
package m
fun shared(s: String) = "public $s"
fun String.ext() = "public ext"
// CASE: types on further lines
@Suppress("INVISIBLE_REFERENCE")
private lateinit var y: Map<
    String,
    PC>
@Suppress("INVISIBLE_REFERENCE")
private class G<T>
    where T : PC
interface I {
    @Suppress("INVISIBLE_REFERENCE", "EXPOSED_PROPERTY_TYPE")
    val x: List<
        PC>
}
fun main() { println("ok") }
// FILE: Other.kt
private class PC
// CASE: constants that name other errors
@file:Suppress(UNUSED)
import l.*
const val UNUSED = "UNUSED"
const val INVISIBLE = "INVISIBLE_REFERENCE"
@Suppress(INVISIBLE) fun inside() = hidden()
class C { @Suppress(OWN) fun f() = hidden(); companion object { const val OWN = "INVISIBLE_REFERENCE" } }
fun main() { println(inside() + C().f()) }
// FILE: lib/l/L.kt
package l
internal fun hidden() = 1
