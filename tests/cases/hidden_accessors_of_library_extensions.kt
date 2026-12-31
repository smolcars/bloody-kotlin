// Properties of a library whose getters or setters are hidden. An assignment means one with a hidden getter, and a read passes it over.
// CASE: property hidden member
// FILE: lib/Props.kt
package lib
open class C { @Deprecated("", level = DeprecationLevel.HIDDEN) open var String.p: Int get() = 4; set(v) { println("C $v") } }
@get:JvmName("ga") @set:JvmName("sa") var Any.p: Int get() = 9; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
class E : C() { fun f() { "".p = 2; println("".p) } }
fun main() { E().f(); with(C()) { "".p = 3; println("".p) } }
// CASE: a read
// FILE: lib/Props.kt
package lib
interface J
class M : J
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gj") @set:JvmName("sj") var J.p: Int get() = 2; set(v) { println("J $v") }
@get:JvmName("ga") @set:JvmName("sa") var Any.p: Int get() = 9; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { println(M().p); with(M()) { println(p) } }
// CASE: an update
// FILE: lib/Props.kt
package lib
interface J
class M : J
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gj") @set:JvmName("sj") var J.p: Int get() = 2; set(v) { println("J $v") }
@get:JvmName("ga") @set:JvmName("sa") var Any.p: Int get() = 9; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { M().p += 1; M().p++; with(M()) { p += 2; p-- } }
// CASE: both accessors hidden
// FILE: lib/Props.kt
package lib
interface J
class M : J
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gj") @set:JvmName("sj") var J.p: Int get() = 2; set(v) { println("J $v") }
@get:JvmName("ga") @set:JvmName("sa") var Any.p: Int get() = 9; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { M().p = 1; println(M().p); with(M()) { p = 2 } }
// CASE: a hidden setter before a visible one
// FILE: lib/Props.kt
package lib
interface I
class N : I
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gi") @set:JvmName("si") var I.p: Int get() = 1; set(v) { println("I $v") }
@get:JvmName("ga") @set:JvmName("sa") var Any.p: Int get() = 9; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { N().p = 1; with(N()) { p = 2 }; println(N().p) }
// CASE: a reference that reads one with a hidden setter
// FILE: lib/Props.kt
package lib
interface I
class N : I
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gi") @set:JvmName("si") var I.p: Int get() = 1; set(v) { println("I $v") }
@get:JvmName("ga") @set:JvmName("sa") var Any.p: Int get() = 9; set(v) { println("any $v") }
// FILE: Main.kt
import lib.*
fun main() { val r = N()::p; println(r.get()) }
// CASE: hidden val beside a hidden setter
// FILE: lib/Props.kt
package lib
interface I
interface J : I
@set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gxI") @set:JvmName("sxI") var I.p: Int get() = 1; set(v) { println("I $v") }
@Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("gxJ") @set:JvmName("sxJ") var J.p: Int get() = 2; set(v) { println("J $v") }
@get:JvmName("gany") @set:JvmName("sany") var Any.p: Int get() = 9; set(v) { println("any $v") }
class M : I, J
// FILE: Main.kt
import lib.*
fun g(t: J) { t.p = 1; with(t) { p = 2 } }
fun main() { g(M()) }
// CASE: plusAssign after a smart cast, by the name alone
// FILE: lib/P.kt
package lib
class Bag { operator fun plusAssign(v: Int) { println(v) } }
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Bag get() = Bag(); set(v) {}
// FILE: Main.kt
import lib.*
fun f(a: Any) { if (a is String) { with(a) { p += 2 } } }
fun main() { f("") }
// CASE: a write of one whose getter is an error
// FILE: lib/P.kt
package lib
@Deprecated("warn") @get:Deprecated("err", level = DeprecationLevel.ERROR) var String.p: Int get() = 1; set(v) { println("x") }
// FILE: Main.kt
import lib.*
fun main() { "".p = 1 }
// CASE: a reference to one whose getter is an error
// FILE: lib/P.kt
package lib
@Deprecated("P", level = DeprecationLevel.WARNING) @get:Deprecated("G", level = DeprecationLevel.ERROR) var String.p: Int get() = 1; set(v) { println(v) }
// FILE: Main.kt
import lib.*
fun main() { println(String::p.get("")) }
// CASE: a reference to a member whose getter is an error
// FILE: lib/P.kt
package lib
class C { @Deprecated("P", level = DeprecationLevel.WARNING) @get:Deprecated("G", level = DeprecationLevel.ERROR) var p: Int = 1 }
// FILE: Main.kt
import lib.*
fun main() { println(C::p.get(C())) }
// CASE: plusAssign beside a setter that is an error
// FILE: lib/P.kt
package lib
class Bag { operator fun plusAssign(v: Int) { println(v) } }
@Deprecated("P", level = DeprecationLevel.WARNING) @set:Deprecated("S", level = DeprecationLevel.ERROR) var String.p: Bag get() = Bag(); set(v) {}
// FILE: Main.kt
import lib.*
fun main() { "".p += 1 }
