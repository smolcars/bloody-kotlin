// A finally that jumps throws away the value of its try, so the code after it never runs.
// The try still has the type of its blocks.
fun returns(x: String): String {
    val a = try { x } finally { try { } catch (e: Exception) { }; return "finally" }
}
fun name(x: Any) = "other $x"
fun name(x: Int) = "int $x"
fun inBranch(c: Boolean, x: String): Any {
    val a = if (c) try { x } finally { return 1 } else 2
    return name(a)
}
fun nested(c: Boolean, x: String): Int {
    var a: Any = 1
    a = if (c) try { x } finally { return 1 } else x
    return a.length
}
fun loops(): Int {
    var n = 0
    while (n < 3) { val a = try { n++ } finally { continue } }
    return n
}
fun main() { println(returns("try")); println(inBranch(true, "x")); println(inBranch(false, "x")); println(nested(false, "four")); println(loops()) }
