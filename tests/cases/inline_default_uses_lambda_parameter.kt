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
    println(Member(5).use())
}
