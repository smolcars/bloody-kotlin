// A generic call is inferred with the branches it is in, so the literals beside it follow the
// rules of the whole expression too.
fun <T> id(x: T): T = x
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
fun t(n: Int, total: Long, none: Long?) {
    println("chain " + name(if (n == 0) id("s") else if (n == 1) total else if (n == 2) 300 else -1))
    println("chain call " + name(if (n == 0) "s" else if (n == 1) id(total) else if (n == 2) 300 else -1))
    println("brace " + name(if (n == 0) id("s") else if (n == 1) total else { if (n == 2) 300 else -1 }))
    println("whole " + name(if (n == 0) id(total) else if (n == 1) 1 else if (n == 2) 300 else -1))
    println("null first " + name(if (n == 0) null else if (n == 1) id(total) else if (n == 2) 300 else -1))
    println("elvis " + name(id(none) ?: if (n == 1) 1 else 2))
    println("elvis other " + name(id(none) ?: if (n == 1) "s" else 2))
    println("elvis in branch " + name(if (n == 0) id("s") else none ?: (if (n == 1) 1 else 2)))
    println("elvis beside long " + name(if (n == 0) id(total) else none ?: (if (n == 1) 1 else 2)))
    val any: Any? = if (n == 0) id(total) else if (n == 1) null else if (n == 2) 3 else 4
    println("any " + name(any))
    val nulls: Any? = if (n == 0) null else if (n == 1) id(total) else (if (n == 2) 3 else null)
    println("nulls " + name(nulls))
    val value = if (n == 0) id("s") else if (n == 1) total else if (n == 2) 300 else -1
    println("value " + name(value))
    val whole = when { n == 0 -> id(total); n == 1 -> 1; else -> if (n == 2) 300 else -1 }
    println("when " + name(whole))
    val tried = try { id(total) } catch (e: Exception) { if (n == 2) 300 else -1 }
    println("try " + name(tried))
    val first = none ?: if (n == 1) id("s") else 2
    println("first " + name(first))
    val right: Any = none ?: if (n == 1) id("s") else 2
    println("right " + name(right))
}
fun main() { for (n in 0..3) t(n, 7, if (n == 3) 9 else null) }
