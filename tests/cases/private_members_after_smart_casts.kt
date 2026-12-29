// FILE: J.java
public class J {
    public static A make() { return new B(); }
    public static Shape makeShape() { return new Square(); }
}
// FILE: Main.kt
// The code of a class uses its private members on values that are smart cast from it to a subclass or an interface, also if their declared
// type may be null.
interface Plain
interface I
class Box<V>(val v: V)
open class Holder<V>(val v: V)

open class A {
    private val p = "p"
    private fun f() = "f"
    fun nullable(a: A?): Any = if (a is B) a.p + a.f() else 0
    fun platform(): Any { val a = J.make(); return if (a is B) a.p + a.f() else 0 }
    fun box(b: Box<A>): Any = if (b.v is B) b.v.p + b.v.f() else 0
    fun <T : A> param(a: T): Any = if (a is B) a.p + a.f() else 0
    fun <T> several(a: T): Any where T : Plain, T : A = if (a is I) a.p + a.f() else 0
    fun A.ext(): Any = if (this is B) this.p + this.f() else 0
    fun own(): Any = if (this is B) this.p + this.f() else 0
    fun implicit(): Any = if (this is B) p + f() else 0
    fun iface(a: A): Any = if (a is I) a.p + a.f() else 0
    fun twoCasts(a: A): Any = if (a is B && a is Plain) a.p + a.f() else 0
    fun twoCastsBack(a: A): Any = if (a is Plain && a is B) a.p + a.f() else 0
    fun ofExt() = B().ext()
}
open class B : A()
class C : A(), Plain, I
class D : B(), Plain

open class Shape {
    protected open fun kind(): Any = "shape"
    protected open val k: Any = 1
    private val p = "p"
    class In(s: Shape) : Holder<Shape>(s) { fun g(): Any = if (v is Square) listOf(v.kind(), v.k, v.p) else 0 }
    fun Shape.ext(): Any = if (this is Square) listOf(this.kind(), this.k) else 0
    fun own(): Any = if (this is Square) listOf(this.kind(), this.k) else 0
    fun implicit(): Any = if (this is Square) listOf(kind(), k) else 0
    fun ofExt() = Square().ext()
    fun ofJava(): Any { val s = J.makeShape(); return if (s is Square) listOf(s.kind(), s.k) else 0 }
}
open class Square : Shape() { override fun kind(): String = "square"; override val k: String = "2" }

interface Outer {
    private fun secret() = "s"
    private val hidden get() = "h"
    open class In {
        protected open fun kind(): Any = "in"
        protected open val k: Any = 1
        private val p = "p"
        fun <T> several(t: T): Any where T : Outer, T : In = if (t is Lower) listOf(t.kind(), t.k, t.p) else 0
        fun <T> around(t: T): Any where T : Outer, T : In = if (t is Lower) t.secret() + t.hidden + t.p else 0
        fun <T> aroundLast(t: T): Any where T : In, T : Outer = if (t is Lower) t.secret() + t.hidden + t.p else 0
        fun <T> aroundWithoutCast(t: T): Any where T : In, T : Outer = t.secret() + t.hidden + t.p
    }
}
open class Lower : Outer.In() { override fun kind(): Any = "lower"; override val k: Any = 2 }
class LowerOuter : Lower(), Outer

fun main() {
    println(listOf(A().nullable(B()), A().nullable(null), A().platform(), A().box(Box(B())), A().param(B()), A().several(C())))
    println(listOf(A().ofExt(), B().own(), B().implicit(), A().iface(C())))
    println(listOf(A().twoCasts(D()), A().twoCastsBack(D()), Outer.In().several(LowerOuter())))
    println(listOf(Outer.In().around(LowerOuter()), Outer.In().aroundLast(LowerOuter()), Outer.In().aroundWithoutCast(LowerOuter())))
    println(listOf(Shape.In(Square()).g(), Shape().ofExt(), Shape().ofJava(), Square().own(), Square().implicit()))
}
