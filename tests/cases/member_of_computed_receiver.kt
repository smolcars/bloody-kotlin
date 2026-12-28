// The member of a receiver that isn't a simple name comes before a local variable of its name, too.
class Named(val n: Int) {
    fun block() = "member $n"
    fun with(i: Int) = "member $n $i"
    operator fun plus(o: Named) = Named(n + o.n)
}

fun member(x: Named, block: Named.() -> String, with: Named.(Int) -> String, named: List<Named?>) {
    println(x.apply { println(n) }.block())
    println(x.let { Named(it.n + 1) }.block())
    println(x.run { this }.with(1))
    println((x + x).block())
    println(named[0]!!.block())
    println(named[0]?.block())
    println(named[1]?.block())
    println((if (named.size > 1) x else Named(9)).block())
    println((named[1] ?: x).with(2))
    println(named.map { it ?: x }.first().apply { }.block())
    println((x as Any as Named).block())
    val first = named[0]
    println(first?.block() + ", " + first?.with(3) + ", " + named[1]?.with(4))
}

fun local(x: String, block: String.() -> String, other: String?.(Int) -> String?) {
    println(x.apply { println(length) }.block())
    println(x.let { it + it }.block())
    println((x + x).block())
    println(listOf(x)[0].block())
    println((if (x.isEmpty()) null else x).other(1))
    println(x.let { it.takeIf { false } }.other(2))
    println(x.let { it.takeIf { false } }?.block())
    println(x.let { it }?.other(3))
    println(listOf(1, 2).map { x + it }.joinToString { it.block() }.block().block())
}

fun Named.inside(): String {
    val block: Named.() -> String = { "local" }
    return apply { }.block() + ", " + run { Named(n + 1) }.block() + ", " + block(this)
}

inline fun inlined(x: String, block: String.() -> Int): Int = x.let { it + "!" }.block() + (x + x).block()

// What the receiver tells of a variable holds for the arguments and after the call.
fun narrowing(x: Named?, y: Any, on: Boolean, block: Named.() -> String, of: Named.(Int) -> String) {
    if (on && x!!.apply { }.block() != "") println(x.n)
    if ((y as? Named)?.block() != null) println(y.n)
    if ((y as? Named)?.of(y.n) != null) println(y.n)
    if ((y as? Named)?.with(y.n) != null) println(y.n)
    requireNotNull(x) { "null" }.block()
    println(x.n)
}

fun narrowingArgument(x: Named?, with: Named.(Int) -> String) = println(requireNotNull(x) { "null" }.with(x.n))
fun narrowingVariable(x: Named?, of: Named.(Int) -> String) = println(requireNotNull(x) { "null" }.of(x.n))

fun unit(x: String?, show: Any?.() -> String, ran: Any.() -> String) {
    println(x?.let { println(it) }.show())
    println(x?.let { println(it) }?.ran())
}

fun <T : Any> none(f: (T) -> Unit): T? = null
fun elvis(block: Named.() -> String) = (none { it.n } ?: Named(9)).block()

fun jumping(x: Named, block: Named.() -> String): String {
    x.apply { return "early" }.block()
}

fun jumpingIfNull(x: String?, y: Named, block: Named.() -> String) {
    if (x == null) { y.apply { return }.block() }
    println(x.length)
}

class OfText(val n: Int) {
    fun block(a: String) = "member $a"
    fun block(a: String, f: (String) -> Int) = "member ${f(a)}"
}
fun otherArgument(x: OfText, xs: List<OfText>, block: OfText.(Int) -> String) {
    println(xs[0].block(1) + x.block(2) + x.apply { }.block("3") + x?.block(4))
}
fun otherLambda(xs: List<OfText>, block: OfText.(Int, (Int) -> Int) -> String) {
    println(xs[0].block(1) { it + 1 } + xs[0].block("a") { it.length })
}

fun long(inv: Int.() -> Int): Long = (2 + 2 * 3).inv()
fun sum(plus: Int.(Int) -> Int): Long = (1 + 2).plus(3)

fun main() {
    member(Named(1), { "local" }, { "local $it" }, listOf(Named(2), null))
    local("ab", { "<$this>" }, { "$this $it" })
    println(Named(4).inside())
    println(inlined("abc") { length })
    narrowing(Named(5), Named(6), true, { "local" }, { "local $it" })
    narrowingArgument(Named(7)) { "local $it" }
    narrowingVariable(Named(8)) { "local $it" }
    unit(null, { "<$this>" }, { "ran" })
    println(elvis { "local" } + long { 1 } + sum { it })
    println(jumping(Named(10)) { "local" })
    jumpingIfNull("abc", Named(11)) { "local" }
    otherArgument(OfText(1), listOf(OfText(2))) { "local $n $it" }
    otherLambda(listOf(OfText(3))) { i, f -> "local ${f(i)}" }
    unit("text", { "<$this>" }, { "ran" })
}
