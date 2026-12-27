// The type arguments that ::Pair infers are fixed before the last lambda is
// checked, though the call taking ::Pair is itself inside a lambda.
class Flow<out T>(val value: T)
class Box<A>(val item: A)

fun <A, R> convert(a: A, f: (A) -> R): Flow<R> = Flow(f(a))
fun <A, B, R> combine(a: Flow<A>, b: Flow<B>, f: (A, B) -> R): Flow<R> = Flow(f(a.value, b.value))
fun <T, R> combineAll(flows: Iterable<Flow<T>>, f: (List<T>) -> R): Flow<R> = Flow(f(flows.map { it.value }))

fun lengths(p: List<Int>) = combineAll(p.map { convert("ab", ::Box) }) { boxes -> boxes.sumOf { it.item.length } }
fun sums(p: List<Int>, x: Flow<String>, y: Flow<Int>) =
    combineAll(p.map { combine(x, y, ::Pair) }) { pairs -> pairs.filter { (a, _) -> a.isNotEmpty() }.sumOf { (_, b) -> b } }
fun nested(p: List<Int>, x: Flow<String>) =
    combineAll(p.map { combine(x, convert(1, ::Box), ::Pair) }) { pairs -> pairs[0].first.length + pairs[0].second.item }
fun branches(p: List<Int>) =
    combineAll(p.map { if (it > 1) convert("a", ::Box) else convert("bcd", ::Box) }) { it[0].item.length }

fun main() {
    val p = listOf(1, 2)
    println(lengths(p).value)
    println(sums(p, Flow("x"), Flow(3)).value)
    println(nested(p, Flow("xy")).value)
    println(branches(p).value)
}
