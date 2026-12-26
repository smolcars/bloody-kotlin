// Null of a type that has none, from generic code, Java or a val read too early: where it throws.
// FILE: Main.kt
import java.math.BigDecimal
fun <T> none(): T = null as T
class Holder<T> { val t: T get() = null as T; operator fun get(i: Int): T = null as T }
@JvmInline value class Id(val s: String) { fun m() = 1; val q get() = 2 }
@JvmInline value class Num(val n: Int) { fun m() = 1 }
fun Int?.orZero() = this ?: 0
fun Any?.any() = "any $this"
fun <T> T.gen() = "gen $this"
fun Number?.num() = "num $this"
fun Id?.id() = 5
fun Int.next() = this + 1
val Int?.orOne get() = this ?: 1
infix fun Int?.plusN(o: Int) = (this ?: 0) + o
class Scope { fun Int?.inScope() = this ?: 8 }
fun interface Sam { fun go(): Any? }
fun str(): String? = System.getProperty("none")
fun r(name: String, f: () -> Any?) = println(name + " " + runCatching(f).fold({ "$it" }, { it.javaClass.simpleName }))
fun ref(name: String, f: () -> () -> Any?) = r(name) { val g = f(); print("bound "); g() }
open class Early { init { early() }; open fun early() {} }
class Late : Early() { val s = "x"; val id = Id("a")
  override fun early() { r("early") { s.toString() }; r("early text") { "$s ${s.toString()}" }; r("early id") { id.toString() } } }
fun main() { Late()
  // String.toString() is a call, but in a text, which shows null.
  r("string") { none<String>().toString() }
  r("string twice") { none<String>().toString().toString() }
  r("string dropped") { none<String>().toString(); "ok" }
  r("string let") { none<String>().let { it.toString() } }
  r("string with") { with(none<String>()) { toString() } }
  r("string map") { listOf(none<String>()).map { it.toString() } + listOf(none<String>()).map(String::toString) }
  r("string text") { "${none<String>().toString()}" + none<String>().toString() }
  r("java string") { System.getProperty("none").toString() }
  r("java string val") { val s = System.getProperty("none"); s.toString() }
  r("nullable string") { str().toString() }
  r("kept string") { "a".toString() + System.getProperty("none", "b").toString() }
  r("hash") { none<String>().hashCode() }; r("equals") { none<String>().equals("a") }; r("==") { none<String>() == "a" }
  r("id") { none<Id>().toString() }; r("id text") { "${none<Id>()}" }; r("id hash") { none<Id>().hashCode() }
  // A Java Integer's is String.valueOf(it), but append(int) in a text.
  r("integer") { Integer.getInteger("none").toString() }
  r("integer let") { Integer.getInteger("none").let { it.toString() } }
  r("integer text") { "a${Integer.getInteger("none").toString()}" }
  r("integer plus") { Integer.getInteger("none").toString() + "a" }
  r("integer itself") { "a${Integer.getInteger("none")}" + Integer.getInteger("one", 1).toString() }
  r("integer hash") { Integer.getInteger("none").hashCode() }
  // An extension takes a Java Integer's box if it can be null.
  r("ext") { listOf(Integer.getInteger("none").orZero(), Integer.getInteger("none").orOne, Integer.getInteger("none") plusN 2, with(Scope()) { Integer.getInteger("none").inScope() }) }
  r("ext any") { Integer.getInteger("none").any() + Integer.getInteger("none").gen() + Integer.getInteger("none").num() }
  r("ext let") { Integer.getInteger("none").let { it.orZero() } + Integer.getInteger("one", 1).orZero() }
  r("ext int") { Integer.getInteger("none").next() }; r("ext int 1") { Integer.getInteger("one", 1).next() }
  // A reference keeps the box of generic code, and unboxes it when called.
  ref("ref") { none<Id>()::hashCode }; ref("ref member") { none<Num>()::m }; ref("ref property") { none<Id>()::q }
  ref("ref int") { none<Int>()::next }; ref("ref ext") { none<Id>()::id }; ref("ref any") { none<Id>()::any }
  ref("ref getter") { Holder<Id>().t::m }; ref("ref index") { Holder<Num>()[0]::m }; ref("ref string") { none<String>()::toString }
  ref("ref branch") { (if (str() == null) none<Id>() else Id("a"))::m }; ref("ref value") { Holder<Int>().t::any }
  ref("ref fine") { listOf(Id("b"))[0]::toString }; ref("ref fine int") { listOf(3)[0]::next }
  r("ref twice") { try { str() } finally { val g = none<Int>()::next; print("bound "); if (str() != null) g() } }
  r("ref name") { none<Id>()::m.name + (none<Id>()::m == none<Id>()::m) }
  r("ref sam") { val s = Sam(none<Id>()::m); print("bound "); s.go() }
  // A Java value is checked when it is bound, unless null is fine.
  ref("java ref") { System.getProperty("none")::length }; ref("java ref ext") { System.getProperty("none")::orEmpty }
  ref("java ref int") { Integer.getInteger("none")::hashCode }; ref("java ref int ext") { Integer.getInteger("none")::orZero }
  ref("java ref int any") { Integer.getInteger("none")::any }; ref("java ref next") { Integer.getInteger("none")::next }
  // Members of a Java String or Integer have references.
  val s = System.getProperty("none", "ab"); val i = Integer.getInteger("one", 1); val plus: (Any?) -> String = s::plus
  println(listOf((s::toString)(), plus(1), (s::get)(1), (i::toString)(), (i::inc)(), (i::toLong)(), (BigDecimal.ONE::toString)())) }
