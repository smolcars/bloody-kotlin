private fun bridge(s: String) = "\uD83C" + s + "\uDF09"
private const val head = "\uD83C"
private const val tail = "\uDF09"
private const val width = head.length
private fun choose(s: String) = when (s) {
    "\uD83C" -> 1
    "\uDF09" -> 2
    head + tail -> 3
    "a" -> 4
    else -> 0
}
fun main() {
    check(bridge("") == "\uD83C\uDF09")
    check(bridge("x")[0].code == 0xd83c)
    check(bridge("x")[2].code == 0xdf09)
    check(width == 1 && tail[0].code == 0xdf09)
    check(head + tail == "🌉")
    check(choose(head) == 1 && choose(tail) == 2)
    check(choose("🌉") == 3 && choose("a") == 4 && choose("b") == 0)
}
