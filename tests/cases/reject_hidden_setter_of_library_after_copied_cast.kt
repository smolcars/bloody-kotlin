// A `var` that is declared with a smart cast value: the type of that cast has the member that is meant, and that of a later cast hides the setter of an
// extension of a library, which JetBrains' compiler makes synthetic.
// CASE: an assignment
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/Lib.kt
package lib
interface I { val p: Int }
interface J
class M : I, J { override val p = 0 }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var J.p: Int get() = 2; set(v) { println("hidden") }
var Any.p: Int get() = 3; set(v) { println("any") }
// FILE: Main.kt
import lib.*
fun f(a: Any?) {
    if (a is I?) {
        var t: Any? = a
        if (t is J) with(t) { p = 1 }
    }
}
fun main() { f(M()) }
// CASE: an update
// REJECT: val cannot be reassigned
// LIBRARY: jetbrains
// FILE: lib/Lib.kt
package lib
interface I { val p: Int }
interface J
class M : I, J { override val p = 0 }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var J.p: Int get() = 2; set(v) { println("hidden") }
var Any.p: Int get() = 3; set(v) { println("any") }
// FILE: Main.kt
import lib.*
fun f(a: Any?) {
    if (a is I?) {
        var t: Any? = a
        if (t is J) with(t) { p++ }
    }
}
fun main() { f(M()) }
// CASE: a reference
// REJECT: set
// LIBRARY: jetbrains
// FILE: lib/Lib.kt
package lib
interface I { val p: Int }
interface J
class M : I, J { override val p = 0 }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var J.p: Int get() = 2; set(v) { println("hidden") }
var Any.p: Int get() = 3; set(v) { println("any") }
// FILE: Main.kt
import lib.*
fun f(a: Any?) {
    if (a is I?) {
        var t: Any? = a
        if (t is J) t::p.set(1)
    }
}
fun main() { f(M()) }
// CASE: a delegate
// REJECT: p
// LIBRARY: jetbrains
// FILE: lib/Lib.kt
package lib
interface I { val p: Int }
interface J
class M : I, J { override val p = 0 }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var J.p: Int get() = 2; set(v) { println("hidden") }
var Any.p: Int get() = 3; set(v) { println("any") }
// FILE: Main.kt
import lib.*
fun f(a: Any?) {
    if (a is I?) {
        var t: Any? = a
        if (t is J) { var z by t::p; z = 1 }
    }
}
fun main() { f(M()) }
