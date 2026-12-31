// What an unchecked cast made a `Unit` fails where an inlined lambda takes it, before the body runs, also if nothing reads the parameter. Null passes.
// FILE: lib/Lib.kt
package lib
inline fun <T> each(l: List<T>, f: (T) -> Unit) { for (x in l) f(x) }
inline fun <T> later(l: List<T>, crossinline f: (T) -> Unit): () -> Unit = { f(l[0]) }
inline fun <T> second(l: List<T>, f: (T, Int) -> Unit) { f(l[0], 2.also { println("second argument") }) }
inline fun <T> value(x: T, f: (T) -> Unit) { println("before"); f(x); println("after") }
class Box<T>(val v: T) { inline fun use(f: (T) -> Unit) { f(v) } }
// CASE: functions of Kotlin's library
// FILE: Main.kt
fun f(l: List<Any>) = l as List<Unit>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    ran("read") { f(listOf(3)).forEach { println(it) } }
    ran("unread") { f(listOf(3)).forEach { println("body") } }
    ran("named") { f(listOf(3)).forEach { u -> println("body $u") } }
    ran("underscore") { f(listOf(3)).forEach { _ -> println("body") } }
    ran("empty") { f(listOf(3)).forEach { } }
    ran("anonymous") { f(listOf(3)).forEach(fun(u: Unit) { println("body $u") }) }
    ran("later") { f(listOf(Unit, 3, Unit)).forEach { println("body $it") } }
    ran("indexed") { f(listOf(Unit, "s")).forEachIndexed { i, u -> println("body $i $u") } }
    ran("only the index") { f(listOf(Unit, "s")).forEachIndexed { i, _ -> println("body $i") } }
    ran("map") { println(f(listOf(Unit, 3)).map { println("body"); 1 }) }
    ran("fold") { println(f(listOf(Unit, 3)).fold(0) { a, u -> println("body $u"); a + 1 }) }
    ran("fold to a Unit") { f(listOf(Unit, 3)).fold(Unit) { a, u -> println("body $a $u") } }
    ran("reduce") { println(f(listOf(Unit, 3)).reduce { a, _ -> println("body"); a }) }
    ran("let") { f(listOf(3)).first().let { println("body $it") } }
    ran("with") { with(f(listOf(3)).first()) { println("body $this") } }
    ran("nullable") { (listOf<Any>(3) as List<Unit?>).forEach { println("body $it") } }
    ran("nullable unread") { (listOf<Any>(3) as List<Unit?>).forEach { println("body") } }
    ran("star") { (listOf<Any>(3) as List<*>).forEach { println("body $it") } }
}
// CASE: elements that are a Unit or null
// FILE: Main.kt
fun f(l: List<Any?>) = l as List<Unit>
fun main() {
    f(listOf(Unit, Unit)).forEach { println(it) }
    f(listOf(Unit)).forEachIndexed { i, u -> println("$i $u") }
    println(f(listOf(Unit)).map { it })
    println(f(listOf(Unit)).fold(1) { a, _ -> a + 1 })
    f(listOf(null)).forEach { println("null") }
    f(listOf(null)).forEachIndexed { i, _ -> println("null $i") }
    (listOf<Any?>(null, Unit) as List<Unit?>).forEach { println(it) }
}
// CASE: results that nothing uses
// FILE: Main.kt
inline fun <T> value(x: T, f: (T) -> Unit) { f(x) }
inline fun <T> result(x: T, f: (T) -> T): T = f(x)
fun three(): Int { println("three"); return 3 }
fun main() {
    listOf(Unit).forEach { three() }
    listOf(1).forEach { if (it == 1) three() else "s" }
    value(println("argument")) { three() }
    value(Unit) { it.toString() }
    value(three()) { it }
    println(result(Unit) { three(); it })
    println(result(println("argument")) { value(3) { it } })
    println(result(Unit) { if (three() == 3) println("branch") })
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
inline fun <T> twice(l: List<T>, f: (T) -> T): T = f(f(l[0]))
inline fun <T> java(j: J<T>, f: (T) -> Unit) = f(j.get())
inline fun <T> branch(b: Boolean, l: List<T>, x: T, f: (T) -> Unit) = f(if (b) l[0] else x)
inline fun <T> cast(x: Any?, f: (T) -> Unit) = f(x as T)
inline fun <T> value(x: T, f: (T) -> Unit) { println("before"); f(x); println("after") }
@JvmInline value class V(val n: Int)
inline fun <T> smart(x: T, f: (T) -> Unit) { if (x is V) f(x) else if (x is Int) f(x) else if (x is Long) f(x) else if (x is String) f(x) else println("else") }
inline fun <T> smartElements(l: List<T>, f: (T) -> Unit) { for (x in l) try { smart(x, f) } catch (e: ClassCastException) { println("caught") } }
var waiting: Continuation<Int>? = null
suspend fun waited(): Int = suspendCoroutine { println("suspended"); waiting = it }
suspend inline fun <T> suspending(l: List<T>, f: suspend (T, Int) -> Unit) = f(l[0], waited())
class Box<T>(val v: T) { inline fun use(f: (T) -> Unit) = f(v) }
inline var <T> List<T>.watch: (T) -> Unit
    get() = {}
    set(f) { f(this[0]) }
fun f(l: List<Any?>) = l as List<Unit>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun reference(u: Unit) = println("reference")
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
    ran("twice") { twice(l) { println("body"); Unit } }
    ran("java") { java(J { x } as J<Unit>) { println("body") } }
    ran("branch") { branch(true, l, Unit) { println("body") } }
    ran("other branch") { branch(false, l, Unit) { println("body") } }
    ran("cast") { cast<Unit>(x) { println("body") } }
    ran("member") { (Box(x) as Box<Unit>).use { println("body") } }
    ran("setter") { l.watch = { println("body") } }
    ran("value") { value(l[0]) { println("body $it") } }
    ran("suspending") {
        suspend { suspending(l) { _, i -> println("body $i") } }.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.exceptionOrNull()?.javaClass) })
        println("started")
        waiting!!.resume(2)
    }
}
fun main() {
    for (x in listOf(V(1), 1, 1L, "s", Unit)) ran("smart") { smart((listOf(x) as List<Unit>)[0]) { println("body") } }
    for (x in listOf(V(1), 1, 1L, "s", Unit)) ran("smart element") { (listOf(x) as List<Unit>).let { l -> each(l) { println("body") } } }
    ran("smart in the function") { for (x in listOf(V(1), 1, 1L, "s", Unit)) smartElements(listOf(x) as List<Unit>) { println("body") } }
    all(3)
    all(Unit)
    all(null)
    for (x in listOf(3, Unit)) {
        val l = f(listOf(x))
        ran("read") { each(l) { println("body $it") } }
        ran("captured") { each(l) { val g = { println("body $it") }; g() } }
        ran("read receiver") { received(l) { println("body $this") } }
        ran("read twice") { println(twice(l) { println("body $it"); it }) }
        ran("not inlined") { notInlined(l) { println("body $it") } }
        ran("reference") { each(l, ::reference) }
    }
}
// CASE: inline functions of a library
// FILE: Main.kt
import lib.*
fun f(l: List<Any?>) = l as List<Unit>
fun ran(name: String, run: () -> Unit) = try { run(); println("$name ended") } catch (e: Throwable) { println("$name ${e.javaClass.name}") }
fun main() {
    for (x in listOf(3, Unit, null)) {
        val l = f(listOf(x))
        println("-- $x")
        ran("each") { each(l) { println("body") } }
        ran("underscore") { each(l) { _ -> println("body") } }
        ran("later") { later(l) { println("body") }() }
        ran("second") { second(l) { _, i -> println("body $i") } }
        ran("member") { (Box(x) as Box<Unit>).use { println("body") } }
        ran("value") { value(l[0]) { println("body $it") } }
    }
}
