import library.Wrap

fun box(): Wrap = Wrap { child -> child() }
fun main() {
    var value = 0
    Wrap(box()) { value++ }
    check(value == 1)
}
