// The value takes the innermost receiver that fits, and the builder's own type stays open.
fun numbers(block: MutableList<String>.() -> Unit): List<Int> = buildList {
    with(mutableListOf<String>()) { block() }
    add(1)
}

fun texts(block: MutableList<String>.() -> Unit) = buildList {
    with(mutableListOf(1)) { block() }
    add("b")
}

class Lines(val lines: MutableList<String>) {
    fun counts(block: Lines.() -> Unit) = buildMap {
        block()
        put("lines", lines.size)
    }
}

fun main() {
    println(numbers { add("a") })
    println(texts { add("a") })
    println(Lines(mutableListOf()).counts { lines += "a" })
}
