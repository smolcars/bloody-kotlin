import library.Data

fun <T> read(block: () -> T): T = block()
fun <T> accept(initial: T, update: (T) -> Unit): T = initial.also(update)
fun result(empty: Boolean): Int {
    val a = read { read { if (empty) Data.Waiting() else Data.Ready("abc") } }
    val b = accept(if (empty) Data.Ready("def") else Data.Waiting()) { }
    val text: Data<String> = a
    val other: Data<String> = b
    return if (text is Data.Ready) text.value.length else (other as Data.Ready).value.length
}
fun main() {
    check(result(true) == 3)
    check(result(false) == 3)
}
