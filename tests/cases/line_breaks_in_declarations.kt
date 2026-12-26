import java.lang.reflect.Modifier.isFinal
import java.lang.reflect.Modifier.isPublic

// A class ends before the modifiers of the next declaration, also on its line.
class First private class Second(val x: Int)
interface Third open class Fourth
class Fifth : Fourth()
class Plain internal
constructor(val x: Int)

open class Base(val x: Int)
interface Id { val id: Int get() = 5 }
class A {
    var ends = 1
        ; get() = field + 1
    var two = 0; private set
    val lazy
        by lazy { 6 }
}
// Names that are also modifiers.
val data = "variable"
val open = { println("called") }

fun labeled() = l@
    fun(x: Int): Int { return@l x + 1 }

fun main() {
    println("${First()::class.java.constructors.size} ${isPublic(Second::class.java.modifiers)} ${isFinal(Fourth::class.java.modifiers)} ${Fifth() is Fourth} ${Plain(2).x}")
    println("${A().ends} ${A().two} ${A().lazy}")

    data
    class Point(val x: Int)
    println("${Point(1)} ${Point(1) == Point(1)}")
    open
    class Parent { open fun f() = 1 }
    class Child : Parent() { override fun f() = 2 }
    println(Child().f())
    lateinit
    var late: String
    late = "late"
    infix
    fun Int.plus2(o: Int) = this + o + 2
    println("$late ${1 plus2 3}")
    data
    println(data)
    open
    object : Id { init { println("object") } }

    val a
        by lazy { 4 }
    val b: Int
        by lazy { 5 }
    fun `by`(x: Int) = x
    val c: Int
    `by`(3)
    c = 6
    println(a + b + c)

    val o = object : Id, Base
    (3) { val y = x + id }
    println(o.y)
    println(labeled()(1))
    val d = d@
    fun(): Int { return@d 4 }
    println(d())

    L@ val v = { 1 }
    M@ fun f(x: Int): Int { return@M x + 1 }
    N@ class X(val a: Int)
    O@ val (p, q) = 5 to 6
    P@ @Suppress("x") val w = p + q
    println("${v()} ${f(1)} ${X(3).a} $w")
    Q@

    for (i in 1..3) { if (i == 2) break@Q; println(i) }
}
