// FILE: lib/Lib.kt
package lib
fun <T> pass(a: Any?): T = a as T
inline fun <T> passInline(a: Any?): T = a as T
class Holder<T>(val a: Any?) { val t: T get() = a as T; fun <R> to(): R = a as R }
// FILE: Main.kt
import lib.*
fun interface M<T> { fun map(s: String): T }
class D { fun own() = 1 }
fun <T> arg(a: Any?): T = a as T
fun any(a: Any?) = "$a "
fun <T> id(t: T): T = t
fun <T : CharSequence> bound(t: T) = t.length
fun ret(): D = pass("s")
fun r(name: String, f: () -> Any?) = println(name + " " + runCatching(f).fold({ "$it" }, { it.javaClass.simpleName }))
@JvmInline value class Id(val v: Int)
fun main() { val raw: Any = M<Any> { it }; val m = arg<M<D?>>(raw); println(listOf(m.map("x")).size)
  // Goes where any object may: no cast.
  r("argument") { any(pass<D>("s")) + any(Holder<D>("t").t) + any(Holder<Any>("u").to<D>()) + id(pass<Int>("v")) }
  r("chain") { id(id(pass<D>("s"))) as Any }
  r("text") { "${pass<D>("s")} ${pass<Int>("t")}" + pass<D>("u") }
  r("equals") { pass<D>("s") == pass<D>("s") }
  r("test") { (pass<D>("s") as Any) is String }
  r("toString") { pass<D>("s").toString() }
  // A member of the value's class, which null doesn't have: no Any?.hashCode().
  r("hash") { pass<Id>(null).hashCode() }
  r("hash of another") { pass<Id>("s").hashCode() }
  r("hash of a Result") { pass<Result<Int>>(null).hashCode() }
  r("hash of a UInt") { pass<UInt>(null).hashCode() }
  r("hash of a class") { pass<D>(null).hashCode() }
  r("hash of a nullable") { pass<Id?>(null).hashCode() }
  r("smart") { val a: Any = "s"; if (a is CharSequence) bound(a) + pass<String>(a).length else 0 }
  r("null") { pass<D>(null) == null }
  r("dropped") { pass<D>("s"); pass<Long>("s"); "ok" }
  // Goes where a D must be: cast there.
  r("variable") { val d: D = pass("s"); "unreached" }
  r("returned") { ret(); "unreached" }
  r("receiver") { pass<D>("s").own() }
  r("branch") { val d = if (raw is M<*>) pass<D>("s") else D(); "unreached" }
  r("inline") { val d = passInline<D>("s"); "unreached" }
  r("int") { pass<Int>("s") + 1 }
  r("long") { pass<Long>(2L) + pass<Int>(3) }
}
