// Where a value of the type `T?` is null or an A, it is an `A?`. K2 joins what two conditions say of a value of a type parameter without its own type, for `||` and for a `when` branch alike.
interface S { fun s() = 1 }
class A(val a: Int) : S
class B(val b: Int) : S
fun <T : S> a5(x: T?): Int = when (x) { null, is A -> x?.a ?: 0; else -> 1 }
fun <T : S> a6(x: T?): Int = if (x == null || x is A) x?.a ?: 0 else 1
fun <T : S?> a8(x: T): Int = when (x) { is A? -> x?.a ?: 0; else -> 1 }
fun <T : S?> a9(x: T): Int = if (x is A?) x?.a ?: 0 else 1
fun <T : S?> a10(x: T): Int = when (x) { null, is A -> x?.s() ?: 0; else -> x.s() }
fun <T : Any?> a12(x: T): Int = when (x) { is A, is B -> x.s(); else -> 1 }
fun <T : Any?> a13(x: T): Int = if (x is A || x is B) x.s() else 1
fun <T : Any?> a14(x: T): T = when (x) { is A, is B -> x; else -> x }
fun <T : Any?> a15(x: T): T = when (x) { null, is A -> x; else -> x }
fun <T : S> a18(x: T): Int = when (x) { null, is A -> x.a; else -> 1 }
fun <T : Any?> a22(x: T): Int = when (x) { is String, is Int -> x.hashCode(); else -> 1 }
fun main() {
    println(listOf(a5<S>(null), a5(A(3)), a5(B(3)), a6<S>(null), a6(A(3)), a6(B(3)), a8(null), a8(A(3)), a8(B(3)), a9(null), a9(A(3)), a9(B(3))))
    println(listOf(a10(null), a10(A(3)), a10(B(3)), a12(null), a12(A(3)), a12(B(3)), a12(""), a13(null), a13(A(3)), a13(B(3)), a13("")))
    println(listOf(a14(null), a14("a"), a15(null), a15("a"), a18(A(3)), a18(B(3)), a22("a"), a22(1), a22(null)))
}
