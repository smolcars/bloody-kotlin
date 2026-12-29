// CASE: types that never fit
// NAMES:
// ONLY JETBRAINS: Main.kt:10:69: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:64: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:54: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:45: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:45: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:16:48: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:18:32: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:20:41: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:22:19: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:23:20: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:24:38: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:25:56: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:26:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:27:47: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:10:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:11:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:12:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:13:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:14:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:15:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:16:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:18:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:20:17: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:26: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:23:29: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:24:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:25:56: TYPE_INTERSECTION_AS_REIFIED_ERROR
// ONLY OURS: Main.kt:26:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:27:13: TYPE_MISMATCH
import java.util.concurrent.Callable
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T> two(a: T, f: (T) -> Unit) { f(a) }
fun <K, V> put(m: MutableMap<K, V>, k: K, v: V) { m[k] = v }
fun <T : Comparable<T>> top(a: T, f: (T) -> Boolean): Boolean = f(a)
fun interface Get<T> { fun get(): T }
fun <T> got(g: Get<T>, f: (T) -> Unit) { f(g.get()) }
fun <T> run2(c: Callable<T>, f: (T) -> Unit) { f(c.call()) }
fun <T> id(x: T): T = x
fun e1() { same({ x: List<String> -> println(x.first().length) }, { listOf(1) }) }
fun e2() { same({ x: Set<Any> -> println(x) }, { listOf(1) }) }
fun e3() { same({ x: Map<String, List<Int>> -> println(x) }, { mapOf("a" to listOf("b")) }) }
fun e5() { same({ x: List<String> -> println(x) }, { "a" }) }
fun e6() { same({ x: Int -> println(x) }, { if (id(true)) 1 else "a" }) }
fun e7() { same({ x: Int -> println(x) }, { id("a") }) }
fun e8() { same({ x: String -> println(x) }, { 1 }) }
fun e9() { two("a") { x: Int -> println(x) } }
fun e10() { two(listOf("a")) { x: List<Int> -> println(x) } }
fun e11() { put(HashMap<String, Int>(), "a", "b") }
fun e12() { put(HashMap<String, Int>(), 1, 1) }
fun e13() { top(1) { x: String -> x == "" } }
fun e14() { got({ 1 }) { x: String -> println(x) } }
fun e15() { run2({ "a" }) { x: Int -> println(x) } }
fun e16() { run2(Callable { "a" }) { x: Int -> println(x) } }
fun e18() { same({ x: Array<String> -> println(x) }, { arrayOf(1) }) }
fun e19() { same({ x: Boolean -> println(x) }, { 'c' }) }
fun e20() { same({ x: UInt -> println(x) }, { 1 }) }
// CASE: more kinds of types
// NAMES:
// ONLY JETBRAINS: Main.kt:26:43: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:27:43: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:28:43: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:29:43: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:30:44: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:31:44: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:32:45: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:33:43: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:34:53: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:35:52: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:36:44: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:37:44: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:38:44: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:40:45: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:42:21: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:43:22: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:44:22: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:45:22: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:46:30: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:47:28: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:48:54: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:49:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:50:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:51:46: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:52:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:53:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:54:58: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:55:78: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:56:73: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:57:54: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:58:54: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:59:49: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:60:49: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:61:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:62:42: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:63:44: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:65:53: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:66:48: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:67:42: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:68:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:69:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:70:53: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:71:42: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:72:56: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:73:44: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:74:61: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:75:54: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:76:53: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:77:56: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:78:58: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:79:52: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:80:58: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:81:61: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:82:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:83:62: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:84:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:85:56: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:86:56: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:87:59: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:88:49: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:89:68: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:26:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:27:17: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:28:17: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:29:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:30:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:31:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:32:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:33:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:34:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:35:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:36:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:37:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:38:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:40:54: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:42:30: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:42:43: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:43:33: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:44:33: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:45:41: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:46:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:47:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:48:24: TYPE_MISMATCH
// ONLY OURS: Main.kt:48:24: INITIALIZER_TYPE_MISMATCH
// ONLY OURS: Main.kt:49:21: TYPE_MISMATCH
// ONLY OURS: Main.kt:50:13: NONE_APPLICABLE
// ONLY OURS: Main.kt:51:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:52:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:53:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:53:20: TYPE_MISMATCH
// ONLY OURS: Main.kt:54:27: TYPE_MISMATCH
// ONLY OURS: Main.kt:55:23: TYPE_MISMATCH
// ONLY OURS: Main.kt:56:23: TYPE_MISMATCH
// ONLY OURS: Main.kt:57:23: TYPE_MISMATCH
// ONLY OURS: Main.kt:58:23: TYPE_MISMATCH
// ONLY OURS: Main.kt:59:18: TYPE_MISMATCH
// ONLY OURS: Main.kt:60:18: TYPE_MISMATCH
// ONLY OURS: Main.kt:61:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:62:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:63:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:65:27: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:66:22: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:67:18: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:68:18: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:69:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:70:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:71:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:72:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:73:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:74:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:75:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:76:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:77:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:78:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:79:21: TYPE_MISMATCH
// ONLY OURS: Main.kt:80:27: TYPE_MISMATCH
// ONLY OURS: Main.kt:81:30: TYPE_MISMATCH
// ONLY OURS: Main.kt:82:19: TYPE_MISMATCH
// ONLY OURS: Main.kt:83:31: TYPE_MISMATCH
// ONLY OURS: Main.kt:85:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:86:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:87:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:88:44: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:89:46: EXPECTED_PARAMETER_TYPE_MISMATCH
import java.util.concurrent.Callable
import java.util.function.*
class P
class Q
open class A; class B : A()
interface I; class J : I
class Box<T>(val v: T)
class In<in T>(f: (T) -> Unit)
@JvmInline value class Id(val v: Int)
@JvmInline value class Id2(val v: Int)
enum class E { X }
fun interface Get<T> { fun get(): T }
fun interface Use<T> { fun use(x: T) }
fun interface Conv<A, B> { fun conv(a: A): B }
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T> samU(f: Use<T>, g: Get<T>) { f.use(g.get()) }
fun <T> samJ(f: Consumer<T>, g: Supplier<T>) { f.accept(g.get()) }
fun <T> susp(f: suspend (T) -> Unit, g: suspend () -> T) { }
fun <T> three(f: (T) -> Unit, g: () -> T, h: () -> T) { f(g()); f(h()) }
fun <T> chain(a: () -> T, f: (T) -> T, b: (T) -> Unit) { b(f(a())) }
fun <T, R> map(x: T, f: (T) -> R, g: (R) -> Unit) { g(f(x)) }
fun <T> cell(b: Box<T>, f: (T) -> Unit) { f(b.v) }
fun <T> ret(f: (T) -> Unit, g: () -> T): T = g()
fun <T> id(x: T): T = x
fun <T> run1(f: () -> T): T = f()
fun f1() { same({ x: P -> println(x) }, { Q() }) }
fun f2() { samU({ x: P -> println(x) }, { Q() }) }
fun f3() { samJ({ x: P -> println(x) }, { Q() }) }
fun f4() { susp({ x: P -> println(x) }, { Q() }) }
fun f5() { same({ x: Id -> println(x) }, { Id2(1) }) }
fun f6() { same({ x: Id -> println(x) }, { 1 }) }
fun f7() { same({ x: Int -> println(x) }, { Id(1) }) }
fun f8() { same({ x: B -> println(x) }, { A() }) }
fun f10() { same({ x: Box<out B> -> println(x) }, { Box<A>(A()) }) }
fun f11() { same({ x: Box<in A> -> println(x) }, { Box<B>(B()) }) }
fun f12() { same({ x: E -> println(x) }, { "X" }) }
fun f13() { same({ x: J -> println(x) }, { object : I {} }) }
fun f14() { same({ x: I -> println(x) }, { P() }) }
fun f15() { three({ x: P -> println(x) }, { P() }, { Q() }) }
fun f16() { three({ x: P -> println(x) }, { Q() }, { P() }) }
fun f17() { chain({ P() }, { Q() }, { x: P -> println(x) }) }
fun f18() { chain({ P() }, { x: Q -> x }, { x: P -> println(x) }) }
fun f19() { map(1, { "$it" }, { x: Int -> println(x) }) }
fun f20() { map(1, { "$it" }) { x: P -> println(x) } }
fun f21() { map(1, { listOf("$it") }) { x: List<Int> -> println(x) } }
fun f22() { cell(Box("a")) { x: Int -> println(x) } }
fun f23() { cell(Box(1)) { x: String -> println(x) } }
fun f24() { val r: P = ret({ x: P -> println(x) }, { Q() }) }
fun f25() { val r = ret({ x: P -> println(x) }, { Q() }) }
fun f26() { println(ret({ x: P -> println(x) }, { Q() })) }
fun f27() { id(ret({ x: P -> println(x) }, { Q() })) }
fun f28() { run1 { ret({ x: P -> println(x) }, { Q() }) } }
fun f29() { run1 { same({ x: P -> println(x) }, { Q() }) } }
fun f30() { if (id(true)) same({ x: P -> println(x) }, { Q() }) else println() }
fun f31(c: Boolean) { same({ x: P -> println(x) }, { if (c) return@same P(); Q() }) }
fun f32(c: Boolean) { same({ x: P -> println(x) }, { if (c) return@same Q(); P() }) }
fun f33(c: Boolean) { same({ x: P -> println(x) }, { when { c -> P(); else -> Q() } }) }
fun f34(c: Boolean) { same({ x: P -> println(x) }, { try { P() } catch (e: Exception) { Q() } }) }
fun f35(q: Q?) { same({ x: P -> println(x) }, { q ?: P() }) }
fun f36(q: Q?) { same({ x: P -> println(x) }, { q!! }) }
fun f37() { same({ x: P -> println(x) }, fun() = Q()) }
fun f38() { same({ x: P -> println(x) }, fun(): Q { return Q() }) }
fun f39() { same(fun(x: P) { println(x) }, fun(): Q { return Q() }) }
fun f40() { same({ x: P -> println(x) }, fun(): P { return Q() }) }
fun f41() { samJ(Consumer { x: P -> println(x) }, { Q() }) }
fun f42() { samU(Use { x: P -> println(x) }, { Q() }) }
fun f43() { samU({ x: P -> println(x) }, Get { Q() }) }
fun f44() { samU({ x: P -> println(x) }, fun() = Q()) }
fun f45() { same({ x: IntArray -> println(x) }, { arrayOf(1) }) }
fun f46() { same({ x: Array<Int> -> println(x) }, { intArrayOf(1) }) }
fun f49() { same({ x: P -> println(x) }, { }) }
fun f50() { same({ x: String -> println(x.length) }, { println() }) }
fun f51() { same({ x: P -> println(x) }, { listOf(1).forEach { println(it) } }) }
fun f52() { same({ x: MutableList<String> -> x.add("") }, { listOf("") }) }
fun f53() { same({ x: Map<Int, P> -> println(x) }, { mapOf("a" to P()) }) }
fun f54() { same({ x: Pair<P, P> -> println(x) }, { P() to Q() }) }
fun f55() { same({ x: Comparable<P> -> println(x) }, { "a" }) }
fun f56() { same({ x: Comparable<Int> -> println(x) }, { "a" }) }
fun <T> f57(t: T) { same({ x: P -> println(x) }, { t }) }
fun <T : Any> f58(t: T) { same({ x: T -> println(x) }, { P() }) }
fun <T, U> f59(t: T, u: U) { same({ x: T -> println(x) }, { u }) }
fun f60(a: Any) { same({ x: P -> println(x) }, { a }) }
fun f61(a: Any) { if (a is Q) same({ x: P -> println(x) }, { a }) }
fun f62() { same({ x: Nothing -> println(x) }, { P() }) }
fun f63() { same({ x: List<Nothing> -> println(x) }, { listOf(P()) }) }
fun f64() { same({ x: List<List<P>> -> println(x) }, { listOf(listOf(Q())) }) }
fun f65() { same({ x: List<Box<out A>> -> println(x) }, { listOf(Box(Q())) }) }
fun f66() { val g: (P) -> Unit = { }; same(g, { Q() }) }
fun f67() { val g: () -> Q = { Q() }; same({ x: P -> println(x) }, g) }
