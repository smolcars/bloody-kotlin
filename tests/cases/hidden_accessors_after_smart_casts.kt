// CASE: a write to the type of the receiver itself
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { var String.p: Int }
interface K { var String.p: Int }
class M : I, J, K { override var String.p: Int get() = 0; set(v) { println("member") } }
var String.p: Int get() = 3; set(v) { println("top") }
fun J.f() { if (this is I && this is K) "".p = 1 }
fun J.g() { if (this is K && this is I) with("") { p = 2 } }
fun main() { M().f(); M().g() }
// CASE: a write to the name alone, hidden in the last cast
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface K { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
class M : I, J, K { override var String.p: Int get() = 0; set(v) { println("member") } }
var String.p: Int get() = 3; set(v) { println("top") }
fun J.f() { if (this is I && this is K) with("") { p = 1 } }
fun main() { M().f() }
// CASE: a write to the name alone before a global property
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface K { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
class M : I, J, K { override var String.p: Int get() = 0; set(v) { println("member") } }
var p: Int get() = 0; set(v) { println("global") }
fun J.f() { if (this is I && this is K) with("") { p = 1 } }
fun main() { M().f() }
// CASE: hidden in the middle cast
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface K { var String.p: Int }
class M : I, J, K { override var String.p: Int get() = 0; set(v) { println("member") } }
var String.p: Int get() = 3; set(v) { println("top") }
fun Any.f() { if (this is I && this is J && this is K) "".p = 1 }
fun g(t: Any) { if (t is I && t is J && t is K) with(t) { "".p = 2 } }
fun main() { M().f(); g(M()) }
// CASE: a read of the wider type of the last cast
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { val String.p: Any }
interface K { var String.p: Int }
interface L { val String.p: Any }
class M : I, J, K, L { override var String.p: Int get() = 10; set(v) {} }
fun show(v: Any) { println("any") }
fun show(v: Int) { println("int") }
fun J.f() { if (this is I && this is K && this is L) show("".p) }
fun main() { M().f() }
// CASE: a read of the type that a type argument gives
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val String.p: Int }
interface J<out T> { val String.p: T }
interface K : J<Int>
interface L { val String.p: Any }
class M : I, K, L { override val String.p get() = 10 }
fun show(v: Any?) { println("any") }
fun show(v: Int) { println("int") }
fun J<Any>.f() { if (this is I && this is K && this is L) show("".p) }
fun J<Any>.g() { if (this is K && this is I) show("".p) }
fun main() { M().f(); M().g() }
// CASE: updates
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { var String.p: Int }
interface K { var String.p: Int }
class M : I, J, K { override var String.p: Int get() = 5; set(v) { println("member $v") } }
fun J.f() { if (this is K && this is I) { "".p++; "".p += 2 } }
fun main() { M().f() }
// CASE: updates of the name alone
interface I { val String.p: Any }
interface J { var String.p: Int }
interface K { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
class M : I, J, K { override var String.p: Int get() = 5; set(v) { println("member $v") } }
fun f(t: Any) { if (t is J && t is I && t is K) with(t) { with("") { p++; p += 2 } } }
fun main() { f(M()) }
// CASE: updates of the name alone in a class
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface N : J { fun f() { if (this is I) with("") { p++ } } }
class O : N, I { override var String.p: Int get() = 5; set(v) { println("member $v") } }
fun main() { O().f() }
// CASE: a cast of the instance of a class
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
var String.p: Int get() = 3; set(v) { println("top") }
interface N : J { fun f() { if (this is I) with("") { p = 1 } } }
class O : N, I { override var String.p: Int get() = 2; set(v) { println("member") } }
fun main() { O().f() }
// CASE: a cast of the instance of a class to a subclass
open class N {
    @set:Deprecated("", level = DeprecationLevel.HIDDEN) open var String.p: Int get() = 1; set(v) { println("N") }
    fun f() { if (this is O) with("") { p = 1 } }
}
class O : N() { override var String.p: Int get() = 2; set(v) { println("O") } }
var String.p: Int get() = 3; set(v) { println("top") }
fun main() { O().f() }
// CASE: a copy in a variable
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface K { var String.p: Int }
class M : I, J, K { override var String.p: Int get() = 0; set(v) { println("member") } }
var String.p: Int get() = 3; set(v) { println("top") }
fun f(a: Any) { if (a is I && a is K) { var t: Any = a; if (t is J) with(t) { with("") { p = 1 } } } }
fun main() { f(M()) }
// CASE: a copy in a variable of which only the first cast hides
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface K { var String.p: Int }
interface J
class M : I, K, J { override var String.p: Int get() = 1; set(v) { println("member") } }
var String.p: Int get() = 2; set(v) { println("top") }
fun f(a: Any) { if (a is I && a is K) { var t: Any = a; with(t) { "".p = 1; with("") { p = 1 } }; if (t is J) with(t) { "".p = 1 } } }
fun g(a: K) { if (a is I) { var t: Any = a; with(t) { "".p = 1 } } }
fun main() { f(M()); g(M()) }
// CASE: a copy in a variable of which only the first cast hides from reads
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val String.p: Int }
interface K { val String.p: Int }
interface J { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val String.p: Int }
class M : I, K, J { override val String.p: Int get() = 1 }
val String.p: Int get() = 2
fun f(a: Any) { if (a is I && a is K) { var t: Any = a; with(t) { println("".p) }; if (t is J) with(t) { println("".p) } } }
fun g(a: K) { if (a is I) { var t: Any = a; with(t) { println("".p) } } }
fun main() { f(M()); g(M()) }
// CASE: copies of a copy in a variable
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
class M : I, J { override var String.p: Int get() = 1; set(v) { println("member") } }
class N : J { override var String.p: Int get() = 1; set(v) { println("N") } }
var String.p: Int get() = 2; set(v) { println("top") }
fun f(a: Any) { if (a is I) { val v = a; var t: Any = v; if (t is J) with(t) { with("") { p = 1 } } } }
fun g(a: Any) { if (a is I) { var t: Any = a; when (t) { is J -> with(t) { with("") { p = 1 } } } } }
fun h(a: Any) { if (a is I) { var t: Any = a; t as J; with(t) { with("") { p = 1 } } } }
fun main() { f(M()); g(M()); h(M()) }
// CASE: a copy in a variable of a type with another property that a cast hides
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.q: Int }
interface K { var String.q: Int; var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
class M : I, K, J {
    override var String.p: Int get() = 1; set(v) { println("p") }
    override var String.q: Int get() = 2; set(v) { println("q") }
}
var String.q: Int get() = 3; set(v) { println("top") }
fun f(a: K) { if (a is I) { var t: Any = a; if (t is J) with(t) { "".q = 1; with("") { q = 1 } } } }
fun main() { f(M()) }
// CASE: a check of an alias
interface I { var String.p: Int }
interface J { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
class M : I, J { override var String.p: Int get() = 0; set(v) { println("member") } }
var String.p: Int get() = 1; set(v) { println("top") }
fun f(a: Any) { if (a is I) { var t: Any = a; val b = t; if (b is J) with(t) { with("") { p = 1 } } } }
fun g(a: Any) { if (a is I) { var t: Any = a; val b = t; if (t is J) object { fun f() { with(b) { with("") { p = 1 } } } }.f() } }
fun main() { f(M()); g(M()) }
// CASE: a copy in a variable, in an interface that hides the setter too
interface I { var String.p: Int }
interface J {
    @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int
    fun f(a: Any) { if (a is I) { var t: Any = a; if (t is N) with(t) { with("") { p = 1; p++; p += 1 } } } }
}
interface N
class M : I, J, N { override var String.p: Int get() = 1; set(v) { println("member $v") } }
var String.p: Int get() = 5; set(v) { println("top $v") }
fun main() { M().f(M()) }
// CASE: other receiver types of which none is more specific
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { var CharSequence.p: Int }
interface K { var Comparable<String>.p: Int }
class M : I, J, K {
    override var String.p: Int get() = 1; set(v) { println("String $v") }
    override var CharSequence.p: Int get() = 2; set(v) { println("CharSequence $v") }
    override var Comparable<String>.p: Int get() = 3; set(v) { println("Comparable $v") }
}
var String.p: Int get() = 4; set(v) { println("top $v") }
fun K.f() { if (this is I && this is J) { "".p = 1; with("") { p = 2 } } }
fun main() { M().f() }
// CASE: a cast of another value to a Java class with two getters of the name
// FILE: Foo.java
public class Foo {
    public String getUrl() { return "foo"; }
    public String getURL() { return "bar"; }
}
// FILE: Main.kt
interface J
class M : J
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var J.url: Int get() = 2; set(v) { println("hidden") }
fun f(a: Any, t: J) {
    if (a is Foo) {
        val r = t::url
        println(r.get())
        r.set(1)
        println(t.url)
        println(J::url.get(t))
        var z by t::url
        z = 1
    }
}
fun main() { f(Foo(), M()) }
// CASE: an update whose error is suppressed
@set:Deprecated("", level = DeprecationLevel.HIDDEN)
var String.p: Int get() = 0; set(v) { println(v) }
@Suppress("DEPRECATION_ERROR")
fun f(a: Any) { if (a is String) with(a) { p++ } }
fun main() { f("") }
