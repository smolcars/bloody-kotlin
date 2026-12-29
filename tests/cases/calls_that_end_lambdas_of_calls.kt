// The call and the end of its lambda are inferred together.
class Names<K, V>(val names: Map<K, V>) {
    operator fun get(key: K): V? = names[key]
}

fun text(): String = "text"

fun <T> both(a: T, b: T): List<T> = listOf(a, b)

fun label(x: Int): String = "label $x"

fun kind(x: Any?): String = if (x == null) "null" else x::class.java.simpleName + " " + x

fun <T> made(value: T): List<() -> String> = listOf(object : () -> String { override fun invoke() = "$value" }, { "b" })

fun show(c: Boolean) {
    val names = Names(mapOf("a" to "x"))
    println(kind(run { if (c) names.get("a") else text() }))
    println(kind(run { if (c) names["b"] else text() }))
    println(kind(run { names.get("a") ?: text() }))
    println(kind(run { names["b"] ?: text() }))
}

fun main() {
    println(made(1).map { it() })
    println(both(::label, { it.inc() }).map { it(1) })
    for (c in listOf(true, false)) show(c)
}
