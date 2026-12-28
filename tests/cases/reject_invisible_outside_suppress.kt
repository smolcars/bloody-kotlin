// What `@Suppress("INVISIBLE_REFERENCE")` hides: the errors in the code that it stands on, and no others.
// CASE: declarations
// REJECT: cannot access
@Suppress("INVISIBLE_REFERENCE") fun inside(x: X) { x.f(); x.v; x.v = 3; pf(); pv; PO.q; PC().g(); val n: PC.N? = null; val a: PA = ""; X.z; val i: X.In? = null }
@Suppress("INVISIBLE_REFERENCE") fun references(x: X) { val a = PC::g; val b = ::pf; val c = x::f }
fun member(x: X) = x.f()
fun property(x: X) = x.v
fun assigned(x: X) { x.v = 3 }
fun function() = pf()
fun global() = pv
fun objects() = PO.q
fun type() { val n: PC? = null }
fun nested() { val n: PC.N? = null }
fun alias() { val a: PA = "" }
fun companion() = X.z
fun reference() { val b = ::pf }
@Suppress("INVISIBLE_REFERENCE") val inferred = pf()
val outside = pf()
@Suppress("INVISIBLE_REFERENCE") @PAnn fun annotated() {}
@PAnn @Suppress("INVISIBLE_REFERENCE") fun annotatedBefore() {}
@PAnn fun annotatedOutside() {}
@Suppress("INVISIBLE_REFERENCE") class S1 : Base(1)
class S2 : Base(1)
@Suppress("INVISIBLE_REFERENCE") class S3 : Base { constructor() : super(1) }
class S4 : Base { constructor() : super(1) }
class S5 @Suppress("INVISIBLE_REFERENCE") constructor(a: Int = pf()) : Base("")
class S6(
    @Suppress("INVISIBLE_REFERENCE") val a: Int = pf(),
    val b: Int = pf(),
) : Base("")
class S7 {
    @Suppress("INVISIBLE_REFERENCE") val a = pf()
    val b @Suppress("INVISIBLE_REFERENCE") get() = pf()
    val c get() = pf()
    @Suppress("INVISIBLE_REFERENCE") val d by lazy { pf() }
    val e by lazy { pf() }
    @Suppress("INVISIBLE_REFERENCE") companion object { val g = pf() }
    @Suppress("INVISIBLE_REFERENCE") constructor(i: Int) { pf() }
    init { pf() }
}
@Suppress("INVISIBLE_REFERENCE")
fun several(): Int {
    pf()
    return pf()
}
fun after() = pf()
@Suppress("INVISIBLE_REFERENCE") enum class E1(val a: Int) { A(pf()), B(pf()) }
enum class E2(val a: Int) {
    @Suppress("INVISIBLE_REFERENCE") A(pf()),
    B(pf()),
}
// FILE: Other.kt
class X { private fun f() = 1; private var v = 2; private class In; private companion object { val z = 1 } }
private class PC { fun g() = 1; class N }
private fun pf() = 1
private val pv = 2
private typealias PA = String
private object PO { val q = 1 }
private annotation class PAnn
open class Base private constructor(i: Int) { constructor(s: String) : this(1) }
// CASE: statements and expressions
// REJECT: cannot access
fun code(l: List<Int>) {
    @Suppress("INVISIBLE_REFERENCE")
    for (i in l) { pf() }
    @Suppress("INVISIBLE_REFERENCE")
    if (pf() == 1) { pf() } else { pv }
    pf()
    val x = l.map { @Suppress("INVISIBLE_REFERENCE") pf() }
    var y = 1
    @Suppress("INVISIBLE_REFERENCE")
    y = pf()
    y = pf()
    @Suppress("INVISIBLE_REFERENCE") val a = pv
    val b = pv
    @Suppress("INVISIBLE_REFERENCE") run { pf() }
    run { pf() }
    @Suppress("INVISIBLE_REFERENCE") fun local() { pf() }
    class L {
        @Suppress("INVISIBLE_REFERENCE") fun g() = pf()
        fun h() = pf()
    }
}
// FILE: Other.kt
private fun pf() = 1
private val pv = 2
// CASE: the name of the error
// REJECT: cannot access
const val NAME = "INVISIBLE_REFERENCE"
@Suppress("INVISIBLE_" + "REFERENCE") fun sum() = pf()
@Suppress(NAME) fun constant() = pf()
@Suppress("invisible_reference") fun otherCase() = pf()
@Suppress("UNUSED", "INVISIBLE_REFERENCE") fun second() = pf()
@Suppress("INVISIBLE_MEMBER") fun member() = pf()
@Suppress("UNUSED") fun other() = pf()
fun none() = pf()
@Suppress("INVISIBLE_REFERENCE") fun inString() = "${pf()} ${pf()}"
@Suppress("INVISIBLE_REFERENCE") val getter get() = "${pf()} ${pf()}"
fun stringOutside() = "${pf()}"
// FILE: Other.kt
private fun pf() = 1
// CASE: INVISIBLE_MEMBER for the file
// REJECT: cannot access
@file:Suppress("INVISIBLE_MEMBER")
fun f() = pf()
// FILE: Other.kt
private fun pf() = 1
// CASE: a constant for the file
// REJECT: unresolved
@file:Suppress(NAME)
const val NAME = "INVISIBLE_REFERENCE"
fun f() = pf()
fun g() = missing()
// FILE: Other.kt
private fun pf() = 1
// CASE: setters
// REJECT: the setter is private
@Suppress("INVISIBLE_REFERENCE") fun f(x: X) { x.w = 4 }
@Suppress("INVISIBLE_REFERENCE") fun h(x: X) { x.v = 4 }
// FILE: Other.kt
class X { var w = 3; private set; private var v = 2 }
// CASE: a library
// REJECT: hiddenFun
// REJECT: Hidden
// REJECT: Open
import l.*
@Suppress("INVISIBLE_REFERENCE") fun inside() { hiddenFun(); Open(1); Hidden().g(); val h: Hidden? = null; 1.hiddenExtension() }
fun function() { hiddenFun() }
fun constructor() { Open(1) }
fun type() { val h: Hidden? = null }
fun called() { Hidden() }
@Suppress("INVISIBLE_REFERENCE") fun again() { hiddenFun(); Hidden() }
@Suppress("INVISIBLE_MEMBER") fun member() { hiddenFun() }
// FILE: lib/Lib.kt
package l
internal class Hidden { fun g() = 2 }
internal fun hiddenFun() = 3
internal fun Int.hiddenExtension() = this
class Open internal constructor(val a: Int)
// CASE: names found by other code before
// REJECT: hiddenExtension
// REJECT: hiddenFun
import l.*
fun before() { hiddenFun() }
fun extensionBefore() { 1.hiddenExtension() }
@Suppress("INVISIBLE_REFERENCE") fun inside() { hiddenFun(); 1.hiddenExtension() }
fun after() { hiddenFun() }
fun extensionAfter() { 1.hiddenExtension() }
// FILE: lib/Lib.kt
package l
internal fun hiddenFun() = 3
internal fun Int.hiddenExtension() = this
// CASE: a constant that a class inherits
// REJECT: cannot access
const val N = "INVISIBLE_REFERENCE"
class C : B() { @Suppress(N) class D : H() { fun f() = pf() } }
open class B : A()
open class A { companion object { const val N = "UNUSED" } }
open class H
// FILE: Other.kt
private fun pf() = 1
// CASE: a function that suppressed code calls
// REJECT: cannot access
@Suppress("INVISIBLE_REFERENCE") fun first() = second()
fun second() = pf()
// FILE: Other.kt
private fun pf() = 1
// CASE: an internal class of a library in the file's package, and two imports
// REJECT: X
package p
import q.*
import r.*
fun make() { X() }
fun type(x: X) = x
// FILE: lib/p/P.kt
package p
internal class X
// FILE: lib/q/Q.kt
package q
class X
// FILE: lib/r/R.kt
package r
class X
// CASE: internal classes of several packages
// REJECT: X
package p
import q.*
@Suppress("INVISIBLE_REFERENCE") fun make() { X() }
@Suppress("INVISIBLE_REFERENCE") fun type(x: X) = x
// FILE: lib/p/P.kt
package p
internal class X
// FILE: lib/q/Q.kt
package q
internal class X
