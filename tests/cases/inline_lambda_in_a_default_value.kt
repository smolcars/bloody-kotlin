// A default value of an inline function calls the function's lambda from a lambda or object.

inline fun fromLambda(
    n: Int,
    crossinline b: (Int) -> Int,
    x: Int = run {
        val ten = n * 10
        val inner = { b(ten) + ten }
        inner()
    },
): () -> Int = { x + n }

interface Source { fun get(): Int }

inline fun fromObject(
    n: Int,
    crossinline b: (Int) -> Int,
    source: Source = object : Source { override fun get() = b.invoke(n) + 1 },
): Int = source.get() * 10 + n

fun main() {
    println(fromLambda(1, { it })())
    println(fromLambda(1, { a -> fromLambda(2, { b -> a + b })() })())
    println(fromObject(4, { it * 2 }))
    println(fromObject(4, { a -> fromObject(5, { b -> a * b }) }))
    val a = 1; val b = 2; val c = 3
    println("${fromLambda(1, { v -> fromLambda(2, { y -> v + y })() })()} ${a + b + c}")
}
