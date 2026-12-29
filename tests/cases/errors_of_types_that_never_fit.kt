// CASE: calls that would fail when they run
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
// ONLY JETBRAINS: Main.kt:25:59: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:26:56: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:27:50: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:28:47: RETURN_TYPE_MISMATCH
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
// ONLY OURS: Main.kt:25:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:26:56: TYPE_INTERSECTION_AS_REIFIED_ERROR
// ONLY OURS: Main.kt:27:13: TYPE_MISMATCH
// ONLY OURS: Main.kt:28:13: TYPE_MISMATCH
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
fun e17() { same({ x: MutableList<Any> -> println(x) }, { mutableListOf<Int>(1) }) }
fun e18() { same({ x: Array<String> -> println(x) }, { arrayOf(1) }) }
fun e19() { same({ x: Boolean -> println(x) }, { 'c' }) }
fun e20() { same({ x: UInt -> println(x) }, { 1 }) }
// CASE: values of several types that never fit
// NAMES:
// ONLY JETBRAINS: Main.kt:7:57: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:8:53: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:9:54: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:10:67: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:7:22: TYPE_MISMATCH
// ONLY OURS: Main.kt:8:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:9:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:10:12: TYPE_MISMATCH
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
abstract class Animal
interface Loud
class Dog : Animal(), Loud
class Cat : Animal(), Loud
open class Stone
fun x1(c: Boolean) { same({ x: Stone -> println(x) }, { if (c) Dog() else Cat() }) }
fun x2() { same({ x: List<Stone> -> println(x) }, { listOf(Dog(), Cat()) }) }
fun x3() { same({ x: List<Number> -> println(x) }, { listOf(1, "a") }) }
fun x4() { same({ x: Map<String, List<Number>> -> println(x) }, { mapOf("a" to listOf(1, "q")) }) }
