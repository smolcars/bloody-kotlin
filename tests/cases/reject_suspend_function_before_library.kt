// REJECT: can only be called from a coroutine
// kotlinc chooses the program's function before it finds out that it can't be called here. It doesn't look on for the library's.
fun interface Test<T> { fun test(x: T): Boolean }
class Longer : (String) -> Boolean { override fun invoke(x: String) = x.length > 2 }
suspend fun <T> with(t: Test<T>, f: () -> Unit) { println("own") }
fun main() { with(Longer()) { println("library") } }
