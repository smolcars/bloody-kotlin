// A default value of an inline function gives a lambda parameter to an inline operator, and calls a function `invoke` that
// isn't an operator on an `it` that isn't the parameter of that name.
class Box
inline operator fun Box.get(crossinline b: () -> Int, noinline other: () -> Int = { b() }): Int = other() + b()
inline fun indexed(crossinline block: () -> Int, x: Int = Box()[block, { 7 }]) = x

inline operator fun Box.plus(crossinline b: () -> Int): () -> Int = { b() }
inline fun added(crossinline block: () -> Int, noinline f: () -> Int = Box() + block) = f()

class Invoked { fun invoke(): Int = 100 }
inline fun withIt(crossinline it: () -> Int, noinline other: (Invoked) -> Int = { it.invoke() }) = other(Invoked()) + it()

fun main() {
    val n = 1
    val text = "ab"
    println("${indexed({ n + text.length })} ${added({ n + text.length })} ${withIt({ n + text.length })}")
}
