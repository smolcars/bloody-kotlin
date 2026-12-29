// What is wrong with a lambda on a value whose type has a projection, with a typealias's constructor and with a bound that names its own type parameter.
// NAMES:
// ONLY JETBRAINS: Main.kt:11:22: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:20:12: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:33:21: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:34:9: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:11:24: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:20:5: TYPE_MISMATCH
// ONLY OURS: Main.kt:33:9: TYPE_MISMATCH
class Sm<T>(val v: T) {
    fun <R> mp(f: (T) -> R): R = f(v)
    fun <R> keep(f: (T) -> R, g: (R) -> T): T = g(f(v))
}
class Nm<T : Number>(val v: T) { fun <R> mp(f: (T) -> R): R = f(v); fun <R> rec(f: T.() -> R): R = v.f() }
class Sink<T>(var l: Any?) { fun <R> take(r: R, f: (R) -> T) { l = f(r) } }
fun <R> anything(f: Function1<*, R>): Int = 1
fun f(a: Sm<out CharSequence>, n: Nm<*>, i: Sink<in Int>, b: Sm<out CharSequence>, s: Sm<*>) {
    a.keep({ it }, { "a" })
    a.keep({ it }, { b.v })
    a.keep({ it.length }, { it })
    a.mp { it.substring(1) }
    val x: String = a.mp { it }
    n.mp { it.length }
    n.rec { length }
    i.take("abc") { it }
    i.take(3L) { it }
    a.mp { x: String -> x }
    n.mp { x: Int -> x }
    val y: Int = s.mp { it }
    val z: Any = s.mp { it }
    val w: Int = n.mp { x -> x }
    anything { it.length }
}
class Pair2<X, Y>(val x: X, val y: Y)
class One<X>(val x: X)
typealias WithList<T> = Pair2<T, List<T>>
typealias WithText<T> = Pair2<T, String>
typealias OfList<T> = One<List<T>>
val a = WithList(1, null)
val b = WithText(1, null)
val c = WithList(1, 2)
val d = OfList(null)
val e: WithList<Int> = WithList(1, listOf("a"))
interface Sh<T>
fun <E> both(): E where E : Enum<E>, E : Sh<String> = TODO()
val g = both()
