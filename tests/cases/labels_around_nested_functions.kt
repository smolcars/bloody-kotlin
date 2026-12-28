// A label around a function is not one for the functions in it, also not for those in a string.
// The old parser couldn't read the type arguments of `Unit`.
fun main() {
    val text = outer@ (fun(): String {
        val inner = "${(fun(): Int { return 1 })()} ${(fun(): Int { return 2 })()}"
        return "$inner ${(fun(): String { return "${(fun(): Int { return 3 })()}" })()}"
    })
    println(text())
    val named = a@ (`fun$1`@ fun(): Int { return@`fun$1` 4 })
    println(named())
    println(Unit<Int>)
}
