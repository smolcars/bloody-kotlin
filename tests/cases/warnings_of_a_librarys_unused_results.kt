// CASE: disabled
// NAMES: -Xreturn-value-checker=full
// LIBRARY OPTIONS: -Xreturn-value-checker=disable
// FILE: lib/Library.kt
package p
interface I { fun i(): Int }
class C(val x: Int) : I {
    var y = 1
    fun f() = 1
    override fun i() = 2
    override fun toString() = "C"
    constructor() : this(1)
}
data class D(val a: Int)
fun top() = 1
// FILE: Main.kt
import p.*
fun use(c: C, i: I, d: D) {
    C(1)
    c.f()
    c.i()
    c.toString()
    c.x
    c.y
    i.i()
    top()
    D(1)
    d.a
    d.component1()
    d.copy()
}
// CASE: as by default
// NAMES: -Xreturn-value-checker=full
// FILE: lib/Library.kt
package p
interface I { @IgnorableReturnValue fun i(): Int }
class C(val x: Int) : I {
    var y = 1
    fun f() = 1
    override fun i() = 2
    override fun toString() = "C"
    constructor() : this(1)
}
data class D(val a: Int)
fun top() = 1
// FILE: Main.kt
import p.*
fun use(c: C, i: I, d: D) {
    C(1)
    c.f()
    c.i()
    c.toString()
    c.x
    c.y
    i.i()
    top()
    D(1)
    d.a
    d.component1()
    d.copy()
}
// CASE: full
// NAMES: -Xreturn-value-checker=full
// LIBRARY OPTIONS: -Xreturn-value-checker=full
// FILE: lib/Library.kt
package p
interface I { @IgnorableReturnValue fun i(): Int }
class C(val x: Int) : I {
    var y = 1
    fun f() = 1
    override fun i() = 2
    override fun toString() = "C"
    constructor() : this(1)
}
data class D(val a: Int)
fun top() = 1
// FILE: Main.kt
import p.*
fun use(c: C, i: I, d: D) {
    C(1)
    c.f()
    c.i()
    c.toString()
    c.x
    c.y
    i.i()
    top()
    D(1)
    d.a
    d.component1()
    d.copy()
}
// CASE: asked for by the file
// NAMES: -Xreturn-value-checker=full
// FILE: lib/Library.kt
@file:MustUseReturnValues
package p
class C(val x: Int) {
    fun f() = 1
    @IgnorableReturnValue fun g() = 1
}
fun top() = 1
// FILE: Main.kt
import p.*
fun use(c: C) {
    C(1)
    c.f()
    c.g()
    c.x
    top()
}
