// The array of a vararg parameter is one of the erasure of the type argument, also
// where that names a type parameter of the caller: List[] for listOf(s), Number[] for
// an S : Number. A reified one's was left to be copied, which threw.
inline fun <reified T> arr(vararg a: T): String = a.javaClass.simpleName + a.size
fun <T> plain(vararg a: T): String = a.javaClass.simpleName + a.size
fun <T : Any> plainAny(vararg a: T): String = a.javaClass.simpleName + a.size
fun <T : Number> plainNum(vararg a: T): String = a.javaClass.simpleName + a.size
class V<T> { fun f(vararg a: T): String = a.javaClass.simpleName + a.size; fun g(vararg a: List<T>): String = a.javaClass.simpleName + a.size }
class Box<T>(val v: T)
class Held<S>(val s: S) { fun g() = arr(listOf(s)); fun h() = arr(mapOf(s to 1), emptyMap()) }
fun <S> a0(s: S) = arr(listOf(s)) + arr(Box(s), Box(s)) + arr<List<S>>(listOf(s), emptyList())
fun <S> a1(s: S) = plain(s)
fun <S : Number> a2(s: S) = plain(s) + plainNum(s) + plainAny(s)
fun <S : Comparable<S>> a3(s: S) = plain(s) + plain(s, null)
fun <S> a4(s: S) = plain(listOf(s)) + plain(Box(s), null) + plain(arrayListOf(s), listOf(s))
fun <S> a5(s: S) = V<S>().f(s) + V<S>().g(listOf(s)) + V<List<S>>().f(listOf(s))
inline fun <reified S> b1(s: S) = arr(s) + arr(s, null) + plain(s) + arr(listOf(s))
inline fun <reified S : Any> b2(s: S) = arr(arrayOf(s)) + arr(arrayOf(listOf(s))) + arr(s as S?)
fun <S> b3(s: Array<out S>) = plain(*s) + plain(s)
inline fun <reified S> b4(noinline f: () -> S) = { arr(f()) + arr(Box(f())) }
inline fun <S> b5(s: S, f: (S) -> String) = f(s) + plain(s) + plain(Box(s))
class C<S : Number>(val s: S) { fun f() = plain(s) + plain(Box(s)) + arr(Box(s)) + plain(s, 1) ; inline fun <reified R> g(r: R) = arr(r) + arr(s to r) + plain(s) }
fun <S> sam(s: S) = java.util.Arrays.asList(s, s).size.toString() + java.util.Arrays.asList(listOf(s)).toTypedArray<Any?>().javaClass.simpleName
fun <S : Enum<S>> en(s: S) = plain(s) + plainAny(s)
fun <S> two(s: S) where S : Number, S : Comparable<S> = plain(s) + plainNum(s)
fun <S : R, R : Number> chain(s: S, r: R) = plain(s) + plain(r) + plain(s, r)
suspend fun <S : Number> sus(s: S) = plain(s)
enum class E { A }
fun main() {
    println(a0("a")); println(Held(1).g() + Held(1).h())
    println(a1("a")); println(a2(1)); println(a3("a")); println(a4("a")); println(a5(1)); println(b1("a")); println(b1(1)); println(b1(listOf(1))); println(b2("a")); println(b2(1)); println(b3(arrayOf("a"))); println(b3(arrayOf<Any?>(1)))
    println(b4 { "a" }()); println(b4 { 1 }()); println(b5(1) { plain(it) }); println(C(1).f()); println(C(1L).g("a")); println(sam(1)); println(en(E.A)); println(two(1)); println(chain(1, 2)); println(plain(1, 2)); println(plain(1, "a")); println(plain<Any?>(1, null)); println(arr(1.toUByte())); println(plain(Result.success(1)))
}
