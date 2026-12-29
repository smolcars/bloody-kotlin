// The inner lambda waits for the types of its parameters, which the call around it gives.
fun <T> later(f: () -> T): T = f()
fun <T> id(x: T): T = x
fun <A, B> steps(a: A, f: (A) -> (A) -> B): B = f(a)(a)
fun <B> ints(f: (Int) -> (Int) -> B): B = f(1)(2)
fun <A, B> with(a: A, f: (A) -> B): B = f(a)

fun main() {
    println(later { steps("a") { a -> { b -> a + b } } })
    println(later { ints { a -> { b -> a + b } } })
    println(with(3) { x -> ints { a -> { b -> listOf(x, a, b) } } })
    println(ints { a -> { b -> ints { c -> { d -> a + b + c + d } } } })
    println(steps(0) { a -> { b -> steps(1L) { c -> { d -> a + b + c + d } } } })
    val given = later { with("s") { s -> { n: Int -> s.repeat(n) } } }
    println(given(2))
    val sum: Int = later { later { ints { a -> { b -> a * b } } } }
    println(sum)
    println(id(later { listOf(ints { a -> { b -> if (a < b) null else b } }) }))
}
