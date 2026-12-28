// functions_in_string_of_argument.kt with type arguments of `Unit`, which the old parser couldn't read.
fun take(block: () -> String) = block()

fun main() {
    println(take(fun(): String {
        val inner = "${(fun(): Int { return 1 })()} ${take(fun(): String { return "${(fun(): Int { return 2 })()}" })}"
        return "$inner ${(fun(): Int { return 3 })()}"
    }))
    println(Unit<Int>)
}
