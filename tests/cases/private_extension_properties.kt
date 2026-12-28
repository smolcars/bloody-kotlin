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

// CASE: private and protected extensions of a receiver with a smart cast
open class A(val n: String) {
    private val Int.q get() = n
    private fun Int.f() = n
    protected open val Int.r get() = "A.r"
    protected open fun Int.s() = "A.s"
    var last = ""
    private var Int.w: String get() = n; set(v) { last = v }
    fun g(a: A) = with(a) { if (this is B) 1.q + 1.f() + 1.r + 1.s() else "" }
    fun h(a: A) = with(a) { if (this is B) { 1.w = "x"; last } else "" }
    class Nested { fun g(a: A) = with(a) { if (this is B) 1.q + 1.f() else "" } }
}
class B : A("b") { override val Int.r get() = "B.r"; override fun Int.s() = "B.s" }
fun main() {
    println(A("outer").g(B()))
    println(A("outer").h(B()))
    println(A.Nested().g(B()))
}

// CASE: protected extensions of another receiver
open class C(val n: String) {
    protected fun Int.p() = n
    protected open fun Int.o() = n
}
class Sub : C("sub") {
    fun m(c: C) = with(c) { 1.p() }
    override fun Int.o() = "Sub.o"
    fun o(c: C) = with(c) { 1.o() }
}
open class A { protected open fun Int.s() = "A"; fun f(b: B) = with(b) { 1.s() } }
class B : A() { override fun Int.s() = "B" }
class Other { fun Int.p() = "other"; fun f(c: C) = with(c) { 1.p() } }
fun main() {
    println(Sub().m(C("other")))
    println(Sub().o(C("other")))
    println(A().f(B()))
    println(Other().f(C("c")))
}

// CASE: protected and private extensions that nothing takes the place of
// NAMES:
open class S { protected fun Int.p() = 1; private fun Int.q() = 1 }
class N : S() { class Nested { fun S.f() = 1.p(); fun S.g() = 1.q() } }
class M : S() { fun S.f() = 1.p(); fun S.g() = 1.q() }
fun S.f() = 1.p() + 1.q()
fun main() {}

// CASE: setters that take their visibility from an override that has none
// NAMES:
fun C.f() { 1.p = 3 }
fun D.g() { 1.p = 3 }
class D : C() { override var Int.p: Int get() = 3; set(v) {} }
open class C : B() { override var Int.p: Int get() = 3; set(v) {} }
open class B : A() { override var Int.p: Int get() = 2; set(v) {} }
open class A { open var Int.p: Int get() = 1; protected set(v) {} }
fun main() {}

// CASE: calls behind hidden extension properties
class K { fun invoked(x: Int) = "member"; fun f() = with(1) { invoked(2) } }
val called: Int.(Int) -> Int = { this + it }
fun main() {
    println(K().f())
    println(1.called(2))
}
// FILE: own/P.kt
private val Any.invoked: (Int) -> String get() = { "hidden" }
private val Int.called: (Int) -> Int get() = { it + 1 }

// CASE: calls of the values of hidden extension properties
// NAMES:
fun Int.f() = invoked(2)
fun g() = 1.called(2)
fun h() = 1.plain(2)
fun Int.i() = plain(2)
fun j() = 1.invoked { 2 }
fun A.k() = 1.own(2) + 1.prot(2)
open class A { private val Int.own: (Int) -> Int get() = { it + 1 }; protected val Int.prot: (Int) -> Int get() = { it + 1 } }
class B : A() { fun f() = 1.own(2); fun g() = 1.prot(3) }
fun main() {}
// FILE: own/P.kt
private val Any.invoked: (Int) -> String get() = { "hidden" }
private val Int.called: (Int) -> Int get() = { it + 1 }
private val Int.plain: Int get() = 1

// CASE: lambdas that don't use a hidden member
open class A { private val Any.title get() = "hidden" }
val title = "top"
class B : A() { fun f(): () -> String = { title } }
fun main() {
    val b = B()
    println(b.f() === b.f())
    println(b.f()())
}

// CASE: extensions that a companion object inherits
// NAMES:
open class Base { protected val Int.p get() = 1; protected fun Int.q() = 1 }
open class A { companion object : Base() }
class Sub : A() { fun f() = 1.p; fun g() = 1.q() }
fun main() {}

// CASE: hidden extension properties in a file that sees everything
// NAMES:
@file:Suppress("INVISIBLE_REFERENCE")
fun f(h: H) = with(h) { 1.x }
open class P { protected val Int.p get() = 1; protected fun Int.q() = 1 }
fun g(p: P) = with(p) { 1.p + 1.q() }
class Q : P() { fun g(p: P) = with(p) { 1.p + 1.q() } }
fun main() {}
// FILE: own/H.kt
class H { private val Int.x get() = 1 }
