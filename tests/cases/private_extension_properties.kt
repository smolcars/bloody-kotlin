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
