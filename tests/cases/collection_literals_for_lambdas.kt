// CASE: collection literals that a lambda of the same call takes
// OPTIONS: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
fun <T> last(a: T, b: T): T = b
fun <T> same(a: T, f: (T) -> T): T = f(a)
inline fun <T, R> on(a: T, f: (T) -> R): R = f(a)
fun leaves(): Int { println(last(setOf(1), on([1, 1]) { return 3 })); return 4 }
fun branches(c: Boolean) {
    println(if (c) setOf(1) else same([1, 1]) { it })
    println(last(if (c) setOf(1) else setOf(2), same([1, 1]) { it }))
}
fun main() {
    run { val r = last(setOf(1), same([1, 1]) { it }); println(r) }
    run { val r = last(setOf(1), same([1, 1]) { it + 2 }); println(r) }
    run { val r: Set<Int> = last(setOf(1), same([1, 1]) { it }); println(r) }
    run { val r: Set<Int> = same([1, 1]) { it }; println(r) }
    run { val r = last(setOf(1), [1, 1].let { it }); println(r) }
    run { val r = last(setOf(1), with([1, 1]) { this }); println(r) }
    run { val r = last(listOf(1), same([1, 1]) { it.get(0); it }); println(r) }
    run { val s: String? = "a"; if (s != null) { val r = last(setOf(1), same([1, 1]) { println(s.length); it }); println(r) } }
    run { val r = last(setOf(1), same([1, 1]) { same([2, 2]) { same([3, 3]) { it } } }); println(r) }
    run { val r = last(1, on([1, 1]) { it.size }); println(r) }
    run { val r = on([1, 1]) { it.map { x -> x + 1 } }; println(r) }
    run { val r = listOf(on([1, 1]) { it.size }, 2); println(r) }
    run { val s: Set<Int>? = null; println(last(s, same([1, 1]) { it })) }
    println(leaves())
    branches(true)
    branches(false)
}
