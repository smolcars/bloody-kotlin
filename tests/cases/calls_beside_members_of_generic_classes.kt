// Inside of a generic class its type parameters are types like others. For a receiver of the class they are the receiver's type arguments.
fun interface Test<T> { fun test(x: T): Boolean }
class Longer : (String) -> Boolean { override fun invoke(x: String) = x.length > 2 }
open class Own<T> {
    fun go(t: Test<T>, f: () -> Unit) = "member"
    fun with(t: Test<T>, f: () -> Unit) { println("own") }
    fun call() { with(Longer()) { println("library") } }
}
class OfOwnStrings : Own<String>() { fun callOwn() { with(Longer()) { println("library") } } }
class OfNumbers : Own<Int>() { fun callOwn() { with(Longer()) { println("library") } } }
class OfOwn<T> : Own<T>() { fun callOwn() { with(Longer()) { println("library") } } }
class OfCompanion : Own<Int>() {
    companion object : Own<String>()
    fun callOwn() { with(Longer()) { println("library") } }
}
fun <T> Own<T>.go(t: (String) -> Boolean, f: () -> Unit) = "extension"
fun <T> outer(f: () -> Unit) {
    fun with(t: Test<T>, f: () -> Unit) { println("local") }
    with(Longer()) { println("library") }
}
class OfStrings { val own = Own<String>() }
fun main() {
    Own<Int>().call()
    println(Own<Int>().go(Longer()) { })
    println(Own<String>().go(Longer()) { })
    println(OfStrings().own.go(Longer()) { })
    outer<Int> { }
    with(Own<Int>()) { println(go(Longer()) { }) }
    with(Own<String>()) { println(go(Longer()) { }) }
    OfOwnStrings().callOwn()
    OfNumbers().callOwn()
    OfOwn<String>().callOwn()
    OfCompanion().callOwn()
}
