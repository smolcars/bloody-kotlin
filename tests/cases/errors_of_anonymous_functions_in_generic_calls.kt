// CASE: a body that doesn't fit the call around it
// NAMES:
// ONLY JETBRAINS: Main.kt:8:21: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:20: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:11:33: NO_RETURN_IN_FUNCTION_WITH_BLOCK_BODY
// ONLY JETBRAINS: Main.kt:12:19: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:20: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:17:15: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:18:14: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:19:25: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:21:21: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:27:29: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:28:17: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:28:23: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:8:41: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:11:20: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:12:33: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:19:60: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:21:42: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:27:51: RETURN_TYPE_MISMATCH
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun interface Make<T> { fun make(): T }
fun <T> id(x: T): T = x
fun <T> make(m: Make<T>): T = m.make()
fun <T> later(f: () -> T): T = f()
fun <T> both(a: () -> T, b: () -> T): List<T> = listOf(a(), b())
fun <A, B> change(a: A, f: (A) -> B): B = f(a)
fun <A, B> onIt(a: A, f: A.() -> B): B = a.f()
fun result(): Int = later(fun(): Long = 1)
fun body() = later(fun(): Int = "a")
fun bodyReturn() = later(fun(): Int { return "a" })
fun none() = later(fun(): Int { })
fun unit(): Int = later(fun() { 1 })
fun nullable(s: String?) = change(s, fun(x): Int = x.length)
fun nullResult() = change("a", fun(x): String? = x).length
fun wrongParam() = change("a", fun(x: Int): Int = x)
fun member() = change(1, fun(x) = x.length)
fun fewer() = change(1, fun(): Int = 1)
fun more() = change(1, fun(a, b): Int = a)
fun both(): List<Int> = both(fun(): Int = 1, fun(): Long = 1)
fun bothMember() = both(fun(): Int = 1, fun(): String = "a").map { it.length }
fun inMake(): Int = make(fun(): String = "a")
fun inMakeNull() = make(fun(): String? = null).length
fun receiver() = onIt("a", fun(): Int = length)
fun receiverListed() = onIt("a", fun(x): Int = x.size)
fun assigns() = change(1, fun(x): Int { x = 2; return x })
fun inBranch(c: Boolean): Int = if (c) id(later(fun(): Long = 3)) else 1
fun nested(): Int = later { later(fun(): String = "a") }
fun missing() = later(fun(): Missing = 1)
fun jumps(): Int = later(fun(): Int { return@jumps 1 })
fun smart(o: Any?) = later(fun(): Int { if (o is String) return o.length; return o.length })
fun vararg() = listOf(1).fold(0L, fun(a, b): Int = b)
// CASE: parameters and receivers that don't fit
// NAMES:
// ONLY JETBRAINS: Main.kt:22:11: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:22:16: CANNOT_INFER_VALUE_PARAMETER_TYPE
// ONLY OURS: Main.kt:11:35: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:11:62: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:25: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:32: RETURN_TYPE_MISMATCH
fun <T> same(a: T, b: T): T = b
fun <T> list(vararg a: T): List<T> = a.toList()
fun <A, B> onIt(a: A, f: A.() -> B): B = a.f()
fun <T> id(x: T): T = x
fun a() = same({ x: Int -> println(x + 1) }, { "a" })
fun b() = same({ x: Int -> x }, { a: Int, b: Int -> a })
fun c() = same({ x: Int -> x }, { a, b -> 1 })
fun d() = same({ x: Int -> x }, { 1 })
fun e() = same({ x: Int -> x }, { it })
fun f() = same({ 1 }, { it })
fun g() = list({ x: Int -> x }, { "a" }, { x: Int, y: Int -> "a" })
fun h() = onIt("a", fun(): Int = length)
fun i() = onIt("a", fun(x: String): Int = x.length)
fun j() = onIt("a", fun(x: String, y: Int): Int = x.length)
fun k() = same(id { x: Int -> x }, id { "a" })
fun l(k: Boolean) = if (k) { { x: Int -> x } } else { { "a" } }
fun m(k: Boolean) = id(if (k) { { x: Int -> x } } else { { "a" } })
fun n(g: (Int) -> Int) = same(g, { "a" })
fun o(g: () -> Int) = same(g, { x: Int -> "a" })
fun p(g: () -> Int) = same(g) { a: Int -> 1 }
fun q() = same({ "a" }, { x: Int -> println(x + 1) })
fun r() = same({ "a" }, { x -> 1 })
fun s() = same({ }, { x: Int -> 1 })
