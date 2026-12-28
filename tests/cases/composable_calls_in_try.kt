// PLUGIN: compose
// MESSAGES: -nowarn
// A try whose body calls a composable, by any syntax, is an error. Lambdas that aren't inlined, local functions and
// the members of objects are code of their own, but not an object's initializers.
import androidx.compose.runtime.*
@Composable fun Child(n: Int) = n
val colour: Int @Composable get() = 3
class Values {
    @Composable operator fun get(i: Int) = i
    @Composable operator fun plus(i: Int) = i
    @Composable operator fun contains(i: Int) = true
    @Composable operator fun inc() = this
    @Composable operator fun not() = 1
    @Composable operator fun plusAssign(i: Int) {}
    @Composable operator fun component1() = 1
    @Composable operator fun iterator() = listOf(1).iterator()
    @Composable operator fun compareTo(i: Int) = 1
    @Composable operator fun set(i: Int, v: Int) {}
}
class D { @Composable operator fun getValue(r: Any?, p: kotlin.reflect.KProperty<*>) = 1 }
inline fun cross(crossinline f: () -> Unit) { f() }
inline fun no(noinline f: () -> Unit) { f() }
inline fun run2(f: () -> Unit) { f() }
@Composable fun Screen(v: Values) {
    try { Child(1); Child(2) } finally {}
    try { try { Child(3) } finally {} } finally {}
    try { currentComposer } finally {}
    try { colour } finally {}
    try { run2 { Child(4) } } finally {}
    run2 { try { Child(4) } finally {} }
    try { val o = object { val x = Child(5) } } finally {}
    try { val o = object { val x = 5; @Composable fun f() = Child(5) } } finally {}
    try { @Composable fun g() = Child(6) } finally {}
    try { val f = @Composable { Child(7) } } finally {}
    try { 1 } catch (e: Exception) { Child(8) } finally { Child(9) }
    try { val f = 2; { 42 } } finally {}
    try { val a = v[0] } finally {}
    try { val a = v + 0 } finally {}
    try { val a = 1 in v } finally {}
    try { val a = !v } finally {}
    try { v += 1 } finally {}
    try { val (a) = v } finally {}
    try { for (i in v) {} } finally {}
    try { val a = v > 1 } finally {}
    try { v[1] = 2 } finally {}
}
@Composable fun Late(a: Int = try { Child(1) } finally {}) {}
@Composable fun Delegates() {
    val n by D()
    try { n } finally {}
    try { val m by D() } finally {}
    try { run2 { n } } finally {}
}
val top = @Composable { try { Child(1) } finally {} }
val late by lazy { try { 1 } finally {} }
@Composable fun Objects() {
    val a = object { val f = try { { 42 } } finally {}; val x = Child(1); init { try { later { 1 } } finally {} } }
    val b = object { val x = object { val y = try { Child(2) } finally {} } }
    val c = object { val x = try { object { val y = Child(2) } } finally {} }
    val d = (object { val x = try { Child(3) } finally {}; fun read() = x })::read
    val e = object { val x = try { Values()[0] } finally {} }
    val f = try { made { Child(4) } } catch (e: Exception) { 3 }
    fun local() { try { val h = 1 } finally {} }
}
@Composable inline fun <T> made(f: @Composable () -> T): T = f()
fun later(f: () -> Unit) { f() }
class Holder { val x: @Composable () -> Int = { try { Child(2) } finally {} } }
