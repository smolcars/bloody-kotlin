// kotlinc copies a lambda for a `crossinline` parameter with those in it, whose parameters then aren't boxed. A template with one shows the value and not the class.
// OPTIONS: -jvm-target 9
// LIBRARY OPTIONS: -jvm-target 9
// FILE: lib/Lib.kt
package l
@JvmInline value class Size(val value: Double)
@JvmInline value class Name(val s: String) { override fun toString() = "N($s)" }
fun interface Act<T> { fun go(t: T): String }
inline fun cr(crossinline b: () -> String) = b()
inline fun crl(crossinline b: () -> String): String { val f = { b() }; return f() }
inline fun cro(crossinline b: () -> String): String = object { fun q() = b() }.q()
inline fun <T> cr1(t: T, crossinline b: (T) -> String): String { val f = { b(t) }; return f() }
inline fun <T> act(crossinline b: (T) -> String): Act<T> = Act { b(it) }
inline fun obj(s: Size, crossinline b: (Size) -> String): String = object { fun r() = b(s) }.r()
inline fun two(s: Size, crossinline a: (Size) -> String, noinline b: (Size) -> String): String = { a(s) + b(s) }()
class K { inline fun m(crossinline b: () -> String) = { b() }(); inline fun n(crossinline b: K.() -> String) = b() }
interface Src<T> { suspend fun each(f: suspend (T) -> Unit) }
class Of<T>(vararg val all: T) : Src<T> { override suspend fun each(f: suspend (T) -> Unit) { for (x in all) f(x) } }
inline fun <T, R> Src<T>.to(crossinline f: suspend (T) -> R): Src<R> = object : Src<R> { override suspend fun each(g: suspend (R) -> Unit) { this@to.each { x -> g(f(x)) } } }
// FILE: Main.kt
import kotlin.coroutines.*
import l.*
inline fun inl(b: () -> String) = b()
inline fun noi(noinline b: () -> String) = b()
fun ord(b: () -> String) = b()
inline fun mix(a: () -> String, crossinline b: () -> String) = a() + b()
inline fun dflt(s: Size, crossinline b: (Size) -> String = { x -> val g: (Size) -> String = { "d=${it as Any}" }; g(x) }) = b(s)
inline fun viaInline(s: Size) = cr { val g: (Size) -> String = { "vi=${it as Any}" }; g(s) }
inline fun own(s: Size, crossinline b: (Size) -> String): String = object { fun r() = { b(s) }() }.r()
fun p(s: String) = println(s)
fun f1(s: Size) {
  p(cr { val f: (Size) -> String = { "1=${it as Any}" }; f(s) })
  p(crl { val f: (Size) -> String = { "2=${it as Any}" }; f(s) })
  p(cro { val f: (Size) -> String = { "3=${it as Any}" }; f(s) })
  p(inl { val f: (Size) -> String = { "4=${it as Any}" }; f(s) })
  p(noi { val f: (Size) -> String = { "5=${it as Any}" }; f(s) })
  p(ord { val f: (Size) -> String = { "6=${it as Any}" }; f(s) })
  p(cr { inl { val f: (Size) -> String = { "7=${it as Any}" }; f(s) } })
  p(inl { cr { val f: (Size) -> String = { "8=${it as Any}" }; f(s) } })
  p(cr { ord { val f: (Size) -> String = { "9=${it as Any}" }; f(s) } })
  p(ord { cr { val f: (Size) -> String = { "10=${it as Any}" }; f(s) } })
  p(ord { crl { val f: (Size) -> String = { "11=${it as Any}" }; f(s) } })
  p(cr { val f: (Size) -> String = { x -> val g: (Size) -> String = { "12=${it as Any}" }; g(x) }; f(s) })
  p(mix({ val f: (Size) -> String = { "13=${it as Any}" }; f(s) }, { val f: (Size) -> String = { "14=${it as Any}" }; f(s) }))
  p(cr { object { fun r(): String { val f: (Size) -> String = { "15=${it as Any}" }; return f(s) } }.r() })
  p(crl { object { fun r(): String { val f: (Size) -> String = { "16=${it as Any}" }; return f(s) } }.r() })
  p(cro { object { fun r(): String { val f: (Size) -> String = { "17=${it as Any}" }; return f(s) } }.r() })
  p(inl { object { fun r(): String { val f: (Size) -> String = { "18=${it as Any}" }; return f(s) } }.r() })
  p(cr { fun r(): String { val f: (Size) -> String = { "19=${it as Any}" }; return f(s) }; r() })
  p(cr { class L { fun r(): String { val f: (Size) -> String = { "20=${it as Any}" }; return f(s) } }; L().r() })
  p(cr1(s) { x -> val f: (Size) -> String = { "21=${it as Any}" }; f(x) })
  p(act<Size> { x -> val f: (Size) -> String = { "22=${it as Any}" }; f(x) }.go(s))
  p(K().m { val f: (Size) -> String = { "23=${it as Any}" }; f(s) })
  p(K().n { val f: (Size) -> String = { "24=${it as Any}" }; f(s) })
  p(dflt(s)); p(dflt(s) { x -> val f: (Size) -> String = { "25=${it as Any}" }; f(x) }); p(viaInline(s))
  p(cr { val f: Size.() -> String = { "26=${this as Any}" }; s.f() })
  p(cr { val f = fun(v: Size): String { return "27=${v as Any}" }; f(s) })
  p(cr { listOf(s).map { "28=${it as Any}" }[0] })
  p(cr { sequenceOf(s).map { "29=${it as Any}" }.first() })
  p(cr { val f: (Size?) -> String = { "30=${it as Any?}" }; f(s) })
  p(cr { Act<Size> { "31=${it as Any}" }.go(s) })
  p(cr { object : Act<Size> { override fun go(t: Size): String { val f: (Size) -> String = { "32=${it as Any}" }; return f(t) } }.go(s) })
  p(listOf(s).sortedWith(compareBy { x -> val f: (Size) -> String = { "33=${it as Any}".also(::p) }; f(x) }).size.toString())
  p(listOf(s, s).sortedWith(compareBy { x -> val f: (Size) -> String = { "34=${it as Any}".also(::p) }; f(x) }).size.toString())
  p(listOf(s, s).sortedWith(compareBy { x -> object { fun r(): String { val f: (Size) -> String = { "35=${it as Any}".also(::p) }; return f(x) } }.r() }).size.toString())
  p(cr(fun(): String { val f: (Size) -> String = { "36=${it as Any}" }; return f(s) }))
  p(cr1(s) { "50=${it as Any}" }); p(act<Size> { "51=${it as Any}" }.go(s)); p(two(s, { "52=${it as Any}" }, { "53=${it as Any}" })); p(obj(s) { "54=${it as Any}" }); p(obj(s, fun(x: Size) = "55=${x as Any}")); p(own(s) { "56=${it as Any}" })
  val h: (Size) -> String = { "57=${it as Any}" }; p(obj(s, h)); p(cr { obj(s) { "58=${it as Any}" } }); p(inl { obj(s) { "59=${it as Any}" } })
  p(cr { val z = { val f: (Size) -> String = { "37=${it as Any}" }; f(s) }; z() })
}
// A `Result` stays in its box, unless the other types give the method of the `fun interface` another name or descriptor.
fun interface Two<T, U> { fun go(t: T, u: U): String }
fun interface Of1<T, R> { fun go(t: T): R }
fun interface TwoInt<T> : Two<T, Int>
fun interface TwoNumber<T, U : Number> : Two<T, U>
fun interface OfText<T> : Of1<T, String>
fun interface OfUnit<T> : (T) -> Unit
fun f2(r: Result<String>) {
  p(cr { TwoInt<Result<String>> { a, b -> "76=${a as Any}$b" }.go(r, 1) }); p(cr { TwoNumber<Result<String>, Number> { a, b -> "77=${a as Any}$b" }.go(r, 1) }); p(cr { TwoNumber<Result<String>, Int> { a, b -> "78=${a as Any}$b" }.go(r, 1) })
  p(cr { OfText<Result<String>> { "79=${it as Any}" }.go(r) }); p(cr { OfUnit<Result<String>> { p("80=${it as Any}") }.invoke(r); "" })
  p(cr { Act<Result<String>> { "64=${it as Any}" }.go(r) }); p(crl { Act<Result<String>> { "65=${it as Any}" }.go(r) }); p(cr { val f: (Result<String>) -> String = { "66=${it as Any}" }; f(r) })
  p(cr { Two<Result<String>, Int> { a, b -> "67=${a as Any}$b" }.go(r, 1) }); p(cr { Two<Result<String>, Any> { a, b -> "68=${a as Any}$b" }.go(r, 1) }); p(cr { Two<Result<String>, Name> { a, b -> "69=${a as Any}${b as Any}" }.go(r, Name("n")) })
  p(cr { Of1<Result<String>, String> { "70=${it as Any}" }.go(r) }); p(cr { Of1<Result<String>, Any> { "71=${it as Any}" }.go(r).toString() }); p(cr { Of1<Result<String>, Unit> { p("72=${it as Any}") }.go(r); "" }); p(cr { Of1<Result<String>, Result<String>> { p("73=${it as Any}"); it }.go(r).toString() })
}
class Ctor { constructor(s: String = cr { val f: (Size) -> String = { "74=${it as Any}" }; f(Size(1.0)) }) { p(s) }; constructor(a: Int, s: String = crl { val f: (Size) -> String = { "75=${it as Any}" }; f(Size(1.0)) }) : this(s) }
class H(val s: Size) { val a = cr { val f: (Size) -> String = { "38=${it as Any}" }; f(s) }; val b by lazy { cr { val f: (Size) -> String = { "39=${it as Any}" }; f(s) } } }
val top = cr { val f: (Size) -> String = { "40=${it as Any}" }; f(Size(1.0)) }
val get get() = cr { val f: (Size) -> String = { "41=${it as Any}" }; f(Size(1.0)) }
fun <T : Size> bt(x: T) = cr { object { fun r(): String { val f: (T) -> String = { "42=$it" }; return f(x) } }.r() }
fun <T : Size> bu(x: T) = cr { val f: (T) -> String = { "43=$it" }; f(x) }
fun <T : Name> bn(x: T) = cr { val f: (T) -> String = { "44=$it" }; f(x) }
fun arg(s: String = cr { val f: (Size) -> String = { "45=${it as Any}" }; f(Size(1.0)) }) = s
fun main() { f1(Size(1.0)); f2(Result.success("r")); Ctor(); Ctor(1); p(H(Size(1.0)).a); p(H(Size(1.0)).b); p(top); p(get); p(bt(Size(1.0))); p(bu(Size(1.0))); p(bn(Name("n"))); p(arg())
  suspend { val s = Of(Size(1.0), Size(2.0))
    s.to { x -> val g: (Size) -> String = { "46=${it as Any}" }; g(x) }.each(::println)
    s.to { x -> object { fun r(): String { val g: (Size) -> String = { "47=${it as Any}" }; return g(x) } }.r() }.each(::println)
    s.to { x -> val g: suspend (Size) -> String = { "48=${it as Any}" }; g(x) }.each(::println)
    s.to { "60=${it as Any}" }.each(::println); s.to { x -> s.each { println("61=${it as Any}") }; "62=${x as Any}" }.each { println("63=${it as Any}") }
    s.each { x -> val g: (Size) -> String = { "49=${it as Any}" }; println(g(x)) }
  }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
}
