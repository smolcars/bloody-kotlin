// CASE: reads and writes
open class P
class R : P() { fun own() { x = x; this.x = this.x } }
var P.x: String get() = "P"; set(v) { println("parent $v") }
var R.x: String get() = "R"; @Deprecated("", level = DeprecationLevel.HIDDEN) set(v) { println("R $v") }
fun main() {
    val r = R()
    with(r) { x = "1"; println(x); this.x = "2" }
    r.x = "3"
    r.x = r.x
    r.own()
    val n: R? = r
    n?.apply { x = "5" }
    (r as R?)?.let { it.x = "6" }
    val f: (String) -> Unit = { v -> r.x = v }
    f("7")
    r.run { if (x == "R") x = "8" else x = "9" }
}
// CASE: reads and writes of a library
// FILE: lib/Lib.kt
package lib
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
// FILE: Main.kt
import lib.*
fun main() {
    val n: R? = R()
    n?.apply { x = 2; this.x = 3 }
    listOf(R()).forEach { it.x = it.x + 1 }
    (R() as R?)?.let { it.x = 5 }
    val f: (Int) -> Unit = { v -> R().x = v }
    f(6)
}
// CASE: the assigned value gets the type of the property that is written
open class P
class R : P()
var P.list: List<Int> get() = listOf(1); set(v) { println("P $v") }
var R.list: List<String> get() = listOf("R"); @Deprecated("", level = DeprecationLevel.HIDDEN) set(v) { println("R $v") }
var P.map: (Int) -> Any get() = { it }; set(v) { println("P ${v(1)}") }
var R.map: (String) -> Any get() = { it }; @Deprecated("", level = DeprecationLevel.HIDDEN) set(v) { println("R ${v("")}") }
var P.any: Long? get() = 1; set(v) { println("P $v") }
var R.any: Int get() = 2; @Deprecated("", level = DeprecationLevel.HIDDEN) set(v) { println("R $v") }
fun main() {
    val r = R()
    r.list = emptyList()
    r.list = buildList { add(3); addAll(r.list.map { it.length }) }
    with(r) { map = { it + 1 }; any = 4; any = null }
    r.map = { v -> if (v > 0) r.map("s") else v }
    r.any = if (r.any == 2) 5 else null
}
// CASE: references keep the property they name
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() {
    val r = R()
    r::x.set(1)
    R::x.set(r, 2)
    println(R::x.get(r))
    with(r) { ::x.set(4) }
    var d by r::x
    d = 5
}
// CASE: another annotation class with the name
// FILE: a.kt
package a
annotation class Deprecated(val m: String, val level: DeprecationLevel)
open class P
open class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
// FILE: Main.kt
import a.*
fun main() { with(R()) { x = 1; x += 2; println(x++) } }
// CASE: an annotation class with the name that only its file sees
// FILE: a.kt
package a
enum class DeprecationLevel { HIDDEN }
annotation class Deprecated(val m: String, val level: DeprecationLevel)
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
// FILE: Main.kt
import a.P
import a.R
import a.x
fun main() { with(R()) { x = 3 } }
// CASE: a hidden member of a receiver that may be null
// FILE: lib/Lib.kt
package lib
open class C {
    @Deprecated("", level = DeprecationLevel.HIDDEN) var Int.a: Int
        get() = 1
        @Deprecated("") set(v) { println("C.a $v") }
    var Int.b: Int
        @Deprecated("", level = DeprecationLevel.HIDDEN) get() = 1
        set(v) { println("C.b $v") }
}
// FILE: Main.kt
import lib.*
var Int.a: Int get() = 70; set(v) { println("a $v") }
var Int.b: Int get() = 70; set(v) { println("b $v") }
fun main() { with(null as C?) { 1.a = 3; println(1.a); with(1) { b = 4 } } }
// CASE: a class that delegates to an interface with a hidden property
interface I {
    @Deprecated("", level = DeprecationLevel.HIDDEN) var Int.x: Int
    @set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:Deprecated("", level = DeprecationLevel.HIDDEN) var Int.y: Int
}
@Suppress("OVERRIDE_DEPRECATION") class E : I {
    override var Int.x: Int get() = 2; set(v) { println("E.x $v") }
    override var Int.y: Int get() = 2; set(v) { println("E.y $v") }
}
class D(i: I) : I by i
var Int.x: Int get() = 1; set(v) { println("x $v") }
fun main() { with(D(E())) { 1.x = 3; with(1) { x = 4 } } }
// CASE: no other setter
// NAMES:
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println(v) }
fun main() {
    val r = R()
    with(r) { B = "1" }
    r.B = "2"
    println(r.B)
}
// CASE: a val before another var
// NAMES:
open class P
class R : P()
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 1; set(v) {}
val P.B: Int get() = 2
var Any.B: Int get() = 3; set(v) {}
fun f(r: R) { r.B = 1; with(r) { B = 2 } }
// CASE: the setter takes another type
// NAMES:
open class Parent
class R : Parent()
var Parent.B: Int get() = 1; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println(v) }
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: an error beside an assignment that isn't supported
// NAMES:
interface I
interface J
class M : I, J
var <T> T.p: Int where T : J, T : I
    get() = 1
    set(v) { println("both") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var J.p: Int get() = 2; set(v) { println("J") }
var Any.p: Int get() = 3; set(v) { println("any") }
fun f(a: Any) {
    if (a is I) {
        var t: Any = a
        if (t is J) with(t) { p = 1 }
    }
}
fun main() { f(M()) }
// CASE: files of one package
// FILE: p/A.kt
package p
open class Q
open class P : Q()
class R : P()
var Q.x: Int get() = 1; set(v) { println("Q $v") }
// FILE: p/B.kt
package p
var P.x: Int get() = 2; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 3; set(v) { println("R $v") }
// FILE: Main.kt
import p.*
import p.x
fun main() { R().x = R().x; with(R()) { x = x; 1.run { this@with.x = 4 } } }
// CASE: an update assigns the property that it reads
// NAMES:
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { with(R()) { x += 1; x++ } }
// CASE: an operator that assigns nothing
class Box(val name: String) { operator fun plusAssign(n: Int) { println("$name += $n") } }
open class P
class R : P()
val list = mutableListOf(1, 2)
var P.x: Box get() = Box("P"); set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Box get() = Box("R"); set(v) { println("R $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.y: MutableList<Int> get() = list; set(v) { println("R $v") }
fun main() {
    with(R()) { x += 1; y += 5; y[0] = 7; y[1] += 3; y[1]++ }
    println(list)
}
// CASE: updates whose operators have errors
// NAMES:
class Box { operator fun plusAssign(n: Int) {} }
class Both { operator fun plus(n: Int) = this; operator fun plusAssign(n: Int) {} }
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Box get() = Box(); set(v) { println("R $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.y: Both get() = Both(); set(v) { println("R $v") }
fun main() { with(R()) { x += "a"; y += 1; y += nope } }
// CASE: other names of the annotation and its level
// FILE: a.kt
import kotlin.Deprecated as Old
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Old("", level = kotlin.DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
// FILE: b.kt
import kotlin.DeprecationLevel.WARNING as HIDDEN
var P.y: Int get() = 1; set(v) { println("P.y $v") }
@set:Deprecated("", level = HIDDEN) var R.y: Int get() = 2; set(v) { println("R.y $v") }
// FILE: Main.kt
fun main() { R().x = 3; R().y = 4; with(R()) { x = 5; y = 6 } }
// CASE: values of several kinds of classes
interface P
@JvmInline value class V(val n: Int) : P
object O : P
class C { companion object : P { fun f() { z = 1; this.z = 2 } } }
typealias A = C.Companion
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var V.x: Int get() = 2; set(v) { println("V $v") }
var P.y: Int get() = 1; set(v) { println("P.y $v") }
var P.z: Int get() = 1; set(v) { println("P.z $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var O.y: Int get() = 2; set(v) { println("O $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var A.z: Int get() = 2; set(v) { println("C $v") }
fun main() { V(1).x = 1; with(V(1)) { x = 2 }; O.y = 3; with(O) { y = 4 }; C.z = 5; with(C) { z = 6 }; C.f() }
// CASE: generic properties of a library
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
// FILE: lib/Lib.kt
package lib
open class P
class R : P()
var <T : P> T.x: String get() = "g"; set(v) { println("T $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: String get() = "r"; set(v) { println("R $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var <T> List<T>.y: Int get() = 1; set(v) { println("L $v") }
var Any.y: Int get() = 2; set(v) { println("A $v") }
// FILE: Main.kt
import lib.*
fun main() { R().x = "1"; with(R()) { x = "2" }; listOf(1).y = 3; with(listOf("")) { y = 4 } }
// CASE: alias and star
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
// FILE: api/Types.kt
package api
open class Parent
class R : Parent()
// FILE: one/One.kt
package one
import api.*
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.C: String get() = "read"; set(v) { println("hidden $v") }
// FILE: two/Two.kt
package two
import api.*
var Parent.B: String get() = "other"; set(v) { println("write $v") }
// FILE: Main.kt
import api.R
import one.C as B
import two.*
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: stars from source and library
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
// FILE: lib/Lib.kt
package lib
open class Base
open class Parent : Base()
class R : Parent()
var Parent.B: String get() = "lib"; set(v) { println("parent $v") }
var Base.C: String get() = "lib"; set(v) { println("base $v") }
// FILE: src/Other.kt
package other
import lib.*
var Base.B: String get() = "src"; set(v) { println("base $v") }
var Parent.C: String get() = "src"; set(v) { println("parent $v") }
// FILE: Main.kt
import lib.*
import other.*
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "B"; set(v) { println("hidden $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.C: String get() = "C"; set(v) { println("hidden $v") }
fun main() { val r = R(); r.B = r.B; r.C = r.C; with(r) { B = B; C = C } }
// CASE: a variable instead of the property
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
class R
class C { var B: Int = 42 }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 1; set(v) { println("hidden") }
var B: Int = 0
fun main() { val c = C(); with(c) { with(R()) { B = B } }; println(c.B); println(B) }
// CASE: a library's property in the package of the program
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
// FILE: lib/Lib.kt
package demo
open class P
open class Q : P()
class R : Q()
var Q.x: Int get() = 2; set(v) { println("Q $v") }
// FILE: Main.kt
package demo
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 3; set(v) { println("R $v") }
fun main() { R().x = 5; with(R()) { x = 6 } }
// CASE: two packages
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
// FILE: p/A.kt
package p
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
// FILE: q/B.kt
package q
import p.*
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
// FILE: Main.kt
import p.*
import q.*
fun main() { with(R()) { x = 3 } }
// CASE: a receiver farther out
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { with(R()) { with("") { x = 3 } } }
// CASE: a class that may have subclasses
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
open class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { R().x = 3 }
// CASE: a marker of the next property
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
@RequiresOptIn annotation class E
open class P
class R : P()
@E var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
@OptIn(E::class) fun main() { R().x = 3 }
// CASE: a marker of the next property that the code does not opt in to
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
@RequiresOptIn annotation class E
open class P
class R : P()
@set:E var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { R().x = 3 }
// CASE: two alternatives
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
interface I
interface J
class R : I, J
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 1; set(v) {}
var I.B: Int get() = 2; set(v) {}
var J.B: Int get() = 3; set(v) {}
fun f(r: R) { r.B = 1; with(r) { B = 2 } }
// CASE: a smart cast that an inferred type loses
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
interface P
interface S
class R : P, S
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var P.y: Int @JvmName("a") get() = 1; @JvmName("b") set(v) { println("P $v") }
var S.y: Int @JvmName("c") get() = 2; @JvmName("d") set(v) { println("S $v") }
var Any.y: Int @JvmName("e") get() = 3; @JvmName("f") set(v) { println("Any $v") }
fun g(r: Any) = run { require(r is S); var t: Any = r; t }
fun main() { val u = g(R()); if (u is P) u.y = 1 }
// CASE: a smart cast that the inferred type of a property loses
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
interface P
interface S
class R : P, S
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var P.y: Int @JvmName("a") get() = 1; @JvmName("b") set(v) { println("P $v") }
var S.y: Int @JvmName("c") get() = 2; @JvmName("d") set(v) { println("S $v") }
var Any.y: Int @JvmName("e") get() = 3; @JvmName("f") set(v) { println("Any $v") }
class C(r: Any) {
    fun f() { val u = z; if (u is P) u.y = 1 }
    val z = run { require(r is S); var t: Any = r; t }
}
fun main() { C(R()).f() }
// CASE: an array as a Serializable
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
import java.io.Serializable
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var IntArray.y: Int @JvmName("a") get() = 1; @JvmName("b") set(v) { println("array $v") }
var Serializable.y: Int @JvmName("c") get() = 2; @JvmName("d") set(v) { println("Serializable $v") }
var Any.y: Int @JvmName("e") get() = 3; @JvmName("f") set(v) { println("Any $v") }
fun main() { intArrayOf(1).y = 1 }
// CASE: a suspend function as a Function
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var (suspend () -> Unit).y: Int @JvmName("a") get() = 1; @JvmName("b") set(v) { println("suspend $v") }
var Function<*>.y: Int @JvmName("c") get() = 2; @JvmName("d") set(v) { println("Function $v") }
var Any.y: Int @JvmName("e") get() = 3; @JvmName("f") set(v) { println("Any $v") }
fun main() { val f: suspend () -> Unit = {}; f.y = 1 }
// CASE: after a parameter whose @Suppress ends too late
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.ERROR) var Any.p: Int get() = 2; set(v) { println(v) }
fun f(@Suppress("DEPRECATION_ERROR") x: Int) { "".p = x }
// CASE: after a local function whose @Suppress ends too late
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.ERROR) var Any.p: Int get() = 2; set(v) { println(v) }
fun f() { @Suppress("DEPRECATION_ERROR") fun g() {}; "".p = 3 }
// CASE: a projected receiver
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class B<T>(var v: T)
class D<T>(v: T) : B<T>(v)
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var <T> D<T>.y: T @JvmName("a") get() = v; @JvmName("b") set(x) { v = x }
var <T> B<T>.y: T get() = v; set(x) { v = x }
fun f(d: D<in Int>) { d.y = "s" }
fun main() { val d = D<Int>(1); f(d); println(d.v + 1) }
// CASE: an operator whose @Suppress ends too late
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int get() = 1; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.ERROR) var Any.p: Int get() = 2; set(v) { println(v) }
fun f() {
    @Suppress("DEPRECATION_ERROR") 1 to
        run { "".p = 3 }
}
// CASE: a @Suppress that ends too late
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun f(@Suppress("ASSIGNMENT_TYPE_MISMATCH") a: Int) { R().x = "" }
// CASE: a smart cast
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun f(a: Any) { if (a is R) a.x = 1 }
fun g(a: Any) { if (a is R?) a?.x = 2 }
fun h(a: R?) { if (a != null) a.x = 3 }
fun main() { f(R()); g(R()); h(R()) }
// CASE: a property for a class of the JDK
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
class R : RuntimeException()
var java.io.Serializable.x: Int @JvmName("a") get() = 1; @JvmName("b") set(v) { println("Serializable $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int @JvmName("c") get() = 2; @JvmName("d") set(v) { println("R $v") }
var Any.x: Int @JvmName("e") get() = 3; @JvmName("f") set(v) { println("Any $v") }
fun main() { R().x = 3 }
// CASE: a property that overload resolution puts last
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
open class P
class R : P()
@kotlin.internal.LowPriorityInOverloadResolution var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
var Any.x: Int get() = 3; set(v) { println("Any $v") }
fun main() { R().x = 3 }
// CASE: a safe call
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val n: R? = R(); n?.x = 1 }
// CASE: a safe call after a label
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val n: R? = R(); l@ n?.x = 1 }
// CASE: a safe call after an annotation
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val n: R? = R(); @Suppress("UNCHECKED_CAST") n?.x = 1 }
// CASE: type arguments of the property
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { R().x<Int> = 1 }
// CASE: type arguments of the property in an update
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { R().x = 1; P().x<Int> += 1 }
// CASE: a marker of the hidden property, which is read
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
@RequiresOptIn annotation class E
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@E @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val r = R(); r.x = 1; println(r.x) }
// CASE: a marker of the property with the value
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
@RequiresOptIn annotation class E
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
@E val P.r: R by lazy { R() }
fun main() { P().r.x = 1 }
// CASE: a marker in a local class
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
@RequiresOptIn annotation class E
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val o = object { @E val P.r: R get() = R() }; with(o) { P().r.x = 1 } }
// CASE: a property of a newer version
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
@SinceKotlin("9.9") val P.w: Int get() = 1
fun main() { R().x = P().w }
// CASE: another property that is invalid
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
const val P.w: Int get() = 1; fun main() { R().x = 1 }
// CASE: a setter with an invalid parameter
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
var P.w: () -> Int get() = { 1 }; set(crossinline v) {}; fun main() { R().x = 1 }
// CASE: an update where all errors are suppressed
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
@Suppress("errors") fun main() { with(R()) { x += 1; x++ } }
// CASE: an ambiguous reference to the property
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun R.x(): Int = 3
fun take(f: () -> Int) { println(f()) }
fun main() { val r = R(); r.x = 1; take(r::x) }
// CASE: a reference to the property
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val r = R(); with(r) { x = 3; ::x.set(4) } }
// CASE: a reference to the property in another file
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
// FILE: a.kt
fun get(r: R): Int = (r::x).get()
// FILE: b.kt
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val r = R(); r.x = 1; println(get(r)) }
// CASE: a reference to the property by another name
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
// FILE: a.kt
package a
import b.R
import b.x as y
fun of(r: R) = (r::y).get()
// FILE: b.kt
package b
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val r = R(); r.x = 1; println(a.of(r)) }
// CASE: an ambiguous reference to the property in another file
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
// OTHER LINES: we miss the error of the reference
// FILE: a.kt
fun take(f: () -> Int) { println(f()) }
fun of(r: R) = take(r::x)
// FILE: b.kt
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun R.x(): Int = 3
fun main() { val r = R(); r.x = 1; of(r) }
// CASE: type arguments of the property in another file
// REJECT: the setter of this property is hidden, and kc isn't sure which other property is assigned
// OTHER LINES: we miss the error of the type arguments
// FILE: a.kt
fun add(p: P) { p.x<Int> += 1 }
// FILE: b.kt
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { val r = R(); r.x = 1; add(r) }
// CASE: an error in another file that its @Suppress leaves out
// UNSUPPORTED: the setter of this property is hidden, and kc isn't sure which other property is assigned
// FILE: a.kt
@Suppress("UNSAFE_CALL") fun length(s: String?): Int = s.length
// FILE: b.kt
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
fun main() { R().x = 1 }
// CASE: a reference to another property
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println("R $v") }
val R.y: Int get() = 3
fun main() { val r = R(); r.x = 1; println((r::y).get()) }
