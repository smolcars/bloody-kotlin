// A setter takes a `Unit` as an object, though most values of that type never become one.
// CASE: of extensions and members
// FILE: Main.kt
interface I { var Int.v: Unit; var w: Unit }
class A : I {
    override var Int.v: Unit get() = Unit; set(v) { println("set v$this $v") }
    override var w: Unit = Unit; get() { println("get w"); return field } set(v) { println("set w $v"); field = v }
}
var String.top: Unit get() = println("get top $this")
    set(v) { println("set top $this $v") }
var plain: Unit get() = println("get plain")
    set(v) { println("set plain $v") }
var stored: Unit = Unit
class B { companion object { var String.c: Unit get() = Unit
    set(v) { println("c $this $v") } }
  private var Int.p: Unit get() = Unit
    set(v) { println("p $this $v") }
  fun f() { 1.p = Unit; val l = { 2.p = println("in lambda") }; l(); run { 3.p = Unit } } }
inline var Long.inl: Unit get() = Unit
    set(v) { println("inl $this $v") }
var <T> T.gen: Unit get() = Unit
    set(v) { println("gen $this $v") }
var Unit.onUnit: Unit get() = Unit
    set(v) { println("onUnit $this $v") }
var Int.orNull: Unit? get() = null
    set(v) { println("orNull $this $v") }
object O { operator fun get(i: Int): Unit {}; operator fun set(i: Int, v: Unit) { println("set $i $v") } }
class S { var s: Unit by D() ; var Int.d: Unit by D() ; fun f() { s = Unit; 1.d = Unit; s; 1.d } }
class D { operator fun getValue(a: Any?, p: Any?) { println("getValue") }; operator fun setValue(a: Any?, p: Any?, v: Unit) { println("setValue $v") } }
fun main() {
    with(A()) { 1.v = Unit; 2.v = println("side"); w = Unit; w }
    "a".top = Unit; "b".top = println("x"); plain = Unit; plain = println("y"); stored = Unit; stored = println("z"); println(stored)
    with(B) { "q".c = Unit }; B().f(); 1L.inl = Unit; 2L.inl = println("side"); 'c'.gen = Unit; Unit.onUnit = Unit; 1.orNull = Unit; 1.orNull = null; 1.orNull = println("n")
    O[1] = Unit; O[2] = println("o"); S().f()
    val r = ::stored; r.set(Unit); println(r.get()); val e = String::top; e.set("ref", Unit)
    val a: A? = A(); a?.w = Unit; a?.w = println("safe"); 5.apply { a?.run { v = Unit } }
}
// CASE: of delegates, super and objects, and operators
// FILE: Main.kt
import kotlin.reflect.KProperty
operator fun Unit.inc(): Unit = println("inc")
operator fun Unit.plus(i: Int): Unit = println("plus $i")
class D { operator fun getValue(a: Any?, p: KProperty<*>) { println("getValue") }; operator fun setValue(a: Any?, p: KProperty<*>, v: Unit) { println("setValue $v") } }
open class Base { open var b: Unit = Unit; set(v) { println("base $v"); field = v } }
class Sub : Base() { override var b: Unit get() = super.b
    set(v) { super.b = v; super.b = println("sub") } }
object Static { @JvmStatic var st: Unit = Unit; set(v) { println("static $v"); field = v }
    @JvmStatic var Int.ext: Unit get() = Unit
    set(v) { println("ext $this $v") } }
inline var Int.inl: Unit get() = println("get $this")
    set(v) { println("inl $this $v"); println(v) }
fun main() {
    var l: Unit by D()
    l = Unit
    l = println("local")
    var i: Unit = Unit
    i++
    i += 3
    val before = i++
    println(before)
    Sub().b = Unit
    Static.st = Unit
    Static.st = println("st")
    with(Static) { 1.ext = Unit; 2.ext = println("e") }
    1.inl = Unit
    2.inl = println("i")
    3.inl += 4
    var shared: Unit = Unit
    val f = { shared = println("shared"); shared }
    println(f())
    println(shared)
    val a = arrayOf(Unit)
    a[0] = println("a")
    println(a[0])
    var n: Unit? = null
    n = println("n")
    println(n)
}
