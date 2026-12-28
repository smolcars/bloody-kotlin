// CASE: names and nested strings in string literals
fun main() {
    val x = "X"
    val y = "Y"
    val `a b` = "AB"
    println("""a
\n$x${y}"""")
    println("$x $`a b` $$y $ $")
    println($"$x")
    println($$"$x $$x $$$x ${y} $${y} $$")
    println($$$$"$$$x$$$$x")
    println($$"""a $$x ${"$y"} $${"$y"} $${$$"$$y"}""")
    println("${"${"$x}"}"}{")
}
// CASE: imports
// FILE: a.kt
package a

val one = 1
fun two() = 2
class Three { override fun toString() = "3" }
// FILE: Main.kt
import a.one
import a.*
import a.Three as Drei

fun main() = println("$one ${two()} ${Drei()}")
// CASE: classes of files
// FILE: fizzBuzz.kt
fun a() = Throwable().stackTrace[0].className
// FILE: my-file.kt
fun b() = Throwable().stackTrace[0].className
// FILE: -Ext.kt
fun c() = Throwable().stackTrace[0].className
// FILE: 1st.kt
fun d() = Throwable().stackTrace[0].className
// FILE: _x.kt
fun e() = Throwable().stackTrace[0].className
// FILE: util.kt
@file:JvmName("Utils")

package com.example.util

fun f() = Throwable().stackTrace[0].className
// FILE: Main.kt
import com.example.util.f

fun main() = println(listOf(a(), b(), c(), d(), e(), f()))
// CASE: type arguments and comparisons
class Box<out T, S>(val value: T)
fun <T> g(x: T) = "g $x"
val a = 1
val b = 2
fun <T : Any> f(box: Box<out T, *>?) {
    println(g<Int>(1))
    println(a < b)
}
class `_`
inline fun <reified A, reified B, C> names(x: A, y: C) = "${A::class.simpleName} ${B::class.simpleName}"
fun main() {
    f(Box<Int, String>(1))
    println(names<_, `_`, List<String>>(1, listOf("")))
}
// CASE: type arguments that a call infers
// NAMES:
// OTHER COLUMNS: Main.kt:3:29
class `_`
fun <A, B, C> g() {}
fun f() = g<_, `_`, List<_>>()
// CASE: class headers on several lines
interface I
open class B(val y: Int)
class A
private constructor(val x: Int) {
    companion object { fun make() = A(4) }
}
class D
fun f() = "f"
class C
(val y: Int) {
}
class E(val x: Int)
  : B(x),
    I
fun main() {
    println("${A.make().x} ${D() is Any} ${f()} ${C(2).y} ${E(3).y} ${(E(3) as Any) is I}")
}
// CASE: classes that extend others
interface Named
interface Shape : Named, Comparable<Shape> {
    val area: Double
    val label: String get() = "shape"
    fun scale(k: Double): Shape
    fun describe(): String { return label }
}
abstract class Base<T>(val x: T) : java.lang.Object(), Shape {
    abstract fun f(): Int
    open val y: Int = 1
    override final fun scale(k: Double): Shape = this
    override fun compareTo(other: Shape) = area.compareTo(other.area)
    var count = 0
        private set
    fun more() = ++count
}
open class Sub : Base<Int>(1) {
    override fun f() = x + super<Base>.y
    override val area: Double
        get() {
            return 1.0
        }
}
fun main() {
    val s = Sub()
    s.more()
    println("${s.f()} ${s.area} ${s.count} ${s.describe()} ${s.scale(2.0) === s} ${s < s}")
    println(Base::class.java.getMethod("scale", Double::class.java).modifiers)
    println(Base::class.java.getMethod("f").modifiers)
}
// CASE: type checks and casts
fun g(x: Any): Any? = x
fun f(x: Any) {
    val a = x is String && x !is Int
    val c = x
        as? String ?: ""
    val d = when (val y = g(x)) {
        is String, !is Int -> "1$y"
        null -> 2
        else -> 3
    }
    println("$a $c $d")
}
fun main() {
    f("s")
    f(4)
    f(1L)
}
// CASE: try, catch, finally and throw
fun g(n: Int): Int = if (n == 0) throw IllegalStateException() else if (n == 1) throw Exception("g") else n
fun done() = println("done")
fun f(n: Int): Int {
    val x: Int? = try {
        g(n)
    }
    catch (e: IllegalStateException) { null }
    catch (e: Exception) {
        throw RuntimeException("wrapped", e)
    } finally {
        done()
    }
    try { println(x) } finally { }
    return x ?: throw IllegalArgumentException()
}
fun main() {
    for (n in 0..2) println(runCatching { f(n) })
}
// CASE: type aliases in functions
// NAMES:
// OTHER COLUMNS: Main.kt:4:14
annotation class A
fun <T> f() {
  typealias L = List<T>
  @A private typealias M<K> = Map<K, T>
  val x: L = listOf()
}
// CASE: objects
interface I
object O : I {
    const val k = 1
}
class A {
    companion object Named {
        fun make() = A()
    }
    class B
    interface C
    object D
}
class N { companion object }
fun main() {
    println("${O.k} ${(O as Any) is I} ${A.make() is A} ${A.Named::class.simpleName} ${N.Companion::class.simpleName}")
    println(A::class.java.declaredClasses.map { "${it.simpleName} ${it.modifiers}" }.sorted())
}
// CASE: default values, names of arguments and spread ones
class P(val x: Int = 1, val y: Int = x + 1, vararg val xs: Int)
fun g(a: Int, vararg b: Int, c: Int = 9, d: Int, e: (Int) -> Int) = "$a ${b.toList()} $c $d ${e(5)}"
fun f(a: Int, b: String = "b") = g(a, c = 2, d =
    3) { it } + b
fun h(xs: IntArray, vararg ys: String?) = g(1, *xs, 2, d = 4) { it + 1 } + ys.size
fun main() {
    println("${P().y} ${P(5).y} ${P(1, 2, 3, 4).xs.toList()}")
    println(f(1))
    println(f(b = "c", a = 1))
    println(h(intArrayOf(7, 8), null, "x"))
    println(h(ys = arrayOf("y"), xs = intArrayOf()))
}
// CASE: characters and numbers
fun main() {
    val chars = listOf('a', '\n', '\'', '\u0041', '\\', '$')
    println(chars.map { it.code })
    println(listOf(1.5, .5, 1e3, 1.5e-3, 2f, 1.5F, 1_0.5, 0x1F, 0b101, 1_000L))
    println(listOf(1e400, 1e-400, 1e40f, 1_0.5F))
}
// CASE: characters with errors
// NAMES:
val a = ''
val b = '\x'
val c = '\u000z'
val d = 'ab'
// CASE: a character without its end
// NAMES:
val a = '\'
// CASE: destructured variables and parameters of lambdas
data class P(val a: Int, val b: String)
fun main() {
    val (a, b) = P(1, "x")
    val (_, c: String) = P(2, "y")
    println("$a $b $c")
    val ps = mapOf(P(1, "k") to P(2, "v"))
    println(ps.map { (k, v) -> "${k.a} ${v.b}" })
    println(listOf(P(3, "z")).map { (n, _): P -> n })
    for ((n, s) in ps.values) println("$n $s")
    val f = { x: Int, (n, s): P, y: Int -> "$x $n $s $y" }
    println(f(1, P(2, "w"), 3))
}
// CASE: annotations and labels of lambdas
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.EXPRESSION, AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class A(val x: Int = 0)
fun main() {
    val f = @A { x: Int -> x + 1 }
    val g = @A(1) l@{ x: Int -> if (x > 1) return@l 0; x }
    println("${f(1)} ${g(1)} ${g(2)}")
    println(listOf(1, 2).map @A { it * 2 })
    println(listOf(1, 2).map m@{ if (it == 1) return@m 7; it })
    println(listOf(1, 2).map(@A fun(@A x: Int) = x))
}
// CASE: enum classes
enum class Color(val rgb: Int) {
    @Deprecated("x") RED(0xff0000),
    GREEN(0x00ff00), BLUE(0x0000ff),
    ;
    fun hex() = rgb.toString(16)
}
enum class Dir { UP, DOWN }
enum class Empty { ; val x = 1 }
fun main() {
    println(Color.entries.map { it.hex() })
    println("${Dir.entries} ${Empty.entries}")
    println(Color::class.java.getField("RED").annotations.map { it.annotationClass.simpleName })
}
// CASE: types of functions with receivers
class A(val n: Int)
fun f(g: List<Int>?.(Int) -> String, h: (A.() -> Int)?) = null.g(1) + listOf(1).g(2) + (h?.invoke(A(3)) ?: "none")
fun main() {
    println(f({ x -> "$this$x " }, { n }))
    println(f({ "$it " }, null))
}
// CASE: extensions
class Outer { class Nested }
class Vec(val x: Int)
fun String.f() = "f$this"
fun Map<String, Int>
    .firstKey() = keys.first()
fun <T> List<T>.second(): T = this[1]
fun String?.orEmpty2() = this ?: ""
fun java.lang.StringBuilder.f() = this
fun Map<String, List<Int>>?.f(x: Int) = x
infix fun Int.pow(e: Int): Int = if (e == 0) 1 else this * (this pow e - 1)
operator fun Vec.plus(o: Vec) = Vec(x + o.x)
fun (() -> Unit).twice() { this(); this() }
fun ((Int) -> Int)?.f() = this?.invoke(1)
fun Outer.Nested.f() = 1
val String.lastChar: Char get() = this[length - 1]
val String.firstChar: Char
    get() = this[0]
val String.n get() = 1
val <T> List<T>.penultimate: T get() = this[size - 2]
val Int?.orZero get() = this ?: 0
// These aren't extensions.
fun f(x: Int) = x
fun <T : Comparable<T>> max(a: T, b: T) = if (a < b) b else a
val x: Map<String, Int>? = null
val y = 1 < 2
var z = 1
    get() = field + 1
fun main() {
    println("${"a".f()} ${mapOf("k" to 1).firstKey()} ${listOf(1, 2).second()} ${null.orEmpty2()}| ${StringBuilder("sb").f()} ${null.f(3)}")
    println("${2 pow 3} ${(Vec(1) + Vec(2)).x} ${Outer.Nested().f()} ${{ i: Int -> i + 1 }.f()}");
    { print("twice ") }.twice()
    println("${"ab".lastChar}${"ab".firstChar} ${"".n} ${listOf(1, 2, 3).penultimate} ${null.orZero}")
    println("${f(1)} ${max(1, 2)} $x $y $z")
}
// CASE: an initializer of an extension property
// NAMES:
val Int?.orZero = 1
// CASE: operator and infix are names too
class V(val n: Int) {
    operator fun plus(o: V) = V(n + o.n)
    infix fun to(o: V) = "$n to ${o.n}"
}
operator fun V.minus(o: V) = V(n - o.n)
fun f(operator: Int, infix: Int) = operator + infix
fun main() = println("${(V(1) + V(2)).n} ${V(1) to V(2)} ${(V(3) - V(1)).n} ${f(1, 2)}")
// CASE: expected declarations without a common module
// NAMES: -Xmulti-platform
// ONLY OURS: Main.kt:3:1: NO_ACTUAL_FOR_EXPECT
// ONLY OURS: Main.kt:4:1: NO_ACTUAL_FOR_EXPECT
// ONLY JETBRAINS: Main.kt:1:12: EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE
// ONLY JETBRAINS: Main.kt:2:12: ACTUAL_WITHOUT_EXPECT
// ONLY JETBRAINS: Main.kt:2:12: EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE
expect fun f(): Int
actual fun f(): Int = 1
expect val x: Int
expect class A
fun g() = 1
// CASE: bounds after where
interface A
interface B
interface C
interface D
class All : A, B, C, D { override fun toString() = "All" }
open class S
fun <T : A, U> f(t: T, u: U) where T : B,
  U : C, T : D = "$t $u"
class K<T>(val x: T) : S() where T : A, T : B { }
val <T> T.p: Int
  where T : A
  get() = 1
fun main() {
    println("${f(All(), All())} ${K(All()).x} ${All().p}")
    println(Class.forName("MainKt").methods.filter { it.name == "f" || it.name == "getP" }.flatMap { it.typeParameters.map { p -> "$p: ${p.bounds.toList()}" } }.sorted())
    println(K::class.java.typeParameters.map { it.bounds.toList() })
}
// CASE: inline accessors
annotation class A
val Int.s: Boolean
  inline get() = this > 0
var stored = 5
var x: Int
  @A inline get() = stored
  inline set(v) { stored = v * 2 }
val y: Int get() = 2
fun main() {
    x = 3
    println("${1.s} $x $y")
}
// CASE: suspend functions, types and names
import kotlin.coroutines.*
suspend fun f(g: suspend () -> Unit, h: suspend Int.(String) -> Int, k: (suspend () -> Int)?): Int { g(); return 1.h("ab") + (k?.invoke() ?: 100) }
interface I { suspend fun m(): Int }
class A : I { override suspend fun m(): Int {
    suspend fun local() = 1
    return local() + 1
} }
fun suspend(suspend: Int, f: (Int) -> Int) = f(suspend)
fun named(suspend: Int) = suspend(suspend) { suspend + it }
fun main() {
    suspend { println(f({ print("g ") }, { this + it.length }, null)); println(f({}, { it.length }, { A().m() })) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    println(named(2))
}
// CASE: the modifier suspend before lambdas
import kotlin.coroutines.*
@Target(AnnotationTarget.EXPRESSION) @Retention(AnnotationRetention.SOURCE) annotation class A
fun run(f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow()) })
suspend fun one() = 1
fun main() {
    run(suspend { one() })
    run(suspend @A { one() + 1 })
    run(suspend l@{ if (one() == 1) return@l 3; 4 })
    run(suspend @A l@ { return@l 4 })
}
// CASE: calls that look like the modifier suspend
// NAMES:
// OTHER ORDER: ours reports the form of a call after the types in the function
annotation class A
class C
fun <T> C.suspend(f: () -> T) = f
infix fun Int.suspend(f: () -> Unit) = f
infix fun Int.to(f: () -> Unit) = f
fun b() {}
fun f(a: Int, c: C) {
    `suspend` { }
    c.suspend { }
    a suspend { }
    a suspend @A { }
    a suspend fun() { }
    a suspend ({ })
    a to ::b
    suspend() { }
    suspend({ })
    c.suspend<Int> { 1 }
}
// CASE: context parameters
class A(val n: Int)
class B<T>(val t: T)
context(a: A, _: B<String>)
public inline fun <T> T.f(g: context(A) () -> Unit, h: context(A, B<String>) Int.(String) -> T): String { g(a); return "$this ${h(a, B("b"), 1, "s")} ${a.n}" }
fun context(x: Int, f: () -> Int) = x + f()
fun named(x: Int) = context(x) { 1 }
class C {
    context(a: A)
    fun f() = a.n
    context(a: A) var p: Int get() = a.n + 1; set(v) { println("$v ${a.n}") }
}
fun main() {
    println(named(4))
    with(A(7)) {
        with(B("x")) { println("r".f({ println(contextOf<A>().n) }) { "$this$it" }) }
        val c = C()
        println(c.f())
        println(c.p)
        c.p = 3
        context(a: A) fun h() = a.n * 2
        println(h())
        val k = context(a: A) fun (x: Int) = a.n + x
        println(k(this, 1))
    }
}
// CASE: context parameters where they can't be
// NAMES:
// OTHER COLUMNS: Main.kt:20:18
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A
class B
val b0 = B()
annotation class Ann
context(c: A) class C context(c: A) constructor() {
  context(c: A)
  constructor(x: Int)
  context(c: A) typealias T = Int
  context(c: A) init {}
}
enum class E {
  context(c: A)
  X
}
val p: Int
  context(c: A)
  get() = 1
context(vararg a: A, b: B = b0) fun f() {}
context(private _: A) fun h() {}
context(noinline @Missing a: () -> Unit) fun g() {}
context(noinline a: () -> Unit) inline fun i() { val x = a }
// CASE: accessors without bodies
import java.lang.reflect.Modifier
annotation class Ann
class A {
    var size: Int = 3
        @JvmName("count")
        get
        @Ann
        private set
    fun more() { size++ }
}
class Outer<T>(val t: T) { inner class Inner<S>(val s: S) { fun both() = "$t $s" } }
fun f(x: Outer<Int>.Inner<String>) = x.both()
fun g(f: () -> Int) = f()
fun main() {
    val a = A()
    a.more()
    println("${a.size} ${f(Outer(1).Inner("s"))}")
    println(A::class.java.declaredMethods.map { "${it.name} ${Modifier.toString(it.modifiers)}" }.sorted())
    println(g()
    { 1 })
}
// CASE: code after a receiver of a wrong type
// NAMES:
class A<T>
@Deprecated("x")
fun <T> A<T & Any>.f() {}
private val g =
 fun (x: Int) = x
fun ok() {}
class B {
 var v = 1
 private set(value) { field = value }
 fun ok2() {}
}
// CASE: explicit backing fields
class A {
    val a: List<Int> field = mutableListOf()
    val b: Number
        field: Int = 1
    val c: Any
        field: String
    init { c = "c" }
    fun more() { a.add(b + 1) }
}
val e: Any field: Int = 1
fun main() {
    val a = A()
    a.more()
    println("${a.a} ${a.b} ${a.c} ${e as Int + 1}")
    println(A::class.java.declaredFields.map { "${it.name} ${it.type.simpleName} ${it.modifiers}" })
}
// CASE: an explicit backing field with modifiers and one beside an accessor
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A {
    val c: Any
        @Volatile internal field: String
    init { c = "" }
    val d: Int
        field = 1
        get() = 2
}
// CASE: bodies in braces with labels
fun h() = print("h ")
fun f(c: Boolean, xs: List<Int>) {
    var n = 0
    while (n < 2) a@ { print("w "); n++ }
    do a@ { print("d "); n++ } while (n < 4)
    for (x in xs) a@ { print("f$x ") }
    if (c) a@ { print("i ") } else b@ { h() }
    println()
}
fun main() {
    f(true, listOf(1, 2))
    f(false, listOf())
}
// CASE: a loop with two labels
// NAMES:
fun f(xs: List<Int>) {
    l1@ l2@ for (x in xs) { break@l2 }
    kotlincCannotCompileTheLoopButHasNoErrorInIt()
}
// CASE: a lambda with a label as a loop's body
// NAMES:
fun f(c: Boolean) {
    while (c) a@ { x: Int -> println(x) }
}
// CASE: reserved names of annotations
// NAMES:
// OTHER COLUMNS: Main.kt:3:1
annotation class __(val x: String)
@__("") class C
@`__` class D
// CASE: code around a string with a brace
// NAMES:
// OTHER COLUMNS: Main.kt:4:1
@file:JvmName("X")
package a.b

import a.C

val (a, b) = 1 to 2

fun ok() = 1

class K {
  fun f() = x as String
  fun g() = 2
  companion object {
    fun h() {
      try { } finally { }
    }
  }
  val n: Int
    get() = 1
}

interface I {
  fun f()
}

fun ok2() {
  println("${ "}" }")
}

fun uses(k: K, i: I) {
  val a: String = ok()
  val b: String = k.g()
  val c: String = K.h()
  val d: String = i.f()
  val e: String = ok2()
}
// CASE: a cast binds stronger than a product, and weaker than a sign
// NAMES:
fun f(x: Any) = -x as Int * 2
// CASE: an annotation of a setter without a body
// NAMES:
// OTHER COLUMNS: Main.kt:3:9
class A {
    var size: Int = 3
        @Missing
        private set
}
