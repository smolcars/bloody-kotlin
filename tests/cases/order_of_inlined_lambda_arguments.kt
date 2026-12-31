// An inlined lambda gets all of its arguments before the last one is cast and unboxed, then the one before it, and so on. So of two that an unchecked cast made
// something else, the last one fails, and what all of them do has happened by then.
// FILE: lib/Lib.kt
package lib
fun <T> T.say(s: String): T { println(s); return this }
@JvmInline value class V(val n: Int)
inline fun <A, B> lists(a: List<A>, b: List<B>, f: (A, B) -> Unit) = f(a[0].say("first"), b[0].say("second"))
inline fun <A, B> plain(a: List<A>, b: List<B>, f: (A, B) -> Unit) = f(a[0], b[0])
inline fun <A, B> received(a: List<A>, b: List<B>, f: A.(B) -> Unit) = a[0].say("first").f(b[0].say("second"))
inline fun <A, B> later(a: List<A>, b: List<B>, crossinline f: (A, B) -> Unit): () -> Unit = { f(a[0].say("first"), b[0].say("second")) }
inline fun <A, B> inObject(a: List<A>, b: List<B>, crossinline f: (A, B) -> Unit) = object : Runnable { override fun run() = f(a[0].say("first"), b[0].say("second")) }
inline fun <A, B> forwarded(a: List<A>, b: List<B>, f: (A, B) -> Unit) = lists(a, b) { x, y -> f(x, y) }
inline fun <A, B, C> three(a: List<A>, b: List<B>, c: List<C>, f: (A, B, C) -> Unit) = f(a[0].say("first"), b[0].say("second"), c[0].say("third"))
inline fun <B> ints(a: List<Int>, b: List<B>, f: (Int, B) -> Unit) = f(a[0], b[0].say("second"))
inline fun <B> values(a: List<V>, b: List<B>, f: (V, B) -> Unit) = f(a[0], b[0].say("second"))
inline fun <A : Number, B> numbers(a: List<A>, b: List<B>, f: (A, B) -> Unit) = f(a[0], b[0].say("second"))
class Lists<A, B>(val a: List<A>, val b: List<B>) {
    inline var watch: (A, B) -> Unit
        get() = { _, _ -> }
        set(f) { f(a[0].say("first"), b[0].say("second")) }
    inline var kept: (A, B) -> Unit
        get() = { _, _ -> }
        set(noinline f) { f(a[0].say("first"), b[0].say("second")) }
}
inline var <A, B> Pair<List<A>, List<B>>.kept: (A, B) -> Unit
    get() = { _, _ -> }
    set(noinline f) { f(first[0].say("first"), second[0].say("second")) }
var log = listOf<Any?>()
inline var kept: (Int, String) -> Unit
    get() = { _, _ -> }
    set(noinline f) { f((log as List<Int>)[0], (log as List<String>)[1]) }
// CASE: inline functions of a library
// FILE: Main.kt
import lib.*
fun <T> l(x: Any?) = listOf(x) as List<T>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    for (x in listOf(null, "s", 1)) for (y in listOf(null, "t", 3, Unit)) {
        println("-- $x $y")
        ran("Int and Unit") { lists(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("Int and Int") { lists(l<Int>(x), l<Int>(y)) { p, q -> println("body $p $q") } }
        ran("unread") { lists(l<Int>(x), l<String>(y)) { _, _ -> println("body") } }
        ran("Unit and Int") { lists(l<Unit>(x), l<Int>(y)) { p, q -> println("body $q") } }
        ran("Nothing? and Int") { lists(l<Nothing?>(x), l<Int>(y)) { p, q -> println("body $p $q") } }
        ran("Int and Nothing?") { lists(l<Int>(x), l<Nothing?>(y)) { p, q -> println("body $p $q") } }
        ran("V and Long") { lists(l<V>(x), l<Long>(y)) { p, q -> println("body $p $q") } }
        ran("plain") { plain(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("received") { received(l<Int>(x), l<Unit>(y)) { println("body $this") } }
        ran("later") { later(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") }() }
        ran("in an object") { inObject(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") }.run() }
        ran("forwarded") { forwarded(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("three") { three(l<Int>(x), l<Unit>(y), l<Int>(x)) { p, q, r -> println("body $p $r") } }
        ran("ints") { ints(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("values") { values(l<V>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("numbers") { numbers(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("setter") { Lists(l<Int>(x), l<Unit>(y)).watch = { p, q -> println("body $p") } }
        ran("noinline setter") { Lists(l<Int>(x), l<String>(y)).kept = { p, q -> println("body $p $q") } }
        ran("noinline setter of an extension") { Pair(l<Int>(x), l<String>(y)).kept = { p, q -> println("body $p $q") } }
        ran("noinline setter of a package") { log = listOf(x, y); kept = { p, q -> println("body $p $q") } }
        ran("zip") { l<Int>(x).zip(l<Unit>(y)) { p, q -> println("body $p") } }
        ran("fold") { l<Unit>(y).fold(l<String>(x)) { a, b -> println("body $a"); a } }
        ran("reduce") { (listOf(x, y) as List<Int>).reduce { a, b -> println("body $a $b"); a } }
    }
}
// CASE: inline functions of the program
// FILE: Main.kt
fun <T> T.say(s: String): T { println(s); return this }
@JvmInline value class V(val n: Int)
inline fun <A, B> lists(a: List<A>, b: List<B>, f: (A, B) -> Unit) = f(a[0].say("first"), b[0].say("second"))
inline fun <A, B> plain(a: List<A>, b: List<B>, f: (A, B) -> Unit) = f(a[0], b[0])
inline fun <A, B> received(a: List<A>, b: List<B>, f: A.(B) -> Unit) = a[0].say("first").f(b[0].say("second"))
inline fun <A, B> later(a: List<A>, b: List<B>, crossinline f: (A, B) -> Unit): () -> Unit = { f(a[0].say("first"), b[0].say("second")) }
inline fun <A, B> inObject(a: List<A>, b: List<B>, crossinline f: (A, B) -> Unit) = object : Runnable { override fun run() = f(a[0].say("first"), b[0].say("second")) }
inline fun <A, B> forwarded(a: List<A>, b: List<B>, f: (A, B) -> Unit) = lists(a, b) { x, y -> f(x, y) }
inline fun <A, B, C> three(a: List<A>, b: List<B>, c: List<C>, f: (A, B, C) -> Unit) = f(a[0].say("first"), b[0].say("second"), c[0].say("third"))
inline fun <B> ints(a: List<Int>, b: List<B>, f: (Int, B) -> Unit) = f(a[0], b[0].say("second"))
inline fun <B> values(a: List<V>, b: List<B>, f: (V, B) -> Unit) = f(a[0], b[0].say("second"))
inline fun <A : Number, B> numbers(a: List<A>, b: List<B>, f: (A, B) -> Unit) = f(a[0], b[0].say("second"))
inline fun <B> nothings(a: List<Nothing?>, b: List<B>, f: (String?, B) -> Unit) = f(a[0], b[0].say("second"))
inline fun <B> signed(a: List<Int>, b: List<B>, f: (Int, B) -> Unit) = f(+a[0], b[0].say("second"))
inline fun <B> signedByName(a: List<Int>, b: List<B>, f: (Any, B) -> Unit) = f(a[0].unaryPlus(), b[0].say("second"))
inline fun <A, B> local(a: List<A>, b: List<B>, f: (A, B) -> Unit) { val x = a[0]; f(x, b[0].say("second")) }
// The lambda of a default value converts them from the first one on.
inline fun omitted(a: List<Int>, b: List<Int>, f: (Int, Int) -> Unit = { p, q -> println("default $p $q") }) = f(a[0].say("first"), b[0].say("second"))
inline var <A, B> Pair<List<A>, List<B>>.watch: (A, B) -> Unit
    get() = { _, _ -> }
    set(f) { f(first[0].say("first"), second[0].say("second")) }
fun <T> l(x: Any?) = listOf(x) as List<T>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun reference(a: Int, b: String) = println("reference $a $b")
fun ofNothing(a: String, b: Nothing) { println("reference") }
fun main() {
    for (x in listOf(null, "s", 1)) for (y in listOf(null, "t", 3, Unit)) {
        println("-- $x $y")
        ran("Int and Unit") { lists(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("Int and Int") { lists(l<Int>(x), l<Int>(y)) { p, q -> println("body $p $q") } }
        ran("unread") { lists(l<Int>(x), l<String>(y)) { _, _ -> println("body") } }
        ran("Unit and Int") { lists(l<Unit>(x), l<Int>(y)) { p, q -> println("body $q") } }
        ran("Nothing? and Int") { lists(l<Nothing?>(x), l<Int>(y)) { p, q -> println("body $p $q") } }
        ran("Int and Nothing?") { lists(l<Int>(x), l<Nothing?>(y)) { p, q -> println("body $p $q") } }
        ran("V and Long") { lists(l<V>(x), l<Long>(y)) { p, q -> println("body $p $q") } }
        ran("plain") { plain(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("received") { received(l<Int>(x), l<Unit>(y)) { println("body $this") } }
        ran("later") { later(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") }() }
        ran("in an object") { inObject(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") }.run() }
        ran("forwarded") { forwarded(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("three") { three(l<Int>(x), l<Unit>(y), l<Int>(x)) { p, q, r -> println("body $p $r") } }
        ran("ints") { ints(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("values") { values(l<V>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("numbers") { numbers(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("nothings") { nothings(l<Nothing?>(x), l<Int>(y)) { p, q -> println("body $p $q") } }
        ran("signed") { signed(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("signed by name") { signedByName(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("local") { local(l<Int>(x), l<Unit>(y)) { p, q -> println("body $p") } }
        ran("omitted") { omitted(l<Int>(x), l<Int>(y)) }
        ran("reference") { lists(l<Int>(x), l<String>(y), ::reference) }
        ran("setter") { Pair(l<Int>(x), l<Unit>(y)).watch = { p, q -> println("body $p") } }
        ran("setter with a reference") { Pair(l<String>(x), l<Nothing>(y)).watch = ::ofNothing }
        ran("setter, other way") { Pair(l<Unit>(x), l<Int>(y)).watch = { p, q -> println("body $q") } }
    }
}
// CASE: jumps, blocks and calls in the arguments
// FILE: Main.kt
fun <T> T.say(s: String): T { println(s); return this }
fun <T> l(vararg x: Any?) = listOf(*x) as List<T>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
inline fun <A, B> tried(a: List<A>, b: List<B>, f: (A, B) -> Unit) = f(a[0], try { b[5] } catch (e: IndexOutOfBoundsException) { b[0].say("caught") } finally { println("finally") })
inline fun <A, B> continued(a: List<A>, b: List<B?>, f: (A, B) -> Unit) { for (i in a.indices) f(a[i], b[i] ?: continue) }
inline fun <A, B> returned(a: List<A>, b: List<B?>, f: (A, B) -> Unit): Int { for (i in a.indices) f(a[i], b[i] ?: return i); return -1 }
inline fun <A, B> thrown(a: List<A>, f: (A, B) -> Unit) = f(a[0], throw IllegalStateException())
inline fun <A, B> looped(a: List<A>, b: List<B>, f: (A, B) -> Unit) = f(a[0], b.first { println("in a loop"); true })
inline fun <A> nested(a: List<A>, f: (A, A) -> A): A = f(f(a[0], a[1]), f(a[2], f(a[3], a[4])))
inline fun <A> summed(a: List<A>, s: Int, f: (A, A) -> Int): Int { var t = s; t += f(a[0], a[1]) + f(a[1], a[0]); return t }
fun early(): String { tried(l<Int>(1), l<String>("q")) { p, q -> if (p == 1) return "early $q" }; return "late" }
fun main() {
    for (x in listOf(null, "s", 1)) for (y in listOf(null, "t", 3)) {
        println("-- $x $y")
        ran("tried") { tried(l<Int>(x), l<Int>(y)) { p, q -> println("body $p $q") } }
        ran("continued") { continued(l<Int>(x, x), l<Int?>(null, y)) { p, q -> println("body $p $q") } }
        ran("returned") { println(returned(l<Int>(x, x), l<Int?>(y, null)) { p, q -> println("body $p $q") }) }
        ran("thrown") { thrown<Int, Int>(l<Int>(x)) { p, q -> println("body $p $q") } }
        ran("looped") { looped(l<Int>(x), l<Int>(y)) { p, q -> println("body $p $q") } }
        ran("nested") { println(nested(l<Int>(1, 2, x, 4, y)) { p, q -> println("body $p $q"); p * 10 + q }) }
        ran("summed") { println(summed(l<Int>(x, y), 3) { p, q -> println("body $p $q"); p - q * 2 }) }
    }
    println(early())
}
// CASE: arguments that suspend
// FILE: Main.kt
import kotlin.coroutines.*
fun <T> l(x: Any?) = listOf(x) as List<T>
var waiting: Continuation<Unit>? = null
suspend fun <T> pause(x: T): T { suspendCoroutine<Unit> { println("suspended"); waiting = it }; return x }
suspend inline fun <A, B> two(a: List<A>, b: List<B>, f: suspend (A, B) -> Unit) = f(pause(a[0]), pause(b[0]))
suspend inline fun <B> ints(a: List<Int>, b: List<B>, f: (Int, B) -> Unit) = f(a[0], pause(b[0]))
fun go(name: String, f: suspend () -> Unit) {
    f.startCoroutine(Continuation(EmptyCoroutineContext) { println("$name ${it.exceptionOrNull()?.javaClass?.name}") })
    while (true) { val w = waiting ?: break; waiting = null; w.resume(Unit) }
}
fun main() {
    for (x in listOf(null, "s", 1)) for (y in listOf(null, "t", 3, Unit)) {
        println("-- $x $y")
        go("Int and Unit") { two(l<Int>(x), l<Unit>(y)) { p, q -> pause(3); println("body $p") } }
        go("Int and Int") { two(l<Int>(x), l<Int>(y)) { p, q -> pause(3); println("body $p $q") } }
        go("ints") { ints(l<Int>(x), l<Unit>(y)) { p, q -> pause(3); println("body $p") } }
    }
}
// CASE: a lambda called in place converts each argument before the next one
// FILE: Main.kt
@JvmInline value class V(val s: String)
fun <T> T.say(s: String): T { println(s); return this }
fun <T> l(x: Any?) = listOf(x) as List<T>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    for (x in listOf(null, "s", 1)) for (y in listOf(null, "t", 3)) {
        println("-- $x $y")
        ran("Int and Int") { { p: Int, q: Int -> println("body $p $q") }(l<Int>(x)[0].say("first"), l<Int>(y)[0].say("second")) }
        ran("Nothing? and Int") { { p: Nothing?, q: Int -> println("body $p $q") }(l<Nothing?>(x)[0].say("first"), l<Int>(y)[0].say("second")) }
        ran("Nothing? as another type") { { p: V?, q: Int -> println("body $p $q") }(l<Nothing?>(if (x == 1) V("v") else x)[0].say("first"), l<Int>(y)[0].say("second")) }
        ran("invoke") { { p: Int, q: String -> println("body $p $q") }.invoke(l<Int>(x)[0].say("first"), l<String>(y)[0].say("second")) }
    }
}
