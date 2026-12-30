// CASE: collection literals beside other calls in a builder's lambda
// OPTIONS: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
fun cond(s: String) = s.length > 1
fun some(s: String): String? = if (s.length > 1) s else null
fun <T> id(t: T): T = t
fun <T> last(a: T, b: T): T = b
fun <T, R> conv(a: T, f: (T) -> R): R = f(a)
fun branches(c: Boolean, l: List<List<Int>>) {
    run { val r = buildList { add([if (c) l else [[1]]]) }; println(r) }
    run { val r = buildList { add([if (c) 1 else listOf([1])]) }; println(r) }
    run { val r = buildList { add([when { c -> 1; else -> listOf([1]) }]); add([try { 1 } catch (e: Exception) { listOf([1]) }]) }; println(r) }
    run { val r = buildList { add(id([if (c) 1 else [[1]]])) }; println(r) }
    run { val r = sequence { yield([if (c) 1 else [[1]]]) }; println(r.toList()) }
}
fun main() {
    run { val r = buildList { add(if (cond("a")) "s" else with([1, 2]) { size }) }; println(r) }
    run { val r = buildList { add(if (cond("a")) null else with([1, 2]) { size }) }; println(r) }
    run { println(buildList { add(if (cond("a")) "s" else with([1, 2]) { size }) }) }
    run { val r = buildMap { put(1, if (cond("a")) listOf(1) else with([1, 2]) { size }) }; println(r) }
    run { val r = buildList { add("a"); add(if (cond("a")) "b" else with([first()]) { size }) }; println(r) }
    run { val r = buildList { add(some("a") ?: with([1, 2]) { size }) }; println(r) }
    run { val r = sequence { yield(when { cond("a") -> "s"; else -> with([1, 2]) { size } }) }; println(r.toList()) }
    run { val r = buildList { add(if (cond("a")) "s" else with([1, 2]) { size }); add(if (cond("a")) [1] else setOf(2)) }; println(r) }
    run { val r = buildList { add(if (cond("a")) [1] else setOf(2)); add(if (cond("a")) "s" else with([1, 2]) { size }) }; println(r) }
    run { val r = buildMap { put(1, if (cond("a")) [1] else setOf(2)); put(2, when { cond("a") -> listOf(1); else -> with([1, 2]) { size } }) }; println(r) }
    run { val r = buildList { add(setOf(1)); val q: Set<Int> = id([3]); add([2, 2]); println(q) }; println(r) }
    run { val r = buildList { add(setOf(1)); add(last([1, 1], conv([1, 1]) { it })) }; println(r) }
    run { val r = buildList { add(setOf(1)); add(last(conv([1, 1]) { it }, [1, 1])) }; println(r) }
    branches(true, listOf())
    branches(false, listOf())
}
