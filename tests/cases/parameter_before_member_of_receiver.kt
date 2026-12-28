// A local variable comes before a function of a nearer receiver, unless the call leaves out the receiver that it takes.
import java.util.concurrent.atomic.AtomicReference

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
fun once(block: Named.() -> String) = with(Named(16)) { block(apply { }) }
fun mayJump(x: Named?, block: Named.() -> String): String = with(Named(17)) { block(x ?: return "early") }
class Many {
    fun block(vararg a: Int) = "member of ${a.size}"
    fun <T> block(a: T, b: Int = 1) = "generic member $a"
}
fun spread(block: Any.() -> String) = with(Many()) { block(*intArrayOf(1, 2)) }
fun typed(block: Any.() -> String) = with(Many()) { block<Int>(3) }
class Taking {
    fun block(a: Taking, f: (String) -> Int) = "member ${f("abc")}"
}
fun length(s: String) = s.length
fun half(i: Int) = i / 2
fun otherReference(block: Taking.((Int) -> Int) -> String) = with(Taking()) { block(this, ::length) }
fun reference(block: Taking.((Int) -> Int) -> String) = with(Taking()) { block(this, ::half) }
fun otherLambda(block: Taking.((Int) -> Int) -> String) = with(Taking()) { block(this) { s: String -> s.length } }
fun lambda(block: Taking.((Int) -> Int) -> String) = with(Taking()) { block(this) { i: Int -> i } + block(this) { it } }
class TakingAny {
    fun block(a: TakingAny, f: (Int) -> String) = "member ${f(1)}"
    fun block(a: TakingAny, f: () -> Int) = "member ${f()}"
}
fun otherResult(block: TakingAny.((Int) -> Int) -> String) = with(TakingAny()) { block(this, fun(i: Int): String = "$i") }
fun noReceiver(block: TakingAny.(Int.() -> Int) -> String) = with(TakingAny()) { block(this, fun() = 1) }
fun withoutContext(block: context(Taking) Named.() -> String) = with(Named(19)) { block(this) }
fun ofJava(): String {
    val block = AtomicReference<Named.() -> String>({ "platform $n" }).get()
    return with(Named(15)) { block(this) }
}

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
    println(once { "lambda $n" } + mayJump(Named(18)) { "lambda $n" } + mayJump(null) { "lambda $n" })
    println(spread { "lambda" })
    println(typed { "lambda" })
    println(otherReference { "lambda ${it(8)}" } + reference { "lambda ${it(8)}" })
    println(otherLambda { "lambda ${it(8)}" } + lambda { "lambda ${it(8)}" })
    println(otherResult { "lambda" } + noReceiver { "lambda" } + withoutContext { "lambda" })
    println(ofJava())
    println(with("context") { ofContext { "lambda $n ${contextOf<String>()}" } })
}
