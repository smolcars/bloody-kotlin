// A reified type parameter that a Comparable of itself bounds, or bounds another
// literal's, is inferred with the others: a literal passed for it is a Long
// beside one. One that is only a bound's, or bounded by another class, isn't.
fun <T> two(a: T, b: T) = a
fun <T> id(a: T) = a
fun say(x: Any?) = println(x?.javaClass?.simpleName + " " + x)
inline fun <reified T> log(d: T): T { print(T::class.simpleName + " "); return d }
inline fun <reified T : Comparable<T>> cmp(d: T): T { print(T::class.simpleName + " "); return d }
inline fun <reified T : Comparable<Int>> cmpInt(d: T): T { print(T::class.simpleName + " "); return d }
inline fun <reified T : Comparable<*>> cmpAny(d: T): T { print(T::class.simpleName + " "); return d }
inline fun <reified T, C : Comparable<T>> other(a: T, b: C): T { print(T::class.simpleName + " " + b.javaClass.simpleName + " "); return a }
inline fun <reified T, C : Comparable<C>> own(a: T, b: C): T { print(T::class.simpleName + " "); return a }
inline fun <reified T, C : T> below(a: T, b: C): T { print(T::class.simpleName + " "); return a }
inline fun <reified T, C : List<T>> list(a: T, b: C): T { print(T::class.simpleName + " "); return a }
inline fun <reified T, R : Any> any(a: T, b: R): T { print(T::class.simpleName + " "); return a }
fun <T : Comparable<T>> max(a: T): T = a
fun <T : Comparable<T>> max(a: T, b: T): T = a

fun main() {
    val l = 5L
    val c = l == 5L
    val i = 7
    say(two(cmp(1), l)); say(if (c) cmp(1) else l); say(listOf(cmp(1), l)[0]); say(two(cmp(id(1)), l)); say(two(id(cmp(1)), l))
    say(two(other(1, 2), l)); say(if (c) other(1, 2) else l); say(other(l, 2)); say(other(1, 2))
    say(two(cmp(log(1)), l)); say(if (c) cmp(log(1)) else l); say(two(max(log(1)), l)); say(max(log(1), l)); say(maxOf(log(1), l))
    // Ints.
    say(two(log(cmp(1)), l)); say(if (c) log(cmp(1)) else l)
    say(two(cmpInt(1), l)); say(if (c) cmpAny(1) else l); say(two(own(1, 2), l)); say(if (c) own(1, "") else l)
    say(two(below(1, 2), l)); say(if (c) below(1, 2) else l); say(if (c) list(1, listOf(2)) else l); say(if (c) any(1, 2) else l)
    say(two(log(id(1)), l)); say(if (c) log(id(id(1))) else l); say(two(log(run { 1 }), l)); say(if (c) two(log(1), 2) else l)
    say(if (c) two(1, i) else l); say(two(log(if (c) 1 else 2), l))
    say(cmp(1)); say(max(log(1)))
}
