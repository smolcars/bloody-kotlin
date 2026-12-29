// CASE: steps on variables of a type parameter
open class K { var n = 0; operator fun inc(): K { n++; return this } }
interface KT<T : KT<T>> { var n: Int; operator fun inc(): T; operator fun plus(i: Int): T }
class KA : KT<KA> { override var n = 0; override fun inc(): KA { n++; return this }; override fun plus(i: Int): KA { n += i; return this } }
operator fun <T : K> T.dec(): T { n--; return this }
fun <T : KT<T>> up(x: T): T { var y = x; y++; val a = y++; val b = ++y; y += 5; return b }
fun <T : KT<T>> all(x: Array<T>) { x[0]++; ++x[0]; println(x[0]++.n) }
fun <T : K> down(x: T): T { var y = x; y--; val z: T = y--; return --y }
class Box<T : KT<T>>(var value: T) { fun up() { value++; ++value } }
fun main() {
    println(up(KA()).n)
    all(arrayOf(KA()))
    println(down(K()).n)
    val box = Box(KA())
    box.up()
    box.value++
    println(box.value.n)
}

// CASE: steps on variables of a type parameter that has them in Java
// FILE: lib/L.java
public abstract class L<T extends L<T>> { public int n; public abstract T inc(); public abstract T dec(); }
// FILE: lib/A.java
public class A extends L<A> { public A inc() { n++; return this; } public A dec() { n--; return this; } }
// FILE: Main.kt
fun <T : L<T>> up(x: T): T { var y = x; y++; ++y; y--; return y }
fun main() { println(up(A()).n) }

// CASE: steps on variables of a type parameter without them
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
open class K { operator fun inc(): K = this }
interface KT<T : KT<T>> { operator fun inc(): T }
fun <T : Int> f1(x: T) { var y = x; y++ }
fun <T> f2(x: T) { var y = x; y++ }
fun <T : Any> f3(x: T) { var y = x; y++ }
fun <T : K> f4(x: T) { var y = x; y++ }
fun <T : K?> f5(x: T) { var y = x; y++ }
fun <T : KT<T>> f6(x: T?) { var y = x; y++ }
fun <T : KT<T>> f7(x: T) { var y = x; y--; --y }
fun <T : Comparable<T>> f8(x: T) { var y = x; ++y }
fun <T> f9(x: T) where T : K, T : Comparable<T> { var y = x; ++y }
fun <T : Double> f10(x: T) { var y = x; ++y }
fun <T : Char> f11(x: T) { var y = x; val z = ++y }

// CASE: steps whose result has a type parameter of its own
// NAMES:
// FILE: lib/S.java
public class S { public <T extends S> T inc() { return (T) this; } }
// FILE: Main.kt
class K { operator fun <T> dec(): T = TODO() }
class G<A> { operator fun <B> inc(): G<B> = TODO(); operator fun dec(): G<A> = this }
fun a(x: S) { var y = x; y++ }
fun b(x: S) { var y = x; val z = y++; val w = ++y }
fun c(x: K) { var y = x; y-- }
fun d(x: G<Int>) { var y = x; y++; y-- }

// CASE: places of errors about local delegates
// NAMES:
import kotlin.reflect.KProperty
class X
class Y { operator fun getValue(a: Any?, p: KProperty<*>) = 1 }
class Z { fun getValue(a: Any?, p: KProperty<*>) = 1 }
class W { operator fun getValue(a: String, p: KProperty<*>) = 1 }
class P { fun provideDelegate(a: Any?, p: KProperty<*>) = Y(); operator fun getValue(a: String, p: KProperty<*>) = 1 }
fun x() = X()
val o = X()
fun f() {
    val a: String by X()
    val b by X()
    var c by Y()
    val d: String by Y()
    val e by Z()
    val g by W()
    val h by x()
    val i by o
    var k: Int by Y()
    val q by if (true) X() else X()
    val r by lazy { X() }.value
    val s by unknown()
    val p: Int
        by
        P()
}

// CASE: lines of a local delegate that isn't on that of its name
import kotlin.reflect.KProperty
class D { operator fun getValue(a: Any?, p: KProperty<*>): String = error("get") }
fun main() {
    val a: String
        by D()
    try { println(a) } catch (e: IllegalStateException) { println(e.stackTrace.first { it.className == "MainKt" }.lineNumber) }
}
