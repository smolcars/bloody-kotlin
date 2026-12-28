// REJECT: type mismatch: inferred type is Int but String was expected
// An import under another name hides a library's function, so the call can only be of the program's.
import kotlin.Char as Letter

fun Char(x: String): String = "own $x"

fun main() {
    println(Letter(65))
    println(Char(65))
}
