// MESSAGES:
// The operators of a delegate, a loop and a destructuring declaration are called where the value is named.
package p

import kotlin.reflect.KProperty

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh class New
class Marked {
    @Fresh operator fun getValue(t: Any?, p: KProperty<*>): Int = 1
    @Fresh operator fun setValue(t: Any?, p: KProperty<*>, v: Int) {}
    @Fresh operator fun iterator(): Iterator<Int> = listOf(1).iterator()
    operator fun plus(o: Marked) = this
    infix fun or(o: Marked) = this
}
class Provides { @Fresh operator fun provideDelegate(t: Any?, p: KProperty<*>) = Marked() }
@OptIn(Fresh::class) class Del<T> { operator fun getValue(t: Any?, p: KProperty<*>): New = New() }
@OptIn(Fresh::class) fun make(): Del<New> = Del()
object A { val m = Marked(); fun make() = Marked() }
val m = Marked()

val a by A.make()
var b by (A.make())
val c by A.m
val d by m + m
val e by m
val f by make()
val g by Provides()
class C { val a by A.make(); var b by A.m; val f by make() }
fun local() { val a by A.make(); var b by A.m; val f by make(); b = 2; println("$a $b $f") }
fun loops() { for (i in A.make()) {}; for (i in m + m) {}; for (i in A.m) {}; for (i in (m)) {}; for (i in m or m) {} }
@Fresh class Many<T>(val v: T)
@OptIn(Fresh::class) operator fun <T> Many<T>.iterator(): Iterator<T> = listOf(v).iterator()
@OptIn(Fresh::class) fun many(): Many<Int> = Many(1)
@OptIn(Fresh::class) fun enumeration(): java.util.Enumeration<New> = java.util.Collections.enumeration(listOf(New()))
class Plain<T>(val v: T)
@Fresh operator fun <T> Plain<T>.iterator(): Iterator<T> = listOf(v).iterator()
fun plain() = Plain(1)
fun genericLoops() { for (i in many()) {}; for (i in enumeration()) {}; for (i in plain()) {}; for (i in (plain())) { many() } }
