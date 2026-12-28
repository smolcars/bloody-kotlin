// Copies of inline functions and lambdas inside of each other: arguments, captures and class names that must not be mixed up.
inline fun order(b: (Int, Int) -> Int) = b(1, b(2, 3))
inline fun thrice(b: (Int, Int, Int) -> Int) = b(b(1, 2, 3), 4, b(5, b(6, 7, 8), 9))
interface Op { fun op(x: Int): Int }
inline fun explicit(crossinline b: (Int) -> Int): Op = object : Op { override fun op(x: Int) = b.invoke(x) + b(x) }
inline fun explicitDeep(crossinline b: (Int) -> Int): Op = object : Op {
    val first = b.invoke(1)
    override fun op(x: Int) = object : Op { override fun op(x: Int) = b.invoke(x) - first }.op(x + 1)
}
inline fun later(n: Int, crossinline b: (Int) -> Int): () -> Int { val x = n * 10; return { b(x) + x } }
inline fun laterObject(n: Int, crossinline b: (Int) -> Int): Op { val x = n * 10; return object : Op { override fun op(y: Int) = b(x) + x + y } }
inline fun withDefault(n: Int, m: Int = n + 1, crossinline b: (Int) -> Int = { it * m }): (Int) -> Int = { b(it) + n }
inline fun runIt(b: () -> Int) = b()
inline fun forwards(crossinline b: (Int) -> Int): () -> Int = { runIt { later(2, b)() } + laterObject(3, b).op(1) }

fun main() {
    println(order { x, y -> x * 100 + y })
    println(thrice { x, y, z -> x * 7 + y * 3 + z })
    println(explicit { it * 3 }.op(4))
    println(explicitDeep { x -> explicitDeep { y -> x * y }.op(x) }.op(4))
    run { val x = 3; println(later(1) { y -> x * y }()) }
    run { val x = 3; println(laterObject(1) { y -> later(2) { z -> x * y + z }() + x }.op(5)) }
    println(withDefault(2) { x -> withDefault(x)(3) }(4))
    println(withDefault(2, 9) { x -> withDefault(x, b = { y -> withDefault(y)(x) })(3) }(4))
    println(forwards { x -> x + 1 }())
    println(forwards { x -> forwards { y -> x * y }() }())
}
