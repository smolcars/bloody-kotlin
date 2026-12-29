// The lambdas are for functional interfaces or suspend functions, and the call's type parameters are inferred with their bodies.
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Supplier
import java.util.stream.Collectors
import kotlin.coroutines.*

fun interface Make<T> { fun make(): T }
fun interface Change<in A, out B> { fun change(a: A): B }
fun interface On<T, R> { fun T.on(n: Int): R }
fun interface Later<T> { suspend fun later(): T }
inline fun <reified T> log(x: T): T { print("<${T::class.simpleName}>"); return x }
fun <T> id(x: T): T = x
fun <T> make(m: Make<T>): T = m.make()
fun <A, B> change(a: A, c: Change<A, B>): B = c.change(a)
fun <A, B, C> twice(a: A, f: Change<A, B>, g: Change<B, C>): C = g.change(f.change(a))
fun <T> both(a: Make<T>, b: () -> T): List<T> = listOf(a.make(), b())
fun <T, R> on(x: T, o: On<T, R>): R = with(o) { x.on(2) }
fun <T> runs(f: suspend () -> T): T { var r: Result<T>? = null; f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it }); return r!!.getOrThrow() }
fun <T, R> runsWith(x: T, f: suspend T.(Int) -> R): R = runs { x.f(3) }
fun <T> runsLater(l: Later<T>): T = runs { l.later() }
suspend fun <T> wait(x: T): T = x
fun show(x: Any?) = println("${x?.javaClass?.simpleName} $x")

fun main() {
    val c = true
    val long = 5L
    show(make { 1 })
    show(make { if (c) log(1) else long })
    val l: Long = make { if (c) log(1) else long }
    show(l)
    show(change("abc") { it.length })
    show(twice("abc", { it.length }, { it + 1L }))
    show(twice("abc", { s -> listOf(s) }) { it.map { s -> s.length } })
    show(both({ "a" }) { null })
    show(on("ab") { n -> repeat(n) })
    show(runs { wait(id(3)) + 1 })
    show(runs { if (c) wait(listOf()) else listOf("a") })
    show(runsWith("abc") { n -> wait(length) * n })
    show(runsLater { wait("x").length })
    show(id(make { id(make { listOf(1) }) }).map { it + 1 })
    show(listOf("b", "abc").sortedWith(Comparator { a, b -> b.length - a.length }))
    show(listOf("b", "abc").sortedWith { a, b -> b.length - a.length })
    show(mutableMapOf("a" to 1).apply { computeIfAbsent("bc") { it.length }; merge("a", 4) { x, y -> x + y } }.toString())
    show(listOf("a", "bb", "cc").stream().collect(Collectors.groupingBy { it.length }).toString())
    show(listOf("a", "bb").stream().map { it.length }.reduce(0) { x, y -> x + y })
    show(Function<String, Int> { it.length }.andThen { it * 2 }.apply("abc"))
    show(BiFunction<Int, Int, Int> { a, b -> a + b }.andThen { "$it" }.apply(1, 2))
    show(ThreadLocal.withInitial { if (c) listOf(1) else emptyList() }.get())
    show(java.util.Optional.of("ab").map { it.length }.orElseGet { 7 })
    show(java.util.Optional.empty<String>().map { it.length }.orElseGet { 7 })
    show(generateSequence(1) { if (it < 3) it + 1 else null }.toList())
    show(Supplier { "s" }.get())
}
