// FILE: lib/Results.kt
package library
sealed interface Data<out T> {
    class Waiting<out T>(val old: T? = null): Data<T>
    class Ready<out T>(val value: T): Data<T>
}
enum class Source { A, B }
enum class Dest { A, B; companion object }
// FILE: Main.kt
// CASE: results
import library.Data

fun <T> read(block: () -> T): T = block()
fun <T> accept(initial: T, update: (T) -> Unit): T = initial.also(update)
fun result(empty: Boolean): Int {
    val a = read { read { if (empty) Data.Waiting() else Data.Ready("abc") } }
    val b = accept(if (empty) Data.Ready("def") else Data.Waiting()) { }
    val text: Data<String> = a
    val other: Data<String> = b
    return if (text is Data.Ready) text.value.length else (other as Data.Ready).value.length
}
fun main() {
    check(result(true) == 3)
    check(result(false) == 3)
}
// CASE: enums
import library.Source
import library.Source.A
import library.Source.B
import library.Dest

fun Dest.Companion.convert(value: Source) = when (value) {
    A -> Dest.B
    B -> Dest.A
}
fun main() {
    check(Dest.convert(Source.A) == Dest.B)
    check(Dest.convert(Source.B) == Dest.A)
}
