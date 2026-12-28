// An unbraced else if is one value with the ifs before it, so that its literals are boxed by the
// type of the whole chain. Any other nested if has a value of its own.
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
fun t(n: Int, total: Long) {
    println("chain " + name(if (n == 0) "s" else if (n == 1) total else if (n == 2) 300 else -1))
    println("paren " + name(if (n == 0) "s" else if (n == 1) total else (if (n == 2) 300 else -1)))
    println("brace " + name(if (n == 0) "s" else if (n == 1) total else { if (n == 2) 300 else -1 }))
    println("when else if " + name(if (n == 0) "s" else when { n == 1 -> total; else -> if (n == 2) 300 else -1 }))
    println("else when " + name(if (n == 0) "s" else if (n == 1) total else when { n == 2 -> 300; else -> -1 }))
    println("brace first " + name(if (n == 0) "s" else { if (n == 1) total else if (n == 2) 300 else -1 }))
    println("when first " + name(when { n == 0 -> "s"; else -> if (n == 1) total else if (n == 2) 300 else -1 }))
    println("then " + name(if (n != 0) (if (n == 1) total else if (n == 2) 300 else -1) else "s"))
    println("then2 " + name(if (n != 0) { if (n == 1) total else if (n == 2) 300 else -1 } else "s"))
    println("four " + name(if (n == 0) "s" else if (n == 1) total else if (n == 5) 7 else if (n == 2) 300 else -1))
    println("four null " + name(if (n == 0) "s" else if (n == 1) total else if (n == 5) null else if (n == 2) 300 else -1))
    println("two " + name(if (n == 0) "s" else if (n == 1) total else 300))
    println("try " + name(if (n == 0) "s" else if (n == 1) total else try { 300 } catch (e: Exception) { -1 }))
    println("mid " + name(if (n == 0) "s" else if (n == 1) total else if (n == 2) (if (n == 2) 300 else 4) else -1))
    println("label " + name(if (n == 0) "s" else if (n == 1) total else l@ if (n == 2) 300 else -1))
    println("whole " + name(if (n == 0) total else if (n == 1) 1 else if (n == 2) 300 else -1))
}
fun main() { for (n in 0..3) t(n, 7) }
