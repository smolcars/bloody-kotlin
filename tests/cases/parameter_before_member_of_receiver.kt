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
    return block(this) + " " + run { block(this) } + " " + this.block() + with(this) { block() }
}
fun outer(block: Named.() -> String) = with(Named(8)) { listOf(1, 2).map { block(this) } }
fun unsafe(block: (Named.() -> String)?) = with(Named(11)) { block(this) }
fun <T> generic(t: T, block: T.() -> String) = with(Named(12)) { block(this) } + with(Named(13)) { block(t) }
fun computed(block: Named.() -> String) = with(Named(14)) { block("a-b".filter { it != '-' }) }
class Many {
    fun block(vararg a: Int) = "member of ${a.size}"
    fun <T> block(a: T, b: Int = 1) = "generic member $a"
}
fun spread(block: Any.() -> String) = with(Many()) { block(*intArrayOf(1, 2)) }
fun typed(block: Any.() -> String) = with(Many()) { block<Int>(3) }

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
    println(unsafe { "lambda" })
    println(generic("t") { "lambda $this" })
    println(computed { "lambda" })
    println(spread { "lambda" })
    println(typed { "lambda" })
    println(with("context") { ofContext { "lambda $n ${contextOf<String>()}" } })
}
