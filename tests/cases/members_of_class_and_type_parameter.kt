// `c is T` for a `c: C` and a `T : A` makes c a `C & T`. Where it is stored, it is of the more specific class, `C` if `C : A`, whose members can be called on it.
open class A { open fun own() = "own" }
open class B : A() { fun mid() = "mid"; val m = "m" }
class C : B() { fun only() = "only"; val o = "o" }
interface I { fun i() = "i" }
class D : A(), I { fun d() = "d" }
inline fun <reified T : A> f(c: C): String = if (c is T) c.only() + c.o + c.mid() + c.m + c.own() else "no"
inline fun <reified T : A> g(c: B): String = if (c is T) c.mid() + c.m + c.own() else "no"
inline fun <reified T : I> h(c: A): String = if (c is T) c.own() + c.i() else "no"
inline fun <reified T : A> k(c: I): String = if (c is T) c.own() + c.i() else "no"
fun <T : A, U : B> two(t: T, u: U): String = if (t === u) t.own() else "no"
inline fun <reified T : B, U : A> both(u: U): String = if (u is T) u.mid() + u.m + u.own() else "no"
fun main() { println(listOf(f<C>(C()), f<D>(C()), g<B>(C()), h<I>(D()), k<A>(D()), two(C(), C()), both<B, A>(C()))) }
