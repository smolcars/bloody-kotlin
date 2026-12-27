// A function that is an argument has the name of the called function as its label. The functions in its strings do not.
fun take(block: () -> String) = block()

fun main() {
    println(take(fun(): String {
        val inner = "${(fun(): Int { return 1 })()} ${take(fun(): String { return "${(fun(): Int { return 2 })()}" })}"
        return "$inner ${(fun(): Int { return 3 })()}"
    }))
}
