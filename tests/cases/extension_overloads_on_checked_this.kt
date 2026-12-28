// `this` is a String and still a V, and only one of the extensions takes it.

fun String.run(n: Int): String = this + n
fun List<String>.run(n: Int): List<String> = map { it + n }
fun Map<String, String>.run(n: Int): String = "$size$n"

@Suppress("UNCHECKED_CAST")
fun <V> V.ifText(n: Int): V = if (this is String) run(n) as V else this

fun main() {
    println("a".ifText(1))
    println(5.ifText(1))
}
