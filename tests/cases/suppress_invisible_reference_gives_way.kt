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
// CASE: members, literals and functions of other files
import kotlin.reflect.KProperty
import l.*
class S(var w: String) {
    private fun f() = "private member"
    private var p = "private p"
    private operator fun plus(o: S) = "private plus"
    private operator fun invoke() = "private invoke"
    private operator fun plusAssign(s: String) { w = "private plusAssign" }
    private operator fun set(i: Int, v: String) { w = "private set" }
    private operator fun component1() = "private component"
}
fun S.f() = "public f"
var S.p: String
    get() = "public p"
    set(v) { w = "public p = $v" }
operator fun S.plus(o: S) = "public plus"
operator fun S.invoke() = "public invoke"
operator fun S.plusAssign(s: String) { w = "public plusAssign" }
operator fun S.set(i: Int, v: String) { w = "public set" }
operator fun S.component1() = "public component"
fun lit(x: Long) = "public lit"
class P { private operator fun provideDelegate(t: Any?, p: KProperty<*>) = "hidden"; operator fun getValue(t: Any?, p: KProperty<*>) = "own" }
val ordinary by P()
@Suppress("INVISIBLE_REFERENCE") val suppressed by P()
@Suppress("INVISIBLE_REFERENCE") fun use(s: S) {
    println(s.f() + ", " + s.p + ", " + (s + s) + ", " + s() + ", " + with(s) { f() + ", " + p } + ", " + (s::f)())
    println(s.f() + ", " + lit(1) + ", " + hidden(lit(2)))
    s.p = "v"
    println(s.w)
    s += "q"
    println(s.w)
    s[0] = "z"
    println(s.w)
    val (c) = s
    println(c)
    println(1)
    println(listOf(1, 2))
    println(listOf(3).map { hidden(lit(4)) + s.f() })
}
fun main() {
    println(ordinary + suppressed)
    use(S(""))
}
// FILE: Other.kt
private fun lit(x: Int) = "private lit"
private fun println(x: Int) = kotlin.io.println("private println")
private fun <T> listOf(vararg x: T) = "private listOf"
// FILE: lib/l/L.kt
package l
internal fun hidden(x: String) = "hidden $x"
// CASE: what is visible in a library doesn't fit
import l.*
import m.*
@Suppress("INVISIBLE_REFERENCE") fun same(s: Same) = s.v + " " + Same().v
@Suppress("INVISIBLE_REFERENCE") fun main() {
    println("".e(1) + " " + "".e("") + " " + "".several(1, 2) + " " + "".several(1) + " " + lit(1))
    println(same(Same()) + " " + ordinary(Same()))
}
fun ordinary(s: Same) = s.v + " " + Same().v
// FILE: lib/l/L.kt
package l
internal fun String.e(x: Int) = "internal e"
fun String.e(x: String) = "public e"
internal fun String.several(a: Int, b: Int) = "internal several"
fun String.several(a: Int) = "public several"
internal fun lit(x: Int) = "internal lit"
fun lit(x: Long) = "public lit"
internal class Same { val v = "internal Same" }
// FILE: lib/m/M.kt
package m
class Same { val v = "public Same" }
