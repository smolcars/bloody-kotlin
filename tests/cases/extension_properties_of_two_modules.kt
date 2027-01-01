// CASE: the source copy of a property in the same package
// FILE: lib/Lib.kt
package api
class R
var R.x: Int get() = 2; set(v) { println("library") }
val <T> List<T>.sizeCopy: Int get() = 2
// FILE: Main.kt
package api
var R.x: Int get() = 3; set(v) { println("source $v") }
val <U> List<U>.sizeCopy: Int get() = 3
fun main() {
    val r = R()
    r.x = r.x
    with(r) { x = x }
    println(R::x.get(r))
    println(listOf(1).sizeCopy)
}
// CASE: copies from a star import and an alias
// FILE: lib/Lib.kt
package api
class R
var R.x: Int get() = 2; set(v) { println("library") }
val R.y: Int get() = 2
// FILE: More.kt
package api
var R.x: Int get() = 3; set(v) { println("source $v") }
val R.y: Int get() = 3
// FILE: Main.kt
import api.*
import api.x as z
fun main() {
    val r = R()
    r.z = r.y
    with(r) { z = y }
    println(R::z.get(r))
}
// CASE: same receiver in two packages
// NAMES:
// FILE: lib/Lib.kt
package api
class R
var R.x: Int get() = 2; set(v) {}
// FILE: More.kt
package other
import api.R
var R.x: Int get() = 3; set(v) {}
// FILE: Main.kt
import api.*
import other.*
fun main() { R().x = 4; println(R().x) }
// CASE: callable values
// FILE: lib/Lib.kt
package api
open class P
class R : P()
val P.x: () -> Int get() = { 2 }
val P.y: (Int) -> Int get() = { it }
// FILE: Main.kt
package api
val R.x: () -> Int get() = { 3 }
val R.y: (Int) -> Int get() = { it + 1 }
fun main() {
    val r = R()
    println(r.x())
    println(r.y(4))
    println(r.y.invoke(4))
    with(r) { println(x()) }
}
// CASE: two declarations with a common alias
// NAMES:
// FILE: lib/Lib.kt
package api
class R
var R.x: Int get() = 2; set(v) {}
// FILE: More.kt
package api
var R.y: Int get() = 3; set(v) {}
// FILE: Main.kt
import api.R
import api.y as z
import api.x as z
fun main() { R().z = 4; with(R()) { z = 5 } }
// CASE: same property with a renamed library getter
// FILE: lib/Lib.kt
package api
class R
@get:JvmName("readX") var R.x: Int get() = 2; set(v) {}
// FILE: Main.kt
package api
var R.x: Int get() = 3; set(v) { println(v) }
fun main() { R().x = 4; with(R()) { x = 5 }; println(R().x) }
// CASE: explicit imports with indistinguishable function values
// UNSUPPORTED: invoking one of several extension properties with values of one type is not supported
// FILE: lib/Lib.kt
package api
open class P
class R : P()
val R.x: () -> Int get() = { 2 }
// FILE: Other.kt
package other
import api.P
val P.x: () -> Int get() = { 3 }
// FILE: Main.kt
import api.R
import other.x
import api.x
fun main() { println(R().x()) }
// CASE: two aliases with indistinguishable function values
// UNSUPPORTED: invoking one of several extension properties with values of one type is not supported
// FILE: lib/Lib.kt
package api
open class P
class R : P()
val P.a: () -> Int get() = { 2 }
// FILE: Other.kt
package other
import api.R
val R.b: () -> Int get() = { 3 }
// FILE: Main.kt
import api.R
import other.b as x
import api.a as x
fun main() { println(R().x()) }
// CASE: a call through one alias in a split package
// FILE: lib/Lib.kt
package api
open class P
class R : P()
val R.x: () -> Int get() = { 2 }
// FILE: Other.kt
package api
val P.x: () -> Int get() = { 3 }
// FILE: Main.kt
import api.R
import api.x as f
fun main() { with(R()) { println(f()) }; println(R().f.invoke()) }
// CASE: an ambiguous call cannot become an ordinary read
// UNSUPPORTED: overload resolution ambiguity: x
// FILE: lib/Lib.kt
package api
open class P
interface I
class R : P(), I
val R.x: () -> String get() = { "library" }
// FILE: Main.kt
package api
val P.x: () -> Unit get() = { println("P effect") }
val I.x: () -> String get() = { "source I" }
fun main() { R().x(); println("end") }
// CASE: a safe call keeps its ambiguous callee
// UNSUPPORTED: overload resolution ambiguity: x
// UNSUPPORTED: cannot infer type for type parameter 'R'. Specify it explicitly.
// FILE: lib/Lib.kt
package api
open class P
interface I
class R : P(), I
val R.x: () -> String get() = { "library" }
// FILE: Main.kt
package api
val P.x: () -> Int get() = { 2 }
val I.x: () -> String get() = { "source I" }
fun f(r: R?) { println(r?.x()) }
fun main() { f(R()); f(null) }
// CASE: reading the same property before invoking its value
// FILE: lib/Lib.kt
package api
open class P
interface I
class R : P(), I
val R.x: () -> String get() = { "library" }
// FILE: Main.kt
package api
val P.x: () -> Int get() = { 2 }
val I.x: () -> String get() = { "source I" }
fun main() {
    val r = R()
    val read = r.x
    println(read())
    println(r.x.invoke())
    println((r.x)())
}
// CASE: a hidden inline getter does not hide a deprecated property's setter
// FILE: lib/Lib.kt
package api
open class P
class R : P()
var P.B: Int get() = 1; set(v) { println("P $v") }
@Deprecated("property")
@get:Deprecated("getter", level = DeprecationLevel.HIDDEN)
inline var R.B: Int get() = 2; set(v) { println("R $v") }
// FILE: Main.kt
import api.*
fun main() { val r = R(); with(r) { B = 1 }; r.B = 2 }
// CASE: only the getter gives way on a read
// FILE: lib/Lib.kt
package api
open class P
class R : P()
var P.B: Int get() = 1; set(v) { println("P $v") }
@Deprecated("property")
@get:Deprecated("getter", level = DeprecationLevel.HIDDEN)
inline var R.B: Int get() = 2; set(v) { println("R $v") }
// FILE: Main.kt
import api.*
fun main() { val r = R(); println(r.B); with(r) { println(B) } }
