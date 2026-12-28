// CASE: fun block
// NAMES:
fun f() { }
// CASE: fun expr
// NAMES:
fun f(x: Int): Int = x * 2
// CASE: brace on next line
// NAMES:
fun f()
{
}
// CASE: params trailing comma
// NAMES:
fun f(a: Int, b: String?,) {}
// CASE: top-level props
// NAMES:
val a = 1
var b: Long = 2L
private val c = "x"
// CASE: class
// NAMES:
class P(val x: Int, var y: Double, z: String) {
 init { println(z) }
 fun m() = x
}
// CASE: class without body
// NAMES:
class E(val v: Int)
// CASE: semicolons
// NAMES:
fun f() { val a = 1; val b = 2; println(a + b) }
// CASE: if else on new line
// NAMES:
fun f(c: Boolean) {
 if (c) println(1)
 else println(2)
}
// CASE: if expression
// NAMES:
fun f(c: Boolean) = if (c) 1 else 2
// CASE: when subject
// NAMES:
fun f(x: Int) = when (x) {
 1, 2 -> "a"
 in 3..4 -> "b"
 !in 0..9 -> "c"
 else -> "d"
}
// CASE: definitely non-nullable type
// NAMES:
fun <T> f(x: T & Any, l: List<T & Any>?): (T & Any) -> T = { it }
// CASE: local extension function
// NAMES:
fun f() { fun Int.g() = 1 }
// CASE: local function with expression body and semicolons
// NAMES:
fun f() { fun a() = 1; ; println(a()); fun b() { }; println(b()); fun c() = 2; }
fun g() = 1; fun h() = 2
// CASE: anonymous function
// NAMES:
fun f() = fun(x: Int) = x
// CASE: labels in backticks
// NAMES:
fun f(p: Int) {
 `yield`@ p
 `a b`@ for (i in 1..2) { break@`a b` }
}
// CASE: type arguments of a call's result
// NAMES:
// ONLY JETBRAINS: Main.kt:1:9: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:2:9: CANNOT_INFER_PARAMETER_TYPE
val a = f()<String>(1)
val b = g()<Int>() { }
// CASE: anonymous function on next line
// NAMES:
val f =
    fun (x: Int): Int { return x }
// CASE: anonymous extension function
// NAMES:
fun f(x: Int) = when (x) {
 0 -> null
 else -> fun Int.() { }
}
// CASE: when guard
// NAMES:
fun f(x: Int) = when (x) { 1 if x > 0 -> 1
 else if x < 0 -> 2
 else -> 0 }
// CASE: when no subject
// NAMES:
fun f(x: Int) = when {
 x < 0 -> 1
 else -> 2
}
// CASE: loops
// NAMES:
fun f() {
 for (i in 0 until 10 step 2) { continue }
 while (true) break
}
// CASE: ranges
// NAMES:
fun f() { for (i in 10 downTo 1) {}; for (i in 0..<3) {} }
// CASE: safe calls and elvis
// NAMES:
fun f(s: String?) = s?.length ?: -1
// CASE: chain across lines
// NAMES:
fun f(s: String) = s
  .uppercase()
  .lowercase()
// CASE: elvis on next line
// NAMES:
fun f(s: String?) = s
  ?: "default"
// CASE: logic across lines
// NAMES:
fun f(a: Boolean, b: Boolean) = a
  && b
  || !a
// CASE: newlines in parens
// NAMES:
fun f() = g(
  1,
  2
)
// CASE: templates
// NAMES:
fun f(n: Int) = "n=$n sq=${n * n} esc=\$n"
// CASE: not null
// NAMES:
fun f(s: String?) = s!!.length
// CASE: postfix inc
// NAMES:
fun f() { var i = 0; i++; i-- }
// CASE: compound assign
// NAMES:
fun f() { var i = 0; i += 1; i -= 1; i *= 2; i /= 2; i %= 2 }
// CASE: return forms
// NAMES:
fun f(x: Int?): Int {
 val y = x ?: return 0
 return y
}
// CASE: comments
// NAMES:
/* block /* nested */ */ fun f() { // line
}
// CASE: literals
// NAMES:
val a = 0x1F
val b = 0b101
val c = 1_000L
val d = 1.5e3
val e = null
val f = true
// CASE: imports
// NAMES:
import java.util.Random
import java.util.*; import java.math.BigInteger as Big

fun f() {}
// CASE: qualified types
// NAMES:
fun f(r: java.util.Random?): java.lang.StringBuilder = java.lang.StringBuilder()
// CASE: generic class
// NAMES:
class Box<out T : Any, in U, V>(val v: T) {
 fun <W : Comparable<W>> m(w: W): Box<T, *, out W>? = null
}
// CASE: type args
// NAMES:
fun f(m: java.util.HashMap<String, java.util.ArrayList<Int?>>?) {}
// CASE: call type args
// NAMES:
// ONLY JETBRAINS: Main.kt:1:18: UNRESOLVED_REFERENCE
fun f() = g<Int, Box<String>>(1).h<Long>()
// CASE: comparisons
// NAMES:
fun f(a: Int, b: Int) = a < b && b > a
// CASE: function types
// NAMES:
fun f(g: (Int, String?) -> Unit, h: () -> (Int) -> Int, k: ((Int) -> Int)?, n: (x: Int) -> Int) {}
// CASE: function type args
// NAMES:
val m: java.util.HashMap<String, (Int) -> Int>? = null
fun f() = g<(Int) -> Int>(h)
// CASE: function types with receivers
// NAMES:
fun f(g: String.() -> Unit, h: Int.(String) -> Int, k: (String.() -> Unit)?, m: List<Int>?.(x: Int) -> Unit) {}
// CASE: qualified this
// NAMES:
// OTHER COLUMNS: Main.kt:1:34
class A { fun f() = g { this@A.h(this@g) } }
// CASE: lambdas
// NAMES:
val a = { }
val b = { x: Int, y -> x + y }
val c = { -> 1 }
val d = {
  it
}
val e = { _, x -> x }
// CASE: trailing lambdas
// NAMES:
// ONLY JETBRAINS: Main.kt:5:2: CANNOT_INFER_PARAMETER_TYPE
fun f() {
 g { it }
 h(1) { x -> x }
 o.m { }
 k<Int> { 1 }(2)
}
// CASE: labeled trailing lambda after type arguments
// NAMES:
fun f() = k<Int> sc@{ return@sc 1 }
// CASE: labeled return
// NAMES:
fun f() = g { if (it) return@g 1
 return@g
}
// CASE: labeled loops
// NAMES:
fun f() {
 outer@ for (i in 0..1) { inner@ while (true) { break@outer; continue@inner } }
 l@ do { continue@l } while (false)
}
// CASE: labeled lambdas
// NAMES:
fun f() {
 xs.forEach lit@{ return@lit }
 g(1) l@{ }
 val h = l@{ x: Int -> return@l x }
}
// CASE: delegated properties
// NAMES:
val a by lazy { 1 }
class C {
 private var b: Int by
  d()
 private set
}
fun f() { val c: Int by m }
// CASE: object expressions
// NAMES:
fun f() = object { val x = 1 }
fun g() = h(object : A(1), I {
 override fun m() = 2
}, 3)
val r = object
 : Runnable { override fun run() {} }
// CASE: do-while
// NAMES:
// ONLY JETBRAINS: Main.kt:3:6: UNRESOLVED_REFERENCE
fun f() {
 do { val x = 1 } while (x < 1)
 do x++
 while (x < 5)
}
// CASE: lambda statements
// NAMES:
fun f() = g {
 val x = 1; println(x)
 x
}
// CASE: conditions before braces
// NAMES:
fun f(a: Int, b: Int) {
 if (a < b) { }
 while (a > b) { }
 when (a) { 1 -> {}; else -> {} }
}
// CASE: raw strings
// NAMES:
// ONLY OURS: Main.kt:2:11: UNINITIALIZED_VARIABLE
// ONLY OURS: Main.kt:2:15: UNINITIALIZED_VARIABLE
val a = """x
  "q" \n $a ${a + 1}"""
val b = """"""""
// CASE: strings in templates
// NAMES:
fun f(m: Map<String, Int>) = "${m["a"]} ${if (m.isEmpty()) "}" else "{"} ${"${1}"}"
// CASE: non-ASCII names
// NAMES:
val π = 3.14
fun größe(ä: Int) = ä + π
// CASE: negation of is-names
// NAMES:
fun f(s: String) = !s.isEmpty() && !isOk(s)
// CASE: modifier names
// NAMES:
fun f(value: Int, data: Int, open: Int) = value + data + open
// CASE: private constructor
// NAMES:
class A private constructor(val x: Int)
class B internal constructor() {}
// CASE: secondary constructors
// NAMES:
// OTHER COLUMNS: Main.kt:12:2
class A(val x: Int) {
 constructor(s: String, k: Int = 1) : this(s.length * k) {
  println(s)
 }
 private constructor() : this(0)
}
class B : E {
 constructor(m: String) : super(m)
 constructor()
 {
 }
 @Inject constructor(x: Int)
  : this(x.toString())
}
// CASE: local functions
// NAMES:
// ONLY JETBRAINS: Main.kt:4:2: INAPPLICABLE_INFIX_MODIFIER
fun f(open: Int) {
 fun g(x: Int = 1): Int = x
 fun <T> h(t: T) { println(t) }
 infix fun k(y: Int) = 0
 open + 1
 private fun p() {}
}
// CASE: class delegation
// NAMES:
// OTHER COLUMNS: Main.kt:5:19
class A(b: I, val c: J) : B(), I by b, J by c
class C : I by f(1) {
 fun g() {}
}
class D : I by run({ x })
// CASE: identity equality
// NAMES:
fun f(a: Any, b: Any?) = a === b || b !== null
// CASE: callable references
// NAMES:
// ONLY JETBRAINS: Main.kt:1:85: UNRESOLVED_REFERENCE
// OTHER COLUMNS: Main.kt:1:24 Main.kt:1:46 Main.kt:1:83
fun f(x: Any) = listOf(::g, String::length, x::m, this::n, a.b.C::d, Box<*>::get, ::C)
// CASE: class literals
// NAMES:
// ONLY JETBRAINS: Main.kt:1:17: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:1:17: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:1:99: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:1:99: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// OTHER COLUMNS: Main.kt:1:57
fun f(x: Any) = listOf(A::class, a.b.C::class.java, Map.Entry<*, *>::class, x::class, this::class.java)
// CASE: annotations
// NAMES:
// OTHER COLUMNS: Main.kt:4:28 Main.kt:4:36 Main.kt:6:11 Main.kt:9:29 Main.kt:9:9
@file:Suppress("X")
package a
@Deprecated("x", level = DeprecationLevel.HIDDEN)
@JvmName("g") public fun f(@Ann x: @Ann2 Int): Int {
  @Suppress("UNCHECKED_CAST")
  val y = @Ann3 x
  return y
}
class A @Inject constructor(@param:Named("n") val n: Int) {
  @Volatile
  var v = 1
  @[A B] fun g() {}
}
// CASE: annotation classes
// NAMES:
annotation class A
@Target(AnnotationTarget.CLASS) annotation class B(val x: Int, vararg val ys: String)
class C { annotation class D }
// CASE: unsigned literals
// NAMES:
val a = 1u + 0xFFu + 1uL + 18446744073709551615u
// CASE: variables assigned later
// NAMES:
fun f(c: Boolean) {
 val x: Int
 var y: String
 if (c) x = 1 else x = 2
}
// CASE: reified type parameters
// NAMES:
inline fun <reified T : Any, reified U> f(x: Any) = x is T && U::class == T::class
// CASE: inline functions
// NAMES:
inline fun f(noinline g: () -> Unit, crossinline h: () -> Unit) { g(); h() }
// CASE: value classes
// NAMES:
@JvmInline
value class A(val x: Int)
@kotlin.jvm.JvmInline internal value class B(override val y: String) : I
fun f(value: Int) = value
// CASE: accessor annotations on their own lines
// NAMES:
// ONLY OURS: Main.kt:9:3: INAPPLICABLE_TARGET_ON_PROPERTY
// OTHER COLUMNS: Main.kt:6:3 Main.kt:9:3
class A {
 val a: Int
  @JvmName("n")
  get() = 1
 var b = 1
  @Ann
  private set
 val c = 2
  @get:Ann get
}
// CASE: return types on the next line
// NAMES:
fun f(x: Int)
 : Int = x
fun <T> g()
        : List<T> {
 return listOf()
}
fun h():
  Int = 1
// CASE: by on the next line
// NAMES:
object A : I
by b()
val x: Int
 by lazy { 1 }
// CASE: bounds on the next line
// NAMES:
class A<E, B
: C<E>>
fun <
 T,
 R : Any,
> f() {}
// CASE: if and parenthesis on different lines
// NAMES:
fun f(c: Boolean) = if
 (c) 1 else 2
// CASE: function type arrow on the next line
// NAMES:
fun f(g: (Int)
 -> Int): (Int, Int)
  -> Int = h
// CASE: annotated expression bodies
// NAMES:
fun f() =
 @Suppress("x")
 when (x) { else -> 1 }
// CASE: trailing comma in when
// NAMES:
fun f(x: Int) = when (x) {
 1,
 2,
 -> 3
 else -> 4
}
// CASE: lambdas as branch bodies
// NAMES:
// ONLY OURS: Main.kt:3:7: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:4:10: ARGUMENT_TYPE_MISMATCH
fun f(c: Boolean) = if (c) { x -> x } else { y: Int -> y }
fun g(x: Int) = when (x) {
 0 -> { a, b -> a }
 else -> { -> 1 }
}
// CASE: else on the next line in a when branch
// NAMES:
fun f(x: Int?) {
 when (x) {
  null -> if (c) return
  else -> g()
 }
}
// CASE: lambda arrow on the next line
// NAMES:
fun f() = g { x
 -> x }
// CASE: type arguments and lambda on the next line
// NAMES:
// ONLY JETBRAINS: Main.kt:3:4: CANNOT_INFER_VALUE_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:3:7: CANNOT_INFER_VALUE_PARAMETER_TYPE
fun f() = xs
 .fold<Int, Int>
 { a, b -> a + b }
// CASE: lambda on the next line is trailing
// NAMES:
fun f() {
 g()
 { 1 }
}
// CASE: callable reference on a nullable type
// NAMES:
val f = String?::plus
// CASE: types of inner classes of generic classes
// NAMES:
fun f(x: Outer<*>.Inner, y: A<Int>.B.C<String>?) = x as Outer<Int>.Inner
// CASE: named function type parameters in type arguments
// NAMES:
val a = ArrayList<(call: Call, id: String) -> Unit>()
// CASE: receiver in parentheses
// NAMES:
fun f(g: (List<*>).() -> Int) {}
// CASE: trailing comma in an index
// NAMES:
fun f() = m[
 1,
 2,
]
// CASE: empty loop body
// NAMES:
fun f() { while (g());
 }
// CASE: annotations on catch parameters and type parameters
// NAMES:
// OTHER COLUMNS: Main.kt:1:6
fun <@A T> f() {
 try { } catch (@Suppress("x") e: E) { }
}
// CASE: annotated primary constructor on the next line
// NAMES:
// OTHER COLUMNS: Main.kt:2:1
class A<S>
@Inject
internal constructor(val s: S)
// CASE: typealiases
// NAMES:
// ONLY JETBRAINS: Main.kt:3:1: ACTUAL_TYPE_ALIAS_WITH_COMPLEX_SUBSTITUTION
typealias A = Int
private typealias F<T> = (T) -> Unit
actual typealias L = java.util.ArrayList<String>
class C {
 typealias N = String
}
// CASE: setters
// NAMES:
class A {
 var a = 1
  set(value) { field = value }
 var b = 2
  private set(v: Int) = g(v)
 var c: Int
  get() = 1
  set(x,) {}
}
// CASE: lateinit and tailrec
// NAMES:
class A { lateinit var a: String }
lateinit var b: String
fun f() {
 lateinit var c: String
 tailrec fun g(n: Int): Int = if (n == 0) 0 else g(n - 1)
}
tailrec fun h(n: Int) {}
// CASE: local classes
// NAMES:
fun f() {
 class A(val x: Int)
 data class P(val a: Int)
 open class B { fun g() = 1 }
}
// CASE: expect and actual
// NAMES:
// ONLY JETBRAINS: Main.kt:4:16: NOT_A_MULTIPLATFORM_COMPILATION
// ONLY JETBRAINS: Main.kt:8:3: NOT_A_MULTIPLATFORM_COMPILATION
expect fun f(): Int
actual fun f(): Int = 1
expect class A(x: Int) { fun g() }
actual class A actual constructor(x: Int) {
 actual fun g() {}
}
actual class B
  actual constructor()
// CASE: redundant nullable types
// NAMES:
// ONLY JETBRAINS: Main.kt:5:14: UNRESOLVED_REFERENCE
// OTHER COLUMNS: Main.kt:3:13 Main.kt:4:20 Main.kt:5:11
val a: Int?? = null
val b: (Int?)? = null
val c: Int? ? = null
val d = String ? ? :: length
fun f(g: (@A C)?.() -> C) {}
// CASE: empty if branches
// NAMES:
fun f(a: Boolean, b: Int) {
 val x = if (a) else b
 if (true) return else return
}
// CASE: float literals out of range
// NAMES:
val a = 1e999
val b = 1e-999f
val c = 3.4e39f
// CASE: labeled declarations
// NAMES:
fun f() {
 L@ val x = 1
 M@ fun g() { return@M }
}
// CASE: annotated reified type parameters
// NAMES:
// OTHER COLUMNS: Main.kt:1:21 Main.kt:1:27
inline fun <reified @A T, @B reified U> f() {}
// CASE: annotation arguments before a declaration
// NAMES:
// OTHER COLUMNS: Main.kt:1:1 Main.kt:2:1
@A (1) typealias T = Int
@B ("x") fun f() {}
// CASE: trailing commas in lambda and catch parameters
// NAMES:
val g = { x: Int, -> x }
fun f() {
 try { } catch (e: Exception,) { }
}
// CASE: declarations on one line
// NAMES:
class A { fun a() {} fun b() {} }
class A2 { fun a() {} val x = 1 }
fun a() {} fun b() {}
class A3 { fun a() = 1 fun b() {} }
class B fun f() {}
typealias T = Int fun g() {}
class A4 { init {} class B {} object O {} fun f() {} }
class A5(val x: Int) { constructor() : this(1) {} fun f() {} }
interface I { fun a() fun b() }
enum class E { X, Y; fun a() {} fun b() {} }
val o = object { fun a() {} fun b() {} }
