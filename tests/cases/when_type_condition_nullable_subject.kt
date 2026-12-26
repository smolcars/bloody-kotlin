// is T in a when gives a nullable subject type T, not only a type that isn't null.
interface A { val a: Int }
class AB(override val a: Int, val b: Int) : A

fun name(x: Any?): String = when (x) {
    is Collection<*> -> x.map { name(it) }.toString()
    is Pair<*, *> -> name(x.first) + name(x.second)
    null -> "null"
    else -> x.toString()
}
fun rest(x: Any?): Int = when (x) { !is A -> -1; is AB -> x.a + x.b; else -> x.a }
fun rest2(x: Any?): Int = when (x) { !is A? -> -1; null -> -2; is AB -> x.b; else -> x.a }

fun main() {
    println(name(listOf(1, null, 2 to "a")))
    for (x in listOf(null, 1, AB(1, 2), object : A { override val a = 5 })) println(listOf(rest(x), rest2(x)))
}
