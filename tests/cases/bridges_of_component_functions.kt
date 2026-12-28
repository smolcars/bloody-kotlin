// CASE: generated component functions behind the interfaces that declare them
interface Of<T> { operator fun component1(): T }
interface SecondOf<T> { operator fun component2(): T }
interface Something { operator fun component1(): Any }
interface MaybeNumber { operator fun component1(): Int? }
interface OfText { operator fun component1(): Text }
abstract class Base<T> { abstract operator fun component1(): T }
@JvmInline value class Text(val text: String)
@JvmInline value class Number(val number: Int)

data class A(val x: Int) : Of<Int>
data class B(val x: String) : Of<String>
data class C(val x: String) : Something
data class D(val x: Int) : Something
data class E(val x: Int) : MaybeNumber
data class F(val x: UInt) : Of<UInt>
data class G(val x: Text) : Of<Text>
data class H(val x: Text) : Something
data class I(val x: Text) : OfText
data class J(val x: Number) : Of<Number>
data class K(val x: Int, val y: Long) : Of<Int>, SecondOf<Long>, Something
data class L(val x: Int) : Base<Int>(), MaybeNumber
data class M<T>(val x: T) : Of<T>
data class N<T : CharSequence>(val x: T) : Of<T>
data class O(val x: Unit) : Of<Unit>
data class P(val x: Int) { operator fun component1(unused: String) = unused }

fun components(c: Class<*>) = c.declaredMethods.filter { it.name.startsWith("component") }
    .map { "${it.modifiers} ${it.returnType.simpleName} ${it.name}(${it.parameterCount}) ${it.genericReturnType}" }.sorted()

fun main() {
    val all = listOf<Of<*>>(A(1), B("b"), F(2u), G(Text("g")), J(Number(3)), K(4, 5L), M(6), M(null), N("n"), O(Unit))
    println(all.map { val (first) = it; first })
    println(listOf<Something>(C("c"), D(7), H(Text("h")), K(8, 9L)).map { it.component1() })
    println((E(10) as MaybeNumber).component1())
    println((I(Text("i")) as OfText).component1())
    println("${(L(11) as Base<Int>).component1()} ${(L(12) as MaybeNumber).component1()} ${(K(13, 14L) as SecondOf<Long>).component2()}")

    val (a) = A(15); val (k, l) = K(16, 17L); val (g) = G(Text("g")); val (f) = F(18u); val (e) = E(19); val (o) = O(Unit)
    println(listOf(a, k, l, g, f, e, o))
    println(A(20).component1() + 1)
    println(A::component1.invoke(A(21)))
    println(listOf(A(3), A(2)).sortedBy(A::component1))

    data class Local(val x: Int) : Of<Int>
    data class LocalText(val x: String) : Of<String>
    println("${(Local(22) as Of<Int>).component1()} ${(LocalText("local") as Of<String>).component1()}")
    val classes = listOf(A(1), B(""), C(""), D(1), E(1), F(1u), G(Text("")), H(Text("")), I(Text("")), J(Number(1)), K(1, 1), L(1), M(1), N(""), O(Unit), P(1), Local(1), LocalText(""))
    for (c in classes) println("${c.javaClass.simpleName}: ${components(c.javaClass)}")
}
