fun <T> id(t: T) = t
fun a(x: Unit?) = listOf(x == Unit, Unit == x, x != Unit, x === Unit)
fun b(x: Unit?, y: Unit?) = x == y
fun c(x: Unit?) = when (x) { Unit -> "unit"; null -> "null"; else -> "else" }

fun main() {
    println(listOf(null, Unit).map { a(it) })
    println(listOf(b(null, null), b(null, Unit), b(Unit, Unit)))
    println(listOf(null, Unit).map { c(it) })
    println(listOf(Unit).firstOrNull() == Unit)
    println(id<Unit?>(null) == Unit)
}
