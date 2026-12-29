// CASE: lambdas for interfaces of Kotlin and Java
// NAMES:
// ONLY JETBRAINS: Main.kt:16:34: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:19:27: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:28:49: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:33: UNSAFE_CALL
// ONLY OURS: Main.kt:19:25: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:28:54: RETURN_TYPE_MISMATCH
import kotlin.coroutines.*
fun interface Make<T> { fun make(): T }
fun interface Change<in A, out B> { fun change(a: A): B }
fun interface Later<T> { suspend fun later(): T }
class Cell(var v: Any?)
fun <T> make(m: Make<T>): T = m.make()
fun <A, B> change(a: A, c: Change<A, B>): B = c.change(a)
fun <T> both(a: Make<T>, b: () -> T): List<T> = listOf(a.make(), b())
fun <T> runs(f: suspend () -> T): T = throw Exception()
fun <T> plain(f: () -> T): T = f()
suspend fun <T> wait(x: T): T = x
fun nullable(s: String?) = change(s) { it.length }
fun wrong(): String = make { 1 }
fun wrongNull(): Int = make { null }
fun member() = change(1) { it.length }
fun nullResult() = make { null }.length
fun list() = both({ "a" }) { null }.map { it.length }
fun count() = change(1) { a, b -> a }
fun typed() = change(1) { a: String -> a }
fun constant(): Int { val n = 1; return make { n = 2; 3 } }
fun cast(h: Cell): Int = make { if (h.v is String) h.v.length else 0 }
fun changed(o: Any?): Int { var x = o; val r = if (x is String) make { x.length } else 0; x = 1; return r }
fun leaves(): Int = make { return 1 }
fun suspends(): Int = runs { wait("a") }
fun suspendsNot() = plain { wait(1) }
fun suspendsInMake() = make { wait(1) }
fun suspendsNull(s: String?) = runs { wait(s).length }
fun label(): Int = make { if (true) return@make "a"; 1 }
fun nothing(b: Boolean): Int { val n: Int; make { if (b) n = 1 }; return n }
fun comparator() = listOf("b").sortedWith { a, b -> a.length }
fun comparatorNull() = listOf("b", null).sortedWith { a, b -> a.length - 1 }
fun java() = mutableMapOf("a" to 1).computeIfAbsent("b") { it.size }
fun javaResult() = mutableMapOf("a" to 1).computeIfAbsent("b") { it }
fun optional(): String = java.util.Optional.of("a").map { it.length }.get()
// CASE: suspend lambdas
// NAMES:
// ONLY JETBRAINS: Main.kt:14:46: INITIALIZER_TYPE_MISMATCH
// ONLY OURS: Main.kt:13:11: CANNOT_INFER_PARAMETER_TYPE
fun interface Later<T> { suspend fun later(): T }
fun <T> runs(f: suspend () -> T): T = TODO()
fun <T> plain(f: () -> T): T = f()
fun <T> later(l: Later<T>): T = TODO()
fun <T> produce(arg: () -> (suspend () -> T)): T = TODO()
fun <T> id(x: T): T = x
fun a() = runs(fun(): Int = 1)
fun b() = later(fun(): Int = 1)
fun c() { val f: suspend () -> Int = fun(): Int = 1 }
fun d() { val f: suspend () -> Int = id(fun(): Int = 1) }
fun e() { val f: suspend () -> Int = plain { fun(): Int = 1 } }
fun f() { val f: suspend () -> Int = plain { { 1 } } }
fun g() = produce { fun() = 1 }
fun h(k: Boolean) { val f: suspend () -> Int = if (k) fun(): Int = 1 else { { 2 } } }
// CASE: anonymous functions for suspend function types
// NAMES:
fun interface SI { suspend fun f(): Int }
fun <T> sus(x: T, f: SI): T = x
fun <T> both(x: T, f: suspend () -> T): T = x
fun <T> over(x: T, f: suspend () -> T): T = x
fun <T> over(x: T, f: () -> T): T = x
fun <T> pass(x: T, y: T): T = x
val a = sus(1, fun(): Int = 1)
val b = SI(fun(): Int = 1)
val c = over(1, fun(): Int = 1)
val d: suspend () -> Int = fun(): Int = 1
val e: SI = SI(fun() = 1)
val s: suspend () -> Int = { 1 }
val f = pass(s, fun(): Int = 1)
val g = both(1, fun(): Int = 1)
val h = both(1, fun() = 1)
