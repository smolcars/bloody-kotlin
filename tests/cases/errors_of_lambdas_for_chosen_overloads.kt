// CASE: wrong lambdas for a function among several
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY JETBRAINS: Main.kt:13:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:53: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:21:35: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:40:60: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:42:60: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:43:77: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:44:58: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:13:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:14:12: TYPE_MISMATCH
// ONLY OURS: Main.kt:21:34: UNSAFE_CALL
// ONLY OURS: Main.kt:26:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:26:17: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:29:23: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:37:29: warning: RETURN_VALUE_NOT_USED
// ONLY OURS: Main.kt:40:63: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:42:21: TYPE_MISMATCH
// ONLY OURS: Main.kt:43:38: TYPE_MISMATCH
// ONLY OURS: Main.kt:44:19: TYPE_MISMATCH
class P { fun hi() = "hi" }
class Q
fun <T> over(x: Int, f: (T) -> Unit, g: () -> T): String { f(g()); return "int" }
fun <T> over(x: String, f: (T) -> Unit, g: () -> T): String { f(g()); return "string" }
fun <T> give(x: Int, g: () -> T): T = g()
fun <T> give(x: String, g: () -> T): List<T> = listOf(g())
fun <T> act(x: T, f: (T) -> Unit) { f(x) }
fun act(f: () -> Unit) { f() }
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <T, R> conv(x: List<T>, f: (T) -> R): List<R> = x.map(f)
fun <T : Comparable<T>> top(a: T, b: T, f: (T) -> Boolean): T = if (f(a)) a else b
fun <T : Comparable<T>> top(a: T, b: T, c: T, f: (T) -> Boolean): T = if (f(a)) a else c
fun o1() { over(1, { x: P -> println(x.hi()) }, { Q() }) }
fun o2() { over("", { x: Int -> println(x + 1) }, { "a" }) }
fun o3() { over("", { x: String -> println(x) }, { null }) }
fun o4() { val p: P = give(1) { Q() } }
fun o5() { val p: List<P> = give("") { Q() } }
fun o6() { give("") { P() }.first().bye() }
fun o7(p: P?) { give(1) { p }.hi() }
fun o8() { act("a") { x: Int -> println(x) } }
fun o9() { act(null) { println(it.length) } }
fun o10() { conv("a") { x: Int -> x } }
fun o11() { conv(listOf("a")) { x: Int -> x } }
fun o12() { val l: List<Int> = conv(listOf("a")) { it } }
fun o13() { top(1, 2) { x: String -> x == "" } }
fun o14() { top("a", 1) { it == "" } }
fun o15() { val s: String = listOf(1).flatMap { listOf(it) } }
fun o16() { val l: List<String> = listOf(1).flatMap { listOf(it) } }
fun o17() { listOf(1).flatMap { it } }
fun o18() { val n: Int = listOf("a").sumOf { it.length.toLong() } }
fun o19() { listOf("a").sumOf { it } }
fun o20() { listOf("a").fold(0) { a, b -> a + b } }
fun o21() { var s: String? = "a"; val f = { s = null }; if (s != null) { f(); give(1) { s.length } } }
fun o22() { val x = 1; listOf(1).forEach { x = it } }
fun o23(l: List<String?>) { l.map { it.length } }
fun o24(l: List<String?>) { l.associateBy { it.length } }
fun o25() { mapOf("a" to 1).map { (k, v) -> v.length } }
fun o26() { listOf(1, 2).joinToString { it } }
fun o27() { listOf("a").maxOf { P() } }
fun o28() { val m: Map<Int, Int> = listOf("a").associate { it to it.length } }
fun o29() { mutableListOf(1).removeAll { it } }
fun o30() { println(over(1, { x: P -> println(x.hi()) }, { Q() })) }
fun o31(c: Boolean) { val s = if (c) over(1, { x: P -> println(x.hi()) }, { Q() }) else "" }
fun o32() { run { over(1, { x: P -> println(x.hi()) }, { Q() }) } }
