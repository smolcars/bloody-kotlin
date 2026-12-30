// CASE: literals beside other calls
// NAMES: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
// ONLY JETBRAINS: Main.kt:21:32: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: Main.kt:24:86: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:24:45: CANNOT_INFER_PARAMETER_TYPE
fun cond(s: String) = s.length > 1
fun <T> id(t: T): T = t
fun <T> last(a: T, b: T): T = b
fun <T> same(a: T, f: (T) -> T): T = f(a)
class Box<T>(var v: T)
class Bld<T> { val l = mutableListOf<T>(); fun yield(x: T) { l.add(x) }; fun mat(): T = l.first() }
fun <T> mk(f: Bld<T>.() -> Unit): T = Bld<T>().apply(f).l.first()
fun <T> give(b: Box<T>, f: () -> T) { b.v = f() }
fun b0() { val r = buildList { add(if (cond("a")) "s" else with([1, 2]) { size }) }; println(r.first().length) }
fun b1() { val r = buildList { add(if (cond("a")) [1] else setOf(2)); add(if (cond("a")) "s" else with([1, 2]) { size }) }; println(r[1].length) }
fun b2() { val r = buildList { add(setOf(1)); add(listOf(1)); add([2, 2]) }; println(r) }
fun b3() { val r = buildList { add(setOf(1)); add(listOf(1)); add(id([2, 2])) }; println(r) }
fun b4() { val r = buildList { add(last(setOf(1), last(listOf(1), [2, 2]))) }; println(r) }
fun b5() { val r = last(setOf(1), same([1, 1]) { it.foo() }); println(r) }
fun b6() { val r = last(setOf(1), same([1, 1]) { it.get(0); it }); println(r) }
fun b7() { val r = last(setOf(1), last(listOf(1), same([1, 1]) { it })); println(r) }
fun b8(b: Box<out Number>) { val r = mk { yield(1); give(b) { mat() } }; println(r) }
fun b9() { val r: List<Set<Int>> = buildList { add(if (cond("a")) [1] else with([1, 2]) { size }) }; println(r) }
fun two(x: Int) {}
fun two(x: String) {}
fun b10() { two(with([1, 2]) { nope(); 1.5 }) }
fun b11() { two(last(setOf(1), last(listOf(1), same([1, 1]) { it })).let { 1.5 }) }
fun <A, B> chain(a: A, f: (A) -> B, g: (B) -> A): B = f(g(f(a)))
fun b12(c: Boolean) { val r: List<String> = listOf(id(if (c) "s" else with([1, 2]) { size })); println(r) }
fun b13() { println(last("a", chain([1, 1], { it.toString() }) { 3 })) }
