// kotlinc: -Xlocal-type-aliases

// A local typealias named like a built-in type hides that type in its scope,
// also if the program has no class of such a name.
class Text(val text: kotlin.String = "own")

fun call(): kotlin.String {
    typealias String = Text
    val x = String()
    val y: String = String("typed")
    return x.text + " " + y.text
}

fun before(): kotlin.String {
    val x: String = "built-in"
    typealias String = Text
    return x + " " + String().text
}

fun main() {
    println(call())
    println(before())
}
