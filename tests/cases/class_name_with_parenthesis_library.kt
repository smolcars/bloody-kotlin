// Calls, overrides and overloads of library members whose types have a class with a `)` in its name.
import l.*

class Mine(a: `A)J`) : Open<`A)J`>(a) {
    override fun take(t: `A)J`, l: Long): String = "mine " + super.take(t, l)
    override fun take(t: `B)J`, l: Long): String = "mine " + super.take(t, l)
    override val kept: `A)J` get() = `A)J`(super.kept.v + 1)
    override fun size(m: Meters?, a: `A)J`): Meters? = super.size(m, a)
}
class Both(val a: `A)J`) : Left, Right { override fun both(a: `A)J`): String = super<Left>.both(a) + super<Right>.both(a) }
class Job1 : Job { override suspend fun go(a: `A)J`): Long = 3L; override suspend fun go(a: `B)J`): Long = 4L }
fun `A)J`.near(l: Long) = "near"

fun main() {
    val a = `A)J`(3); val b = `B)J`("b")
    println(pick(a, 1L)); println(pick(b, 1L)); println(pick(a)); println(pick(b)); println(a.near(1L)); println(b.near(1L)); println(a.far()); println(b.far(2L))
    val m = Mine(a)
    println(m.take(a, 1L)); println(m.take(b, 1L)); println(m.kept.v); println(m.size(Meters(4L), a)); println(m.size(null, a))
    println(Both(a).both(a)); println(Both(a).plain(a)); println(Meters(3L).plus(a)); println(Meters(3L).plus(b)); println(Meters(3L).plus(a, 5L))
    val f: (`A)J`, Long) -> String = ::pick; val g: (`B)J`, Long) -> String = ::pick
    println(f(a, 1L) + g(b, 2L)); println(listOf(a).map(::only)); println(listOf(b).map(::only))
    println(Default(a).l); println(Default(a, b).l); println(Default(b).l); println(Shut.of(a).a.v)
    println(boxed(a)); println(boxed(a, null)); println(maybe(a, true)); println(maybe(a, false))
    println(Job1::class.java.declaredMethods.map { it.toString() }.sorted())
    a.last = b; println(a.last?.s); println(Copy(a, b).copy(b = `B)J`("c")).b.s)
}
// FILE: lib/l.kt
@file:JvmMultifileClass
@file:JvmName("Parts")
package l

class `A)J`(val v: Int) { var last: `B)J`? = null }
class `B)J`(val s: String)
@JvmInline value class Meters(val m: Long) {
    fun plus(a: `A)J`, by: Long = 1L) = Meters(m + a.v * by)
    fun plus(b: `B)J`, by: Long = 1L) = "$m${b.s}$by"
}
fun pick(a: `A)J`, l: Long = 2L) = "A${a.v}$l"
fun pick(b: `B)J`, l: Long = 2L) = "B${b.s}$l"
fun only(a: `A)J`) = a.v
fun only(b: `B)J`) = b.s
fun `A)J`.near(l: Long) = "far"
fun `B)J`.near(l: Long) = "B$l"
fun `A)J`.far(l: Long = 7L) = "A$l"
fun `B)J`.far(l: Long = 8L) = "B$l"
fun boxed(a: `A)J`, m: Meters? = Meters(9L)): Meters? = m
fun maybe(a: `A)J`, yes: Boolean): Long? = if (yes) a.v.toLong() else null
open class Open<T>(open val kept: T) {
    open fun take(t: T, l: Long): String = "T$l"
    open fun take(t: `B)J`, l: Long): String = "B$l"
    open fun size(m: Meters?, a: `A)J`): Meters? = m
}
interface Left { fun both(a: `A)J`): String = "left"; fun plain(a: `A)J`, l: Long = 1L): Long = l }
interface Right { fun both(a: `A)J`): String = "right" }
interface Job { suspend fun go(a: `A)J`): Long; suspend fun go(a: `B)J`): Long }
class Default(val a: Any, val b: `B)J`? = null, val l: Long = 1L) { constructor(b: `B)J`, l: Long = 5L) : this(b, b, l) }
class Shut private constructor(val a: `A)J`, m: Meters) { companion object { fun of(a: `A)J`) = Shut(a, Meters(1L)) } }
data class Copy(val a: `A)J`, val b: `B)J`)
// FILE: lib/m.kt
@file:JvmMultifileClass
@file:JvmName("Parts")
package l
fun another(a: `A)J`): Long = pick(a).length.toLong()
