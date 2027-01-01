// CASE: a global property behind a dispatch receiver that may be null
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
var x: Int = 5
fun main() { with(null as S?) { with(R()) { x = 7; println(x); x += 1; println(x); x++; println(x) } } }
// CASE: a property of the class around behind a dispatch receiver that may be null
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
class C {
    var x = 9
    fun f() { with(null as S?) { with(R()) { x = 2; println(x); x += 1; println(x) } } }
}
fun main() { C().f() }
// CASE: an outer dispatch receiver that isn't null
class R
class S(val n: Int) { var R.x: Int get() = n; set(v) { println("member $n $v") } }
fun main() { with(S(1)) { with(null as S?) { with(R()) { x = 7; println(x); x += 1 } } } }
// CASE: a function value of an outer dispatch receiver
class R
class S(val n: Int) { val R.f: (Int) -> Unit get() = { println("$n $it") } }
fun main() { with(S(1)) { with(null as S?) { with(R()) { f(7) } } } }
// CASE: a dispatch receiver that is checked for null
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
var x: Int = 5
fun S?.f() { with(R()) { if (this@f != null) { x = 7; println(x) } else { x = 8; println(x) } } }
fun main() { S().f(); null.f(); println(x) }
// CASE: a global val behind a dispatch receiver that may be null
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
val x: Int = 5
fun main() { with(null as S?) { with(R()) { x = 7; x += 1; println(x) } } }
// CASE: nothing else has the name
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
fun main() { with(null as S?) { with(R()) { x = 7; println(x); x += 1; x++ } } }
// CASE: nothing else has the name of a val
// NAMES:
class R
class S { val R.x: Int get() = 1 }
fun main() { with(null as S?) { with(R()) { println(x); x = 7 } } }
// CASE: an explicit receiver doesn't go on to a global property
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
var x: Int = 5
fun main() { with(null as S?) { with(R()) { this.x = 7; println(this.x); R().x = 1; println(R().x) } } }
// CASE: a function value of a dispatch receiver that may be null
// NAMES:
class R
class S { val R.f: (Int) -> Unit get() = { println(it) } }
fun main() { with(null as S?) { with(R()) { f(7) } } }
// CASE: a function beside a function value of a dispatch receiver that may be null
class R
class S { val R.f: (Int) -> Unit get() = { println("member $it") } }
fun f(i: Int) { println("global $i") }
fun main() { with(null as S?) { with(R()) { f(7) } } }
// CASE: another name in the value that is assigned
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") }; var R.y: Int get() = 1; set(v) {} }
var y = 3
fun main() { with(null as S?) { with(R()) { x = run { y = 4; y } } } }
// CASE: references to a global property behind a dispatch receiver that may be null
import kotlin.reflect.KMutableProperty0
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
var x: Int = 5
fun show(p: KMutableProperty0<Int>) { p.set(6); println(p.get()) }
fun main() {
    with(null as S?) {
        with(R()) {
            val p = ::x
            println(p.get())
            println((::x).get())
            println(::x.name)
            show(::x)
            val f: () -> Int = ::x
            println(f())
            println(run(::x))
            var d by ::x
            d = 8
            println(x)
        }
    }
}
// CASE: references to nothing else
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
fun main() { with(null as S?) { with(R()) { val f: () -> Int = ::x; val g: (R) -> Int = R::x; val h: () -> Int = R()::x; val i: () -> Int = this::x } } }
// CASE: a delegate that is a reference to nothing else
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
fun main() { with(null as S?) { with(R()) { val q by ::x } } }
// CASE: a reference to a member of the value
// NAMES:
class R
class S { val R.y: String get() = "y" }
fun main() { with(null as S?) { with(R()) { val p = y::length; println(R().y::length) } } }
// CASE: a call of a value that isn't a function
// NAMES:
class R
class I { operator fun invoke(): Int = 90 }
class S { val R.x: Int get() = 1; val R.i: I get() = I() }
fun f(n: R?) { with(null as S?) { println(R().x()); println(n?.x()); println(R().i()); println(n?.i()); with(R()) { println(this.x()); println(R().i()) } } }
// CASE: a call of a function value of a written receiver
// NAMES:
class R
class S { val R.f: (Int) -> Int get() = { it }; val R.g: R.() -> Int get() = { 33 } }
fun f(n: R?) { with(null as S?) { println(R().f(7)); println(n?.f(7)); with(R()) { println(this.f(7)); println(this.g()); println(R().g()) } } }
// CASE: an extension beside a value that isn't a function
class R
class S { val R.x: Int get() = 1 }
fun R.x(): Int = 80
fun main() { with(null as S?) { println(R().x()); with(R()) { println(x()); println(this.x()) } } }
// CASE: a global property beside an extension of a receiver that may be null
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
var x: Int = 5
fun main() { with(S()) { with(null as R?) { x = 7; println(x); x += 1; println(x) } } }
// CASE: nothing beside an extension of a receiver that may be null
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
fun main() { with(S()) { with(null as R?) { x = 7; println(x); x += 1 } } }
// CASE: a dispatch receiver that is known to be null
// NAMES:
class R
open class S { open var R.x: Int get() = 1; set(v) { println("member $v") }; open val R.f: () -> Int get() = { 11 } }
class T : S() { override var R.x: Int get() = 2; set(v) { println("sub $v") }; override val R.f: () -> Int get() = { 12 } }
fun T?.t() { if (this == null) { with(R()) { println(f()); println(x); x = 7; println(R().f()) } } }
// CASE: hidden accessors of a dispatch receiver that may be null
// NAMES:
class R
class S {
    var R.x: Int get() = 1; @Deprecated("", level = DeprecationLevel.HIDDEN) set(v) { println("member $v") }
    val R.f: () -> Int @Deprecated("", level = DeprecationLevel.HIDDEN) get() = { 12 }
}
fun main() { with(null as S?) { with(R()) { x += 1; x++; println(R().f()) } } }
// CASE: references to functions behind a dispatch receiver that may be null
class R
class S { val R.f: Int get() = 1; val R.g: Int get() = 2; val R.h: Int get() = 3 }
fun R.f(i: Int) = i + 30
fun R.g() = 40
fun h(i: Int) = i + 50
fun S?.t(r: R) = with(r) { println(::f.name); println(::f.invoke(1)); println((r::g)()); val p = r::g; println(p.name); println(::h.invoke(1)); println(listOf(r).map(R::g)) }
fun main() { null.t(R()); S().apply { } }
// CASE: a library reference to a function behind a dispatch receiver that may be null
// FILE: lib/Lib.kt
package api
class R
class S { val R.f: Int get() = 1 }
// FILE: Main.kt
import api.*
fun R.f(i: Int) = i + 30
fun main() { with(null as S?) { with(R()) { println(::f.name); println((::f)(2)) } } }
// CASE: references to the more specific of a function and a property behind a dispatch receiver that may be null
open class Q
class R : Q()
class S { val R.a: Int get() = 90; val R.b: Int get() = 91; val R.c: Int get() = 92; val R.d: Int get() = 93 }
val Q.a: Int get() = 1
fun R.a(): Int = 2
val Q.b: Int get() = 3
fun R.b(i: Int = 4): Int = i
val R.c: Int get() = 5
fun Q.c(): Int = 6
val R.d: Int get() = 7
fun R.d(i: Int = 8): Int = i
fun take(f: () -> Int) = println(f())
fun main() { with(null as S?) { with(R()) { take(::a); take(this::b); take(this::c); take(::d); println(let(R::a)); println(let(R::b)) } } }
// CASE: an ambiguous reference behind a dispatch receiver that may be null
// NAMES:
open class Q
class R : Q()
class S { val R.a: Int get() = 90; val R.b: Int get() = 91 }
val R.a: Int get() = 1
fun R.a(): Int = 2
val Q.b: Int get() = 3
fun R?.b(): Int = 4
fun take(f: () -> Int) = println(f())
fun main() { val r = R(); with(null as S?) { take(r::a); take(r::b); with(r) { take(::a) } } }
// CASE: references that nothing else fits behind a dispatch receiver that may be null
// NAMES:
class R
class S { val R.a: Int get() = 90; val R.b: Int get() = 91; val R.c: Int get() = 92 }
val R.a: String get() = "a"
val R.b: () -> Int get() = { 1 }
val R.c: String get() = "c"
fun R.c(): String = "c"
fun take(f: () -> Int) = println(f())
fun main() { val r = R(); with(null as S?) { take(r::a); take(r::b); take(r::c) } }
// CASE: the value of a reference to nothing else
// NAMES:
class R
class S { val R.f: Int get() = 1 }
fun main() { with(null as S?) { with(R()) { val v = ::f; println(v.name); println(::f.name) } } }
