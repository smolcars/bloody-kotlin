// CASE: nullable scope has outer alternative
class R
class S { var R.x: Int get() = 1; set(v) { println("member") } }
var R.x: Int get() = 2; set(v) { println("top") }
fun main() { with(null as S?) { R().x = 1; println(R().x); with(R()) { x = 1; println(x) } } }
// CASE: visible setter with a lower level of deprecation
class R
@Deprecated("property", level = DeprecationLevel.ERROR)
@set:Deprecated("setter")
var Any.B: Int get() = 2; set(v) { println("parent $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) { println("hidden $v") }
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: a warning setter from a library
// FILE: lib/Lib.kt
package lib
class R
@Deprecated("property", level = DeprecationLevel.ERROR)
@set:Deprecated("setter")
var Any.B: Int get() = 2; set(v) { println("parent $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) { println("hidden $v") }
// FILE: Main.kt
import lib.*
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: updates check the property and both accessors
// NAMES:
// FILE: lib/Lib.kt
package lib
@Deprecated("property", level = DeprecationLevel.ERROR)
@get:Deprecated("getter")
@set:Deprecated("setter")
var String.p: Int get() = 2; set(v) { println(v) }
// FILE: Main.kt
import lib.*
fun main() { "".p++; with("") { p += 2 } }
// CASE: update on a source property
// NAMES:
@Deprecated("property", level = DeprecationLevel.ERROR)
@get:Deprecated("getter")
@set:Deprecated("setter")
var String.p: Int get() = 2; set(v) { println(v) }
fun main() { "".p++; with("") { p += 2 } }
// CASE: assignment after a hidden library extension falls back to a global
// FILE: lib/Lib.kt
package lib
@Deprecated("property", level = DeprecationLevel.ERROR)
@set:Deprecated("setter")
var B: Int = 5
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var String.B: Int get() = 1; set(v) { println("hidden $v") }
// FILE: Main.kt
import lib.*
fun main() { with("") { B = 7 }; println("ok") }
// CASE: an update has two different accessor errors at the same position
// NAMES:
@Deprecated("property")
@get:Deprecated("getter", level = DeprecationLevel.ERROR)
@set:Deprecated("setter", level = DeprecationLevel.ERROR)
var String.p: Int get() = 2; set(v) { println(v) }
fun main() { "".p++; with("") { p += 2 } }
// CASE: plusAssign reads a var without using its setter
@RequiresOptIn annotation class Marker
class Value { operator fun plusAssign(i: Int) { println(i) } }
class R { @set:Marker var v = Value() }
@set:Marker var R.x: Value get() = Value(); set(v) {}
fun main() { val r = R(); r.v += 1; r.x += 2; with(r) { v += 3; x += 4 } }
// CASE: an invalid setter annotation on a val still requires opt-in
// NAMES:
@RequiresOptIn annotation class Marker
class Value { operator fun plusAssign(i: Int) {} }
class R { @set:Marker val v = Value() }
@set:Marker val R.x get() = Value()
fun main() { val r = R(); r.v += 1; r.x += 2; with(r) { v += 3; x += 4 } }
// CASE: the read still uses the opt-in of the narrower extension
// NAMES:
@RequiresOptIn annotation class Experimental
open class P
class R : P()
var P.x: Int get() = 1; set(v) {}
@Experimental @set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.x: Int get() = 2; set(v) {}
fun main() { val r = R(); r.x = r.x; with(r) { x = x } }
// CASE: an update checks the property even when both accessors only warn
// NAMES:
open class A {
    @Deprecated("property", level = DeprecationLevel.ERROR)
    @get:Deprecated("read") @set:Deprecated("write")
    var b = 1
}
class B : A()
fun main() {
    val a = A()
    a.b++
    a.b += 1
    with(a) { b += 1 }
    B().b++
}
// CASE: an update of a top-level property checks its own level
// NAMES:
@Deprecated("property", level = DeprecationLevel.ERROR)
@get:Deprecated("read") @set:Deprecated("write")
var b = 1
fun main() { b++; b += 1 }
