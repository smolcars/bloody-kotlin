// CASE: gives way to an extension
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B get() = "hidden" }
val R.B get() = "visible"
fun main() { val r = R(); println(with(r) { B }); println(r.B); val n: R? = r; println(n?.B); println(r.let { it.B }); println(r.run { this.B }) }
// CASE: in its class
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"
  fun f() = B; fun g() = this.B; fun h() = run { B }; inner class I { fun i() = B + this@R.B }; val x = B; val y by lazy { B } }
val R.B get() = "visible"
fun main() { val r = R(); println(r.f() + r.g() + r.h() + r.I().i() + r.x + r.y) }
// CASE: on accessor
class R { val B: String @Deprecated("", level = DeprecationLevel.HIDDEN) get() = "hidden"
  fun f() = B; fun g() = this.B }
val R.B get() = "visible"
fun main() { val r = R(); println(r.f() + r.g() + r.B + with(r) { B }) }
// CASE: writes
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String = "hidden"; set(v) { println("R $v"); field = v }
  fun f() { B = "own"; this.B = "this" } ; init { B = "init"; println(B) } }
var R.B: String get() = "visible"; set(v) { println("ext $v") }
fun main() { val r = R(); r.B = "1"; with(r) { B = "2"; println(B) }; r.f(); val n: R? = r; n?.B = "3"; r.B = r.B + "x"; with(r) { B = B + "y" } }
// CASE: compound assignments
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: Int = 1; set(v) { println("R $v"); field = v }
  fun f() { B += 1; this.B += 1; B++; ++B; this.B++ } }
var R.B: Int get() = 10; set(v) { println("ext $v") }
fun main() { val r = R(); r.B += 1; with(r) { B += 2; B++; println(B++) }; r.f(); r.B++; println(++r.B) }
// CASE: outer receiver and top
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; fun f() = C; @get:Deprecated("", level = DeprecationLevel.HIDDEN) val C: String get() = "hidden" }
class S { val B = "outer" }
val C = "top"
fun main() { val r = R(); println(with(S()) { with(r) { B } }); println(with(r) { C }); println(r.f()) }
// CASE: writes before outer
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String = ""; set(v) { println("R $v") }
@get:Deprecated("", level = DeprecationLevel.HIDDEN) var C: String = ""; set(v) { println("R $v") }
fun f() { C = "own"; println(C); C += "x" } }
class S { var B = "outer" }
var C = "top"
fun main() { val r = R(); with(S()) { with(r) { B = "1"; println(B); B += "2" }; println(B) }; with(r) { C = "3"; println(C) }; r.f(); println(C) }
// CASE: overrides
open class P { open val B: String get() = "parent" }
class R : P() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) override val B: String get() = "hidden"; fun f() = B; fun g() = super.B }
val R.B get() = "visible"
val P.B get() = "visible parent"
fun main() { val r = R(); println(r.B); println(with(r) { B }); println(r.f()); println(r.g()); val p: P = r; println(p.B); if (p is R) { println(p.B); println(with(p) { B }) } }
// CASE: overridden
open class P { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open val B: String get() = "hidden" }
class R : P() { override val B: String get() = "own" }
class Q : P()
val P.B get() = "visible"
fun main() { println(R().B); println(Q().B); println(P().B); println(with(R()) { B }); println(with(Q()) { B }) }
// CASE: interface
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String }
class R(override val B: String) : I
class D(i: I) : I by i
val I.B get() = "visible"
val D.B get() = "visible D"
fun <T : I> f(t: T) = t.B
fun main() { println(R("r").B); val i: I = R("i"); println(i.B); println(D(i).B); println(f(R("t"))); println(with(D(i)) { B }) }
// CASE: constructor
class R(@get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String, @get:Deprecated("", level = DeprecationLevel.HIDDEN) var C: String) { val x = B; fun f() = B; init { println(B); C = "c"; } fun g() { C = "g" } }
val R.B get() = "visible"
val R.C get() = "visible"
fun main() { val r = R("hidden", "hidden"); println(r.x + r.f() + r.B + r.C); r.C = "1"; r.g(); println(with(r) { B + C }) }
// CASE: object and companion
object O { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; fun f() = B; class N { fun f() = B } }
class C { companion object { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden" }; fun f() = B }
val B = "top"
val O.B get() = "ext"
val C.Companion.B get() = "ext"
fun main() { println(O.B); println(O.f()); println(O.N().f()); println(C.B); println(C().f()); println(with(O) { B }) }
// CASE: enum entry
enum class E { A, B; fun f(r: R) = with(r) { B.toString() } ; fun g(r: R) { with(r) { C = "1"; println(C) } } }
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; @get:Deprecated("", level = DeprecationLevel.HIDDEN) var C: String = "" ; set(v) { println("R $v") } }
val C = "top"
fun main() { println(E.A.f(R())); E.A.g(R()) }
// CASE: of a library
// FILE: lib/Lib.kt
package lib
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden" }
class Own : R()
// FILE: Main.kt
import lib.*
val R.B get() = "visible"
class S : R() { fun f() = B; fun g() = this.B }
fun main() { val r = R(); println(r.B); println(with(r) { B }); println(S().f() + S().g()); println(Own().B) }
// CASE: smart cast
open class P
class R : P() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden" }
val P.B: String? get() = "visible"
fun main() { val p: P = R(); if (p is R) { println(p.B); println(with(p) { B }) }; val r = R(); if (r.B != null) println(r.B!!.length) }
// CASE: private
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) private val B: String = "hidden"; fun f() = B; fun g(r: R) = r.B }
val R.B get() = "visible"
val B = "top"
fun main() { println(R().B); println(R().f()); println(R().g(R())) }
// CASE: protected
open class P { @get:Deprecated("", level = DeprecationLevel.HIDDEN) protected var B: String = "hidden"; fun f(p: P) = p.B + B }
class R : P() { fun g() = B; fun h() { B = "x"; println(B) } }
val P.B get() = "visible"
val B = "top"
fun main() { println(P().B); println(P().f(R())); println(R().g()); R().h() }
// CASE: beside another
class X
class R { context(x: X) @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; val B: String get() = "plain"
 @get:Deprecated("", level = DeprecationLevel.HIDDEN) val C: String get() = "hidden"; context(x: X) val C: String get() = "ctx" }
fun main() { context(X()) { val r = R(); println(r.B); println(with(r) { B }); println(r.C); println(with(r) { C }) } }
// CASE: java field
// FILE: J.java
public class J { public String B = "java"; }
// FILE: Main.kt
class R : J() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String get() = "hidden"; set(v) { println("R $v") }; fun f() { B = "1"; println(B) } }
fun main() { val r = R(); println(r.B); println(with(r) { B }); r.f(); r.B = "2" }
// CASE: java overrides
// FILE: J.java
public class J extends R { public String getB() { return "java"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open val B: String get() = "hidden" }
val R.B get() = "visible"
fun main() { println(J().B); println(with(J()) { B }) }
// CASE: java overrides setter only
// FILE: J.java
public class J extends R { public void setB(String s) { System.out.println("java " + s); } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var B: String get() = "hidden"; set(v) { } }
val R.B get() = "visible"
fun main() { println(J().B); J().B = "x"; println(with(J()) { B }) }
// CASE: generic
class R<T>(@get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: T)
val <T> R<T>.B: Int get() = 5
val R<String>.B: String get() = "s"
fun main() { println(R(1).B + 1); println(R("").B.length); println(with(R(1)) { B + 1 }) }
// CASE: index
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: MutableList<Int> get() = mutableListOf(1); fun f() { B[0] = 9; B[0] += 1 } }
val shown = mutableListOf(5)
val R.B: MutableList<Int> get() = shown
fun main() { val r = R(); r.B[0] = 6; println(shown); with(r) { B[0] += 1 }; println(shown); r.f(); println(shown); r.B += 4; println(shown); for (i in r.B) println(i); println(5 in r.B) }
// CASE: assigning operators
class V(var s: String) { operator fun plusAssign(o: String) { s += o; println("plusAssign $s") } }
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: V get() = V("hidden"); fun f() { B += "1" } }
val R.B: V get() = V("visible")
fun main() { val r = R(); r.B += "2"; with(r) { B += "3" }; r.f() }
// CASE: in the header of a constructor
open class P(val s: String)
class R(@get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String, val c: String = B) : P(B) { constructor(i: Int) : this("s$i") { println(B) }; val d = B; val e = c; val l = { B }; init { println(B) } }
val B = "top"
fun main() { val r = R("p"); println(r.c + r.s + r.d + r.e + r.l()); R(1) }
// CASE: read before a call of the name
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: R get() = this; val C = "c"; fun B() = R(); fun f() = B().B.C; operator fun invoke() = R() }
val R.B get() = R().also { println("visible") }
fun main() { val r = R(); println(r.B().B.C); println(with(r) { B().B().C }); println(r.f()) }
// CASE: by a class delegate
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String }
class N : I { override var B = "n" }
class S : I by N() { fun f() = B; fun g() { B = "g" } }
val B = "top"
fun main() { val s = S(); println(with(s) { B }); println(s.f()); s.g(); s.B = "x"; println(N().B); with(N()) { println(B) } }
// CASE: smart cast this
open class P { fun f() = when (this) { is R -> B; else -> "none" }; fun g() { if (this is R) { B = "g"; println(B); println(this.B) } } }
class R : P() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String get() = "hidden"; set(v) { println("R $v") } }
val B = "top"
val R.B get() = "visible"
fun main() { println(R().f()); R().g() }
// CASE: local and param
class R(@get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String) { fun f(B: String) = B; val z = B.length; fun g() { val B = "local"; println(B) } }
val B = "top"
fun main() { val r = R("hidden"); println(r.f("p") + r.z); r.g(); println(with(r) { B }) }
// CASE: nested lambdas with the same name
class R(val n: Int) { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: Int get() = -1 }
val R.B: Int get() = n
class S { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: Int get() = -2; val x = R(3) }
fun main() { println(with(S()) { with(x) { B } }); println(with(R(4)) { with(S()) { B } }); println(R(1).run { listOf(R(2).B, B).map { it + B } }) }
// CASE: a function of the name is called
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val f: () -> String get() = { "hidden" }; fun f() = "function"; fun g() = f() }
fun main() { val r = R(); println(r.f() + r.g()); println(with(r) { f() }) }
// CASE: bounds of a type parameter
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String }
interface J { val B: String }
class X : I, J { override val B get() = "X" }
val I.B get() = "visible"
fun <T> f(t: T) where T : I, T : J = t.B
fun <T> g(t: T) where T : J, T : I = t.B
fun main() { println(f(X())); println(g(X())) }
// CASE: java overrides the getter of a var
// FILE: J.java
public class J extends R { public String getB() { return "java"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var b: String = "hidden"; set(v) { println("R $v") } }
val R.b get() = "visible"
fun main() { println(with(J()) { b }); println(J().b) }
// CASE: java overrides both accessors
// FILE: J.java
public class J extends R { public String getB() { return "java"; } public void setB(String s) { System.out.println("java " + s); } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var b: String = "hidden"; set(v) { println("R $v") } }
var R.b get() = "visible"; set(v) { println("ext $v") }
fun main() { println(J().b); J().b = "1"; J().b += "z"; with(J()) { b += "z" } }
// CASE: java overrides the getter of a var that it can't name
// FILE: J.java
public class J extends R { public String getB() { return "java"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var B: String = "hidden"; set(v) { println("R $v") } }
val R.B get() = "visible"
fun main() { println(with(J()) { B }); println(J().B) }
// CASE: below the java getter
// FILE: J.java
public class J extends R { public String getB() { return "java"; } }
// FILE: K.java
public class K extends J { }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var b: String = "hidden"; set(v) { println("R $v") } }
val R.b get() = "visible"
fun main() { val r: R = K(); println(r.b); println(K().b); with(K()) { println(b); b = "w" } }
// CASE: java overrides getters of a library
// FILE: lib/Lib.kt
package lib
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open val b: String get() = "hidden"; @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var c: String = "hidden" }
// FILE: J.java
public class J extends lib.R { public String getB() { return "java"; } public String getC() { return "java"; } }
// FILE: Main.kt
import lib.*
val R.b get() = "visible"
val R.c get() = "visible"
fun main() { println(J().b + J().c); with(J()) { println(b + c) } }
// CASE: java overrides with another type
// FILE: J.java
public class J extends R { public String getB() { return "java"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var b: CharSequence = "hidden"; set(v) { println("R $v") } }
fun main() { println(J().b.length); val s: String = J().b; println(s); with(J()) { println(b.substring(1)) } }
// CASE: a read whose value is called
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val f: () -> String get() = { "hidden" } ; fun g() = f.invoke() + (f)() }
val R.f: () -> String get() = { "visible" }
fun main() { val r = R(); println(r.f.invoke()); println(with(r) { f.invoke() }); println((r.f)()); println(r.g()) }
// CASE: a value in parentheses is called
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val f: () -> String get() = { "hidden" }; fun g() = (f)() + (this.f)() }
val R.f: () -> String get() = { "visible" }
fun main() { val r = R(); println((r.f)()); println(((r.f))()); println(with(r) { (f)() }); println(r.g()); val n: R? = r; println((n?.f)?.invoke()) }
// CASE: a value in parentheses beside a function
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val f: () -> String get() = { "hidden" }; val g: () -> String get() = { "g" }; fun g() = "fun" }
fun R.f() = "function"
val R.f: () -> String get() = { "visible" }
fun main() { val r = R(); println((r.f)() + (r.g)() + r.g()); with(r) { println((f)() + (g)() + g()) } }
// CASE: a java getter that has another property
// FILE: J.java
public class J extends R { public String getURL() { return "java"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var uRL: String = "hidden" }
val R.uRL get() = "visible"
fun main() { println(J().uRL); println(with(J()) { uRL }) }
// CASE: java overrides a getter that may be null
// FILE: J.java
public class J extends R { public String getB() { return "java"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var b: String? = "hidden" }
fun main() { val s: String = J().b; println(s); val t: String = with(J()) { b }; println(t) }
// CASE: java overrides one of a library that may be null
// FILE: lib/Lib.kt
package lib
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var b: String? = "hidden" }
// FILE: J.java
public class J extends lib.R { public String getB() { return "java"; } }
// FILE: Main.kt
fun main() { val s: String = J().b; println(s); val t: String = with(J()) { b }; println(t) }
// CASE: java overrides a boolean getter
// FILE: J.java
public class J extends R { public boolean isB() { return true; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var isB: Boolean = false }
val R.isB get() = "visible"
fun main() { println(J().isB); println(with(J()) { isB }); println(R().isB) }
// CASE: a java getter with an acronym
// FILE: J.java
public class J extends R { public String getURL() { return "java"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var url: String = "hidden" }
val R.url get() = "visible"
fun main() { println(J().url); println(with(J()) { url }) }
// CASE: java overrides and a smart cast
// FILE: J.java
public class J extends R { public String getB() { return "java"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var b: String = "hidden" }
val R.b get() = "visible"
fun main() { val r: R = J(); if (r is J) println(r.b); println(r.b); val n: R? = r; println(n?.b); if (n is J) println(n?.b) }
// CASE: java overrides twice
// FILE: J.java
public class J extends R { public String getB() { return "java"; } }
// FILE: K.java
public class K extends J { public String getB() { return "k"; } public void setB(String s) { System.out.println("set " + s); } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var b: String = "hidden" }
val R.b get() = "visible"
fun main() { println(K().b); K().b = "x"; K().b += "y"; println(J().b); with(K()) { b += "z" } }
