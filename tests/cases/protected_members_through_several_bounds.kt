// The code of a class uses its protected members, and what overrides them, on values that are smart cast from it to several types or
// whose declared type has several bounds.
interface Plain
interface HasC { val c: Int }
class Box<V>(val v: V)

open class Shape {
    protected open fun kind() = "shape"
    protected open val k = 1
    protected open var c = 1
    fun <T> later(t: T): Any where T : Plain, T : Shape = if (t is Square) listOf(t.kind(), t.k) else 0
    fun <T> first(t: T): Any where T : Shape, T : Plain = if (t is Square) listOf(t.kind(), t.k) else 0
    fun <T> assignLater(t: T): Int where T : Plain, T : Shape { if (t is Square) t.c = 5; return t.c }
    fun <T> assignFirst(t: T): Int where T : Shape, T : Plain { if (t is Square) t.c = 6; return t.c }
    fun boxed(b: Box<Shape>): Any { if (b.v is Square) return listOf(b.v.kind(), b.v.k); return 0 }
    fun boxedPlain(b: Box<Shape>): Any { if (b.v is Plain && b.v is Square) return listOf(b.v.kind(), b.v.k); return 0 }
    fun ofNullable(b: Box<Shape>?): Any { if (b?.v is Square) return listOf(b.v.kind(), b.v.k); return 0 }
    fun assign(o: Shape): Int { if (o is Square && o is HasC) o.c = 7; return o.c }
    fun add(o: Shape): Int { if (o is Plain && o is Square) { o.c += 5; o.c++ }; return o.c }
}
open class Square : Shape() { override fun kind() = "square"; override val k = 2; override var c = 2 }
class Both : Square(), Plain
class WithC : Square(), HasC { override var c = 3 }

fun main() {
    p.Shape().run { println(listOf(later(q.Both()), boxed(p.Box(q.Both())), plain(q.Both()), twice(q.Both()))) }
    val shape = Shape()
    println(listOf(shape.later(Both()), shape.first(Both()), shape.assignLater(Both()), shape.assignFirst(Both())))
    println(listOf(shape.boxed(Box(Both())), shape.boxedPlain(Box(Both())), shape.ofNullable(Box(Both()))))
    println(listOf(shape.assign(WithC()), shape.add(Both())))
}
// FILE: p/Shape.kt
// The override is in another package, so the code can only call the method that it overrides.
package p
interface Plain
class Box<V>(val v: V)
open class Shape {
    protected open fun kind(): Any = "shape"
    protected open val k: Any = 1
    fun <T> later(t: T): Any where T : Plain, T : Shape = if (t is q.Square) listOf(t.kind(), t.k) else 0
    fun boxed(b: Box<Shape>): Any { if (b.v is q.Square) return listOf(b.v.kind(), b.v.k); return 0 }
    fun plain(t: Shape): Any = if (t is q.Square) listOf(t.kind(), t.k) else 0
    fun <T> twice(t: T): Any where T : Plain, T : Shape = if (t is Runnable) listOf(t.kind(), t.k) else 0
}
// FILE: q/Square.kt
package q
open class Square : p.Shape() { override fun kind(): String = "square"; override val k: String = "2" }
class Both : Square(), p.Plain, Runnable { override fun run() {} }
