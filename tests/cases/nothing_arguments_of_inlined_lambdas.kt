// What an unchecked cast made a `Nothing` or `Nothing?` fails where an inlined lambda takes it, once all arguments are there and before the body runs, also if nothing reads
// the parameter. Null passes, and the body reads it as any other value.
// FILE: lib/Lib.kt
package lib
inline fun <T> each(l: List<T>, f: (T) -> Unit) { for (x in l) f(x) }
inline fun <T> later(l: List<T>, crossinline f: (T) -> Unit): () -> Unit = { f(l[0]) }
inline fun <T> inObject(l: List<T>, crossinline f: (T) -> Unit) = object : Runnable { override fun run() = f(l[0]) }
inline fun <T> second(l: List<T>, f: (T, Int) -> Unit) { f(l[0], 2.also { println("second argument") }) }
inline fun <T, R> result(l: List<T>, f: (T) -> R): R = f(l[0])
inline fun <T> received(l: List<T>, f: T.() -> Unit) = l[0].f()
inline fun nothing(x: Any?, f: (Nothing) -> Unit) { f(x as Nothing) }
suspend inline fun <T> susp(l: List<T>, f: suspend (T) -> Unit) = f(l[0])
class Box<T>(val v: T) { inline fun use(f: (T) -> Unit) { f(v) } }
// CASE: functions of Kotlin's library
// FILE: Main.kt
fun h(x: Any?) { println("h $x") }
fun f(l: List<Any?>) = l as List<Nothing>
fun g(l: List<Any?>) = l as List<Nothing?>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    for (x in listOf(3, null)) {
        println("-- $x")
        ran("unread") { f(listOf(x)).forEach { println("body") } }
        ran("read") { f(listOf(x)).forEach { h(it) } }
        ran("read then") { f(listOf(x)).forEach { println("before"); h(it); println("after") } }
        ran("named") { f(listOf(x)).forEach { n -> println("body") } }
        ran("underscore") { f(listOf(x)).forEach { _ -> println("body") } }
        ran("empty") { f(listOf(x)).forEach { } }
        ran("anonymous") { f(listOf(x)).forEach(fun(n: Nothing) { println("body") }) }
        ran("anonymous read") { f(listOf(x)).forEach(fun(n: Nothing) { h(n) }) }
        ran("indexed") { f(listOf(x)).forEachIndexed { i, u -> println("body $i") } }
        ran("indexed read") { f(listOf(x)).forEachIndexed { i, u -> h(u) } }
        ran("map") { println(f(listOf(x)).map { println("body"); 1 }) }
        ran("map it") { println(f(listOf(x)).map { it }) }
        ran("fold") { println(f(listOf(x)).fold(0) { a, u -> println("body"); a + 1 }) }
        ran("let value") { val v: Any? = f(listOf(x)).map { val y = it; h(y); 2 }; println(v) }
        ran("captured") { f(listOf(x)).forEach { val k = { h(it) }; k() } }
        ran("twice") { f(listOf(x)).forEach { h(it); h(it) } }
        ran("any") { println(f(listOf(x)).any { println("body"); true }) }
        ran("compare") { f(listOf(x)).forEach { println(it == null) } }
        ran("if") { f(listOf(x)).forEach { val s: Any? = if (x == 3) "s" else it; println(s) } }
        ran("elvis") { f(listOf(x)).forEach { val s: Any? = null ?: it; println(s) } }
        ran("throw") { f(listOf(x)).forEach { throw it } }
        ran("nullable unread") { g(listOf(x)).forEach { println("body") } }
        ran("nullable read") { g(listOf(x)).forEach { h(it) } }
        ran("nullable map") { println(g(listOf(x)).map { it }) }
        ran("nullable underscore") { g(listOf(x)).forEach { _ -> println("body") } }
        ran("nullable indexed") { g(listOf(x)).forEachIndexed { i, u -> println("body $i") } }
    }
}
// CASE: inline functions of the program
// FILE: J.java
public interface J<T> { T get(); static <T> T id(T t) { return t; } }
// FILE: Main.kt
import kotlin.coroutines.*
inline fun <T> each(l: List<T>, f: (T) -> Unit) { for (x in l) f(x) }
inline fun <T> forwarded(l: List<T>, f: (T) -> Unit) = each(l, f)
inline fun <T> wrapped(l: List<T>, crossinline f: (T) -> Unit) = each(l) { f(it) }
inline fun <T> later(l: List<T>, crossinline f: (T) -> Unit): () -> Unit = { f(l[0]) }
inline fun <T> inObject(l: List<T>, crossinline f: (T) -> Unit) = object : Runnable { override fun run() = f(l[0]) }
inline fun <T> notInlined(l: List<T>, noinline f: (T) -> Unit) = f(l[0])
inline fun <T> omitted(l: List<T>, f: (T) -> Unit = { println("default") }) = f(l[0])
inline fun <T> invoked(l: List<T>, f: (T) -> Unit) = f.invoke(l[0])
inline fun <T> second(l: List<T>, f: (T, Int) -> Unit) = f(l[0], 2.also { println("second argument") })
inline fun <T> received(l: List<T>, f: T.() -> Unit) = l[0].f()
inline fun <T, R> result(l: List<T>, f: (T) -> R): R = f(l[0])
inline fun <T> java(j: J<T>, f: (T) -> Unit) = f(j.get())
inline fun <T> branch(b: Boolean, l: List<T>, m: List<T>, f: (T) -> Unit) = f(if (b) l[0] else m[0])
inline fun <T> cast(x: Any?, f: (T) -> Unit) = f(x as T)
inline fun plain(x: Any?, f: (Nothing) -> Unit) { f(x as Nothing) }
inline fun fails(f: (Nothing) -> Unit) { f(throw IllegalStateException("x")) }
@JvmInline value class V(val n: Int)
inline fun <T> smart(x: T, f: (T) -> Unit) { if (x is V) f(x) else if (x is Int) f(x) else if (x is Long) f(x) else if (x is String) f(x) else println("else") }
var waiting: Continuation<Int>? = null
suspend fun waited(): Int = suspendCoroutine { println("suspended"); waiting = it }
suspend inline fun <T> suspending(l: List<T>, f: suspend (T, Int) -> Unit) = f(l[0], waited())
class Box<T>(val v: T) { inline fun use(f: (T) -> Unit) = f(v) }
inline var <T> List<T>.watch: (T) -> Unit
    get() = {}
    set(f) { f(this[0]) }
fun h(x: Any?) { println("h $x") }
fun f(l: List<Any?>) = l as List<Nothing>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun reference(u: Nothing) = println("reference")
fun all(x: Any?) {
    val l = f(listOf(x))
    println("-- $x")
    ran("each") { each(l) { println("body") } }
    ran("underscore") { each(l) { _ -> println("body") } }
    ran("forwarded") { forwarded(l) { println("body") } }
    ran("wrapped") { wrapped(l) { println("body") } }
    ran("later") { later(l) { println("body") }() }
    ran("in an object") { inObject(l) { println("body") }.run() }
    ran("given") { omitted(l) { println("body") } }
    ran("omitted") { omitted(l) }
    ran("invoked") { invoked(l) { println("body") } }
    ran("second") { second(l) { _, i -> println("body $i") } }
    ran("received") { received(l) { println("body") } }
    ran("result") { println(result(l) { println("body"); 5 }) }
    ran("java") { java(J { x } as J<Nothing>) { println("body") } }
    ran("branch") { branch(true, l, l) { println("body") } }
    ran("cast") { cast<Nothing>(x) { println("body") } }
    ran("plain") { plain(x) { println("body") } }
    ran("fails") { fails { println("body") } }
    ran("member") { (Box(x) as Box<Nothing>).use { println("body") } }
    ran("setter") { l.watch = { println("body") } }
    ran("suspending") {
        suspend { suspending(l) { _, i -> println("body $i") } }.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.exceptionOrNull()?.javaClass) })
        println("started")
        waiting!!.resume(2)
    }
    println("- read")
    ran("each") { each(l) { h(it) } }
    ran("forwarded") { forwarded(l) { h(it) } }
    ran("wrapped") { wrapped(l) { h(it) } }
    ran("later") { later(l) { h(it) }() }
    ran("in an object") { inObject(l) { h(it) }.run() }
    ran("received") { received(l) { h(this) } }
    ran("second") { second(l) { a, i -> println(i); h(a) } }
    ran("result") { val r: Any? = result(l) { it }; println(r) }
    ran("captured") { each(l) { val g = { h(it) }; g() } }
    ran("setter") { l.watch = { h(it) } }
    ran("not inlined") { notInlined(l) { println("body") } }
    ran("reference") { each(l, ::reference) }
    ran("suspending") {
        suspend { suspending(l) { a, i -> println(i); h(a) } }.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.exceptionOrNull()?.javaClass) })
        waiting!!.resume(2)
    }
}
fun main() {
    for (x in listOf(V(1), 1, 1L, "s")) ran("smart") { each(listOf(x) as List<Nothing>) { println("body") } }
    ran("smart in the function") { for (x in listOf(V(1), 1, 1L, "s")) try { (listOf(x) as List<Nothing>).let { l -> each(l) { y -> println("b") } } } catch (e: ClassCastException) { println("caught") } }
    all(3)
    all(null)
}
// CASE: Nothing? and other arguments
// FILE: J.java
public interface J<T> { T get(); static <T> T id(T t) { return t; } static <T> java.util.List<T> list(T t) { return java.util.Collections.singletonList(t); } }
// FILE: Main.kt
inline fun <T> each(l: List<T>, f: (T) -> Unit) { for (x in l) f(x) }
inline fun <T> second(l: List<T>, f: (T, Int) -> Unit) = f(l[0], 2.also { println("second argument") })
inline fun <T> last(l: List<T>, f: (Int, T) -> Unit) = f(2.also { println("first argument") }, l[0])
inline fun <T> two(l: List<T>, m: List<T>, f: (T, T) -> Unit) = f(l[0], m[0].also { println("second argument") })
inline fun <T> null_(f: (T?) -> Unit) = f(null)
inline fun <T> orNull(l: List<T>, f: (T?) -> Unit) = f(l.getOrNull(0))
inline fun <T> elvis(l: List<T?>, x: T, f: (T) -> Unit) = f(l[0] ?: x)
inline fun <T> tried(l: List<T>, f: (T) -> Unit) = f(try { l[0] } finally { println("finally") })
inline fun <T> whened(l: List<T>, b: Int, f: (T) -> Unit) = f(when (b) { 0 -> l[0]; 1 -> l[1]; else -> throw IllegalStateException() })
inline fun <T> javaId(l: List<T>, f: (T) -> Unit) = f(J.id(l[0]))
inline fun <T> javaList(x: Any?, f: (T) -> Unit) = f(J.list(x as T)[0])
inline fun <T, R> result(l: List<T>, f: (T) -> R): R = f(l[0])
inline fun forwardNothing(x: Any?, f: (Nothing) -> Unit) { each(listOf(x) as List<Nothing>) { f(it) } }
inline fun param(x: Nothing?, f: (Nothing?) -> Unit) { f(x) }
fun h(x: Any?) { println("h $x") }
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    for (x in listOf(3, null)) {
        println("-- $x")
        val n = listOf(x) as List<Nothing?>
        ran("n each") { each(n) { println("body") } }
        ran("n read") { each(n) { h(it) } }
        ran("n second") { second(n) { a, b -> h(a) } }
        ran("n second unread") { second(n) { _, b -> h(b) } }
        ran("n last") { last(n) { b, a -> h(a) } }
        ran("n null") { null_<Nothing> { h(it) } }
        ran("n ornull") { orNull(n) { h(it) } }
        ran("n param") { param(null) { h(it) } }
        ran("n result") { h(result(n) { it }) }
        ran("n java") { javaList<Nothing?>(x) { h(it) } }
        val l = listOf(x, x) as List<Nothing>
        ran("last") { last(l) { b, a -> h(a) } }
        ran("two") { two(l, l) { a, b -> h(a); h(b) } }
        ran("two unread") { two(l, l) { a, b -> println("body") } }
        ran("tried") { tried(l) { h(it) } }
        ran("whened") { whened(l, 1) { h(it) } }
        ran("ornull") { orNull(l) { h(it) } }
        ran("javaId") { javaId(l) { h(it) } }
        ran("javaList") { javaList<Nothing>(x) { h(it) } }
        ran("forward") { forwardNothing(x) { h(it) } }
        ran("forward unread") { forwardNothing(x) { println("body") } }
        ran("local") { each(l) { val y = it; h(y) } }
        ran("throws") { each(l) { throw it } }
        ran("return") { val r: Any? = result(l) { return@result it }; println(r) }
        ran("nested") { each(l) { a -> each(l) { b -> h(a); h(b) } } }
        ran("is") { each(l) { h(it is String) } }
        ran("string") { each(l) { println("s$it") } }
        ran("object") { each(l) { val o = object { fun g() = h(it) }; o.g() } }
        ran("long") { each(l) { val o: Long = it; println(o) } }
        ran("typed") { each(l) { val o: String = it; println(o) } }
        ran("run") { each(l) { h(run { 1 }); run { h(it) } } }
        ran("let") { each(l) { it.let { y -> h(y) } } }
        ran("also") { each(l) { it.also { println("a") } } }
        ran("try in it") { each(l) { try { h(it) } finally { println("f") } } }
        ran("last if") { each(l) { if (x == null) it } }
        ran("param of elvis") { elvis(l as List<Nothing?>, "s" as Any as Nothing) { h(it) } }
    }
}
// CASE: inline functions of a library
// FILE: Main.kt
import lib.*
import kotlin.coroutines.*
fun h(x: Any?) { println("h $x") }
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    for (x in listOf(3, null)) {
        val l = listOf(x) as List<Nothing>
        val n = listOf(x) as List<Nothing?>
        println("-- $x")
        ran("each") { each(l) { println("body") } }
        ran("each read") { each(l) { h(it) } }
        ran("later") { later(l) { println("body") }() }
        ran("later read") { later(l) { h(it) }() }
        ran("object") { inObject(l) { println("body") }.run() }
        ran("object read") { inObject(l) { h(it) }.run() }
        ran("second") { second(l) { _, i -> println("body $i") } }
        ran("second read") { second(l) { a, i -> h(i); h(a) } }
        ran("result") { println(result(l) { h(it); 3 }) }
        ran("received") { received(l) { h(this) } }
        ran("nothing") { nothing(x) { println("body") } }
        ran("member") { (Box(x) as Box<Nothing>).use { h(it) } }
        ran("suspend") { suspend { susp(l) { h(it) } }.startCoroutine(Continuation(EmptyCoroutineContext) { h(it.exceptionOrNull()?.javaClass) }) }
        ran("n each") { each(n) { println("body") } }
        ran("n read") { each(n) { h(it) } }
        ran("n second") { second(n) { a, b -> h(a) } }
        ran("local") { each(l) { val y = it; h(y) } }
        ran("nested") { each(l) { a -> each(l) { b -> h(a); h(b) } } }
        ran("object") { each(l) { val o = object { fun g() = h(it) }; o.g() } }
        ran("run") { each(l) { run { h(it) } } }
        ran("let") { each(l) { it.let { y -> h(y) } } }
        ran("typed") { each(l) { val o: String = it; println(o) } }
        ran("try in it") { each(l) { try { h(it) } finally { println("f") } } }
        ran("throws") { each(l) { throw it } }
    }
}
// CASE: tests for null
// FILE: Main.kt
import kotlin.coroutines.*
inline fun <T> each(l: List<T>, f: (T) -> Unit) { for (x in l) f(x) }
fun h(x: Any?) { println("h $x") }
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun go(name: String, f: suspend (Nothing) -> Unit) = (f as suspend (Any?) -> Unit).startCoroutine(null, Continuation(EmptyCoroutineContext) { println("$name ${it.exceptionOrNull()?.javaClass?.name}") })
fun main() {
    val l = listOf<Any?>(null) as List<Nothing>
    ran("equal") { each(l) { h(it == null); h(null == it); h(it === null) } }
    ran("unequal") { each(l) { h(it != null); h(null != it); h(it !== null) } }
    ran("if") { each(l) { if (it == null) h("null") else h("else") } }
    ran("elvis") { each(l) { h(it ?: "e") } }
    ran("elvis as a String") { each(l) { val s: String = it ?: "e"; h(s) } }
    ran("elvis that returns") { each(l) { val z = it ?: return@each; h(z) } }
    ran("elvis that throws") { each(l) { val z = it ?: throw IllegalStateException(); h(z) } }
    ran("safe call") { each(l) { h(it?.toString()) } }
    ran("safe let") { each(l) { h(it?.let { 5 }) } }
    ran("safe comparison") { each(l) { h(it?.hashCode() == 0) } }
    ran("not null") { each(l) { h(it!!) } }
    ran("cast") { each(l) { h(it as Any) } }
    ran("nullable cast") { each(l) { h(it as Any?) } }
    ran("safe cast") { each(l) { h(it as? String) } }
    ran("when") { each(l) { when (it) { null -> h("null"); else -> h("else") } } }
    ran("when of a value") { each(l) { h(when (it) { 3 -> "three"; null -> "null"; else -> "else" }) } }
    ran("when of a variable") { each(l) { when (val z = it) { null -> h("null"); else -> h(z) } } }
    ran("equal in forEach") { l.forEach { h(it == null); h(null == it); h(it === null) } }
    ran("unequal in forEach") { l.forEach { h(it != null); h(null != it); h(it !== null) } }
    ran("if in forEach") { l.forEach { if (it == null) h("null") else h("else") } }
    ran("elvis in forEach") { l.forEach { h(it ?: "e") } }
    ran("elvis as a String in forEach") { l.forEach { val s: String = it ?: "e"; h(s) } }
    ran("elvis that returns in forEach") { l.forEach { val z = it ?: return@forEach; h(z) } }
    ran("elvis that throws in forEach") { l.forEach { val z = it ?: throw IllegalStateException(); h(z) } }
    ran("safe call in forEach") { l.forEach { h(it?.toString()) } }
    ran("safe let in forEach") { l.forEach { h(it?.let { 5 }) } }
    ran("safe comparison in forEach") { l.forEach { h(it?.hashCode() == 0) } }
    ran("not null in forEach") { l.forEach { h(it!!) } }
    ran("cast in forEach") { l.forEach { h(it as Any) } }
    ran("nullable cast in forEach") { l.forEach { h(it as Any?) } }
    ran("safe cast in forEach") { l.forEach { h(it as? String) } }
    ran("when in forEach") { l.forEach { when (it) { null -> h("null"); else -> h("else") } } }
    ran("when of a value in forEach") { l.forEach { h(when (it) { 3 -> "three"; null -> "null"; else -> "else" }) } }
    ran("when of a variable in forEach") { l.forEach { when (val z = it) { null -> h("null"); else -> h(z) } } }
    go("equal in a suspend lambda") { h(it == null); h(null == it); h(it === null) }
    go("unequal in a suspend lambda") { h(it != null); h(null != it); h(it !== null) }
    go("if in a suspend lambda") { if (it == null) h("null") else h("else") }
    go("elvis in a suspend lambda") { h(it ?: "e") }
    go("elvis as a String in a suspend lambda") { val s: String = it ?: "e"; h(s) }
    go("elvis that returns in a suspend lambda") { val z = it ?: return@go; h(z) }
    go("elvis that throws in a suspend lambda") { val z = it ?: throw IllegalStateException(); h(z) }
    go("safe call in a suspend lambda") { h(it?.toString()) }
    go("safe let in a suspend lambda") { h(it?.let { 5 }) }
    go("safe comparison in a suspend lambda") { h(it?.hashCode() == 0) }
    go("not null in a suspend lambda") { h(it!!) }
    go("cast in a suspend lambda") { h(it as Any) }
    go("nullable cast in a suspend lambda") { h(it as Any?) }
    go("safe cast in a suspend lambda") { h(it as? String) }
    go("when in a suspend lambda") { when (it) { null -> h("null"); else -> h("else") } }
    go("when of a value in a suspend lambda") { h(when (it) { 3 -> "three"; null -> "null"; else -> "else" }) }
    go("when of a variable in a suspend lambda") { when (val z = it) { null -> h("null"); else -> h(z) } }
}
// CASE: the parameter as the result of a lambda
// FILE: Main.kt
fun h(x: Any?) { println("h $x") }
fun two(x: Long, y: Any?) { println("$x $y") }
inline fun <T, R> use(xs: List<T>, f: (T) -> R) { for (x in xs) f(x) }
inline fun <T, R> cat(xs: List<T>, f: (T) -> R): String = "a" + f(xs[0])
inline fun <T, R> keep(xs: List<T>, f: (T) -> R): Any? { val r = f(xs[0]); h(r); return r }
inline fun <T, R> list(xs: List<T>, f: (T) -> R): List<R> { val o = ArrayList<R>(); for (x in xs) o.add(f(x)); return o }
inline fun <T> never(xs: List<T>, f: (T) -> Nothing) { f(xs[0]); println("after") }
inline fun <T> neverValue(xs: List<T>, f: (T) -> Nothing): Any? = f(xs[0])
inline fun <T, R> twice(xs: List<T>, f: (T) -> R): List<R> = listOf(f(xs[0]), f(xs[0]))
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    val l = listOf<Any?>(null) as List<Nothing>
    val b = System.nanoTime() > 0
    ran("empty") { use(emptyList<Nothing>()) { if (it == null) return@use it; it } }
    ran("use") { use(l) { if (it == null) return@use it; it } }
    ran("use only return") { use(l) { return@use it } }
    ran("use value") { use(l) { it } }
    ran("cond") { use(l) { if (b) return@use it; it } }
    ran("finally") { use(l) { try { return@use it } finally { println("f") } } }
    ran("finally if") { use(l) { try { if (b) return@use it; it } finally { println("f") } } }
    ran("cat") { println(cat(l) { it }) }
    ran("cat return") { println(cat(l) { if (b) return@cat it; it }) }
    ran("cat finally") { println(cat(l) { try { if (b) return@cat it; it } finally { println("f") } }) }
    ran("keep") { h(keep(l) { if (b) return@keep it; it }) }
    ran("keep2") { h(keep(l) { it }) }
    ran("list") { println(list(l) { if (b) return@list it; it }) }
    ran("list only") { println(list(l) { return@list it }) }
    ran("twice") { println(twice(l) { if (b) return@twice it; it }) }
    ran("map") { println(l.map { return@map it }) }
    ran("map if") { println(l.map { if (b) return@map it; it }) }
    ran("map finally") { println(l.map { try { return@map it } finally { println("f") } }) }
    ran("map throws") { println(l.map { if (b) return@map it; throw it }) }
    ran("never") { never(l) { return@never it } }
    ran("never value") { never(l) { it } }
    ran("never if") { never(l) { if (b) return@never it; it } }
    ran("never as a value") { h(neverValue(l) { it }) }
    ran("called at once") { l.forEach { x -> two(42L, { y: Nothing -> y }(x)) } }
    ran("beside a value") { l.forEach { x -> two(42L, x.let { y -> if (b) return@let y; y }) } }
    ran("nested") { println(l.map { a -> l.map { c -> return@map a } }) }
    ran("anonymous") { println(l.map(fun(x: Nothing): Nothing { return x })) }
    ran("anonymous any") { println(l.map(fun(x: Nothing): Any? { return x })) }
    ran("throws in branch") { use(l) { if (b) return@use it else throw IllegalStateException() } }
}
// CASE: what Java returns
// FILE: J.java
public class J { public static Object v; public static <T> T get() { return (T) v; } }
// FILE: Main.kt
fun h(x: Any?) { println("h $x") }
inline fun use(f: (Nothing) -> Unit) { f(J.get()) }
inline fun useN(f: (Nothing?) -> Unit) { f(J.get()) }
inline fun use2(f: (Nothing, Int) -> Unit) { f(J.get(), 2.also { println("second") }) }
inline fun <T> gen(f: (T) -> Unit) { f(J.get()) }
inline fun <T> genB(b: Boolean, f: (T) -> Unit) { f(if (b) J.get() else throw Exception()) }
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    val l = listOf<Any?>(null) as List<Nothing>
    for (v in listOf(null, 3)) {
        J.v = v
        println("-- $v")
        ran("use") { use { println("body") } }
        ran("use read") { use { h(it) } }
        ran("useN") { useN { println("body") } }
        ran("use2") { use2 { a, b -> println("body") } }
        ran("gen") { gen<Nothing> { println("body") } }
        ran("genB") { genB<Nothing>(true) { h(it) } }
        ran("literal") { { x: Nothing -> println("body") }(J.get()) }
        ran("elvis h") { l.forEach { h(it ?: J.get()) } }
        ran("elvis any") { l.forEach { h(it ?: J.get<Any?>()) } }
        ran("elvis string") { l.forEach { h(it ?: J.get<String>()) } }
        ran("elvis typed") { l.forEach { val s: String = it ?: J.get(); h(s) } }
        ran("elvis itself") { l.forEach { h(it ?: it) } }
        ran("elvis twice") { l.forEach { h(it ?: it ?: "e") } }
        ran("if") { l.forEach { h(if (it == null) J.get() else it) } }
        ran("nothing? elvis") { (l as List<Nothing?>).forEach { h(it ?: J.get()) } }
    }
}
// CASE: casts, and results of other types
// FILE: Main.kt
fun h(x: Any?) { println("h $x") }
@JvmInline value class V(val n: Int)
@JvmInline value class S(val n: String?)
inline fun <T> own(xs: List<T>, f: (T) -> Unit) { for (x in xs) f(x) }
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    val l = listOf<Any?>(null) as List<Nothing>
    ran("uint") { l.forEach { h(it as UInt) } }
    ran("uint own") { own(l) { h(it as UInt) } }
    ran("v") { l.forEach { h(it as V) } }
    ran("v own") { own(l) { h(it as V) } }
    ran("s") { l.forEach { h(it as S) } }
    ran("v?") { l.forEach { h(it as V?) } }
    ran("as? v") { l.forEach { h(it as? V) } }
    ran("int") { l.forEach { h(it as Int) } }
    ran("unit") { l.forEach { h(it as Unit) } }
    ran("string") { l.forEach { h(it as String) } }
    ran("nothing") { l.forEach { h(it as Nothing) } }
    ran("result") { l.forEach { h(it as Result<Int>) } }
    val n = l as List<Nothing?>
    ran("nullable uint") { n.forEach { h(it as UInt) } }
    ran("nullable uint own") { own(n) { h(it as UInt) } }
    ran("nullable v") { n.forEach { h(it as V) } }
    ran("nullable s") { n.forEach { h(it as S) } }
    ran("nullable v?") { n.forEach { h(it as V?) } }
    ran("nullable result") { n.forEach { h(it as Result<Int>) } }
    ran("nullable result typed") { n.forEach { val r: Result<Int> = it as Result<Int>; h(r) } }
    ran("nullable v typed") { n.forEach { val v: V = it as V; h(v.n) } }
    ran("nullable int") { n.forEach { h(it as Int) } }
    ran("nullable string") { n.forEach { h(it as String) } }
    ran("null as v") { h(null as V) }
    ran("null as? v") { h(null as? V) }
    ran("elvis v") { l.forEach { h(it ?: V(3)) } }
    ran("elvis v typed") { l.forEach { val v: V = it ?: V(3); h(v) } }
    ran("elvis int") { l.forEach { h(it ?: 3) } }
    ran("elvis long") { l.forEach { val v: Long = it ?: 3; h(v) } }
    ran("elvis unit") { l.forEach { h(it ?: Unit) } }
    ran("elvis unit statement") { l.forEach { it ?: h("s") } }
    ran("safe unit") { l.forEach { h(it?.let { }) } }
    ran("safe v") { l.forEach { h(it?.let { V(2) }) } }
}
// CASE: the order of arguments
// FILE: Main.kt
inline fun pass(xs: List<Nothing?>, f: (Nothing?, Int) -> Unit) = f(xs[0], 2.also { println("second") })
inline fun passN(xs: List<Nothing>, f: (Nothing, Int) -> Unit) = f(xs[0], 2.also { println("second") })
inline fun passV(xs: List<Nothing?>, f: (Nothing?, Int) -> Unit) { val v = xs[0]; f(v, 2.also { println("second") }) }
inline fun passE(xs: List<Nothing?>, f: (Nothing?, Int) -> Unit) = f(xs[0], error("stop"))
inline fun lit(f: (Nothing?, Int) -> Unit) = f(null, 3)
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    for (x in listOf(3, null)) {
        val l = listOf(x) as List<Nothing?>
        ran("pass") { pass(l) { _, _ -> println("body") } }
        ran("passV") { passV(l) { _, _ -> println("body") } }
        ran("passE") { passE(l) { _, _ -> println("body") } }
        ran("passN") { passN(l as List<Nothing>) { _, _ -> println("body") } }
        ran("lit") { lit { a, _ -> println("body $a") } }
    }
}
