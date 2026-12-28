// An extension property that the code can't see was used all the same, and the program then failed with a NoSuchMethodError.
// CASE: extension properties that the code can't see
// NAMES:
import p.*
import p.top
import p.settable
fun f1() = with(Ob) { 1.property }
fun f2() = 1.top
fun f3() = 1.settable
fun f4() { 1.settable = 2 }
fun f5(c: C) = with(c) { 1.inC }
fun f8() = with(Ob) { 1.settable }
fun f9() { with(Ob) { 1.settable = 3 } }
class Sub : C() { fun m() = 1.inC; fun n() = 1.prot }
fun f10(c: C) = with(c) { 1.prot }
fun f11() = with(Ob) { 1.own }
fun Int.f12() = top
fun f13() = 1.called(2)
fun f14(x: Int?) = x?.top
fun f15() = 1.samePackage
@Suppress("NOTHING_TO_INLINE") inline fun f16() = 1.mine
private val Int.mine get() = 1
// FILE: own/P.kt
package p
object Ob {
    private val Int.property get() = 1
    var Int.settable get() = 1; private set(v) {}
    val Int.own get() = 1
    private val String.own get() = 1
}
private val Int.top get() = 1
private val Int.called: (Int) -> Int get() = { it }
var Int.settable get() = 1
    private set(v) {}
open class C { private val Int.inC get() = 1; protected val Int.prot get() = 1 }
// FILE: own/Q.kt
private val Int.samePackage get() = 1

// CASE: a reference to an extension property of another file with a value on its left
// REJECT: cannot access 'top': it is private in file
fun f() = 1::top
// FILE: own/P.kt
private val Int.top get() = 1

// CASE: a reference to an extension property of another file
// REJECT: cannot access 'top': it is private in file
fun f() = Int::top
// FILE: own/P.kt
private val Int.top get() = 1

// CASE: visible ones further out
import p.*
import q.*
private val Int.inFile get() = "the file's"
val Int.outer get() = "the package's"
class D : B() { fun f() = 1.outer }
fun main() {
    println(with(Ob) { 1.inFile })
    println(1.shadowed)
    println(D().f())
    println(Holder().f() + Holder.g())
}
class Holder {
    private val Int.own get() = "own"
    fun f() = 1.own
    companion object { private val Int.ofCompanion get() = " and the companion's"; fun g() = 1.ofCompanion }
}
// FILE: own/P.kt
package p
object Ob { private val Int.inFile get() = "Ob's" }
open class B { private val Int.outer get() = "B's" }
val Int.shadowed get() = "p's"
// FILE: own/Q.kt
package q
private val Int.shadowed get() = "q's"

// CASE: visible properties of another kind behind hidden ones
var title = "top"
var named = 5
fun invoked(x: Int) = "function $x"
class Screen {
    fun read() = title
    fun write() { title = "changed" }
    fun call() = invoked(1)
    fun readOfText() = with("") { named }
}
fun Screen.outside() = title + invoked(2)
fun main() {
    val screen = Screen()
    println(screen.read() + screen.outside())
    screen.write()
    println(screen.read() + screen.call() + screen.readOfText())
}
// FILE: own/P.kt
private var Any.title: String get() = "hidden"; set(v) {}
private val Any.invoked: (Int) -> String get() = { "hidden" }
private val String.named get() = 7

// CASE: members that the class of a receiver doesn't have or hides
open class C(val n: String) { protected val Int.p get() = n }
class Sub : C("sub") { fun m(c: C) = with(c) { 1.p } }
open class A(val n: String) {
    private val Int.q get() = n
    fun f(): String = object : A("inner") { fun g() = 1.q }.g()
    fun h(b: B) = with(b) { 1.q }
}
class B : A("b")
open class Shape { protected open val Int.r get() = "shape"; fun f(other: Square) = with(other) { 1.r } }
class Square : Shape() { override val Int.r get() = "square" }
fun main() {
    println(Sub().m(C("other")))
    println(A("outer").f() + A("outer").h(B()))
    println(Shape().f(Square()))
}

// CASE: protected ones on receivers of a superclass, and those of its companion
// NAMES:
open class C {
    protected var Int.p: Int get() = 1; set(v) {}
    var Int.s: Int get() = 1; protected set(v) {}
}
class Sub : C() {
    class Nested {
        fun m(c: C) = with(c) { 1.p }
        fun o(c: C) = with(c) { 1.s = 2 }
    }
    fun n(c: C) = with(c) { 1.p = 2 }
    fun o(c: C) = with(c) { 1.s = 2 }
}
open class A { open var Int.p get() = 1; protected set(v) {} }
class B : A() { override var Int.p get() = 2; set(v) {} }
fun f(b: B) = with(b) { 1.p = 3 }
open class WithCompanion {
    companion object {
        protected val Int.c get() = 1
        protected var Int.v get() = 1; set(x) {}
        var Int.w get() = 1; protected set(x) {}
        @JvmStatic protected val Int.j get() = 1
    }
}
class InSub : WithCompanion() {
    fun f() = 1.c
    fun g() { 1.v = 2 }
    fun h() { 1.w = 2 }
    fun i() = 1.j
}
fun main() {}

// CASE: hidden ones that are assigned
// NAMES:
fun f() { 1.q = 2 }
fun g() { 1.q += 2 }
fun h() { 1.q++ }
fun Int.i() { top = 2 }
fun Int.j() = top
fun Int.k() { top += 1 }
context(c: Int) fun l() = top
context(c: Int) fun m() { top = 2 }
fun main() {}
// FILE: own/P.kt
private var Int.q get() = 1; private set(v) {}
private var Int.top get() = 1; set(v) {}

// CASE: private extension functions of the class around a subclass
open class A(val n: String) {
    private fun Int.f() = n
    private fun Int.g(l: List<Int>) = n
    private fun String.g(l: List<Int>) = "String of $n"
    inner class In : A("inner") {
        fun a() = 1.f() + " " + with(1) { f() }
        fun b() = 1.g(listOf()) + " " + "".g(listOf())
    }
    fun o(): Any = object : A("object") { override fun toString() = 1.f() }
    fun p(b: B) = with(b) { 1.f() }
}
class B : A("B")
interface I { fun Int.h() = "I" }
open class H { private fun Int.h() = "H" }
class J : H(), I { fun a() = 1.h() }
fun main() {
    println(A("outer").In().a())
    println(A("outer").In().b())
    println(A("outer").o())
    println(A("outer").p(B()))
    println(J().a())
}

// CASE: private extensions of superclasses
// NAMES:
open class A(val n: String) {
    private fun Int.f() = n
    private val Int.p get() = n
    class Nested : A("nested") {
        fun a() = 1.f()
        fun b() = with(1) { f() }
        fun c(o: A) = with(o) { 1.f() + 1.p }
        fun d(o: Nested) = with(o) { 1.f() + 1.p }
        fun e() = 1.p
        fun g() = Int::p
        fun h() = with(1) { p }
        fun i() { 1.p = "" }
    }
}
class Sub : A("sub") {
    fun a() = 1.f()
    fun b() = with(1) { f() }
    fun e() = 1.p
    fun g() = Int::p
    fun h() = with(1) { p }
}
fun main() {}
