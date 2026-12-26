// A literal passed for a reified type parameter is as open as any other where an
// overloaded function, or another reified type parameter, takes the call.
import java.util.concurrent.atomic.AtomicLong

inline fun <reified T> log(d: T): T { print(T::class.simpleName + " "); return d }
inline fun <reified T> logs(d: T): List<T> { print(T::class.simpleName + " "); return listOf(d) }
inline fun <reified T> named(k: String, d: T): T { print(T::class.simpleName + " "); return d }
inline fun <reified T : Comparable<T>> cmp(d: T): T { print(T::class.simpleName + " "); return d }
fun <T> id(a: T) = a
fun f(x: Long) = "Long"
fun f(x: Any) = "Any"
fun g(x: Long?) = "Long?"
fun g(x: String?) = "String?"
fun h(x: Long) = "Long"
fun h(x: Double) = "Double"
fun i(x: List<Long>) = "Longs"
fun i(x: String) = "String"
fun j(x: ULong) = "ULong"
fun j(x: String) = "String"
fun say(x: Any?) = println(x?.javaClass?.simpleName + " " + x)

class C(val s: String) {
    constructor(x: Long) : this("Long")
    constructor(x: Any, y: Int = 0) : this("Any")
    operator fun plus(x: Long) = "Long"
    operator fun plus(x: Any) = "Any"
    operator fun set(k: String, x: Long) = println("Long")
    operator fun set(k: String, x: Any) = println("Any")
    infix fun to(x: Long) = "Long"
    infix fun to(x: String) = "String"
}

fun main() {
    val l = 5L
    val c = l == 5L
    val none: Long? = if (c) null else l
    println(f(log(1)) + " " + g(log(1)) + " " + h(named("", 1)) + " " + i(logs(1)) + " " + j(log(1u)))
    println(f(id(log(1))) + " " + f(log(id(1))) + " " + f(log(log(1))) + " " + f(cmp(1)) + " " + f(run { log(1) }))
    val o = C("")
    println(C(log(1)).s + " " + (o + log(1)) + " " + (o to log(1)))
    o["a"] = log(1)
    println(AtomicLong(log(1)))
    // Beside another branch.
    println(h(if (c) log(1) else l) + " " + h(when { c -> log(1); else -> l }) + " " + h(try { log(1) } catch (e: Exception) { l }))
    println(h(none ?: log(1)) + " " + h(if (c) (if (c) log(1) else l) else l))
    say(log(if (c) log(1) else l))
    say(log(when { c -> log(1); else -> l }))
    say(log(none ?: log(1)))
    say(arrayOf(if (c) log(1) else l, l)[0])
    // Not where the type parameter that takes them isn't reified.
    say(id(if (c) log(1) else l))
    say(id(none ?: log(1)))
}
