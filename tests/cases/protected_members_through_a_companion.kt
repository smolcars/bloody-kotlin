// CASE: of a generic superclass
open class Inherited {
    protected fun f() = 1
    protected var p = 1
    protected fun String.ext() = 2
    var half = 1
        protected set
    protected var String.q: Int
        get() = 4
        set(value) { println("set $value") }
    protected operator fun iterator() = listOf(1, 2).iterator()
    protected operator fun Int.iterator() = listOf(3).iterator()
    protected operator fun invoke(s: String) = s
    protected operator fun get(i: Int) = i
    protected operator fun set(i: Int, j: Int) { println("$i $j") }
    protected operator fun contains(i: Int) = i == 1
    protected operator fun compareTo(i: Int) = i
    protected operator fun unaryMinus() = 1
    protected operator fun not() = true
    protected operator fun rangeTo(i: Int) = i
    protected operator fun plusAssign(i: Int) { println("+= $i") }
    protected infix fun infix(i: Int) = i
    protected operator fun Int.component1() = 7
    protected operator fun String.getValue(t: Any?, p: Any?) = "got $this"
    protected operator fun String.setValue(t: Any?, p: Any?, v: String) { println("put $v") }
}
open class Base<T> { companion object : Inherited() }
class Sub : Base<Int>() {
    var delegated by "R"
    fun loops() { for (e in Base) println(e); for (e in 1) println(e) }
    fun operators() {
        println(Base("b")); println(Base[1]); Base[1] = 2; println(1 in Base); println(2 !in Base); println(Base < 1)
        println(-Base); println(!Base); println(Base..5); println(Base infix 1)
        Base += 1; Base[1]++; Base[1] += 2
    }
    fun properties() {
        p = 3; p++; Base.p += 2; println(p)
        half = 3; half++; Base.half += 2; println(Base.half)
        "".q = 5; "".q++; println("".q + "".ext() + f() + Base.f())
    }
    fun destructured() { val (x) = 1; println(x) }
    fun local() { var s by "S"; s = "T"; println(s) }
    fun values() {
        println(with(Base.Companion) { f() + "".ext() + "".q })
        val b = Base.Companion
        println(b.f() + b.p + Base.let { it.f() })
        b.half = 9; b[2] = 3; println(b.half)
    }
}
fun main() {
    val s = Sub()
    s.loops(); s.operators(); s.properties(); s.destructured(); s.delegated = "x"; println(s.delegated); s.local(); s.values()
}
// CASE: an operator of the companion with plus
open class Inherited { protected operator fun plus(i: Int) = i }
open class Base<T> { companion object : Inherited() }
class Sub : Base<Int>() { fun f() = Base + 1 }
fun main() = println(Sub().f())
// CASE: outside of the subclasses of its class
abstract class Registry {
    protected fun f() = "f"
    protected val p = "p"
    protected var v = 1
    protected fun Any.ext() = "ext"
    protected val Any.q get() = "q"
    fun direct() = App.f() + App.p
    fun written(): Int { App.v += 1; App.v = App.v + 2; return App.v }
    fun generic() = Gen.f() + Gen.p
}
class App { companion object : Registry() }
class Gen<T> { companion object : Registry() }
class Report : Registry() { fun f(a: String) = App.ext() + App.q + a }
fun main() = println(App.direct() + App.written() + App.generic() + Report().f("!"))
// CASE: static ones of a library
// FILE: lib/Lib.kt
package lib
open class Base {
    companion object {
        @JvmStatic protected inline fun <reified T> nameOf() = T::class.java.name
        @JvmStatic protected inline fun plain(f: () -> Int) = f()
    }
}
open class Gen<T> {
    companion object {
        @get:JvmStatic protected val z = "z"
        protected var w = 1
            @JvmStatic get
            @JvmStatic set
        protected var v = 1
            @JvmStatic set
        protected var String.x: Int
            @JvmStatic get() = 5
            @JvmStatic set(value) { println("x $value") }
    }
}
// FILE: Main.kt
import lib.*
class Sub : Base() { fun f() = nameOf<String>(); fun g() = plain { 3 } }
class SubGen : Gen<Int>() {
    fun f() { w = 2; w += 1; v = 3; "".x = 4; println(z + w + "".x) }
}
fun main() { println(Sub().f()); println(Sub().g()); SubGen().f() }
// CASE: static ones of another package
// FILE: other/Lib.kt
package other
open class Gen<T> {
    companion object {
        @get:JvmStatic protected val z = "z"
        protected var w = 1
            @JvmStatic get
            @JvmStatic set
        protected var String.x: Int
            @JvmStatic get() = 5
            @JvmStatic set(value) { println("x $value") }
        @JvmStatic protected inline fun <reified T> nameOf() = T::class.java.name
        @JvmStatic protected fun f() = 8
    }
}
// FILE: Main.kt
import other.*
class Sub : Gen<Int>() { fun g() { w = 2; w += 1; "".x = 4; println(z + w + "".x + nameOf<String>() + f()) } }
fun main() = Sub().g()
// CASE: overridden on the way
open class First { protected open fun f() = 1; protected open val p = 1 }
open class Second : First() { override fun f() = 2; override val p = 2 }
open class Base<T> { companion object : Second() { override fun f() = 3 } }
open class Between : Base<Int>()
class Sub : Between() {
    fun a() = f() + p + Base.f()
    inner class Inner { fun b() = f() + Base.p }
}
class Alone { companion object : Second(); fun a() = f() + Alone.p }
interface I<T> { companion object : First() { protected fun g() = 5 } }
class C : I<Int> { fun a() = I.g() + I.f() }
fun main() = println("${Sub().a()} ${Sub().Inner().b()} ${Alone().a()} ${C().a()}")
// CASE: after a smart cast to it
open class V { protected open fun f() = 1; protected open val p = 1; protected var q = 1 }
class App {
    companion object : V() { override fun f() = 2; override val p = 2 }
    fun f(v: V) = if (v is Companion) v.f() + v.p else 0
}
class Other {
    companion object : V()
    fun f(v: V) = if (v is Companion) { v.q = 4; v.f() + v.p + v.q } else 0
}
fun main() = println("${App().f(App)} ${Other().f(Other)} ${App().f(Other)}")
