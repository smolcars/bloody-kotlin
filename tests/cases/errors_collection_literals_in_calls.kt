// CASE: literals in a call
// NAMES: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
// ONLY JETBRAINS: Main.kt:10:37: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:28:31: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:31:39: EXPECTED_PARAMETER_TYPE_MISMATCH
// ONLY OURS: Main.kt:10:33: INITIALIZER_TYPE_MISMATCH
// ONLY OURS: Main.kt:11:39: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:17:32: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:31:37: RETURN_TYPE_MISMATCH
fun <K> sel(vararg k: K): K = k[0]
fun <T> id(t: T): T = t
fun <T> two(a: T, b: T): T = a
fun <T> with1(a: T, f: (T) -> Unit): T { f(a); return a }
fun <T> gen(f: () -> T): T = f()
fun <T : Set<*>> aset(t: T): T = t
fun <T : MutableList<Int>> mints(t: T): T = t
class My<T>(val l: List<T>) { companion object { operator fun <T> of(vararg t: T): My<T> = My(t.toList()) }; override fun toString() = "My$l" }
class Ints(val n: Int) { companion object { operator fun of(vararg t: Int): Ints = Ints(t.size) }; override fun toString() = "Ints$n" }
fun b0() { val a: Set<String> = id([1]) }
fun b1() { val a: Set<Int> = sel([1], ["a"]) }
fun b2() { val a: Set<Int> = gen { ["a"] } }
fun b3() { val a: Map<Int, Int> = id([1]) }
fun b4() { val a: String = id([1]) }
fun b5() { val a: Ints = id(["a"]) }
fun b6() { val a: Ints = id([1, null]) }
fun b7() { val a: My<Int> = id(["a"]) }
fun b8() { val a: MutableList<Int> = sel(listOf(1), [2]) }
fun b9() { val a: MutableList<Int> = two([1], listOf(2)) }
fun b10() { val r = aset(["a"]).add("b"); println(r) }
fun b11() { val r = mints(["a"]); println(r) }
fun b12() { val r = mints([null]); println(r) }
fun b13() { val r = sel(setOf(1), mutableListOf(2), [3]); println(r) }
fun b14() { val r = sel(mutableSetOf(1), setOf("a"), [3]); println(r) }
fun b15() { val r = id([]); println(r) }
fun b16() { val r = sel([], []); println(r) }
fun b17() { val r = gen { [] }; println(r) }
fun b18() { val r = with1([]) { println(it) }; println(r) }
fun b19() { val r = with1([1]) { it.foo() }; println(r) }
fun b20() { val r = with1([1]) { x -> x.add(2) }; println(r) }
fun b21() { val r = with1(setOf(1)) { x: List<Int> -> }; println(r) }
fun b22() { val r = id([1]).first().length; println(r) }
fun b23() { val r = id(["a"]).first() + 1 - 2; println(r) }
fun b24() { val r = gen { ["a"] }.first() * 2; println(r) }
fun b25() { val r = id([missing]); println(r) }
fun b26() { val r = id([1, missing(2)]); println(r) }
fun b27() { val r = id([1].foo); println(r) }
// CASE: literals and lambdas in a call
// NAMES: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
// ONLY JETBRAINS: Main.kt:12:62: UNRESOLVED_COLLECTION_LITERAL
// ONLY JETBRAINS: Main.kt:23:38: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:31:40: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:37:21: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:37:25: UNRESOLVED_COLLECTION_LITERAL
// ONLY JETBRAINS: Main.kt:37:30: UNRESOLVED_COLLECTION_LITERAL
// ONLY OURS: Main.kt:12:62: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:25:60: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:31:36: INITIALIZER_TYPE_MISMATCH
// ONLY OURS: Main.kt:31:39: TYPE_INTERSECTION_AS_REIFIED_ERROR
// ONLY OURS: Main.kt:32:63: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:37:21: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:40:37: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:41:40: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:42:46: ARGUMENT_TYPE_MISMATCH
fun <K> sel(vararg k: K): K = k[0]
fun <T> id(t: T): T = t
fun <T> gen(f: () -> T): T = f()
fun <T : Comparable<T>> cmp(a: T, b: T): T = a
fun <A, B> pr(a: A, b: B, f: (A, B) -> A): A = f(a, b)
class Box<T>(var v: T) { fun set(t: T) { v = t }; fun up(f: (T) -> T) { v = f(v) } }
fun cond(s: String) = s.length > 1
fun b28() { val b = Box(setOf(1)); b.set(["a"]) }
fun b29() { val b = Box(setOf(1)); b.up { ["a"] } }
fun b30() { val b = Box(setOf(1)); b.up { [it] } }
fun b31() { val b: Box<out Set<Int>> = Box(setOf(1)); b.set([1]) }
fun b32() { val b: Box<out Set<Int>> = Box(setOf(1)); b.up { [1] } }
fun b33() { val b: Box<*> = Box(setOf(1)); b.up { [1] } }
fun b34() { val b: Box<in Set<Int>> = Box(setOf(1)); b.up { ["a"] } }
fun b35() { val r = buildList<Set<Int>> { add(["a"]) }; println(r) }
fun b36() { val r = buildList { add(setOf(1)); add(["a"]); val x: Set<Int> = first() }; println(r) }
fun b37() { val r = mutableMapOf("a" to mutableListOf(1)).getOrPut("b") { ["c"] }; println(r) }
fun b38() { val r = mutableMapOf("a" to mutableListOf(1)).getOrPut("b") { [null] }; println(r) }
fun b39() { val r = listOf(1, 2).fold(setOf<Int>()) { a, x -> ["$x"] }; println(r) }
fun b40() { val r = listOf(1, 2).fold(setOf<Int>()) { a, x -> [a] }; println(r) }
fun b41() { val r = pr([1], 2) { a, b -> [b, "x"] }; println(r) }
fun b42() { val r = pr(setOf(1), "s") { a, b -> [b] }; println(r) }
fun b43() { val r = listOf(1, 2).map { [it.length] }; println(r) }
fun b44() { val r = listOf("a", null).map { [it.length] }; println(r) }
fun b45() { val m: Map<String, Set<Int>> = mapOf(Pair("a", ["b"])) }
fun b57() { val a: Set<(Int) -> Int> = id([{ it.length }]) }
fun b58() { val a: Set<(Int) -> Int> = id([{ "a" }]) }
fun b59() { val a: Set<(Int) -> Int> = id([{ a, b -> 1 }]) }
fun b60() { val a: LongArray = id([1, "a"]) }
fun b61() { val a: IntArray = id([1L]) }
fun b62() { val a: Array<String> = id([1]) }
fun b63() { val a: Set<Int> = if (cond("ab")) id([1]) else id(["a"]) }
fun b64() { val s: String? = "a"; val a: Set<Int> = id([s.length]) }
fun b65() { val s: String? = "a"; val r = sel(setOf(1), [s.length]); println(r) }
fun b66() { val a: Set<Int> = gen { if (cond("a")) return@gen ["a"]; [1] } }
fun b67() { val a: Set<Int> = gen { if (cond("a")) ["a"] else [1] } }
fun b68() { val r = cmp([1], [2]); println(r) }
fun b69() { val r = id<Set<Int>>(["a"]); println(r) }
fun b70() { val r = id<Int>([1]); println(r) }
fun b71() { val a: Set<Int> = id(id(["a"])) }
fun b72() { val a: Set<Set<Int>> = id([["a"]]) }
fun b73() { val a: List<Set<Int>> = id([[1], ["a"]]) }
// CASE: expected names in a call
// NAMES: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
fun <K> sel(vararg k: K): K = k[0]
fun <T> id(t: T): T = t
fun <T> two(a: T, b: T): T = a
fun <T> gen(f: () -> T): T = f()
enum class E { X, Y; fun up() = Y }
sealed class S { object L : S() { override fun toString() = "L" }; class R(val s: String) : S(); companion object { val D: S = L } }
fun <T : S> ses(a: T, b: T): T = a
fun b46() { val e: E = id(Z) }
fun b47() { val e: E = sel(X, "a") }
fun b48() { val r = sel(X, Y); println(r) }
fun b49() { val r = id(X); println(r) }
fun b50() { val r = sel(E.X, Q); println(r) }
fun b51() { val r = two(E.X, L); println(r) }
fun b52() { val e: E = gen { L } }
fun b53() { val e: S = sel(X, D) }
fun b54() { val r = ses(L, S.L); println(r) }
fun b55() { val e: E = two(X, S.L) }
fun b56() { val r = two(E.X, Y).foo(); println(r) }
// CASE: literals in a builder
// NAMES: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
// ONLY JETBRAINS: Main.kt:10:61: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:14:75: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:14:84: MEMBER_PROJECTED_OUT
// ONLY JETBRAINS: Main.kt:19:90: UNRESOLVED_COLLECTION_LITERAL
// ONLY JETBRAINS: Main.kt:23:66: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:10:60: UNSAFE_CALL
// ONLY OURS: Main.kt:14:84: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:19:90: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:23:65: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:23:65: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:23:66: NO_THIS
fun <T> id(t: T): T = t
fun <T> gen(f: () -> T): T = f()
class Box<T>(var v: T) { fun set(t: T) { v = t }; fun up(f: (T) -> T) { v = f(v) } }
enum class E { X, Y; fun up() = Y }
fun g0() { val r: List<Set<String>> = buildList { add([1]) }; println(r) }
fun g1() { val r = buildList { add(setOf(1)); add(["a"]); first().first() + 1 }; println(r) }
fun g2() { val r = buildList<Set<Int>> { add(["a"]) }; println(r) }
fun g3() { val r = buildList { add(mutableListOf(1)); add(["a"]); val x: MutableList<Int> = first() }; println(r) }
fun g4() { val r = buildList { add([]) }; println(r) }
fun g5() { val r = buildList { add([null]); first().first().length }; println(r) }
fun g6() { val r = buildList { add([missing]) }; println(r) }
fun g7() { val r = buildList { add([1].foo()) }; println(r) }
fun g8() { val r = buildList { add(["a"]); val x: Int = first().first() }; println(r) }
fun g9() { val r = buildMap { put("a", mutableListOf(1)); getOrPut("b") { [] }.add("a") }; println(r) }
fun g10() { val r = buildMap { put("a", setOf(1)); val x: Set<Int> = getOrPut("b") { ["a"] } }; println(r) }
fun g11() { val b = Box(setOf(1)); val r = buildList { add("a"); b.set([first()]) }; println(r) }
fun g12() { val b = Box(setOf(1)); val r = buildList { add("a"); b.up { [first()] } }; println(r) }
fun g13() { val b: Box<out Set<Int>> = Box(setOf(1)); val r = buildList { add(1); b.set([first()]) }; println(r) }
fun g14() { val b: Box<out Set<Int>> = Box(setOf(1)); val r = buildList { add(1); b.up { [first()] } }; println(r) }
fun g15() { val b: Box<*> = Box(setOf(1)); val r = buildList { add(1); b.up { [first()] } }; println(r) }
fun g16() { val b: Box<in Set<Int>> = Box(setOf(1)); val r = buildList { add("a"); b.set([first()]) }; println(r) }
fun g17() { val r = buildList { add(1); val s: Set<String> = [first()] }; println(r) }
fun g18() { val r = buildList { add(1); val s: Set<String> = id([first()]) }; println(r) }
fun g19() { val r = buildList { add(1); val s: Set<String> = gen { [first()] } }; println(r) }
fun g20() { val r = buildList { add(E.X); add(Q) }; println(r) }
fun g21() { val r: List<E> = buildList { add("a"); add(id(X)) }; println(r) }
fun g22() { val s: String? = "a"; val r = buildList { add([s.length]) }; println(r) }
fun g23() { val r = buildList { add(setOf(1)); add(mutableListOf(1)); add([2]) }; println(r) }
fun g24() { val r = buildList { this += [1, 2]; add(3) }; println(r) }
fun g25() { val r = sequence { yield(setOf(1)); yield([2, 2]); yieldAll([[3, 3]]) }; println(r.toList()) }
