// What a builder makes of a Sink<A> and a Sink<B> takes what is both.

interface Sink<in T> { fun put(x: T) }
class A
class B

object All : Sink<Any> { override fun put(x: Any) = println(x) }

fun <T> missing(s: Sink<T>): T? = null

fun first(a: Sink<A>, b: Sink<B>): A? {
    val sinks = buildList { add(a); add(b) }
    return missing(sinks[0])
}

fun main() = println(first(All, All))
