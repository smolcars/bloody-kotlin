// CASE: constructors through a typealias
import java.util.concurrent.atomic.AtomicReference
open class Op<X, Y>(val x: X, val y: Y) { constructor(x: X) : this(x, null as Y) }
typealias OW<T> = Op<T, List<T>>
typealias OI = Op<Int, String>
typealias OL = Op<Long, Any?>
typealias Names = ArrayList<String>
typealias Counts = HashMap<String, Long>
typealias Ref = AtomicReference<CharSequence>
typealias Fn = Op<(Int) -> Int, String.() -> Int>
class A : OW<Int>(1, listOf(2))
class B : OI(1, "b")
class C : OL(1, null)
class D : Names(listOf("x"))
class E(n: Int) : OI(n)
class F : Fn({ it + 1 }, { length })
class G : OL { constructor() : super(3, "g"); constructor(i: Long) : super(i) }
val o = object : OI(2, "o") {}
class In<T>(val t: T) { inner class Deep<S>(val s: S) { override fun toString() = "$t $s" } }
typealias DI = In<Int>.Deep<String>
fun <T> id(x: T): T = x
fun main() {
    println(A().y); println(B().y); println(C().x + 1); println(D()[0]); println(E(4).x); println(F().x(1)); println("ab".(F().y)()); println(G().x); println(G(5).x); println(o.y)
    println(OI(1, "a").y); println(OL(1, 2).x + 1L); println(Names(listOf("a", "b")).size); println(Names()); println(Names(10).size)
    val c = Counts(); c["a"] = 1; println(c); println(Counts(mapOf("b" to 2L)))
    val r = Ref("s"); r.set(StringBuilder("t")); println(r.get()); println(Ref(null).get())
    val f = Fn({ it * 2 }, { length + 1 }); println(f.x(4)); println("abc".(f.y)())
    val a: Any = OI(id(3), id("i")); println((a as OI).x); println(id(OL(1, 1)).x); println(listOf(OI(1, "l"), OI(2, "m")).map { it.x })
    println(In(1).DI("s"))
    println(OW<Long>(1, listOf(2)).y[0] + 1L)
    val s = run { Names(listOf("q")) }; println(s)
}
