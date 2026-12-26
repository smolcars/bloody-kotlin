// A guard on its own line: the file is read from the tree of Kotlin's grammar.
fun kind(a: Any) = when (a) {
    is String
        if a.length == 2 -> "pair"
    else -> "other"
}
fun main() {
    val a = "\uD83D\uDE00"
    println("$a ${kind(a)}")
    for (s in listOf("x\uD83D\uDE00y", "\uD83D", "\uDE00\uD83D", "\uD83D${a}\uDE00", "\uD83D\u0041\u00e9", "😀"))
        println(s.map { it.code.toString(16) })
}
