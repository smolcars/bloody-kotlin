// MESSAGES:
// Only the call whose result depends on the order is reported, not the safe call of a property after it.
class Holds(val g: (Int) -> Int)
fun Int.f(): Holds? = null
class Foo {
    val f = f()
    fun f() = 42.f()?.g(1)
}
fun main() {
    println(Foo().f)
}
