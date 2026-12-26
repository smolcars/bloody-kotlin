// A variable that only a self type bounds is known before those that depend on
// it, in the last call of a lambda too, but the outer call's types come first.
enum class E { A, B }

fun <X : Enum<X>> none(): Set<X> = setOf()
inline fun <reified X : Enum<X>> find(name: String): X? = enumValues<X>().firstOrNull { it.name == name }
fun <X : Enum<X>> maybe(name: String): X? = null
fun <T> id(t: T) = t
fun <T> two(a: T, b: T): List<T> = listOf(a, b)

fun pick(s: String?) = s?.let { maybe(it) } ?: E.A
fun choose(s: String?) = if (s == null) E.A else s.let { maybe(it) }

fun main() {
    println(id(run { none() }))
    val nested = run { run { none() } }
    println(nested.size)
    println(two(E.A, "B".let { find(it) }))
    println(two("A".run { find(this) }, E.B))
    println(pick(null))
    println(pick("B"))
    println(choose("B"))
}
