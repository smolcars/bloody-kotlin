// The types in a builder's body are open. Those of the calls after it aren't, so that they are
// inferred as in a file without a builder.

fun <T> last(a: T, b: T): T = b
fun <T> id(x: T): T = x
fun <T> maybe(x: T): T? = x
fun name(x: Any?): String = "${x?.javaClass?.simpleName} $x"

fun built() = buildList { add(id('x')) }

fun main() {
    val c = "".isEmpty()
    val long = 7L
    println(built())
    println(long + (if (c) last(long, 3) else 1!!))
    println(name(last(long, maybe(3) ?: 1)))
    val branches = if (c) maybe(3) ?: 0 else long
    println(name(branches))
    println(name(last(if (!c) long else 2!!, id(if (c) 4 else 5))))
    for (each in 1..(if (c) maybe(3)!! else 4)) print(each)
    println(buildMap { put(id("a"), if (c) maybe(1) else null) })
    println(name(long * (maybe(2) ?: 1)))
}
