// Without Kotlin's library, `Unit` is null in our classes. Lambdas that take it still run.
fun <T> call(f: (T) -> String, x: T): String = f(x)

fun main() {
    val unit: (Unit) -> String = { "unit" }
    val any: (Any) -> String = { "any" }
    println(unit(Unit))
    println(any(Unit))
    println(call({ x: Unit -> "generic" }, Unit))
}
