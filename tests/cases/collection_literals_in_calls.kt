// CASE: collection literals and expected names are solved with the call around them
// OPTIONS: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
fun <K> sel(vararg k: K): K = k[0]
fun <T> id(t: T): T = t
fun <T> two(a: T, b: T): T = a
fun <T> with1(a: T, f: (T) -> Unit): T { f(a); return a }
fun <T> gen(f: () -> T): T = f()
fun <T : Set<*>> aset(t: T): T = t
fun <T : MutableList<Int>> mints(t: T): T = t
fun <A, B> pr(a: A, b: B, f: (A, B) -> A): A = f(a, b)
class Box<T>(var v: T) { fun set(t: T) { v = t }; fun up(f: (T) -> T) { v = f(v) } }
class My<T>(val l: List<T>) { companion object { operator fun <T> of(vararg t: T): My<T> = My(t.toList()) }; override fun toString() = "My$l" }
class Ints(val n: Int) { companion object { operator fun of(vararg t: Int): Ints = Ints(t.size) }; override fun toString() = "Ints$n" }
enum class E { X, Y; fun up() = Y }
sealed class S { object L : S() { override fun toString() = "L" }; class R(val s: String) : S(); companion object { val D: S = L } }
fun <T : S> ses(a: T, b: T): T = a
fun cond(s: String) = s.length > 1
fun main() {
    run { val r = sel(setOf(1), [2]); println(r) }
    run { val r = sel([1], listOf("a")); println(r) }
    run { val r = sel([1], setOf("a"), 3); println(r) }
    run { val r = two(My(listOf(1)), ["a"]); println(r) }
    run { val r = two(id([1]), mutableSetOf(2)); println(r) }
    run { val r = id([1, 2]); println(r) }
    run { val r = id([id([1])]); println(r) }
    run { val r = two([[1]], listOf(setOf(2))); println(r) }
    run { val r = with1([1]) { it.size }; println(r) }
    run { val r = with1([1, "a"]) { x -> println(x.first()) }; println(r) }
    run { val r = gen { [1, 2] }; println(r) }
    run { val r = gen<Set<Int>> { [1, 1] }; println(r) }
    run { val a: Set<Long> = gen { [1, 1] }; println(a) }
    run { val a: Set<Long> = id([1, 1]); println(a) }
    run { val a: My<Any> = id([1, "b"]); println(a) }
    run { val a: Ints = sel([1, 2], [3]); println(a) }
    run { val r = aset([1, 1]); println(r) }
    run { val r = mints([1, 1]); println(r) }
    run { val b = Box(setOf(1)); b.set([2, 2]); b.up { [3, 3] }; println(b.v) }
    run { val r = buildList { add([1]); add(listOf(2)) }; println(r) }
    run { val r = buildList { add(setOf(1)); add([2, 2]) }; println(r) }
    run { val r = buildMap { getOrPut("a") { [] }.size; put("b", mutableListOf(2)) }; println(r) }
    run { val r = mutableMapOf("a" to mutableListOf(1)).getOrPut("b") { [2] }; println(r) }
    run { val r = listOf(1, 2).fold([]) { a: List<Int>, x -> a + x }; println(r) }
    run { val r = listOf(1, 2).fold(setOf<Int>()) { a, x -> [x] }; println(r) }
    run { val r = pr([1], setOf(2)) { a, b -> a + b.first() }; println(r) }
    run { val r = pr(setOf(1), "s") { a, b -> [b.length] }; println(r) }
    run { val r = listOf(1, 2).map { [it] }.flatten(); println(r) }
    run { val r = listOf(1, 2).flatMap { [it, it] }; println(r) }
    run { val r = listOf([1], setOf(2)).size; println(r) }
    run { val r = mapOf("a" to [1]); println(r) }
    run { val m: Map<String, Set<Int>> = mapOf(Pair("a", [1, 1])); println(m) }
    run { val r = if (cond("ab")) id([1]) else setOf(2); println(r) }
    run { val r = sel(if (cond("ab")) [1] else setOf(2), setOf(3)); println(r) }
    run { val r = gen { if (cond("ab")) [1] else setOf(2) }; println(r) }
    run { val r = gen { if (cond("ab")) return@gen setOf(1); [2] }; println(r) }
    run { val r = sel(E.X, Y); println(r) }
    run { val r = id<E>(Y); println(r) }
    run { val e: E = id(X); println(e) }
    run { val e: S = sel(L, D); println(e) }
    run { val r = ses(S.L, L); println(r) }
    run { val r = two(E.X, Y).up(); println(r) }
    run { val e: E = gen { Y }; println(e) }
    run { val r = with1(E.X) { println(it == Y) }; println(r) }
    run { val r = sel([1, 2].toList(), [3]); println(r) }
    run { val r = sel(null, setOf(1), [2]); println(r) }
    run { val a: Set<Int>? = sel(null, [2, 2]); println(a) }
    run { val r = sel([{ 1 }], setOf({ 2 })).size; println(r) }
    run { val a: Set<(Int) -> Int> = id([{ it + 1 }]); println(a.first()(1)) }
    run { val r = two([], setOf<Int>()); println(r) }
    run { val r = sel(intArrayOf(1), [2]).size; println(r) }
    run { val a: LongArray = id([1, 2]); println(a[0]) }
    run { val a: Array<Any> = id([1, "a"]); println(a.size) }
    run { val r = ["a"].let { [it, setOf("b")] }; println(r) }
}
