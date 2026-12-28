// CASE: object expressions of the class that they are in
open class A(val n: String) {
    fun f() = object : A("f of $n") {}
    fun g() = f().n
    val p get() = object : A("p of $n") { fun more() = n }
    fun h() = object : A("h of $n") { fun more() = "more: $n" }.more()
}
open class Copied(val n: Int) {
    open fun copy() = object : Copied(n + 1) { override fun copy(): Copied = this }
    open val next get() = object : Copied(n + 1) { override val next: Copied = this }
    open infix fun plus(o: Int) = object : Copied(n + o) { override fun plus(o: Int) = n * o; val sum = this plus 3 }.sum
}
interface I {
    fun other() = object : I { override fun name() = "other of " + this@I.name() }
    fun twice() = other().other().name()
    fun name() = "I"
}
abstract class Node<T>(val value: T) {
    abstract fun next(): Node<T>?
    fun with(t: T) = object : Node<T>(t) { override fun next() = this@Node }
    fun all() = generateSequence(this) { it.next() }.map { it.value }.toList()
}
fun main() {
    println(A("a").f().n)
    println(A("a").g())
    println(A("a").p.n)
    println(A("a").h())
    println(object : I {}.twice())
    println(object : Node<Int>(1) { override fun next(): Node<Int>? = null }.with(2).with(3).all())
    open class L(val n: Int) { fun f() = object : L(n + 1) {}; fun g() = f().f().n }
    println(L(1).g())
    println(Copied(1).copy().copy().n)
    println(Copied(1).next.next.n)
    println(Copied(1) plus 4)
}

// CASE: clashes in object expressions and local classes
// NAMES:
open class A {
    fun getX() = 1
    fun f() = object : A() { val x = 1 }
    fun g() = object : A() {
        fun h(l: List<Int>) {}
        fun h(l: List<String>) {}
        inner class In { fun i(l: List<Int>) {}; fun i(l: List<String>) {} }
    }
}
fun k() {
    class L { fun getY() = 1; val y = 1 }
    val o = object : A() { fun getZ() = 1; val z get() = "" }
    run { object : A() { val x = 1 } }
}
val p = object : A() { val x = 1 }
val q by lazy { object : A() { val x = 1 } }
fun <T> any(t: T) = 1
fun <T> any(t: () -> T) = 2
val r = any { object : A() { val x = 1 } }
fun main() {}

// CASE: object expressions that inherit what they can't
// NAMES:
// OTHER COLUMNS: Main.kt:10:66 Main.kt:5:37 Main.kt:6:5 Main.kt:7:52 Main.kt:8:58
interface I { fun f(): Int = 1; val p: Int get() = 1; fun d() = 1 }
abstract class A {
    abstract fun a(): Int
    fun f() = object : A() {}
    val p = object : A() { override fun a() = "" }
    fun g() = object : A(), I { override fun a() = 1 }
    fun h() = object : A() { override fun a() = 1; fun h() = 2; inner class In : A(), I }
    fun k() = run { object : A() { override fun a() = 1; val p = 1 } }
    fun l() = { class L : A(), I; L() }
    open fun o() = object : A() { override fun a() = 1; override fun o() = 1 }
}
fun main() {}

// CASE: inherited properties of different types with several implementations
// NAMES:
// OTHER COLUMNS: Main.kt:14:1
interface I { val p: Int get() = 1 }
interface J { val p: String get() = "" }
interface K { val p: Any get() = 1 }
interface V { var p: Any get() = 1; set(v) {} }
abstract class A { val p = "" }
class C1 : A(), I
class C2 : A(), K
class C3 : I, J
class C4 : I, K
class C5 : K, V
class C6 : I, V
abstract class C7 : A(), I
interface C8 : I, J
val o = object : A(), I {}
fun main() {}

// CASE: protected and infix members that an object overrides
// NAMES:
abstract class B {
    protected abstract val x: Int
    protected abstract fun y(): Int
    abstract infix fun z(o: Int): Int
    private fun f() = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o; val s = this z 3 }
    fun g() = f().x + f().y() + f().s
    fun h() = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }.run { x + y() + (this z 2) }
    fun i() = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }.x
    fun j() = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }.y()
}
private val o = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }
val p = o.x
val q = o.y()
val r = object : B() { override val x = 1; override fun y() = 2; override fun z(o: Int) = o }.x
fun main() {}

// CASE: an object expression of a class in another file
// FILE: Main.kt
fun name() = Shape("a").bigger().n
fun main() {
    println(name())
    println(Shape("b").both().n)
}
// FILE: Shape.kt
open class Shape(val n: String) {
    open fun bigger() = object : Shape("big $n") { override fun bigger(): Shape = this }
    fun both() = object : Shape(name() + bigger().n) {}
}
