// `value` names a parameter here, although a function follows on the next line.
fun shorten(value: String) = if (value.length > 3) value.take(1) + "…" else value
fun first(value: String) = if (value.length > 3) value.take(1) else value
fun number(value: Int) = if (value > 3) 1 else value
fun main() {
    println(shorten("abc") + shorten("abcd") + first("ab") + number(2))
}
