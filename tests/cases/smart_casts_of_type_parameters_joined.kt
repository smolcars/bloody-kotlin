// Where a value of a type parameter is null or an A, it is a `T & A?`. K2 joins what two conditions say of it without its own type, for `||` and for a `when` branch alike.
interface S { fun s() = 1 }
class A(val a: Int) : S
class B(val b: Int) : S
open class O(val o: Int)
class O1(val o1: Int) : O(1)
fun <T : S?> a1(x: T): Int = when (x) { null, is A -> x?.a ?: 0; else -> 1 }
fun <T : S?> a2(x: T): Int = if (x == null || x is A) x?.a ?: 0 else 1
fun <T> a3(x: T): Int = when (x) { null, is A -> x?.a ?: 0; else -> 1 }
fun <T> a4(x: T): Int = if (x == null || x is A) x?.a ?: 0 else 1
fun <T : S> a5(x: T?): Int = when (x) { null, is A -> x?.a ?: 0; else -> 1 }
fun <T : S> a6(x: T?): Int = if (x == null || x is A) x?.a ?: 0 else 1
fun <T : S?> a7(x: T): Int = when (x) { is A, null -> x?.a ?: 0; else -> 1 }
fun <T : S?> a8(x: T): Int = when (x) { is A? -> x?.a ?: 0; else -> 1 }
fun <T : S?> a9(x: T): Int = if (x is A?) x?.a ?: 0 else 1
fun <T : S?> a10(x: T): Int = when (x) { null, is A -> x?.s() ?: 0; else -> x.s() }
fun <T : Any?> a11(x: T): Int = when (x) { null, is A, is B -> x?.s() ?: 0; else -> 1 }
fun <T : Any?> a12(x: T): Int = when (x) { is A, is B -> x.s(); else -> 1 }
fun <T : Any?> a13(x: T): Int = if (x is A || x is B) x.s() else 1
fun <T : Any?> a14(x: T): T = when (x) { is A, is B -> x; else -> x }
fun <T : Any?> a15(x: T): T = when (x) { null, is A -> x; else -> x }
fun <T : Any?> a16(x: T): A? = when (x) { null, is A -> x; else -> null }
fun <T : Any?> a17(x: T): A? = if (x == null || x is A) x else null
fun <T : S> a18(x: T): Int = when (x) { null, is A -> x.a; else -> 1 }
fun <T : Any?> a21(x: T): Int = when (x) { null, is String -> x?.length ?: 0; else -> 1 }
fun <T : Any?> a22(x: T): Int = when (x) { is String, is Int -> x.hashCode(); else -> 1 }
fun <T : Any?> a23(x: T): Int = when (x) { null, is Int -> (x ?: 0) + 1; else -> 1 }
fun <T : O?> a24(x: T): Int = when (x) { null, is O1 -> x?.o1 ?: 0; else -> x.o }
class Q<T : S?>(val v: T) { fun f(): Int = when (v) { null, is A -> v?.a ?: 0; else -> 1 }; fun g(): Int = if (v == null || v is A) v?.a ?: 0 else 1 }
fun <T : S?> a26(q: Q<T>): Int = when (q.v) { null, is A -> q.v?.a ?: 0; else -> 1 }
fun <T : S?> a27(x: T): Int { when (x) { null, is A -> {}; else -> return 1 }; return x?.a ?: 0 }
fun <T : S?> a28(x: T): Int { if (x != null && x !is A) return 1; return x?.a ?: 0 }
fun <T : S, U : T?> a29(x: U): Int = when (x) { null, is A -> x?.a ?: 0; else -> 1 }
fun main() {
    println(listOf(a1(null), a1(A(3)), a1(B(4)), a2(null), a2(A(3)), a2(B(4)), a3(null), a3(A(5)), a3("x"), a4(null), a4(A(5)), a4("x")))
    println(listOf(a5<S>(null), a5(A(3)), a5(B(3)), a6<S>(null), a6(A(3)), a6(B(3)), a7(null), a7(A(3)), a7(B(3)), a8(null), a8(A(3)), a8(B(3)), a9(null), a9(A(3)), a9(B(3))))
    println(listOf(a10(null), a10(A(3)), a10(B(3)), a11(null), a11(A(3)), a11(B(3)), a11(""), a12(null), a12(A(3)), a12(B(3)), a12(""), a13(null), a13(A(3)), a13(B(3)), a13("")))
    println(listOf(a14(null), a14("a"), a15(null), a15("a"), a16(null), a16(A(3))?.a, a16(""), a17(null), a17(A(3))?.a, a17(""), a18(A(3)), a18(B(3))))
    println(listOf(a21(null), a21("abc"), a21(1), a22("a"), a22(1), a22(null), a23(null), a23(5), a23("a"), a24(null), a24(O1(4)), a24(O(4))))
    println(listOf(Q(A(7)).f(), Q(null).f(), Q(B(7)).f(), Q(A(7)).g(), Q(null).g(), Q(B(7)).g(), a26(Q(A(8))), a26(Q(null)), a26(Q(B(8)))))
    println(listOf(a27(A(9)), a27(null), a27(B(9)), a28(A(9)), a28(null), a28(B(9)), a29<S, S?>(A(2)), a29<S, S?>(null), a29<S, S?>(B(2))))
}
