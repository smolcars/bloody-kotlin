// functions_in_string_of_argument.kt for the second parser: the type arguments of `Unit` make the compiler use it.
fun take(block: () -> String) = block()

fun main() {
    println(take(fun(): String {
        val inner = "${(fun(): Int { return 1 })()} ${take(fun(): String { return "${(fun(): Int { return 2 })()}" })}"
        return "$inner ${(fun(): Int { return 3 })()}"
    }))
    println(Unit<Int>)
}
