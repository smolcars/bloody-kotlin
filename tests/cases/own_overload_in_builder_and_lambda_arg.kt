// Program functions beside library functions when arguments are inferred inside builders or contain lambdas.
// CASE: program with takes inferred calls and collection literals inside buildList
// OPTIONS: -XXLanguage:+CollectionLiterals
// FILE: Main.kt
fun with(x: List<Int>, f: () -> Unit): String = "own:${x.size}"
fun <T> make(x: T?): List<T> = if (x == null) emptyList() else listOf(x)

class Implicit(val f: () -> Unit)
fun with(x: Implicit, f: () -> Unit): String = "own:Implicit"

fun main() {
    val r = buildList<String> {
        add(with(make(null)) { })
        add(with([1, 2]) { })
        add(with(Implicit { }) { })
    }
    println(r)
    println(with(Implicit { }) { })
}

// CASE: program with that does not take Implicit is refused rather than falling back to kotlin.with
// NAMES:
// FILE: Main.kt
class Implicit(val f: () -> Unit)
fun with(x: List<Int>, f: () -> Unit): String = "own"

fun bad() {
    with(Implicit { }) { }
}
