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
// CASE: literals, hidden arguments and hidden provideDelegate
import kotlin.reflect.KProperty
import l.*
fun lit(x: Long) = "public lit"
fun top(x: Any) = "public top"
fun String.on(x: Any) = "public on"
class P { private operator fun provideDelegate(t: Any?, p: KProperty<*>) = "hidden"; operator fun getValue(t: Any?, p: KProperty<*>) = "own" }
val ordinary by P()
@Suppress("INVISIBLE_REFERENCE") val suppressed by P()
@Suppress("INVISIBLE_REFERENCE") fun main() {
    println(lit(1) + ", " + libraryLit(1))
    println(top(hidden()) + ", " + "".on(hidden()) + ", " + hidden().on(hidden()) + ", " + Two(hidden()).a)
    println(listOf(1).map { hidden() + top(hidden()) + libraryLit(2) })
    println(ordinary + suppressed)
}
// FILE: Other.kt
private fun lit(x: Int) = "private lit"
private fun top(x: String) = "private top"
private fun String.on(x: String) = "private on"
// FILE: lib/l/L.kt
package l
internal fun hidden() = "hidden"
internal fun libraryLit(x: Int) = "internal lit"
fun libraryLit(x: Long) = "public lit"
class Two internal constructor(val a: String) { constructor(a: Any) : this("public Two") }
// CASE: what is visible in a library doesn't fit
import l.*
import m.*
@Suppress("INVISIBLE_REFERENCE") fun same(s: Same) = s.v + " " + Same().v
@Suppress("INVISIBLE_REFERENCE") fun main() {
    println("".e(1) + ", " + "".e("") + ", " + "".several(1, 2) + ", " + "".several(1) + ", " + "".far(1) + ", " + "".far(""))
    println(same(Same()) + ", " + ordinary(Same()))
}
fun ordinary(s: Same) = s.v + " " + Same().v
fun String.far(x: String) = "public far"
// FILE: lib/l/L.kt
package l
internal fun String.e(x: Int) = "internal e"
fun String.e(x: String) = "public e"
internal fun String.several(a: Int, b: Int) = "internal several"
fun String.several(a: Int) = "public several"
internal fun String.far(x: Int) = "internal far"
internal class Same { val v = "internal Same" }
// FILE: lib/m/M.kt
package m
class Same { val v = "public Same" }
// CASE: a library's internal class and those that every file imports
import l.*
@Suppress("INVISIBLE_REFERENCE") fun main() {
    println("$EmptyList, ${EmptyList.size}, ${ReversedList(listOf(1, 2)).size}, ${RingBuffer().v}")
    println(Thread().v + ", " + ArrayList<Int>().size)
}
// FILE: lib/l/L.kt
package l
internal object EmptyList { val size = 7; override fun toString() = "l.EmptyList" }
internal class ReversedList<T>(val list: List<T>) { val size = 99 }
internal class RingBuffer { val v = "l.RingBuffer" }
internal class ArrayList<T> { val size = 98 }
class Thread { val v = "l.Thread" }
// CASE: what is visible in a library doesn't fit once its type arguments are inferred
import l.*
import m.*
@Suppress("INVISIBLE_REFERENCE") fun main() {
    println(mutableListOf("").put(mutableListOf(1)) + ", " + mutableListOf("").put(mutableListOf("")))
    println("".z(1, 'c') + ", " + "".z(1, 2))
}
// FILE: lib/l/L.kt
package l
fun <T> MutableList<T>.put(a: MutableList<T>) = "public put"
@JvmName("put2") internal fun MutableList<String>.put(a: MutableList<Int>, b: Int = 0) = "internal put"
internal fun String.z(a: Any, b: Any) = "internal z"
// FILE: lib/m/M.kt
package m
fun <T : Comparable<T>> String.z(a: T, b: T) = "public z"
// CASE: an internal class of a library in the file's package
package p
import q.*
fun same(x: X) = x.v
fun main() { println(same(X())) }
// FILE: lib/p/P.kt
package p
internal class X { val v = "internal" }
// FILE: lib/q/Q.kt
package q
class X { val v = "public" }
