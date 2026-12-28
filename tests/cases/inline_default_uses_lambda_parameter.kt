// The default value of an inline function's parameter that uses another parameter, a lambda that is inlined.
interface Get {
    fun get(): Int
}

inline fun lambda(crossinline block: () -> Int, noinline other: () -> Int = { block() }) = other()
inline fun invoked(crossinline block: () -> Int, noinline other: () -> Int = { block.invoke() }) = other()
inline fun direct(block: () -> Int, x: Int = block.invoke()) = x
inline fun instance(crossinline block: () -> Int, other: Get = object : Get { override fun get() = block() + 1 }) = other.get()
inline fun deep(crossinline block: () -> Int, noinline other: () -> Int = { listOf(1).map { it + block() }[0] }) = other() + block()
inline fun forwards(crossinline block: () -> Int) = lambda(block)
inline fun wraps(crossinline block: () -> Int) = lambda({ block() + 1 })
inline fun shadows(crossinline block: () -> Int, noinline other: (Int) -> Int = { block -> block + 1 }) = other(block())
inline fun given(crossinline block: () -> Int, x: Int = lambda(block, { 7 })) = x
inline fun givenOn(crossinline block: () -> Int, x: Int = lambda(block)) = x + block()
inline fun givenTwice(crossinline block: () -> Int, noinline other: () -> Int = { lambda(block) + 1 }) = other()
inline fun invokedInDefault(crossinline block: () -> Int, other: Get = object : Get { override fun get() = block.invoke() + 1 }) = other.get()
inline fun invokedInBody(crossinline block: () -> Int): Get = object : Get {
    fun block() = 100
    val first = block.invoke()
    override fun get() = first + block.invoke() + listOf(1).map { it + block.invoke() }[0]
}
inline fun compares(crossinline by: (String) -> Int, order: Comparator<String> = compareBy(by)) = order.compare("a", "bbb")
inline operator fun Int.plus(crossinline block: () -> Int): () -> Int = { this + block() }
inline fun operand(crossinline block: () -> Int, noinline other: () -> Int = 1 + block) = other() + block()
class Named { fun block(a: Named) = 100; fun block() = 200 }
inline fun receiver(crossinline block: Named.() -> Int, noinline other: Named.() -> Int = { block.invoke(this) }) = Named().other()
inline fun receiverInBody(crossinline block: Named.() -> Int) = with(Named()) { block.invoke(this) + block(this) }
inline fun nearer(crossinline block: () -> Int) = with(Named()) { block.invoke() }

class Member(val base: Int) {
    inline fun lambda(crossinline block: () -> Int, noinline other: () -> Int = { base + block() }) = other() + block()
    fun use(): Int { val n = 1; return lambda({ n + base }) }
}

fun main() {
    val n = 1
    val text = "ab"
    println(lambda({ n + text.length }))
    println(lambda({ n }, { 7 }))
    println(invoked({ n + text.length }))
    println(direct({ n + text.length }))
    println(instance({ n + text.length }))
    println(deep({ n + text.length }))
    println(forwards({ n + text.length }) + wraps { n })
    println(shadows({ n }))
    println(given({ n }))
    println(givenOn({ n + text.length }))
    println(givenTwice({ n + text.length }))
    println(invokedInDefault({ n + text.length }))
    println(invokedInBody({ n + text.length }).get())
    println(compares({ it.length * n }))
    println(operand({ n + text.length }))
    println(receiver({ n + text.length }))
    println(receiverInBody({ n + text.length }))
    println(nearer({ n + text.length }))
    println(Member(5).use())
}
