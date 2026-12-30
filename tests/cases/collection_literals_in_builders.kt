// CASE: collection literals in a builder's lambda
// OPTIONS: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
fun <K> sel(vararg k: K): K = k[0]
fun <T> id(t: T): T = t
class Box<T>(var v: T) { fun set(t: T) { v = t }; fun up(f: (T) -> T) { v = f(v) } }
class My<T>(val l: List<T>) { companion object { operator fun <T> of(vararg t: T): My<T> = My(t.toList()) }; override fun toString() = "My$l" }
enum class E { X, Y; fun up() = Y }
fun main() {
    run { val r = buildList { add(setOf(1)); add([2, 2]) }; println(r) }
    run { val r = buildList { add([2, 2]); add(setOf(1)) }; println(r) }
    run { val r = buildList { add([1]); println(first().size) }; println(r) }
    run { val r: List<Set<Int>> = buildList { add([1, 1]) }; println(r) }
    run { val r = buildList { addAll([1, 2]) }; println(r) }
    run { val r = buildList { add(id([1])); add([2]) }; println(r) }
    run { val r = buildList { add(sel([1, 1], setOf(2))) }; println(r) }
    run { val r = buildList { add(1); val s = sel([first()], setOf(3)); println(s) }; println(r) }
    run { val r = buildList { add(1); val s: Set<Int> = [first(), first()]; println(s) }; println(r) }
    run { val r = buildList { add("a"); println(listOf(1).map { [first(), it] }) }; println(r) }
    run { val r = buildMap { put("a", setOf(1)); put("b", [2, 2]) }; println(r) }
    run { val r = buildMap { getOrPut("a") { mutableSetOf<Int>() }.add(1); getOrPut("b") { [] }.add(1) }; println(r) }
    run { val r = buildList { listOf(1, 2).forEach { add([it]) } }; println(r) }
    run { val r = buildList { add(My(listOf(1))); add([2]) }; println(r) }
    run { val r = buildList { val x = buildList { add(setOf(1)); add([1, 1]) }; add(x) }; println(r) }
    run { val r = buildList<Set<Int>> { add([1, 1]) }; println(r) }
    run { val r = buildList { add(E.X); add(id(E.Y)) }; println(r) }
    run { val r = sequence { yield(setOf(1)); yield([2, 2]); yield([3, 3]) }; println(r.toList()) }
    run { val b = Box(setOf(1)); val r = buildList { add(1); b.set([first(), 1]); b.up { [first(), it.size] } }; println(b.v); println(r) }
}
