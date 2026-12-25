// A receiver's extension that can't take the arguments' types gives way to a
// library's function: repeat(n) { } in a lambda with a receiver.
fun Any.repeat(text: String, action: (Int) -> Unit) = action(text.length)

class C {
    val n = 2
    fun inLambda() = listOf(1).run { repeat(n) { print("a$it ") } }
    fun inClass() = repeat(n) { print("b$it ") }
    fun nested() = listOf(1).run { with("") { repeat(n) { print("e$it ") } } }
    fun extension(text: String) = listOf(1).run { repeat(text) { print("c$it ") } }
}

fun String.inExtension(n: Int) = repeat(n) { print("d$it ") }

fun main() {
    C().inLambda()
    C().inClass()
    C().nested()
    C().extension("abc")
    "".inExtension(2)
}
