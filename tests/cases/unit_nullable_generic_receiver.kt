// The Unit? of a safe call is the receiver of an extension of a T?.
class G(var add: ((Int) -> Unit)? = null) {
    val none: Unit? = null
    fun u(x: Int) = println("u$x")
    fun list(): List<Unit?> = listOf(null, Unit)
}

inline fun <T> T?.ifNull(block: () -> T): T = this ?: block()
fun <T> T?.or(x: T): T { println("$this|$x"); return this ?: x }
fun <T : Any> T?.nonNull(x: T): T = this ?: x
infix fun <T> T?.orElse(x: T): T = this ?: x
fun <T, R> T?.map(x: T, f: (T) -> R): R = f(this ?: x)

fun f(g: G?) {
    g?.add?.invoke(1).ifNull { println("no add") }
    println(g?.u(2).ifNull { println("null") })
    println(g?.u(3).or(Unit))
    println(g?.u(4).nonNull(Unit))
    println(g?.u(5) orElse Unit)
    println(g?.u(6).map(Unit) { "$it!" })
    println(g?.none.or(Unit))
    println(g?.list()?.get(0).or(Unit))
    val unit: Unit = g?.let { it.u(7) }.ifNull { println("let") }
    println(unit)
    for (x in listOf(null, Unit)) x.or(Unit)
}

fun early(g: G?) {
    g?.u(8).ifNull { return println("early") }
    println("late")
}

fun main() {
    f(null)
    f(G())
    f(G { println("add $it") })
    early(null)
    early(G())
}
