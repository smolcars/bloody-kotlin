// CASE: a lambda that gives another built-in type than its neighbour takes
// NAMES:
// ONLY JETBRAINS: Main.kt:11:61: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:11:49: RETURN_TYPE_MISMATCH
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T> id(x: T): T = x
fun <T> lat(f: () -> T): T = f()
fun main() {
    same({ x: Int -> println(x + 1) }, { "a" })
}
fun b1() { same({ x: Int -> println(x + 1) }, { null }) }
fun b2() { same({ x: Int -> println(x + 1) }, { if (id(true)) 1 else "a" }) }
fun b3() { same({ x: String -> println(x.length) }, { 1 }) }
fun b5() { same(fun(x: Int) { println(x + 1) }, { "a" }) }
fun b6() { same({ x: Int -> println(x + 1) }, { return@same "a" }) }
fun b7() { val y = lat { same({ x: Int -> println(x + 1) }, { "a" }); 1 } }
fun b8() { same({ x: Int -> println(x + 1) }, { id("a") }) }
// CASE: a lambda that gives another class than its neighbour takes
// NAMES:
// ONLY JETBRAINS: Main.kt:7:29: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:30: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:7:18: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:12:41: RETURN_TYPE_MISMATCH
class P
class Q
fun <T> pass(f: (T) -> Unit, g: () -> T): T { f(g()); return g() }
fun <T> sam(f: (T) -> Unit, g: T) { f(g) }
fun <T> two(f: (T) -> Unit, h: (T) -> Unit, g: () -> T) { f(g()); h(g()) }
fun d1() { pass({ x: P -> }, { Q() }) }
fun d2() { sam({ x: P -> }, Q()) }
fun d3() { pass({ x: P -> }) { Q() } }
fun d4() { pass({ x: P -> println(x) }, { val q = Q(); q }) }
fun d5() { pass(fun(x: P) { }, { Q() }) }
fun d6() { pass(fun(x: P) { }, fun() = Q()) }
fun d7() { pass({ x: P -> }, fun(): Q = Q()) }
fun d8(q: Q) { pass({ x: P -> }, { q }) }
fun d9(q: Q) { two({ x: P -> }, { }, { q }) }
