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

fun main() {
    member(Named(1), { "local" }, { "local $it" }, listOf(Named(2), null))
    local("ab", { "<$this>" }, { "$this $it" })
    println(Named(4).inside())
    println(inlined("abc") { length })
}
