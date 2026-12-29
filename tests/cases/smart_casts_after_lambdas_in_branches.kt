// A lambda that ends a branch assigns a variable. The code after the branches still knows what the variable was before.
fun <T> id(x: T): T = x
fun text() = "text"
fun branch(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k = if (c) run { r = "ab"; 1 } else 2; return r.length + k }
fun strings(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k = if (c) run { r = "ab"; id(text()) } else text(); return r.length + k.length }
fun mixed(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k = if (c) run { r = "ab"; text() } else 2; return r.length + "$k".length }
fun inCall(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k = if (c) id(run { r = "ab"; 1 }) else 2; return r.length + k }
fun nested(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k = if (c) (if (t == "x") run { r = "ab"; 1 } else 3) else 2; return r.length + k }
fun whens(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k = when { c -> run { r = "ab"; 1 } else -> 2 }; return r.length + k }
fun tries(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k = try { run { r = "abc"; if (c) 1 else 2 } } catch (e: Exception) { 3 }; return r.length + k }
fun elvis(t: String?, o: Int?): Int { var r = t; if (r == null) return -1; val k = o ?: run { r = "ab"; 1 }; return r.length + k }
fun left(t: String?, o: Int?): Int { var r = t; if (r == null) return -1; val k = run { r = "ab"; o } ?: 7; return r.length + k }
fun givesLambda(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k = if (c) run { r = "ab"; { x: Int -> x + 1 } } else { x: Int -> x }; return r.length + k(1) }
fun givesLater(t: String?, c: Boolean): Int { var r = t; if (r == null) return -1; val k: (Int) -> Int = if (c) run { r = "ab"; { it + 1 } } else { x -> x }; return r.length + k(1) }

fun main() {
    for (c in listOf(true, false)) {
        println("${branch("text", c)} ${strings("text", c)} ${mixed("text", c)} ${inCall("text", c)} ${nested("text", c)} ${nested("x", c)}")
        println("${whens("text", c)} ${tries("text", c)} ${elvis("text", if (c) null else 5)} ${left("text", if (c) null else 5)} ${givesLambda("text", c)} ${givesLater("text", c)}")
    }
}
