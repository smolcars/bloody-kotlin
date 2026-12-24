import nav.open
import nav.openOther
fun main() {
    val xs = listOf("a")
    fun open(item: String) { check(open(xs, item) == "ab") }
    fun openOther(item: String) { check(openOther(item = item, list = xs, saved = true) == "b") }
    open("b")
    openOther("b")
}
