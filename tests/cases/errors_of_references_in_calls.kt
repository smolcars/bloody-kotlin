// CASE: wrong references to generic and adapted functions
// NAMES:
// ONLY JETBRAINS: Main.kt:21:22: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:22:12: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:22:29: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:23:12: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:24:22: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:25:12: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:26:12: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:27:12: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:32:56: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:34:20: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:35:21: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:36:42: INITIALIZER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:38:20: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:39:20: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:21:20: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:21:22: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:21:22: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:22:27: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:22:27: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:27: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:29: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:23:22: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:24:32: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:30:20: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:32:56: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:33:42: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:36:50: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:37:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:41:65: INAPPLICABLE_CANDIDATE
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <A, B, R> both(a: A, b: B, f: (A, B) -> R): R = f(a, b)
fun <R> make(f: () -> R): R = f()
fun <T> same(use: (T) -> Unit, give: () -> T) { use(give()) }
fun <T> keep(x: T, f: (T) -> T): T = f(x)

fun <T> wrap(x: T): List<T> = listOf(x)
fun <T> first(xs: List<T>): T = xs[0]
fun <T : Comparable<T>> largest(a: T, b: T): T = if (a > b) a else b
fun <T : CharSequence> sizeOf(x: T): Int = x.length
fun <T> none(): List<T> = emptyList()
fun text(x: Int, prefix: String = "<"): String = prefix + x
fun sum(vararg xs: Int): Int = xs.sum()
fun over(x: Int): String = "int$x"
fun over(x: String): Int = x.length
class Box<T>(val v: T)
class Tool { fun add(x: Int, y: Int = 10): Int = x + y; fun <T> twice(x: T): List<T> = listOf(x, x) }

fun a1() { val x: String = conv(1, ::wrap) }
fun a2() { val x: List<String> = conv(1, ::wrap); println(x[0].length) }
fun a3() = conv(1, ::first)
fun a4() = both(1, Any(), ::largest)
fun a5() = conv(1, ::sizeOf)
fun a6(s: String?) = conv(s, ::sizeOf)
fun a7() = conv("a", ::text)
fun a8() = both(1, 2, ::text)
fun a9() = both(1, "a", ::sum)
fun a10() = conv(1.5, ::over)
fun a11() { val n: Int = conv(1, ::over); println(n + 1) }
fun a12() = make(::none)
fun a13() = keep("a", ::wrap)
fun a14() = same({ x: String -> println(x.length) }, ::none)
fun a15() { val b: Box<String> = conv(1, ::Box); println(b.v.length) }
fun a16(t: Tool) = conv("a", t::add)
fun a17(t: Tool?) = conv(1, t::add)
fun a18(t: Tool) { val x: List<String> = conv(1, t::twice); println(x[0].length) }
fun a19() = conv(1, ::missing)
fun a20(n: Int?) = conv(n, ::text)
fun a21(n: Int?) = conv(n, ::over)
fun a22() = both("a", 1, Tool::add)
fun a23() = same({ x: (String) -> Int -> println(x("a")) }) { ::text }
fun <A, B, C> chain(f: (A) -> B, g: (B) -> C): (A) -> C = { g(f(it)) }
fun a25() = println(chain(::over, String::length)(12))
// CASE: wrong references with types and values on their left
// NAMES:
// ONLY JETBRAINS: Main.kt:10:33: UNSAFE_CALLABLE_REFERENCE
// ONLY JETBRAINS: Main.kt:11:30: UNSAFE_CALLABLE_REFERENCE
// ONLY JETBRAINS: Main.kt:13:28: INITIALIZER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:20:40: INITIALIZER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:21:39: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:22:23: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:23:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:24:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:27:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:27:34: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:28:28: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:29:45: INITIALIZER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:35:13: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:10:33: UNRESOLVED_REFERENCE
// ONLY OURS: Main.kt:11:30: UNRESOLVED_REFERENCE
// ONLY OURS: Main.kt:13:33: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:20:48: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:21:39: NONE_APPLICABLE
// ONLY OURS: Main.kt:24:31: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:25:44: INAPPLICABLE_CANDIDATE
// ONLY OURS: Main.kt:27:32: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:27:32: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:27:32: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:27:34: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:29:49: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:30:13: CANNOT_INFER_PARAMETER_TYPE
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <A, B, R> both(a: A, b: B, f: (A, B) -> R): R = f(a, b)
fun <R> make(f: () -> R): R = f()
fun <T> keep(x: T, f: (T) -> T): T = f(x)
fun <T> List<T>.second(): T = this[1]
fun <T : Any> T.solid(): T = this
fun String?.size0(): Int = this?.length ?: 0
fun <T : Comparable<T>> top(a: T, b: T): T = a
class Box<T>(var v: T) { fun <R> with(r: R): Pair<T, R> = v to r; fun get(): T = v; fun over(x: Int): T = v; fun over(x: String): List<T> = listOf(v); fun def(n: Int = 5): Int = n; fun <R : CharSequence> cs(r: R): Int = r.length }
fun f1(s: String?) = conv(1, s::length)
fun f2(s: String?) = make(s::length)
fun f3() { val x: String = conv(listOf(1), List<Int>::second) }
fun f4() { val x: String = make(listOf(3, 4)::second) }
fun f5() = conv(listOf("a"), List<Int>::second)
fun f6() = conv(Box("a"), Box<Int>::get)
fun f7() = conv(1.5, Box(1)::over)
fun f8() = conv(Box(1), Box<Int>::missing)
fun f9() = conv(1, Box(1)::missing)
fun f10() = make(nope()::get)
fun f11() { val x: Pair<String, Int> = conv(1, Box(1)::with) }
fun f12(s: String?) = conv(s, String::length)
fun f13(s: String?) = make(s::solid)
fun f14() = both(1, "a", Box(1)::def)
fun f15() = conv(1, Box("x")::cs)
fun f16() { val x: Int = keep("a", Box(1)::def) }
fun f17() = keep(1, Box("a")::over)
fun f18() = both(Any(), Any(), ::top)
fun f19(b: Box<String>?) = make(b::get)
fun f20() { val x: List<String> = listOf(1).map(Box("a")::with) }
fun f21() = conv(Box(1), Box<Int, Int>::get)
fun f22() = conv(Box(1), Box::get)
fun f23(b: Box<out Number>) { val n: Int = make(b::get) }
fun f24() { val x: (Int) -> String = conv(1) { _ -> Box(1)::over } }
fun f25() { listOf(1).forEach(mutableListOf<String>()::add) }
fun f26() = conv("a", listOf("a")::get)
fun f27(s: String?) { val x: Int = conv(s, String?::orEmpty) }
// CASE: references to functions that need a type
// NAMES:
fun <T> done(x: T, f: (T) -> Unit): T { f(x); return x }
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <T> keep(xs: List<T>, f: (T) -> Boolean) = xs.filter(f)
fun q(x: Any?) {}
fun q(x: CharArray) {}
fun r(x: Any?) {}
fun r() {}
fun a1() = done("z", ::q)
fun a2() = done("z", ::r)
fun a3() = conv("z", ::arrayListOf)
fun a4() = conv(listOf(1), List<Int>::isNotEmpty)
fun a5() = conv(listOf(1), List<Int>::isEmpty)
fun a6() = conv(listOf(1), List<Int>::firstOrNull)
fun a7() = conv(listOf(1), List<Int>::sum)
fun a8() = conv(listOf(1), List<Int>::average)
fun a9() = conv(1, ::println)
fun a10() = conv(true, ::check)
fun a11() = conv(1, ::error)
// CASE: references with results that don't fit
// NAMES:
// ONLY JETBRAINS: Main.kt:26:45: INAPPLICABLE_CANDIDATE
// ONLY OURS: Main.kt:26:45: NONE_APPLICABLE
import java.util.function.Consumer
fun <T> same(use: (T) -> Unit, give: () -> T) { use(give()) }
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
class Box<T>(var v: T)
open class Animal
class Dog : Animal()
fun number() = 1
fun text() = "a"
fun text(x: Int, p: String = "a") = p + x
fun none(): String? = null
fun box() = Box(1)
fun list() = listOf(1)
fun function(): () -> Int = { 1 }
fun animal() = Animal()
fun over() = "a"
fun over(n: Int = 1) = 1.5
fun use(c: Consumer<String>) = same({ x: Consumer<String> -> x.accept("a") }, ::text)
fun a1() = same({ x: Int -> println(x + 1) }, ::text)
fun a2() = same({ x: Long -> println(x + 1) }, ::number)
fun a3() = same({ x: String -> println(x.length) }, ::none)
fun a4() = same({ x: Box<Int?> -> x.v = null }, ::box)
fun a5() = same({ x: Box<String> -> println(x.v.length) }, ::box)
fun a6() = same({ x: List<String> -> println(x[0].length) }, ::list)
fun a7() = same({ x: List<Int> -> println(x) }, ::function)
fun a8() = same({ x: Dog -> println(x) }, ::animal)
fun a9() = same({ x: Int -> println(x) }, ::over)
fun a10(c: Boolean) = if (c) same({ x: Int -> println(x + 1) }, ::text) else Unit
fun a11() { val f: () -> Unit = { same({ x: Int -> println(x + 1) }, ::text) } }
fun a13() { listOf(1).forEach { same({ x: Int -> println(x + it) }, ::text) } }
// CASE: references to extensions behind members
// REJECT: no function 'f' takes 0 arguments
// REJECT: no function 'g' takes 0 arguments
// REJECT: inferred type is Int but String was expected
// REJECT: cannot infer type for type parameter 'R'
// REJECT: X::g needs a receiver of type X
// REJECT: bound callable reference cannot be created on nullable receiver of type 'X?'
// REJECT: inferred type is Long but String was expected
// REJECT: inferred type is String? but String was expected
fun <R> run2(f: () -> R) = f()
fun <T, R> on(t: T, f: (T) -> R) = f(t)
class X {
    fun f(i: Int) = "member $i"
    fun g(i: Int) = 1
}
fun X.f(s: String) = "extension $s"
val X.g: Int get() = 1
fun text(f: () -> String) = f()
fun a(x: X, y: X?) {
    run2(x::f)
    on(x, X::f)
    text(x::g)
    on(y, X::g)
    run2(y::g)
    listOf(1L).map(x::f)
    listOf("s", null).map(x::f)
}
