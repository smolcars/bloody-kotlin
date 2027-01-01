// CASE: implicit write
open class Parent
class R : Parent()
var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); with(r) { B = "1" } }
// CASE: explicit write
open class Parent
class R : Parent()
var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); r.B = "2" }
// CASE: reads and writes
open class Parent
class R : Parent() { fun own() { B = B; this.B = this.B } }
var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
var R.B: String get() = "R"; @Deprecated("", level = DeprecationLevel.HIDDEN) set(v) { println("R $v") }
fun main() {
    val r = R()
    with(r) { B = B; println(B) }
    r.B = r.B
    val n: R? = r
    n?.B = "safe"
    r.own()
}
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
// CASE: read before write
// NAMES:
open class Parent
class R : Parent()
var Parent.B: Int get() = 1; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 10; set(v) { println(v) }
fun main() {
    val r = R()
    r.B += 1
    with(r) { B += 2 }
    r.B++
    with(r) { ++B }
}
// CASE: plusAssign only reads
class Value { operator fun plusAssign(i: Int) { println(i) } }
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Value get() = Value(); set(v) { println(v) }
fun main() { val r = R(); r.B += 1; with(r) { B += 2 } }
// CASE: library
// FILE: lib/Lib.kt
package lib
open class Parent
class R : Parent()
var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println("R $v") }
// FILE: Main.kt
import lib.*
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: alias and star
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
// CASE: renamed away
// NAMES:
// FILE: api/Types.kt
package api
open class Parent
class R : Parent()
var Parent.B: String get() = "other"; set(v) { println("write $v") }
// FILE: Main.kt
import api.B as C
import api.*
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "read"; set(v) { println("hidden $v") }
fun main() { val r = R(); r.C = r.B; r.B = "no"; with(r) { B = "no" } }
// CASE: stars from source and library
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
// CASE: suppressed deprecation
@file:Suppress("DEPRECATION_ERROR")
open class Parent
class R : Parent()
var Parent.B: Int get() = 1; set(v) { println("parent $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 10; set(v) { println("R $v") }
fun main() { val r = R(); r.B = r.B; r.B++; with(r) { B = B; B += 2 } }
// CASE: opt in to the setter
// NAMES:
@RequiresOptIn annotation class Experimental
open class Parent
class R : Parent()
@set:Experimental var Parent.B: String get() = "visible"; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println(v) }
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: reified setter
open class Parent
class R : Parent()
inline var <reified T : Parent> T.B: String
    get() = "visible"
    set(v) { println(T::class.simpleName + v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println(v) }
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: opt in to the receiver
// NAMES:
@RequiresOptIn annotation class Experimental
@Experimental open class Parent
@OptIn(Experimental::class) class R : Parent()
@OptIn(Experimental::class)
var Parent.B: String get() = "visible"; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println(v) }
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: cannot reify
// NAMES:
open class Parent
open class R : Parent()
inline var <reified T : Parent> T.B: String
    get() = "visible"
    set(v) { println(T::class.simpleName + v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println(v) }
fun <T : R> f(r: T) { r.B = r.B; with(r) { B = B } }
// CASE: the setter takes another type
// NAMES:
open class Parent
class R : Parent()
var Parent.B: Int get() = 1; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println(v) }
fun main() { val r = R(); r.B = r.B; with(r) { B = B } }
// CASE: the setter is an error
// NAMES:
open class Parent
class R : Parent()
@set:Deprecated("error", level = DeprecationLevel.ERROR)
var Parent.B: String get() = "visible"; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: String get() = "R"; set(v) { println(v) }
fun main() { val r = R(); (@Suppress("DEPRECATION_ERROR") r).B = r.B; with(r) { B = B } }
// CASE: the setter of a reference
open class Parent
class R : Parent()
var Parent.B: Int get() = 1; set(v) { println("parent $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 10; set(v) { println("R $v") }
fun main() {
    val r = R()
    r.B = 1
    R::B.set(r, 2)
    r::B.set(3)
    var alias by r::B
    alias = 4
    println(alias)
}
// CASE: an error on the setter of a library
// NAMES:
// FILE: lib/P.kt
package lib
open class Parent
class R : Parent()
@Deprecated("property") @set:Deprecated("setter", level = DeprecationLevel.ERROR)
var Parent.B: Int get() = 1; set(v) { println("parent $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 2; set(v) { println("R $v") }
// FILE: Main.kt
import lib.*
object Diagnostics { const val KEY = "DEPRECATION_ERROR" }
@Suppress(Diagnostics.KEY)
fun ok(r: R) { r.B = 1 }
fun bad(r: R) {
    (@Suppress("DEPRECATION_ERROR") r).B = 2
    @Suppress("DEPRECATION_ERROR") val a = r; a.B = 3
}
// CASE: receiver type opt in through alias
// NAMES:
@RequiresOptIn annotation class E
@E open class P
@OptIn(E::class) class R : P()
@OptIn(E::class) typealias A = P
@OptIn(E::class) var A.x: Int get() = 1; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 2; set(v) { println(v) }
fun main() { R().x = 5; with(R()) { x = 6 } }
// CASE: setter type opt in
// NAMES:
@RequiresOptIn annotation class E
@E class Token
open class P
class R : P()
@OptIn(E::class) var P.x: Token? get() = null; set(v) { println(v) }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: String? get() = ""; set(v) { println(v) }
fun main() { R().x = null; with(R()) { x = null } }
// CASE: reified fallback of a library
// FILE: lib/P.kt
package demo
open class Parent
class R : Parent()
inline var <reified T : Parent> T.x: String
    get() = "visible"
    set(v) { println(T::class.simpleName + v) }
// FILE: Main.kt
import demo.*
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: String get() = "R"; set(v) { println("hidden") }
fun main() { R().x = "5"; with(R()) { x = "6" } }
// CASE: library implicit and explicit read modify write
// NAMES:
// FILE: lib/P.kt
package demo
open class P
class R : P()
var P.x: Int get() = 1; set(v) { println("P $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.x: Int get() = 3; set(v) { println(v) }
// FILE: Main.kt
import demo.*
fun main() { R().x++; with(R()) { x += 6 } }
// CASE: hidden beside unrelated
// NAMES:
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 1; set(v) {}
var String.B: Int get() = 1; set(v) {}
fun f(r: R) { r.B = 1; with(r) { B = 2 } }
// CASE: hidden beside val
// NAMES:
open class P
class R : P()
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 1; set(v) {}
val P.B: Int get() = 2
var Any.B: Int get() = 3; set(v) {}
fun f(r: R) { r.B = 1; with(r) { B = 2 } }
// CASE: hidden beside an outer receiver
class R
class C { var B: Int = 42 }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 1; set(v) { println("hidden") }
var B: Int = 0
fun main() { val c = C(); with(c) { with(R()) { B = B } }; println(c.B); println(B) }
// CASE: two alternatives
// NAMES:
interface I
interface J
class R : I, J
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 1; set(v) {}
var I.B: Int get() = 2; set(v) {}
var J.B: Int get() = 3; set(v) {}
fun f(r: R) { r.B = 1; with(r) { B = 2 } }
// CASE: import from same package renamed away
// NAMES:
// FILE: lib/P.kt
package api
open class P
class R : P()
var P.B: Int get() = 1; set(v) {}
// FILE: Main.kt
package api
import api.B as C
import api.*
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int get() = 2; set(v) {}
fun f(r: R) { r.C = 0; r.B = 1; with(r) { B = 2 } }
// CASE: ambiguous reference used as a delegate
// NAMES:
// FILE: lib/Props.kt
package lib
interface I
interface J : I
interface K
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gxI") @set:JvmName("sxI") var I.p: Int get() = 1; set(v) { println("I $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gxJ") @set:JvmName("sxJ") var J.p: Int get() = 2; set(v) { println("J $v") }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gone") @set:JvmName("sone") var <T : J> T.p: Int get() = 6; set(v) { println("one $v") }
class M : I, J, K

// FILE: Main.kt
import lib.*
fun f(a: J) { var w by a::p; w = 5 }
fun main() { f(M()) }
// CASE: a nullable receiver cannot make a hidden setter available
// NAMES:
open class P
class R : P()
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.x: Int get() = 1; set(v) {}
var P.y: Int get() = 2; set(v) {}
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.y: Int get() = 3; set(v) {}
fun f(n: R?) {
    n.x = 1
    n?.x = 2
    n.y = 3
    n?.y = 4
}
// CASE: an update needs the getter even when the setter is hidden
// NAMES:
class R
@get:Deprecated("", level = DeprecationLevel.HIDDEN)
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) { println(v) }
fun main() {
    val r = R()
    with(r) { B += 1 }
    with(r) { ++B }
    with(r) { B = 1 }
}
// CASE: a hidden getter with a visible setter
// NAMES:
class R
@get:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) { println(v) }
fun main() {
    val r = R()
    with(r) { B = 1 }
    with(r) { B += 1 }
    r.B += 1
}
// CASE: assigning to a val does not read its hidden getter
// NAMES:
class R
@get:Deprecated("", level = DeprecationLevel.HIDDEN)
val R.B: Int get() = 1
fun f(r: R) {
    with(r) { B = 1 }
    r.B = 2
}
// CASE: a failed write to a library val still checks the property
// NAMES:
// FILE: lib/Lib.kt
package lib
class R
@Deprecated("property", level = DeprecationLevel.ERROR)
@get:Deprecated("getter")
val R.B: Int get() = 1
// FILE: Main.kt
import lib.*
fun f(r: R) { r.B = 1 }
// CASE: an update of a library val checks both the getter and property
// NAMES:
// FILE: lib/Lib.kt
package lib
class R
@Deprecated("property", level = DeprecationLevel.ERROR)
@get:Deprecated("getter")
val R.B: Int get() = 1
// FILE: Main.kt
import lib.*
fun f(r: R) { with(r) { B += 2 } }
// CASE: an invalid setter annotation on a val still hides writes
// NAMES:
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
val R.B: Int get() = 1
fun f(r: R) {
    with(r) { B = 1 }
    r.B = 2
    r.B += 3
}
