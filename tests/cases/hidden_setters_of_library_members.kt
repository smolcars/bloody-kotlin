// CASE: an extension beside members with hidden setters
// FILE: lib/Lib.kt
package api
open class C {
    var a: Int = 1
        @Deprecated("", level = DeprecationLevel.HIDDEN) set
    @Deprecated("", level = DeprecationLevel.HIDDEN) var b: Int = 2
}
// FILE: Main.kt
import api.*
var C.a: Int get() = 70; set(v) { println("ext a $v") }
var C.b: Int get() = 80; set(v) { println("ext b $v") }
fun main() { val c = C(); c.a = 3; println(c.a); c.b = 4; println(c.b); with(c) { a = 5; b = 6 } }
// CASE: a global property beside members with hidden setters
// FILE: lib/Lib.kt
package api
open class C {
    @Deprecated("") var a: Int = 1
        @Deprecated("", level = DeprecationLevel.HIDDEN) set
}
// FILE: Main.kt
import api.*
var a: Int = 80
class D : C() { fun t() { a = 3; println(super.a) } }
fun main() { with(C()) { a = 2; println(this.a) }; println(a); D().t(); println(a) }
// CASE: assignments and updates of members with hidden setters
// NAMES:
// FILE: lib/Lib.kt
package api
open class C {
    var a: Int = 1
        @Deprecated("", level = DeprecationLevel.HIDDEN) set
    @Deprecated("", level = DeprecationLevel.HIDDEN) var b: Int = 2
}
// FILE: Main.kt
import api.*
class D : C() { fun t() { a = 3; a += 4; super.a = 5; super.b = 6 } }
fun test(c: C) {
    c.a = 1
    c.a += 2
    c.a++
    c.b = 3
    with(c) { a = 4; a += 5; ++a }
}
// CASE: updates of a member of the program with a hidden setter
// NAMES:
class C {
    var a: Int = 1
        @Deprecated("", level = DeprecationLevel.HIDDEN) set
}
fun test(c: C) { c.a += 2; c.a++; with(c) { a += 3; a++ } }
// CASE: delegation to an interface with a hidden setter
// FILE: lib/Lib.kt
package api
interface I {
    var a: Int
        @Deprecated("", level = DeprecationLevel.HIDDEN) set
}
class E : I { override var a: Int = 5 }
@Suppress("DEPRECATION_ERROR", "UNRESOLVED_REFERENCE") fun raise(i: I) { i.a += 1 }
// FILE: Main.kt
import api.*
class D(i: I) : I by i
fun main() { val d = D(E()); println(d.a) }
// CASE: delegation to an interface whose hidden property has a setter of another level
// FILE: lib/Lib.kt
package api
interface I {
    @Deprecated("", level = DeprecationLevel.HIDDEN) var a: Int
        @Deprecated("") set
}
@Suppress("OVERRIDE_DEPRECATION") class E : I { override var a: Int = 5; fun own() = a }
// FILE: Main.kt
import api.*
var a: Int = 80
class D(i: I) : I by i { fun t() { a = 3 } }
fun main() { val e = E(); val d = D(e); d.a = 7; println(e.own()); with(d) { a = 9 }; println(e.own()); d.t(); println(e.own()); println(a) }
// CASE: a class that overrides a property with a hidden setter
// FILE: lib/Lib.kt
package api
interface I<T> {
    var a: T
        @Deprecated("", level = DeprecationLevel.HIDDEN) set
}
open class C {
    open var b: Int = 1
        @Deprecated("", level = DeprecationLevel.HIDDEN) set
}
// FILE: Main.kt
import api.*
class E : C(), I<Int> { override var a: Int = 5; override var b: Int = 6 }
fun main() { val e = E(); e.a = 7; e.a += 1; e.b = 8; e.b++; println(e.a); println(e.b); val i: I<Int> = e; println(i.a) }
