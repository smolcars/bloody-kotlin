// FILE: lib/Lib.kt
package lib
@JvmInline value class N(val v: Int)
@JvmInline value class S(val v: String)
@JvmInline value class O(val v: String?)
fun <T> pass(a: Any?): T = a as T
inline fun <T> passInline(a: Any?): T = a as T
suspend fun <T> passLater(a: Any?): T = a as T
class Holder<T>(val a: Any?) { val t: T get() = a as T; operator fun get(i: Int): T = a as T }
// FILE: Main.kt
import java.lang.reflect.Proxy
import kotlin.coroutines.*
import kotlin.time.Duration
import lib.*
interface C { fun f(a: Long): Result<Unit>; fun <T> h(t: T): T; suspend fun <T> s(t: T): T }
fun <T> w(t: T): String = if (t == null) "null" else "value $t"
fun any(a: Any?) = w(a)
fun <T> call(f: () -> T): String = w(f())
fun r(name: String, f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) {
  println(name + " " + it.fold({ v -> "$v" }, { e -> e.javaClass.simpleName })) })
fun ret(): N = pass(null)
fun main() { val c = Proxy.newProxyInstance(C::class.java.classLoader, arrayOf(C::class.java)) { _, _, _ -> null } as C
  println(runCatching { w(c.h(Result.success(1))) })
  // Only passes through generic code or Any?: stays the null it is.
  r("argument") { w(pass<N>(null)) + w(pass<S>(null)) + w(pass<O>(null)) + w(pass<Result<Int>>(null)) + w(pass<UInt>(null)) }
  r("any") { any(pass<N>(null)) + any(pass<S>(null)) + any(pass<O>(null)) + any(pass<Duration?>(null)) }
  r("member") { w(Holder<N>(null).t) + any(Holder<S>(null)[0]) }
  r("equals") { pass<N>(null) == pass<Any?>(null) }
  r("elvis") { any(pass<N?>(null) ?: "none") + any(pass<S?>(null) ?: "none") }
  r("lambda") { call { pass<N>(null) } + call<N?> { pass(null) } }
  r("suspend") { w(passLater<N>(null)) + any(passLater<O>(null)) + w(c.s(N(1))) }
  r("inline") { w(passInline<N?>(null)) + any(passInline<O?>(null)) }
  r("branch") { w(if (c.hashCode0() == 0) pass<N?>(null) else N(1)) }
  // Used as the value class: unboxed there.
  r("unbox") { pass<N>(null).v }
  r("unboxS") { pass<S>(null).v }
  r("variable") { val n: N = pass(null); "unreached" }
  r("returned") { ret(); "unreached" }
  r("text") { "${pass<N>(null)}" }
  r("property") { pass<N>(N(3)).v + passInline<N>(N(4)).v + passLater<N>(N(5)).v + Holder<N>(N(6)).t.v }
  r("strings") { pass<S>(S("a")).v + passInline<S>(S("b")).v + pass<O>(O("c")).v + pass<O>(O(null)).v + pass<Any>(S("d")) }
  r("numbers") { pass<Char>('a').code + pass<Short>(5.toShort()).toInt() + pass<UInt>(7u).toInt() }
}
fun C.hashCode0() = 0
