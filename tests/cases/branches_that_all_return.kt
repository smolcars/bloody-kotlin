// The end of these functions is never reached.
fun plain(c: Boolean): Int {
    val v: Int = if (c) return 1 else return 2
}
fun mixed(c: Boolean): Int {
    val x = if (c) try { "s" } finally { return 3 } else return 4
}
fun whens(n: Int): Int {
    val x: String = when (n) { 0 -> return 5; 1 -> throw IllegalStateException(); else -> { return 6 } }
}
fun caught(c: Boolean): Int {
    val x: Int = try { if (c) throw IllegalStateException() else return 7 } catch (e: IllegalStateException) { return 8 }
}
// An operand that jumps can still have a type.
fun plus(): Int { return 1 + try { 2 } finally { return 9 } }
fun plusAssign(): Int {
    var x = 1
    x += try { 2 } finally { return 42 }
    return x
}
fun main() {
    println("${plain(true)} ${plain(false)} ${mixed(true)} ${mixed(false)} ${whens(0)} ${whens(2)}")
    println("${caught(true)} ${caught(false)} ${plus()} ${plusAssign()}")
}
