// CASE: a call of a source property beside a library one
// FILE: lib/Lib.kt
package api
open class P
class R : P()
val R.x: Boolean get() = true
// FILE: Main.kt
package api
val P.x: (Int) -> String get() = { "source $it" }
fun test(f: R?) { println(f?.x(2)); println(R().x(2)) }
fun main() { test(R()) }
// CASE: an ambiguous property reference
// NAMES:
open class P
class R : P()
var P.y: Int get() = 1; set(v) {}
@get:JvmName("gy") @set:JvmName("sy") var <T : P> T.y: Int get() = 2; set(v) {}
fun f(p: P) {
    P::y.get(p)
    P::y.set(p, 1)
    println(p::y.get())
    p::y.set(1)
}
// CASE: an ambiguous property reference in a variable
// NAMES:
open class P
var P.y: Int get() = 1; set(v) {}
@get:JvmName("gy") @set:JvmName("sy") var <T : P> T.y: Int get() = 2; set(v) {}
fun f(p: P) {
    val bound = p::y
    val unbound = P::y
    bound.set(1)
    unbound.set(p, 1)
    println(bound.get())
    println(unbound.get(p))
    println(bound.name)
    println(unbound.name)
}
// CASE: an ambiguous property reference with an unknown member
// NAMES:
open class P
var P.y: Int get() = 1; set(v) {}
@get:JvmName("gy") @set:JvmName("sy") var <T : P> T.y: Int get() = 2; set(v) {}
fun f(p: P) {
    p::y.foo()
    p::y.foo
    println(P::y)
}
// CASE: a reference to the more specific property
open class P
class R : P()
var P.y: Int get() = 1; set(v) { println("P $v") }
var R.y: Int get() = 2; set(v) { println("R $v") }
fun main() {
    R::y.set(R(), 1)
    val bound = R()::y
    bound.set(2)
    println(bound.get())
    println(P::y.get(R()))
}
// CASE: writes through a projected dispatch receiver
// NAMES:
class B<T>(var v: T) { var String.p: T get() = v; set(x) { v = x }; var T.q: Int get() = 1; set(x) {}; var List<T>.l: T get() = v; set(x) {} }
fun write(b: B<out Number>) { with(b) { "".p = 1 } }
fun update(b: B<in Int>) { with(b) { "".p = 1; listOf(1).l = 5 } }
// CASE: a hidden setter on a nullable receiver
// NAMES:
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.x: Int get() = 1; set(v) {}
fun f(r: R?) { r.x = 1; r?.x = 1; println(r.x) }
// CASE: a hidden getter of a member extension
// NAMES:
// FILE: lib/Lib.kt
package lib
class R
open class S {
    @Deprecated("d") @get:Deprecated("get:d", level = DeprecationLevel.HIDDEN)
    var R.B: Int get() = 2; set(v) { println("R $v") }
}
// FILE: Main.kt
import lib.*
fun main() { val r = R(); with(S()) { println(r.B); with(r) { println(B) } } }
// CASE: a hidden getter of a source member extension
// NAMES:
class R
open class S {
    @get:Deprecated("get:d", level = DeprecationLevel.HIDDEN)
    var R.B: Int get() = 2; set(v) { println("R $v") }
}
fun main() { val r = R(); with(S()) { println(r.B); with(r) { println(B) }; with("") { println(B) } } }
// CASE: a member extension for another receiver
// NAMES:
class R
class S { var R.B: Int get() = 2; set(v) { println("R $v") } }
fun main() { with(S()) { with("") { println(B); Unit } } }
// CASE: a call through a hidden getter
// NAMES:
class R
class S { @get:Deprecated("g", level = DeprecationLevel.HIDDEN) var R.B: () -> Unit get() = {}; set(v) { println("R") } }
@get:Deprecated("g", level = DeprecationLevel.HIDDEN)
var R.C: () -> Unit get() = {}; set(v) { println("R") }
fun main() { val r = R(); with(S()) { with(r) { B() }; r.B() }; with(r) { C() }; r.C() }
// CASE: a hidden property of another receiver beside a function
// NAMES:
class Q
class R
@get:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) {}
fun R.B() {}
fun f(q: Q) { println(q.B); with(q) { println(B) } }
// CASE: a hidden setter of another receiver beside a function
// NAMES:
class Q { fun B() {} }
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) {}
fun f(q: Q) { q.B = 1 }
// CASE: hidden accessors of two other receivers
// NAMES:
class P
class R
class Q
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @set:Deprecated("", level = DeprecationLevel.HIDDEN)
var P.B: Int get() = 2; set(v) {}
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) {}
fun f(q: Q) { q.B = 1; with(q) { B = 2 }; q.B += 1; with(q) { B += 2 }; println(q.B) }
// CASE: a hidden and a visible setter of other receivers
// NAMES:
class P
class R
class Q
var P.B: Int get() = 2; set(v) {}
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) {}
fun f(q: Q) { q.B = 1; with(q) { B = 2 }; println(q.B) }
// CASE: a call through a hidden getter of a function with a receiver
// NAMES:
class R
@get:Deprecated("g", level = DeprecationLevel.HIDDEN)
val R.B: R.() -> Unit get() = { println("R") }
fun main() { val r = R(); r.B(r); with(r) { B(r); B() }; r.B() }
// CASE: a call of a function with a receiver
class R
val R.B: R.() -> Unit get() = { println("R") }
fun main() { val r = R(); r.B(r); with(r) { B(r); r.B(); this.B(); B() } }
// CASE: a call through one of two hidden getters
// NAMES:
open class P
class R : P()
@get:Deprecated("g", level = DeprecationLevel.HIDDEN)
val P.x: () -> Int get() = { 2 }
@get:Deprecated("g", level = DeprecationLevel.HIDDEN)
val R.x: () -> Int get() = { 1 }
fun main() { println(R().x()); println((R() as R?)?.x()) }
// CASE: wrong arguments beside a hidden getter that the library declares first
// NAMES:
// FILE: lib/Lib.kt
package api
open class P
class R : P()
@Deprecated("p") @get:Deprecated("g", level = DeprecationLevel.HIDDEN)
val R.x: () -> Int get() = { 1 }
val P.x: () -> Int get() = { 2 }
// FILE: Main.kt
import api.*
fun main() { println(R().x(3)) }
// CASE: hidden accessors, the more specific of two
// NAMES:
open class P
class R : P()
class Q
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @set:Deprecated("", level = DeprecationLevel.HIDDEN)
var P.B: Int get() = 2; set(v) {}
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @set:Deprecated("", level = DeprecationLevel.HIDDEN)
var R.B: Int get() = 1; set(v) {}
fun f(q: Q, r: R) { q.B = 1; with(r) { B = 2 }; r.B = 3; r.B += 1; println(q.B); with(r) { println(B) } }
// CASE: a library setter with an error of its own in a hidden property
// NAMES:
// FILE: lib/Lib.kt
package lib
class R { @Deprecated("p", level = DeprecationLevel.HIDDEN) @set:Deprecated("s", level = DeprecationLevel.ERROR) var B: Int get() = 1; set(v) {} }
// FILE: Main.kt
import lib.*
fun f(r: R) {
    r.B = 2
}
// CASE: values of a generic extension on an ambiguous reference
// NAMES:
open class P
var P.y: Int get() = 1; set(v) {}
@get:JvmName("gy") @set:JvmName("sy") var <T : P> T.y: Int get() = 2; set(v) {}
fun f(p: P) {
    val r = p::y
    r.get(p)
    val none = r.get(p)
    val present: Int = r.get(p)
    val nullable: Int? = r.get(p)
    val other: Int = r.get(p) ?: 1
    println(r.get(p))
    println(r[p])
    r.set(p, 1)
    r[p] = 1
}
// CASE: unused values of an ambiguous reference
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// NAMES:
class C : I, J
interface I
interface J
val I.x: Int get() = 1
val J.x: Int get() = 2
fun f(c: C) {
    val r = c::x
    r.toString()
    r.hashCode()
    r.equals(1)
    println(r.toString())
}
// CASE: values of a generic extension on an ambiguous call in a builder
// NAMES:
interface A
interface B
class C : A, B
fun size(a: A): Int = 1
fun size(b: B): Int = 2
fun f(c: C) {
    val l = buildList {
        val x = size(c).apply { val q = this[1] }
        add(1)
    }
}
// CASE: a function that doesn't fit beside a hidden getter
// NAMES:
open class P
class R : P()
@get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.f: (Int) -> Int get() = { it + 100 }
fun R.f(i: String): Int = 300
@get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.g: (() -> Int) -> Int get() = { it() }
fun P.g(i: Int = 7): Int = i
fun test(n: R?) {
    println(n.f(2))
    println(n.g { 2 })
}
