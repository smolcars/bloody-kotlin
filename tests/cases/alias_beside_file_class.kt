// The class of a file named after a typealias in it doesn't hide the typealias.
import lib.Out
import lib.Outcome
import lib.outcome
fun all(l: List<Int>): List<Outcome<Int>> = l.map { Out.Bad(it) }

fun main() {
    val o: Outcome<String> = outcome()
    println(o)
    println(all(listOf(1, 2)))
}
// FILE: Star.kt
import lib.*
fun one(): Outcome<Int> = Out.Good(1)
// FILE: lib/Outcome.kt
@file:JvmName("Outcome")
package lib
sealed interface Out<out S, out F> {
    data class Good<out S>(val s: S) : Out<S, Nothing>
    data class Bad<out F>(val f: F) : Out<Nothing, F>
}
typealias Outcome<T> = Out<T, T>
fun outcome(): Outcome<String> = Out.Good("a")
