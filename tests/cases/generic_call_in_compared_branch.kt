// A generic call whose type only the operand's place gives: equals' and String.plus's Any?.
fun <T> make(): T = null as T
fun <T> makeNullable(): T? = null
fun <T> cast(x: Any?): T = x as T
fun yes() = System.nanoTime() > 0

fun equality(x: Any?, l: Long, n: Int?, s: String) {
    println("${x == (makeNullable() ?: make())} ${x != (makeNullable() ?: make())}")
    println("${x === (makeNullable() ?: make())} ${x !== (makeNullable() ?: make())}")
    println("${x == if (yes()) make() else make()} ${x == when { yes() -> make(); else -> make() }} ${x == try { make() } finally {}}")
    println("${s == (makeNullable() ?: make())} ${l == (n ?: make())} ${s === if (yes()) cast("b") else cast("a")}")
    println("${x == (n ?: cast("a"))} ${s == (n ?: cast("a"))} ${s == if (yes()) cast(5) else cast("a")}")
    val z = x == (makeNullable() ?: make())
    println(z == (x === make()))
}

fun others(x: Any?, l: Long, n: Int?, s: String) {
    println(s + (makeNullable() ?: make()) + (n ?: cast("b")) + if (yes()) make() else make())
    println("${s < (makeNullable() ?: "b")} ${x in (makeNullable() ?: listOf(null))} ${1..(makeNullable() ?: 3)}")
    println("${l + (makeNullable() ?: 1)} ${l + (n ?: 1)} ${l == (n ?: 5L)} ${s == (n ?: "a")} ${x == if (yes()) 0 else l}")
}

fun main() {
    equality(null, 5, null, "a")
    others(null, 5, null, "a")
}
