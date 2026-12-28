// The class that filterIsInstance's lambda is in the library is copied for each type argument, also into a function that
// passes on a reified type parameter of its own, whose copy is copied again.
inline fun <reified S> Sequence<*>.only(): Sequence<S> = filterIsInstance<S>()
inline fun <reified S> Sequence<*>.onlyOrNull(): Sequence<S?> = filterIsInstance<S?>()
inline fun <reified A> Sequence<*>.twice(): Sequence<A> = only<A>().only<A>()

fun main() {
    val values = sequenceOf(1, "a", null, 'c', "b", listOf("d"))
    println(values.filterIsInstance<String>().toList())
    println(values.filterIsInstance<String?>().toList())
    println(values.only<String>().toList())
    println(values.only<String?>().toList())
    println(values.onlyOrNull<Int>().toList())
    println(values.onlyOrNull<Int?>().toList())
    println(values.twice<List<*>>().toList())
    println(values.twice<Any>().toList())
    println(values.twice<Any?>().toList())
}
