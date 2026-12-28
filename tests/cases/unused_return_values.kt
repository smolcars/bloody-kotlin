// LIBRARY OPTIONS: -Xreturn-value-checker=check
// MESSAGES: -Xreturn-value-checker=check
// FILE: lib/must.kt
@file:MustUseReturnValues
package lib
class C(val x: Int) {
    var y = 1
    fun f() = 1
    @IgnorableReturnValue fun g() = 1
    override fun toString() = "C"
    constructor() : this(1)
}
data class D(val a: Int)
enum class E { A }
fun top() = 1
val prop = 1
interface I { @IgnorableReturnValue fun i(): Int; fun j(): Int }
// FILE: lib/plain.kt
package lib
fun plain() = 1
class P { fun p() = 1 }
// FILE: Main.kt
import lib.*
fun main() {
    val c = C()
    C(1)
    c.x
    c.y
    c.f()
    c.g()
    c.toString()
    D(1)
    D(1).copy()
    D(1).component1()
    D(1).hashCode()
    E.A
    top()
    prop
    plain()
    P().p()
    listOf(1).forEach { top() }
}
class K : I { override fun i() = 1; override fun j() = 2 }
