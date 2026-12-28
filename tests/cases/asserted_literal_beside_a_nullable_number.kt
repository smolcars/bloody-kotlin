// A literal before a !! is a Long beside a Long?, too, where a call takes the result.
fun <T> id(x: T): T = x

fun show(x: Any?) = println("$x ${x?.javaClass}")

fun main() {
    val l = 5L
    for (ln in listOf(7L, null)) {
        for (c in listOf(true, false)) {
            show(listOf(if (c) ln else (-(2147483648))!!)[0])
            show(listOf<Any?>(if (c) ln else (-(2147483648))!!)[0])
            show(listOf(if (c) ln else 2!!)[0])
            show(id(if (c) ln else 2!!))
            show(run { run { when { c -> { l!! }; ln == null -> { (-(2147483648))!! }; else -> { if (c) ln else 1 } } } })
            show(listOf<Any?>(try { if (c) l else (-(2147483648))!! } catch (_: Exception) { 3 as Int? })[0])
        }
    }
}
