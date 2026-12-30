// CASE: accessors_of_two_super_calls
// REJECT: the same JVM signature
interface Aa { fun n() = "Aa" }
interface BB { fun n() = "BB" }
class C : Aa, BB { override fun n() = "C"
  internal inline fun u() = super<Aa>.n() + super<BB>.n() }
fun main() { println(C().u()) }

// CASE: accessor_of_a_private_constructor
// REJECT: the same JVM signature
class C(val n: Int = 0) { private constructor(a: Int, b: Int) : this(a + b)
  internal inline fun u() = C(n, 5).n }
fun main() { println(C(3).u()) }

// CASE: bodies_that_differ_in_null
// REJECT: the same JVM signature
interface Base<T> { fun p(x: T) = "B" }
interface I : Base<String?> { fun p(x: String) = "I" }
class C : I
fun main() { println(C().p("") + C().p(null)) }

// CASE: body_of_an_extension_beside_a_superclass
// REJECT: the same JVM signature
interface Base<T> { fun p(x: T) = "B" }
interface I : Base<Number> { fun Number.p() = "I" }
open class S : Base<Number>
class C : S(), I
fun main() { println(C().p(1)); with(C()) { println(1.p()) } }

// CASE: bodies_of_an_interface
// REJECT: the same JVM signature
interface B<T> { fun p(x: T) = "B"; val a: T get() = TODO(); fun r(): T = TODO(); fun q(x: Int): T = TODO(); fun abs(x: T) }
interface I : B<List<String>> { fun p(x: List<Int>) = "I" }
interface I1 : B<String> { fun getA(): String = "" }
interface I2 : B<Int> { fun getA(): Int = 1 }
interface I3 : B<Int> { fun p(x: Int?) = "I" }
interface I4 : B<Int?> { fun p(x: Int) = "I" }
interface I5 : B<List<String>> { fun abs(x: List<Int>) {} }
interface I6 : B<List<String>> { fun p(x: List<Int>): String }
interface I7 : B<List<String>> { override fun p(x: List<String>) = "J" }
interface I8 : I7 { fun p(x: List<Int>) = "I" }
interface P<T> { fun p(x: List<T>) = "P" }
interface I9 : B<List<String>>, P<Int>
abstract class C1 : B<List<String>>, P<Int>
abstract class C2 : B<List<String>> { fun p(x: List<Int>) = "I" }
abstract class C3 : I6
abstract class C4 : I { override fun p(x: List<String>) = "J" }
abstract class C5 : I { override fun p(x: List<Int>) = "J" }
abstract class C6 : I { override fun p(x: List<Int>) = "J"; override fun p(x: List<String>) = "J" }
abstract class C7 : I2
abstract class C8 : I4
abstract class C9 : I5
abstract class C10 : I1
abstract class C11 : C1()
fun main() {}

// CASE: bodies_with_value_classes_and_receivers
// REJECT: the same JVM signature
@JvmInline value class V(val s: String)
interface B<T> { fun p(x: T) = "B"; fun T.e() = "e"; val T.g: String get() = ""; fun <U> u(x: U, y: T) = 1; suspend fun s(x: T): T = x }
interface I1 : B<String> { fun e(x: String) = "" }
interface I2 : B<String> { fun getG(x: String) = "" }
interface I3 : B<String> { fun u(x: Any?, y: String) = 1 }
interface I4 : B<List<Int>> { suspend fun s(x: List<String>): Any = x }
interface I5 : B<V> { fun `p-Wv3fJ18`(x: String) = "" }
@JvmInline value class C1(val i: Int) : I1
class C2 : I2
object C3 : I3
enum class C4 : I4 { A }
val x = object : I1 {}
fun f() { class L : I2 }
fun main() {}

// CASE: unit_getters_of_value_classes
// REJECT: the same JVM signature
interface I { val a: Unit }
@JvmInline value class V(val i: Int) : I { override val a: Unit get() = Unit }
@JvmInline value class V2(val i: I) : I by i
interface J { fun a(): Unit }
@JvmInline value class V4(val i: Int) : J { override fun a() {} }
interface K { val a: Nothing }
@JvmInline value class V5(val i: Int) : K { override val a: Nothing get() = TODO() }
class N(val i: Int) : I { override val a: Unit get() = Unit }
interface G<T> { val a: T }
@JvmInline value class V6(val i: Int) : G<Unit> { override val a: Unit get() = Unit }
@JvmInline value class V7(val i: G<Unit>) : G<Unit> by i
interface I2 { var b: Unit; val String.c: Unit }
@JvmInline value class V8(val i: Int) : I2 { override var b: Unit get() = Unit
   set(v) {}
 override val String.c: Unit get() = Unit }
@JvmInline value class V9(val i: Int) { val a: Unit get() = Unit }
fun main() { }

// CASE: inherited_unit_getters
// REJECT: the same JVM signature
interface I { val a: Unit get() = Unit }
@JvmInline value class V(val i: Int) : I
interface J : I { override val a: Unit get() = Unit }
@JvmInline value class V2(val i: Int) : J
fun main() { println(V(1).a); println(V2(1).a) ; V::class.java.declaredMethods.map { it.toString() }.sorted().forEach(::println) }

// CASE: unit_getters_overridden_twice
// REJECT: the same JVM signature
interface I { val a: Unit; val b: Unit? }
@JvmInline value class V(val i: Int) : I { override val a: Nothing get() = TODO()
  override val b: Unit get() = Unit }
abstract class AA { abstract val a: Unit }
interface J : I { override val a: Unit }
@JvmInline value class V2(val i: Int) : J { 
  override val a: Unit
    get() = Unit
  override val b: Unit? get() = Unit }
interface K<T> { val a: T }
interface L : K<Unit> { override val a: Unit }
@JvmInline value class V3(val i: Int) : L { override val a get() = Unit }
@JvmInline value class V4(val i: L) : L by i
@JvmInline value class V5(val i: L) : L by i { override val a: Unit get() = Unit }
interface M { val String.c: Unit get() = Unit; var d: Unit get() = Unit
  set(v) {} }
@JvmInline value class V6(val i: Int) : M
interface N : M { override val String.c: Unit }
interface N2 { val String.c: Unit get() = Unit }
@JvmInline value class V7(val i: Int) : N2
fun main() {}

// CASE: private_static_copies
// REJECT: the same JVM signature
open class P { fun f() = 1; open fun g() = 1; protected fun h() = 1; private fun i() = 1; internal fun j() = 1 }
class C : P() { companion object { @JvmStatic private fun f() = 2
 @JvmStatic fun g() = 2
 @JvmStatic private fun h() = 2
 @JvmStatic private fun i() = 2
 @JvmStatic private fun k() = 2 }
 fun k() = 1 }
class D { companion object { @JvmStatic private val x get() = 1
  @JvmStatic val y get() = 1
  @JvmStatic val z = 1 
  @JvmStatic private val w = 1 }
  fun getX() = 2
  fun getY() = 3
  fun getZ() = 3
  fun getW() = 3 }
fun main() { }

// CASE: static_size_of_a_collection
// REJECT: the same JVM signature
abstract class M : List<Int> { companion object { @JvmStatic fun getSize() = 1 } }
fun main() { }

// CASE: renamed_members_of_collections
// REJECT: the same JVM signature
abstract class M : List<Int> { companion object { @JvmStatic fun size() = 1 } }
abstract class M2 : List<Int> { fun getSize() = 1 }
abstract class M3 : List<Int> { fun size() = 1 }
abstract class M4 : Collection<String> { companion object { @JvmStatic fun contains(x: Any?) = false } }
abstract class M5 : AbstractList<Int>() { companion object { @JvmStatic fun getSize() = 1 } }
abstract class M6 : CharSequence { companion object { @JvmStatic fun length() = 1; @JvmStatic fun charAt(i: Int) = 'c'  } }
fun main() { }

// CASE: invoke_and_size_beside_bridges
// REJECT: the same JVM signature
interface F { fun invoke(): Any }
abstract class A1 : () -> Int, F
interface F2 : () -> Int { fun invoke(x: Int) = 1 }
class A3 : (Int) -> Int { override fun invoke(p1: Int) = 1; private fun invoke(x: Any?): Any = 1 }
class A4 : suspend (Int) -> Int { override suspend fun invoke(p1: Int) = 1; fun invoke(x: Any?, y: Any?): Any? = 1 }
class A5 : (Any?) -> Any? { override fun invoke(p1: Any?) = p1 }
open class A6 : (Any?) -> Any? { override fun invoke(p1: Any?) = p1 }
class A7 : A6() { override fun invoke(p1: Any?) = p1 }
interface F8 : (Int) -> Int { fun invoke(x: Any?): Any = 1 }
abstract class A9<T> : (T) -> T { fun invoke(x: Any): Any = 1 }
abstract class B1 : Collection<Int> { val getSize = 1; fun getSize(): Long = 1 }
abstract class B2 : Collection<Int> { override val size = 1; companion object { @JvmStatic fun getSize() = 1 } }
abstract class B3 : Collection<Int>
abstract class B4 : B3() { companion object { @JvmStatic fun getSize() = 1 } }
abstract class B5 : B3() { fun getSize() = 1; fun size() = 1 }
interface S { fun getSize(): Int }
abstract class B6 : B3(), S
abstract class B7 : Collection<Int>, S
interface S2 { val size: Int }
abstract class B8 : Collection<Int>, S2 
abstract class B9 : Collection<Int> { @JvmName("getSize") fun x() = 1 }
abstract class C1 : ArrayList<Int>() { fun getSize() = 1; fun size() = 1 }
abstract class C2 : java.util.AbstractList<Int>() { fun getSize() = 1; fun length() = 1 }
abstract class C3 : Collection<Int> { private fun getSize() = 1 }
abstract class C4 : Collection<Int> { private fun size() = 1 }
class C5(l: Collection<Int>) : Collection<Int> by l { private fun size() = 1 }
class C6(l: Collection<Int>) : Collection<Int> by l { companion object { @JvmStatic fun getSize() = 1 } }
fun main() {}

// CASE: boxed_forms
// REJECT: the same JVM signature
@file:OptIn(ExperimentalStdlibApi::class)
@JvmInline value class V(val s: String)
@JvmInline value class W(val s: Int)
class A {
  @JvmExposeBoxed("y") fun f(a: V) = "f"
  @JvmExposeBoxed("y") fun g(a: V) = "g"
}
class B {
  @JvmExposeBoxed("y") fun f(a: V) = "f"
  @JvmExposeBoxed("y") fun g(a: W) = "g"
}
@JvmExposeBoxed("y") fun f(a: V) = "f"
@JvmExposeBoxed("y") fun g(a: V) = "g"
class D {
  @JvmExposeBoxed fun f(a: V) = "f"
  @JvmExposeBoxed("f") fun g(a: V) = "g"
}
class E { @JvmExposeBoxed("getX") fun g(a: V): V = a
  @JvmExposeBoxed("getX") fun h(a: V): Int = 1 }
@JvmExposeBoxed class F { @JvmName("a") fun x(v: V) = 1
 @JvmName("a") fun y(v: W) = 1 }
@JvmExposeBoxed class G(val i: V) { constructor(s: String): this(V(s)) 
  @JvmExposeBoxed("getI") fun k() = V("") }
fun main() {}

// CASE: boxed_forms_of_constructors_and_members
// REJECT: the same JVM signature
@file:OptIn(ExperimentalStdlibApi::class)
@JvmInline value class V(val s: String)
@JvmInline value class W(val s: Int)
@JvmExposeBoxed class G(val i: W) {
  constructor(a: Int, w: W?) : this(W(a)) 
  constructor(a: Int, w: W) : this(W(a)) }
class H { companion object { @JvmStatic @JvmExposeBoxed("q") fun a(v: V) = 1
   }
  @JvmExposeBoxed("q") fun a(v: V) = 1 }
open class S { @JvmExposeBoxed("y") fun f(a: V) = 1 }
class T : S() {
  @JvmExposeBoxed("y") fun g(a: V) = 1 }
@JvmInline @JvmExposeBoxed value class X(val s: String = "a") {
  constructor() : this("b")
  fun a(v: V) = 1 }
@JvmInline value class Y(val s: String) {
  @JvmExposeBoxed("m") fun a(v: V) = 1
  @JvmExposeBoxed("m") fun b(v: V) = 1 }
class P { @get:JvmExposeBoxed("k") val a = V("")
  @JvmExposeBoxed("k") fun k2() = V("") }
@JvmExposeBoxed data class D(val a: V, val b: W) {
  @JvmName("component1") fun c() : V = a }
class Q { @JvmExposeBoxed("o") @JvmOverloads fun a(v: V, i: Int = 1) = 1
  @JvmExposeBoxed("o") fun b(v: V) = 1 }
fun main() {}

// CASE: renamed_members_of_java_collections
// REJECT: the same JVM signature
// FILE: JC.java
public abstract class JC implements CharSequence { public int length() { return 1; } }
// FILE: JL.java
public abstract class JL implements java.util.Map<String, Integer> { }
// FILE: Main.kt
abstract class A : JC() { fun getLength() = 1 }
abstract class A2 : JC() { companion object { @JvmStatic fun getLength() = 1 } }
abstract class A3 : JC() { fun length() = 1 }
abstract class A4 : JL() { fun getKeys(): Set<String> = setOf() }
abstract class A5 : JL() { fun keySet(): Set<String> = setOf() }
class A6 : Exception() { private fun getMessage(): String? = "" }
abstract class A7 : A() { fun getLength2() = 1 }
abstract class A8 : JC() 
abstract class A9 : A8() { companion object { @JvmStatic fun getLength() = 1 } }
@JvmInline value class V(val l: List<Int>) : List<Int> by l { fun getSize() = 1 }
@JvmInline value class V2(val l: List<Int>) : List<Int> by l { fun size() = 1 }
@JvmInline value class V3(val l: Int) : () -> Int { override fun invoke() = 1; fun invoke(x: Int): Any = 1 }
abstract class A10 : Map<String, Int> { companion object { @JvmStatic private fun getSize() = 1; @JvmStatic private fun size() = 1 } }
interface A11 : Collection<Int> { private fun size() = 1; private fun getSize() = 1 }
object A12 : AbstractList<Int>() { override val size = 1; override fun get(index: Int) = 1; fun getSize(x: Int) = 1; fun size() = 1 }
fun f() { val x = object : AbstractList<Int>() { override val size = 1; override fun get(index: Int) = 1; fun size() = 1 }
  abstract class L : Collection<Int> { fun getSize() = 1 } }
fun main() {}

// CASE: renamed_members_overridden_twice
// REJECT: the same JVM signature
// FILE: JC.java
public abstract class JC implements CharSequence { public int length() { return 1; } }
// FILE: Main.kt
abstract class A2 : JC() { fun charAt(i: Int) = 'c' }
abstract class A4 : List<Int> { fun toArray(): Array<Any?> = arrayOf() }
abstract class A5 : ArrayList<Int>() { fun size() = 1 }
abstract class A6 : ArrayList<Int>() { override val size = 1; fun size() = 1 }
abstract class A7 : JC() { override val length = 1; fun length() = 1 }
abstract class A8 : JC() { override fun get(index: Int) = 'c'; fun charAt(i: Int) = 'c' }
abstract class A9 : CharSequence { override fun get(index: Int) = 'c'; fun charAt(i: Int) = 'c' }
abstract class B1 : HashMap<String, Int>() { fun keySet(): MutableSet<String> = TODO(); fun size() = 1 }
abstract class B2 : HashMap<String, Int>() { fun values(): Int = TODO() }
abstract class B3 : HashMap<String, Int>() { override val keys: MutableSet<String> get() = TODO(); fun keySet(): MutableSet<String> = TODO() }
fun main() {}

// CASE: bodies_that_another_interface_overrides
interface B<T> { fun p(x: T): Any = "B"; val q: Any get() = 1; val Int.e: Any get() = 1; fun T.x(): Any = "Bx" }
interface D : B<String?> {
    override fun p(x: String?): String = "D"
    fun p(x: String): Any = "D2"
    override fun String?.x() = "Dx"
    fun String.x(): Any = "D2x"
}
interface D3 : B<String?> { abstract override fun p(x: String?): String; fun p(x: String): Any = "D3" }
class C : D
class C3 : D3 { override fun p(x: String?): String = "C3" }
fun main() {
    println(C().p("x"))
    println((C() as B<String?>).p(null)); with(C()) { println(null.x()) }
    println(C3().p("x")); println((C3() as B<String?>).p(null))
}

// CASE: hash_of_two_value_classes
// REJECT: the same JVM signature
@JvmInline value class V(val s: String)
@JvmInline value class W(val i: Int)
interface Base<T> { fun p(x: T, v: V): String = "B:$x:$v" }
class K : Base<W> { fun `p-Qru-V_Q`(x: Int, v: String): String = "K" }
fun main() { println(K().`p-Qru-V_Q`(1, "a")) }

// CASE: jvm_name_of_invoke
// REJECT: the same JVM signature
abstract class A : (Int) -> Int {
    @JvmName("invoke") fun foo(x: Any?): Any = 1
}
fun main() { println(A::class) }

// CASE: delegated_function_types
class W1<T>(f: () -> T) : () -> T by f
class W2(f: (Any?) -> Any?) : (Any?) -> Any? by f
class W3(f: (Int) -> Int) : (Int) -> Int by f
class W4(f: suspend () -> Any?) : suspend () -> Any? by f
class W5(l: List<Int>) : List<Int> by l
class W6(l: Map<String, Int>) : Map<String, Int> by l
class W7(l: MutableList<Any?>) : MutableList<Any?> by l
class W8(c: CharSequence) : CharSequence by c
class W9(c: Comparable<Any?>) : Comparable<Any?> by c
abstract class W10(f: (Any) -> Any) : (Any) -> Any by f
class W11(m: Map.Entry<Any?, Any?>) : Map.Entry<Any?, Any?> by m
class W12<A, B>(f: A.(B) -> Any?) : (A, B) -> Any? by f
interface F1 : (Any?) -> Any? { override fun invoke(p1: Any?): Any? = 1 }
class W13 : F1
class W14(f: F1) : F1 by f
interface G<T> { fun invoke(x: T): Any? }
class W15(g: G<Any?>) : G<Any?> by g
fun main() {
    println(W1 { "ok" }()); println(W2 { it }(1)); println(W3 { it }(1)); println(W5(listOf(1)).size); println(W6(mapOf("" to 1)).size); println(W7(mutableListOf(1)).size)
    println(W8("abc").length); println(W12<Int, Int> { it }(1, 2)); println(W13()(1)); println(W14(W13())(1))
}

// CASE: delegated_functions_beside_java_methods
// REJECT: the same JVM signature
interface I { fun invoke(x: Any?): Any? }
interface J { fun size(): Int }
interface K1 { fun getMessage(): String? }
abstract class A1(i: I) : I by i, (Int) -> Int
abstract class A2(j: J) : J by j, Collection<Int>
abstract class A3(k: K1) : K1 by k, Throwable()
class A5(i: I) : I by i, (Int) -> Int { override fun invoke(x: Int) = 1 }
fun main() {}

// CASE: overrides_beside_overloads
interface B<T> { fun p(x: T): Any = "B"; val T.v: Any get() = "Bv"; fun n(x: T, y: Int): Any = 1 }
class D : B<String?> {
    override fun p(x: String?): String = "D"
    fun p(x: String): Any = "D2"
    override fun n(x: String?, y: Int): Int = 1
    companion object { @JvmStatic fun n(x: String, y: Int): Any = 2 }
}
open class E : B<String?> { override fun p(x: String?): String = "E" }
class F : E() { fun p(x: String): Any = "F2" }
class G : B<Int?> { override fun p(x: Int?): Int = 5; fun p(x: Int): Any = "G" }
fun main() {
    println(D().p("x")); println((D() as B<String?>).p(null))
    println(F().p("x")); println((F() as B<String?>).p(null)); println((F() as B<String?>).p("x"))
    println(G().p(1)); println((G() as B<Int?>).p(1))
    println(D.n("", 1)); println((D() as B<String?>).n("", 1))
}
