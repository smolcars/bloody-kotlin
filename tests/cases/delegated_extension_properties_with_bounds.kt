// The type parameter of an extension property is bounded by that of the interface: the delegating class overrides the property too.
interface I<T> { val <U : T> U.n: T get() = this }
interface Abstract<T> { val <U : T> U.n: T; fun <U : T> f(u: U): T }
class Other : I<String>, Abstract<String> {
    override val <U : String> U.n: String get() = "other"
    override fun <U : String> f(u: U): String = "f $u"
}
class C(i: I<String>) : I<String> by i
class D(i: Abstract<String>) : Abstract<String> by i
fun <T> read(i: I<T>, x: T): T = with(i) { x.n }
fun <T> readAbstract(i: Abstract<T>, x: T): String = with(i) { "${x.n} ${f(x)}" }

// The properties of two delegates are different ones if the receivers are other types, though both classes are called `X`.
interface OfP { val p.X.n: Int }
interface OfQ { val q.X.n: Int }
interface OfTexts { val <T : CharSequence> T.m: Int }
interface OfNumbers { val <T : Number> T.m: Int }
class All(a: OfP, b: OfQ, c: OfTexts, d: OfNumbers) : OfP by a, OfQ by b, OfTexts by c, OfNumbers by d
class Each : OfP, OfQ, OfTexts, OfNumbers {
    override val p.X.n get() = 1
    override val q.X.n get() = 2
    override val <T : CharSequence> T.m get() = 3
    override val <T : Number> T.m get() = 4
}

interface Two {
    context(a: List<p.X>) val x: Int get() = 1
    context(a: List<q.X>) val x: String get() = "own"
}
class Impl : Two {
    context(a: List<p.X>) override val x: Int get() = 2
    context(a: List<q.X>) override val x: String get() = "impl"
}
class E(t: Two) : Two by t
context(a: List<p.X>) fun first(v: Two) = v.x
context(a: List<q.X>) fun second(v: Two) = v.x

fun main() {
    println(read(C(Other()), "a"))
    println(readAbstract(D(Other()), "a"))
    val each = Each()
    with(All(each, each, each, each)) { println(listOf(p.X().n, q.X().n, "".m, 1.m)) }
    println(with(listOf(p.X())) { first(E(Impl())) })
    println(with(listOf(q.X())) { second(E(Impl())) })
}
// FILE: p.kt
package p
class X
// FILE: q.kt
package q
class X
