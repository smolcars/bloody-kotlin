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
data class P(val x: Int) { fun component1(unused: String) = unused }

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

// CASE: generated component functions come before those of delegates and supertypes
interface Of<T> { operator fun component1(): T }
interface Number { operator fun component1(): Int }
interface Something { operator fun component1(): Any; fun other(): Int }
interface WithBody<T> { operator fun component1(): T = TODO() }
open class Open { open operator fun component1(): Int = 1 }
interface Second { operator fun component2(): Int }

data class A(val x: Int, val to: Of<Int>) : Of<Int> by to
data class B(val x: String, val to: Of<String>) : Of<String> by to
data class C(val x: UInt, val to: Of<UInt>) : Of<UInt> by to
data class D<T>(val x: T, val to: Of<T>) : Of<T> by to
data class E(val x: Int, val to: Number) : Number by to
data class F(val x: Int, val to: Something) : Something by to
data class G(val x: Int) : WithBody<Int>
data class H(val x: Int) : Open()
data class I(val x: Int, val y: Int) : Second by object : Second { override fun component2() = 9 }

fun <T> of(value: T) = object : Of<T> { override fun component1() = value }

fun local(to: Of<Int>): Of<Int> {
    data class Local(val x: Int) : Of<Int> by to
    return Local(1)
}

fun main() {
    println(listOf<Of<*>>(A(1, of(9)), B("b", of("no")), C(3u, of(9u)), D(4, of(9)), local(of(9))).map { it.component1() })
    println((E(5, object : Number { override fun component1() = 9 }) as Number).component1())
    val f: Something = F(6, object : Something { override fun component1() = "no"; override fun other() = 7 })
    println("${f.component1()} ${f.other()}")
    println("${(G(8) as WithBody<Int>).component1()} ${(H(9) as Open).component1()} ${(I(0, 10) as Second).component2()}")
}

// CASE: component functions and copies that can't override
// NAMES:
interface Of<T> { operator fun component1(): T }
interface OfAnother<T> { operator fun component1(): T; operator fun component2(): T }
interface Copied<T> { fun copy(x: Int): T }
interface WithBody { operator fun component1(): Int = 1 }
open class Final { operator fun component1(): Int = 1 }
data class A(val x: String) : Of<Int>
data class B(val x: Int?) : Of<Int>
data class C(val x: Int) : Of<Int>, OfAnother<String> { override fun component2() = "" }
data class D(val x: Int, val y: String) : OfAnother<Long>
data class E(val x: Int) : Copied<Int>
data class F(val x: Int) : Copied<Any>
data class G(val x: String) : WithBody
data class H(val x: Int) : Final()
interface FinalToo { final fun component1(): Int = 1; final fun f() {}; private fun g() {} }
abstract class BesideIt : FinalToo
data class H2(val x: Int) : FinalToo
data class H3(val x: Int) : BesideIt() { override fun f() {}; fun g() {} }
data class I(val x: String, val to: Of<Int>) : Of<Int> by to
data class Fine<T : CharSequence>(val x: T) : Of<T>
fun main() {
    data class Local(val x: String) : Of<Int>
}

// CASE: boxed forms that are the bridges to methods of Java
// FILE: J.java
public interface J<T> { Text component1(); T same(T it); }
// FILE: Main.kt
@JvmInline value class Text(val text: String)
@OptIn(ExperimentalStdlibApi::class) @JvmExposeBoxed data class A(val x: Text) : J<Text> { override fun same(it: Text) = it }
@OptIn(ExperimentalStdlibApi::class) @JvmExposeBoxed class B(val x: Text) : J<Int> { override fun component1() = x; override fun same(it: Int) = it }

fun main() {
    println(A(Text("a")).component1())
    println((A(Text("a")) as J<Text>).same(Text("b")))
    println(B(Text("c")).component1())
}
