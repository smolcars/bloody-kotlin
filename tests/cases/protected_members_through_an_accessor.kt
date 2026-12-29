// CASE: of a generic superclass
// FILE: other/V.kt
package other
open class V {
    protected fun f() = "f"
    protected fun wide(a: Long, b: Double, s: String = "s") = "$a$b$s"
    protected var p = "p"
    protected fun String.e() = "e"
    protected var String.q: String
        get() = "q"
        set(v) { println(v) }
    var half = "half"
        protected set
    @JvmField protected var field = "field"
}
// FILE: Main.kt
import other.V
open class Base<T> { companion object : V() { @JvmField protected val own = "own"; protected fun g() = "g" } }
class Sub : Base<Int>() {
    fun a() = f() + Base.f() + wide(1L, 2.0, "x") + Base.wide(1L, 2.0, "y")
    fun b() = p + Base.p
    fun c() { p = "x"; Base.p += "y" }
    fun d() = "".e() + "".q
    fun e() { "".q = "s" }
    fun g1() { half = "h"; Base.half += "i" }
    fun h() = field + half
    fun i() { field = "f2"; field += "f3" }
    fun j() = own + g()
    fun k() = listOf(1).map { p + field + f() }
    inner class In { fun l() = p + field + f() }
    fun m() = with(Base.Companion) { f() + "".e() + p }
    fun n(): String { val b = Base.Companion; return b.f() + b.p + b.let { it.f() } }
}
fun main() {
    val s = Sub()
    for (f in listOf<() -> Any?>({ s.a() }, { s.b() }, { s.c() }, { s.b() }, { s.d() }, { s.e() }, { s.g1() }, { s.h() }, { s.i() }, { s.h() }, { s.j() }, { s.k() }, { s.In().l() }, { s.m() }, { s.n() })) println(try { f() } catch (e: Throwable) { e.javaClass.name })
}
// CASE: of a class that extends the same class
// FILE: other/V.kt
package other
open class V {
    protected fun f() = "f"
    protected fun wide(a: Long, b: Double, s: String = "s") = "$a$b$s"
    protected var p = "p"
    protected fun String.e() = "e"
    protected var String.q: String
        get() = "q"
        set(v) { println(v) }
    var half = "half"
        protected set
    @JvmField protected var field = "field"
}
// FILE: Main.kt
import other.V
class Sub : V() {
    companion object : V()
    fun a() = f() + Companion.f() + Sub.p + p + Sub.field + field
    fun b() { Sub.p = "x"; p = "y"; Sub.field = "z"; Sub.half = "h" }
    fun c() = with(Companion) { "".e() + "".q }
}
class Two {
    companion object : V()
    class In : V() { fun d() = Two.f() + f() + Two.p + p }
}
open class Base<T> { companion object : V() }
class Both : Base<Int>() {
    companion object : V()
    fun a() = f() + Both.f() + Base.f()
    fun b() = Base.p + Both.p + p
    fun c() { Base.p = "x"; Both.p = "y"; p += "z" }
}
fun main() {
    val (s, b) = Sub() to Both()
    for (f in listOf<() -> Any?>({ s.a() }, { s.b() }, { s.a() }, { s.c() }, { Two.In().d() }, { b.a() }, { b.b() }, { b.c() }, { b.b() })) println(try { f() } catch (e: Throwable) { e.javaClass.name })
}
// CASE: of a class of Java
// FILE: other/J.java
package other;
public class J {
    protected String field = "field";
    protected String m() { return "m"; }
    protected String getProp() { return "prop"; }
    protected void setProp(String s) { System.out.println(s); }
}
// FILE: Main.kt
import other.J
open class Base { companion object : J() }
class Sub : Base() {
    fun a() = field + Base.field
    fun c() { field = "x"; Base.field += "y" }
    fun d() = m() + Base.m()
    fun f() = prop + Base.prop
    fun g() { prop = "s"; Base.prop = "t" }
}
class Own {
    companion object : J()
    fun a() = field + Own.field + m() + Own.m() + prop + Own.prop
}
class Extends : J() {
    companion object : J()
    fun a() = field + Extends.field + m() + Extends.m() + prop + Extends.prop
}
fun main() {
    val s = Sub()
    for (f in listOf<() -> Any?>({ s.a() }, { s.c() }, { s.a() }, { s.d() }, { s.f() }, { s.g() }, { Own().a() }, { Extends().a() })) println(try { f() } catch (e: Throwable) { e.javaClass.name })
}
// CASE: of a companion object in another file
// FILE: A.kt
package p
open class V { protected fun f() = "f"; @JvmField protected var v = 1 }
open class Base<T> { companion object : V() }
// FILE: Main.kt
package p
class Sub : Base<Int>() {
    private inline fun hidden(crossinline b: () -> Unit) = object : Runnable { override fun run() { b(); Base.v++; println(Base.f() + v) } }
    internal inline fun shown(crossinline b: () -> Unit) = object : Runnable { override fun run() { b(); Base.v++; println(f() + Base.v) } }
    internal inline fun lambda(crossinline b: () -> Unit) { val r = { b(); println(Base.f() + v) }; r() }
    internal inline fun plain(b: () -> Unit) { b(); println(Base.f()) }
    fun go() {
        hidden { }.run()
        shown { }.run()
        lambda { }
        val r = { println(f()) }
        r()
        println(Base.f())
    }
}
fun main() = Sub().go()
// CASE: of a library's companion object
// FILE: lib/Lib.kt
package lib
open class V { protected fun f() = "f"; @JvmField protected var v = 1 }
open class Base<T> { companion object : V() }
open class Both<T> : V() { companion object : V() }
// FILE: Main.kt
import lib.*
class First : Base<Int>() {
    companion object : V() { fun own() = f() + v }
    fun f1() = Base.f()
    fun v1() = Base.v
    fun own1() = Companion.f()
}
class Second : Both<Int>() {
    fun f2() = Both.f()
    fun v2() { Both.v = 2 }
    fun own2() = f() + v
}
/** There is no accessor in the library, so these fail, but only when they run. */
fun attempt(f: () -> Any) = println(try { f() } catch (e: LinkageError) { e.javaClass.simpleName })
fun main() {
    println(First.own() + First().own1() + Second().own2())
    attempt { First().f1() }
    attempt { First().v1() }
    attempt { Second().f2() }
    attempt { Second().v2() }
}
