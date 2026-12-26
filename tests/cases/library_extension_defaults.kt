import l.*

// An override declares no default values. It has those of the function it overrides, an extension's too.
class Sub : Impl() { fun call() = "a".show() + "b".show(2) + "c".show(suffix = "?") + plain() }
class Both : Base(), Contract { fun call() = "a".show() + "b".show(2) + plain() }
fun <T, R> on(receiver: T, block: T.() -> R) = receiver.block()

fun main() {
    println(with(Impl()) { "a".show() + "b".show(2) + "c".show(suffix = "?") + "d".show(3, "!") + show("e") + plain() })
    println(on<Contract, _>(Impl()) { "a".show() + "b".show(2) } + Sub().call())
    println(Both().call() + with(Both()) { "a".show() + plain() } + with(LibraryBoth()) { "a".show() + "b".show(2) })
    println(with(Generic()) { 1.pair() + 2.pair("x") } + with(Object) { "a".show(suffix = "o") })
}
// FILE: lib/Lib.kt
package l
interface Contract {
    fun String.show(times: Int = 1, suffix: String = "."): String
    fun show(x: String, n: Int = 1): String = x.show(n)
    fun plain(times: Int = 4): String
}
open class Impl : Contract {
    override fun String.show(times: Int, suffix: String): String = repeat(times) + suffix
    override fun plain(times: Int): String = "plain".show(times)
}
object Object : Impl()
open class Base {
    open fun String.show(times: Int, suffix: String): String = "base" + repeat(times) + suffix
    open fun plain(times: Int): String = "base$times"
}
class LibraryBoth : Base(), Contract
interface Pairs<T> { fun T.pair(other: String = "default"): String }
class Generic : Pairs<Int> { override fun Int.pair(other: String) = "$this$other" }
