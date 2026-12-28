// CASE: object expressions of the class that they are in
open class A(val n: String) {
    fun f() = object : A("f of $n") {}
    fun g() = f().n
    val p get() = object : A("p of $n") { fun more() = n }
    fun h() = object : A("h of $n") { fun more() = "more: $n" }.more()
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
