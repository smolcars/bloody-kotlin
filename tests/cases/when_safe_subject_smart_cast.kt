sealed class S { val id = 7 }
open class Ci(val rad: Int) : S()
class Cj : Ci(9)
class Sq(val side: Int) : S()
class T3(val side: Int) : S()
object No : S()
class H(val s: S?, val o: H? = null)

// A branch of when (h?.s) whose condition null doesn't meet has h and h.s smart cast.
fun a(h: H?): Any? = when (h?.s) { !is Ci -> 0; else -> h.s.rad }
fun b(h: H?): Any? = when (h?.o?.s) { is Ci -> h.o.s.rad; null -> -1; else -> h.o.s.id }
fun c(h: H?): Any? = when (val z = h?.s) { is Cj, is Ci -> h.s.rad + z.rad; is Sq, is T3 -> h.s.id + z.id; else -> z is No }
fun e(h: H?): Any? = when (h?.s) { is Ci if h.s.rad > 3 -> h.s.rad; is Ci -> -h.s.rad; else -> null }
fun f(h: H?): Any? = when (h?.s) { No, is Sq -> h.s.id; null -> 5; else -> h.s.id + 1 }
open class Base
class A : Base()
class B : Base()
class Ha(val s: Any)
// h.s is an Any: A? and B meet in Base, not in Base?.
fun g(h: Ha?): Base { when (h?.s) { is A?, is B -> if (h != null) return h.s; else -> {} }; return A() }
fun g1(h: Ha?): Base { when (h?.s) { is A? -> if (h != null) return h.s; else -> {} }; return B() }
fun main() {
    println(g(Ha(B()))::class.simpleName + g1(Ha(A()))::class.simpleName)
    for (h in listOf(H(Ci(3)), H(Cj()), H(Sq(1), H(Ci(4))), H(T3(1)), H(No), H(null), null)) println(listOf(a(h), b(h), c(h), e(h), f(h)))
}
