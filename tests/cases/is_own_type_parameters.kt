// Inside C<T>, x is C<T> tells no more of x's arguments than C's own do.
class C<T>(val v: T) {
    override fun equals(other: Any?) = other is C<T> && other.v == v
    fun g(o: Any) = when (o) { is C<T> -> 1; else -> 2 }
    fun <U> h(o: U) = o is C<T>
    fun f(o: Any): T? { if (o is C<T>) return o.v; return null }
}
open class B<T>(val v: T)
class X<T, U>(t: T, val u: U) : B<T>(t) {
    fun f(o: B<T>) = o is X<T, U>
}

fun main() {
    println(C(1) == C(1))
    println(listOf(C(1).g(1), C(1).g(C("a"))))
    println(C(1).h("a"))
    println(X(1, 2).f(B(1)))
    println(try { val i: Int? = C(1).f(C("x")); i } catch (e: ClassCastException) { -1 })
}
