// REJECT: ambig
// Both of the program's functions take the arguments, so kotlinc doesn't look on for the library's.
fun interface Test1<T> { fun test(x: T): Boolean }
class Longer : (String) -> Boolean { override fun invoke(x: String) = x.length > 2 }
fun interface Test2<T> { fun test(x: T): Boolean }
fun <T> with(t: Test1<T>, f: () -> Unit) { println("own 1") }
fun <T> with(t: Test2<T>, f: () -> Unit) { println("own 2") }
fun main() { with(Longer()) { println("library") } }
