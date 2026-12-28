// A local variable comes before a function of a nearer receiver, unless the call leaves out the receiver that it takes.
class Named(val n: Int) {
    fun block(a: Named) = "member ${a.n}"
    fun block(a: Named, b: Int) = "member ${a.n} $b"
    fun block(a: String) = "member $a"
    fun block() = "member"
}

fun Named.other(a: Named) = "extension ${a.n}"

inline fun inlined(crossinline block: Named.() -> String) = with(Named(1)) { block(this) }
fun called(block: Named.() -> String) = with(Named(2)) { block(this) + " " + block() + " " + block("text") }
fun plain(block: (Named) -> String) = with(Named(3)) { block(this) + " " + block() }
fun nullable(block: (Named.() -> String)?) = with(Named(4)) { if (block != null) block(this) else "" }
fun two(block: Named.(Int) -> String) = with(Named(5)) { block(this, 6) + " " + block(this) }
fun ofExtension(other: Named.() -> String) = with(Named(7)) { other(this) + " " + other() }
fun Named.inExtension(): String {
    val block: Named.() -> String = { "local $n" }
    return block(this) + " " + run { block(this) } + " " + apply { println(block(this)) }.block()
}
fun outer(block: Named.() -> String) = with(Named(8)) { listOf(1, 2).map { block(this) } }

context(s: String) fun ofContext(block: context(String) Named.() -> String) = with(Named(9)) { block(this) }

fun main() {
    println(inlined { "lambda $n" })
    println(called { "lambda $n" })
    println(plain { "lambda ${it.n}" })
    println(nullable { "lambda $n" })
    println(two { "lambda $n $it" })
    println(ofExtension { "lambda $n" })
    println(Named(10).inExtension())
    println(outer { "lambda $n" })
    println(with("context") { ofContext { "lambda $n ${contextOf<String>()}" } })
}
