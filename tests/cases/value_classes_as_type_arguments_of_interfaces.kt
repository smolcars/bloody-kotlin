// CASE: members
@JvmInline value class V(val s: String)
@JvmInline value class N(val s: Int)
interface Base<T> { fun p(x: T): Any = "B$x"; val T.e: String get() = "e$this"; fun q(x: List<T>, y: T?) = "q$x$y"; fun r(): T? = null; fun u(x: Int) = "u$x"; fun T.w(): T = this; var z: T get() = TODO(); set(v) { println(v) } }
@JvmInline value class W(val i: Int) : Base<V>
@JvmInline value class WN(val i: Int) : Base<N>
class K(val i: Int) : Base<V>
class KN(val i: Int) : Base<N>
interface J : Base<V>
@JvmInline value class WJ(val i: Int) : J
fun main() { println(W(1).p(V("a"))); println(K(1).p(V("b"))); println(WN(1).p(N(1))); println(KN(1).p(N(2))); println(WJ(1).p(V("c")))
 println(W(1).q(listOf(V("a")), V("c"))); println(WN(1).q(listOf(N(1)), N(3))); println(W(1).r()); println(W(2).u(3)); W(1).z = V("z"); WN(1).z = N(4); K(1).z = V("y")
 with(W(1)) { println(V("i").e); println(V("j").w()) }; with(WN(1)) { println(N(5).e); println(N(6).w()) }
 for (c in listOf(W::class.java, WN::class.java, K::class.java, KN::class.java, WJ::class.java, J::class.java)) { println(c); c.declaredMethods.map { it.toString() }.sorted().forEach(::println) } }

// CASE: library
// FILE: lib/Lib.kt
package lib
@JvmInline value class V(val s: String)
@JvmInline value class N(val s: Int)
interface Base<T> { fun p(x: T): Any = "B$x"; val T.e: String get() = "e$this"; fun r(): T? = null; fun T.w(): T = this; suspend fun s(x: T): T = x; fun <U : T> g(x: U): U = x; fun Int.k(y: T, vararg z: T) = "k$this$y${z.size}" }
interface Two<A, B> { fun h(a: A, b: B): B = b; fun i(a: A): Int = 1; fun d(a: A, b: Int = 4) = "d$a$b" }
open class K : Base<V>, Two<V, Int>
// FILE: Main.kt
import lib.*

class L : K() { override fun p(x: V): Any = "L" + super.p(x); override fun h(a: V, b: Int): Int = b + 1; override val V.e: String get() = "Le"; override fun r(): V? = super.r() ?: V("null"); override fun d(a: V, b: Int) = "Ld$a$b" }
interface J : Base<N>, Two<N, Long> { override fun p(x: N): Any = "J" + super.p(x) }
open class KJ : J
class LJ : KJ() { override fun p(x: N): Any = "LJ" + super.p(x); override fun r(): N? = super.r() }
@JvmInline value class W(val i: Int) : Base<N>, Two<N, V>
class Abs : AbsB<V>()
abstract class AbsB<T> : Base<T>
fun main() { val l = L(); println(l.p(V("a"))); println((l as Base<V>).p(V("b"))); println(l.h(V("a"), 3)); println((l as Two<V, Int>).h(V("a"), 4)); println(l.r()); println(l.d(V("d"))); println(l.d(V("d"), 5)); println(K().d(V("k")))
 with(l) { println(V("q").e); println(V("q").w()); println(3.k(V("q"), V("z"), V("y"))) }; println(l.g(V("g"))); println(K().g(V("g")))
 println(KJ().p(N(1))); println(LJ().p(N(1))); println((LJ() as Base<N>).p(N(2))); println(LJ().r()); println(LJ().h(N(1), 3L)); println(W(1).h(N(1), V("h"))); println(W(1).i(N(3))); println(W(1).d(N(3))); println((W(1) as Two<N, V>).h(N(1), V("i")))
 println(Abs().p(V("abs")))
 for (c in listOf(K::class.java, L::class.java, J::class.java, KJ::class.java, LJ::class.java, W::class.java, Abs::class.java, AbsB::class.java)) { println(c); c.declaredMethods.filter { !it.name.startsWith("access\$") }.map { it.toString() + it.isBridge + it.isSynthetic }.sorted().forEach(::println) } }
