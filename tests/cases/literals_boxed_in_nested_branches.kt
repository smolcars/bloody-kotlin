// A literal takes the number class of the branch around it when it is boxed. 1!! is just 1.
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
fun t(c: Boolean, d: Boolean, e: Boolean, l: Long) {
    println("not null " + name(if (c) "s" else { if (d) l else (if (e) 1 else 2)!! }))
    println("elvis " + name(if (c) "s" else { if (d) l else ((if (e) 1 else null) ?: 2) }))
    if (e) {
        println("null " + name(if (c) "s" else { if (d) l else (if (e) 1 else null)!! }))
    }
    println("when " + name(if (c) (if (d) l else null) else { when { d -> "t"; else -> if (e) 1 else null } }))
    println("two whens " + name((if (c) when (d) { true -> { if (e) l else null }; false -> (if (e) null else { 300 }) } else "s")))
    val chain = if (c) "s" else if (d) l else 1!!
    println("chain " + name(chain))
    val braces = if (c) "s" else { if (d) l else 1!! }
    println("braces " + name(braces))
    val double = if (e) { if (d) 300 else 2.5 } else (if (c) { if (d) l else -1 } else { if (e) 1 else null })
    println("double " + name(double))
}
fun u(c: Boolean, d: Boolean, n: Int?, l: Long, m: Long?) {
    println("try " + name(if (d) n else { if (c) try { 1 } finally { print("") } else m!! }))
    println("try long " + name(if (d) n else { if (c) try { 1 } finally { print("") } else l }))
    println("if " + name(if (d) n else { if (c) (if (d) 1 else 2) else m!! }))
}
fun main() { for (n in 0..7) t(n and 1 != 0, n and 2 != 0, n and 4 != 0, 7); for (n in 0..3) u(n and 1 != 0, n and 2 != 0, 4, 7, 8) }
