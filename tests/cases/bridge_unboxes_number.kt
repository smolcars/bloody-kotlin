// A bridge that takes an Object for an Int unboxes any number, as
// kotlinc's: a heap-polluted call converts a Long instead of failing.
open class G<T> { open fun f(t: T): String = "g"; open var p: T? = null }
class I : G<Int>() { override fun f(t: Int) = "i$t" }
class D : G<Double>() { override fun f(t: Double) = "d$t" }
class C : G<Char>() { override fun f(t: Char) = "c$t" }
class B : G<Boolean>() { override fun f(t: Boolean) = "b$t" }
interface K<T> { fun k(t: T): T }
class KI : K<Int> { override fun k(t: Int) = t + 1 }
class Default : HashMap<String, Int>() { override fun getOrDefault(key: String, defaultValue: Int) = defaultValue + 1 }

fun t(f: () -> Any?) { try { println(f()) } catch (e: RuntimeException) { println(e::class.simpleName) } }

fun main() {
  t { (I() as G<Any>).f(5L) }
  t { (I() as G<Any>).f(5.5) }
  t { (D() as G<Any>).f(5) }
  t { (I() as G<Any>).f("x") }
  t { (C() as G<Any>).f(5) }
  t { (B() as G<Any>).f(true) }
  t { (B() as G<Any>).f(1) }
  t { (KI() as K<Any>).k(5L) }
  t { (I() as G<Any?>).f(null) }
  val m: Map<String, Int> = Default()
  t { (m as Map<String, Any>).getOrDefault("a", 5L) }
  t { (Int::inc as (Any) -> Any)(6L) }
}
