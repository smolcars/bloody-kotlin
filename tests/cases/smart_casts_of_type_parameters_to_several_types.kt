// A `T` that is one of several types has what these have in common, also where it may be null, and is still a `T`.
interface S { fun s(): Int }
interface R { fun r(): Int = 40 }
class A : S, R { override fun s() = 1 }
class B : S, R { override fun s() = 2 }
interface I { fun i(): Int = 10 }
interface J { fun j(): Int = 20 }
class IJ : I, J
fun <U> id(x: U): U = x
fun <T> a1(x: T): Int? { if (x == null || x is I && x is J) return x?.i(); return -1 }
fun <T> a2(x: T): Comparable<*>? { when (x) { null, is String, is Int -> return x; else -> return -1 } }
fun <T> a3(x: T): Comparable<*>? { if (x == null || x is String || x is Int) return x; return -1 }
fun <T> a4(x: T): Comparable<*>? { if (x is String? || x is Int?) return x; return -1 }
fun <T> a5(x: T): Comparable<*> { if (x is String || x is Int) return x; return -1 }
fun <T> a6(x: T): Comparable<*> { when (x) { is String, is Int -> return x; else -> return -1 } }
fun <T : Any> a7(x: T): Comparable<*> { if (x is String || x is Int) return x; return -1 }
fun <T> a8(x: T): Int { if (x is A || x is B) return x.s() + x.r(); return -1 }
fun <T : Any> a9(x: T): Int { when (x) { is A, is B -> return x.s() + x.r(); else -> return -1 } }
fun <T : R?> a10(x: T): Int? { when (x) { null, is A, is B -> return x?.r(); else -> return -1 } }
fun <T : S> a11(x: T): Int { if (x is A || x is B) return x.s() + x.r(); return -1 }
fun <T> b1(x: T): T { val y = when (x) { null, is String, is Int -> x; else -> x }; return y }
fun <T> b2(x: T): T { when (x) { null, is String, is Int -> { val z = x; return z }; else -> return x } }
fun <T> b3(x: T): T { when (x) { null, is String, is Int -> { val z = id(x); return z }; else -> return x } }
fun <T> b4(x: T): T { when (x) { null, is A, is B -> { val z = id(x); return z }; else -> return x } }
fun <T> b5(x: T): T { if (x is I? && x is J?) { val z = id(x); return z }; return x }
fun <T> b6(x: T): T { val y = if (x == null || x is I && x is J) x else x; return y }
fun <T> b7(x: T): List<T> { when (x) { null, is String, is Int -> { val z = listOf(x); return z }; else -> return listOf(x) } }
fun <T> b8(x: T): String { if (x is String || x is Int) return "$x" + x.hashCode() + x.toString(); return "no" }
fun <T : CharSequence?> b9(x: T): Int? { when (x) { null, is String, is StringBuilder -> return x?.length; else -> return -1 } }
class C<T>(val v: T) { fun c(): Comparable<*>? { if (v == null || v is String || v is Int) return v; return -1 } }
fun main() {
    println(listOf(a1(null), a1(IJ()), a1(1)))
    for (x in listOf(null, "s", 7, 2.5)) println(listOf(a2(x), a3(x), a4(x), a5(x), a6(x), b1(x), b2(x), b3(x), b7(x), b8(x), C(x).c()))
    println(listOf(a7("s"), a7(3), a7(2.5), a8(A()), a8(B()), a8(null), a9(A()), a9(""), a10(A()), a10<R?>(null), a10(object : R {}), a11(A()), a11(B())))
    println(listOf(b4(null), b5(null), b6(5), b9(null), b9("abc"), b9(StringBuilder("ab"))))
}
