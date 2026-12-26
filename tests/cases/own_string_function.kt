// A program's own extensions of String come before the standard library's of
// the same name and parameters, also those the compiler builds in.
fun String.uppercase() = "own"
fun String.toInt() = "own"
fun CharSequence.isEmpty() = "own"
fun String.substring(from: Int) = "own"
fun String.substring(from: Int, to: Int) = "own"
fun String.substring(from: String) = "own"

fun String.inside() = isEmpty().toString() + " " + substring(1)

fun main() {
    println("a".uppercase() + " " + "1".toInt() + " " + "a".lowercase())
    println("".isEmpty().toString() + " " + StringBuilder().isEmpty() + " " + "abc".substring(1))
    println("abc".substring(1, 2) + " " + "abc".substring("b"))
    println("abc".inside() + " " + with("abc") { substring(1) } + " " + listOf(1).isEmpty())
}
