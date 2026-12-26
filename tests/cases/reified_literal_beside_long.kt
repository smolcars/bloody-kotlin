// A reified type parameter is inferred before the others: a literal passed for
// it is an Int, whatever is beside its call, but for a type expected of it or
// another reified one.
inline fun <reified T> log(d: T): T { print(T::class.simpleName + " "); return d }
inline fun <reified T> logs(d: T): List<T> { print(T::class.simpleName + " "); return listOf(d) }
inline fun <reified T> both(a: T, b: T): T { print(T::class.simpleName + " "); return a }
fun <T> two(a: T, b: T) = a
fun <T> last(a: () -> T, b: () -> T): T { b(); return a() }
fun say(x: Any?) = println(x?.javaClass?.simpleName + " " + x)
fun take(x: Long) = say(x)

fun main() {
    val none: Long? = null
    val l = 5L
    val c = l == 5L
    val a = if (c) log(1) else l
    say(a)
    say(if (none != null) none else log(1))
    say(when { c -> log(1); else -> l })
    say(try { log(1) } catch (e: Exception) { l })
    say(two(if (c) log(1) else l, l))
    say(run { if (c) log(1) else l })
    say(last({ log(1) }, { l }))
    listOf(1, 2).map { if (it == 1) log(1) else l }.forEach { say(it) }
    say(none ?: log(1))
    say(two(log(1), l))
    say(listOf(log(1), l).first())
    say(two(logs(1), listOf(l)).first())
    say(two(log(1u), 5uL))
    // A Long.
    val b: Long = if (c) log(1) else 2
    say(b)
    take(log(1))
    val list: List<Long> = listOf(log(1), l)
    say(list.first())
    val longs = mutableListOf(l)
    longs.add(log(1))
    say(longs.last())
    say(both(log(1), l))
    say(arrayOf(log(1), l).first())
    say(arrayOf(log(1), 2).first())
}
